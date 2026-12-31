import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

/**
 * Verifies that src/schema.js, which the JSON editor builds its forms from,
 * still matches the mod: every content type, every field of the data classes
 * with its kind and default, and the values of the enums that name a source.
 * Also checks the texts in app/locales: English must have every one that the
 * editor uses, Spanish must be complete, and any other language may miss some,
 * which show in English.
 * <p>
 * Usage: {@code java tools/CheckEditorSchema.java [MOD] [LANGUAGE]}, from the root of
 * the editor's branch. MOD is a folder with one of the mod's branches checked out;
 * without it, only the texts are checked. With a LANGUAGE code, prints the
 * texts that language still misses.
 * Like CheckDocsParity, it needs no compilation step and exits 1 on any error.
 * <p>
 * The classes are read as text, not compiled: they need Gson and Minecraft.
 */
public class CheckEditorSchema {

    static final Path SCHEMA = Paths.get("src/schema.js");
    static final String CLASSES = "common/src/main/java/com/github/arrivedbog593/customgear";

    /** The mod's classes, or null to check only the translations. */
    static Path classes;

    static final List<String> errors = new ArrayList<>();

    static Map<String, Object> structs;

    /** A field of a data class. {@code initial} is its literal default, or null. */
    record Field(String type, String initial) {}

    public static void main(String[] args) throws IOException {
        if (!Files.isRegularFile(SCHEMA)) fail("Cannot find " + SCHEMA + ". Run this from the root of the editor's branch.");
        String language = null;
        for (String arg : args) {
            // Language codes are lowercase, with a hyphen for a variant; anything else is a folder.
            if (!Files.isDirectory(Paths.get(arg)) && arg.matches("[a-z]{2,3}(-[a-z]+)?")) language = arg;
            else classes = Paths.get(arg).resolve(CLASSES);
        }
        if (classes != null && !Files.isDirectory(classes)) fail("Cannot find " + classes + ". Is that folder one of the mod's branches?");
        Map<String, Object> schema = module(SCHEMA);
        structs = object(schema.get("structs"));

        int fields = 0;
        if (classes != null) {
            for (String name : structs.keySet()) fields += checkStruct(name);
            checkTypes(schema);
            checkEnums(schema);
        }
        try {
            checkTexts(schema, language);
        } catch (IllegalStateException e) {
            errors.add(e.getMessage());
        }

        errors.forEach(e -> System.out.println("ERROR  " + e));
        System.out.println(errors.isEmpty()
                ? classes == null ? "The texts are right. Not compared with the mod: no folder given."
                : "The editor matches the mod: " + object(schema.get("types")).size() + " types, " + fields + " fields."
                : errors.size() + " error(s). See README.md.");
        System.exit(errors.isEmpty() ? 0 : 1);
    }

    static void fail(String message) {
        System.err.println(message);
        System.exit(1);
    }

    // ----------------------------------------------------------------- fields

    /** @return how many fields the struct declares itself */
    static int checkStruct(String name) throws IOException {
        Map<String, Object> struct = object(structs.get(name));
        Map<String, Field> java = javaFields((String) struct.get("java"));
        Map<String, Object> own = object(struct.get("fields"));
        Set<String> ignored = struct.containsKey("ignored") ? new HashSet<>(strings(struct.get("ignored"))) : Set.of();
        String parent = (String) struct.get("extends");
        Set<String> inherited = parent == null ? Set.of() : allFields(parent);

        for (String field : java.keySet()) {
            if (!own.containsKey(field) && !ignored.contains(field)) {
                errors.add(name + "." + field + ": in " + struct.get("java") + ", not in the editor");
            }
        }
        for (Map.Entry<String, Object> e : own.entrySet()) {
            Field field = java.get(e.getKey());
            if (field == null) {
                // A child may redefine a field it inherits, to change its help. And
                // the patch classes leave out "type", which only the parser reads.
                if (!inherited.contains(e.getKey()) && !e.getKey().equals("type")) {
                    errors.add(name + "." + e.getKey() + ": in the editor, not in " + struct.get("java"));
                }
                continue;
            }
            checkField(name + "." + e.getKey(), resolve(object(e.getValue())), field);
        }
        return own.size();
    }

    static Set<String> allFields(String name) {
        Map<String, Object> struct = object(structs.get(name));
        Set<String> all = new HashSet<>(object(struct.get("fields")).keySet());
        if (struct.get("extends") != null) all.addAll(allFields((String) struct.get("extends")));
        return all;
    }

    /** Follows "same", as the editor does. */
    static Map<String, Object> resolve(Map<String, Object> def) {
        String same = (String) def.get("same");
        if (same == null) return def;
        String[] path = same.split("\\.");
        Map<String, Object> target = object(object(object(structs.get(path[0])).get("fields")).get(path[1]));
        Map<String, Object> merged = new LinkedHashMap<>(resolve(target));
        merged.putAll(def);
        merged.remove("same");
        return merged;
    }

    static void checkField(String where, Map<String, Object> def, Field field) {
        String type = (String) def.get("type");
        Set<String> expected = switch (field.type()) {
            case "int", "Integer" -> Set.of("int");
            case "float", "Float", "double", "Double" -> Set.of("float");
            case "boolean", "Boolean" -> Set.of("bool");
            case "String" -> Set.of("string", "enum", "color");
            case "JsonObject" -> Set.of("json");
            case "JsonElement" -> Set.of("fall");
            default -> field.type().startsWith("List<") ? Set.of("list", "pattern")
                    : field.type().startsWith("Map<") ? Set.of("map", "keyed", "names", "keyedNames", "refs")
                    : Set.of("object");
        };
        if (!expected.contains(type)) {
            errors.add(where + ": is \"" + type + "\" in the editor and " + field.type() + " in the mod");
        }
        // Of a list or a map, what it holds: List<EffectData>, Map<String, PieceData>...
        if (def.get("of") != null || type.equals("object")) {
            String struct = innerStruct(def);
            String java = field.type().replaceAll(".*[<, ]([A-Za-z0-9_.]+)>+$", "$1").replaceAll(".*\\.", "");
            if (struct != null) {
                String name = ((String) object(structs.get(struct)).get("java")).replaceAll(".*\\.", "");
                if (!name.equals(java)) errors.add(where + ": holds " + struct + " in the editor and " + java + " in the mod");
            }
        }
        if (field.initial() != null) {
            Object value = def.get("default");
            if (value == null) {
                errors.add(where + ": the mod's default is " + field.initial() + ", and the editor does not say so");
            } else if (!sameValue(value, field.initial())) {
                errors.add(where + ": defaults to " + value + " in the editor and " + field.initial() + " in the mod");
            }
        }
    }

    static String innerStruct(Map<String, Object> def) {
        Object struct = def.get("struct");
        if (struct != null) return (String) struct;
        return def.get("of") == null ? null : innerStruct(object(def.get("of")));
    }

    static boolean sameValue(Object value, String literal) {
        if (value instanceof Double number) {
            try {
                return number == Double.parseDouble(literal.replaceAll("[fFdDL]$", ""));
            } catch (NumberFormatException e) {
                return false;
            }
        }
        return literal.equals(value instanceof String ? "\"" + value + "\"" : value.toString());
    }

    // ------------------------------------------------------------ the classes

    static final Pattern MEMBER = Pattern.compile(
            "(?:@SerializedName\\(\"([^\"]+)\"\\)\\s*)?(?:@JsonAdapter\\([^)]*\\)\\s*)?"
                    + "public\\s+(?!static|final|class|record|enum|abstract)([\\w.]+(?:<[\\w.<>, ]+>)?)\\s+(\\w+)\\s*(?:=\\s*([^;]+))?;");

    /** JSON name → field, of a class such as "GearData.PieceData", without inherited ones. */
    static Map<String, Field> javaFields(String qualified) throws IOException {
        String[] names = qualified.split("\\.");
        String source = Files.readString(classes.resolve("data").resolve(names[0] + ".java"));
        // Comments hold sample JSON and code: gone, so only real members match.
        source = source.replaceAll("(?s)/\\*.*?\\*/", "").replaceAll("//[^\\n]*", "");
        String name = names[names.length - 1];

        Map<String, Field> fields = new LinkedHashMap<>();
        Matcher record = Pattern.compile("record " + name + "\\(([^)]*)\\)").matcher(source);
        if (record.find()) {
            for (String part : record.group(1).split(",(?![^<]*>)")) {
                String[] pair = part.trim().split("\\s+(?=\\w+$)");
                fields.put(pair[1], new Field(pair[0], null));
            }
            return fields;
        }
        Matcher declaration = Pattern.compile("class " + name + "\\b[^{]*\\{").matcher(source);
        if (!declaration.find()) throw new IOException("No class " + qualified + " in the data package");
        Matcher member = MEMBER.matcher(ownBody(source, declaration.end()));
        while (member.find()) {
            String json = member.group(1) != null ? member.group(1) : member.group(3);
            String initial = member.group(4) == null ? null : member.group(4).trim();
            fields.put(json, new Field(member.group(2), initial));
        }
        return fields;
    }

    /** The class body from {@code start}, leaving out whatever is inside inner braces. */
    static String ownBody(String source, int start) {
        StringBuilder body = new StringBuilder();
        int depth = 1;
        for (int i = start; i < source.length() && depth > 0; i++) {
            char c = source.charAt(i);
            if (c == '{') depth++;
            else if (c == '}') depth--;
            else if (depth == 1) body.append(c);
        }
        return body.toString();
    }

    // -------------------------------------------------------- types and enums

    static void checkTypes(Map<String, Object> schema) throws IOException {
        String parser = Files.readString(classes.resolve("parser/UniversalParser.java"));
        Set<String> mod = new TreeSet<>();
        Matcher gear = Pattern.compile("GEAR_TYPES = Set\\.of\\(([^)]*)\\)").matcher(parser);
        if (gear.find()) mod.addAll(quoted(gear.group(1)));
        Matcher cases = Pattern.compile("case (\"[^>]*?) -> \\{").matcher(parser.substring(parser.indexOf("switch (type)")));
        while (cases.find()) mod.addAll(quoted(cases.group(1)));

        Map<String, Object> types = object(schema.get("types"));
        Set<String> known = new TreeSet<>(types.keySet());
        for (Object skipped : (List<?>) schema.get("skippedTypes")) known.add((String) skipped);
        for (String type : mod) if (!known.contains(type)) errors.add("Type \"" + type + "\" is in the mod, not in the editor");
        for (String type : known) if (!mod.contains(type)) errors.add("Type \"" + type + "\" is in the editor, not in the mod");

        // A field that no type lists would never show up in a form.
        Map<String, Set<String>> shown = new HashMap<>();
        for (Map.Entry<String, Object> e : types.entrySet()) {
            Map<String, Object> type = object(e.getValue());
            String struct = (String) type.get("struct");
            Set<String> all = allFields(struct);
            for (Object field : (List<?>) type.get("fields")) {
                if (!all.contains((String) field)) errors.add("Type \"" + e.getKey() + "\" lists \"" + field + "\", which " + struct + " does not have");
                shown.computeIfAbsent(struct, s -> new HashSet<>()).add((String) field);
            }
        }
        shown.forEach((struct, fields) -> {
            Set<String> hidden = new TreeSet<>(allFields(struct));
            hidden.removeAll(fields);
            Object ignored = object(structs.get(struct)).get("ignored");
            if (ignored != null) strings(ignored).forEach(hidden::remove);
            for (String field : hidden) errors.add(struct + "." + field + ": no type lists it in its \"fields\"");
        });
    }

    static void checkEnums(Map<String, Object> schema) throws IOException {
        Map<String, Object> enums = object(schema.get("enums"));
        for (Map.Entry<String, Object> e : object(schema.get("enumSources")).entrySet()) {
            Set<String> mod = new TreeSet<>();
            Matcher cases = Pattern.compile("case\\s+(\"[^>]*?)\\s*->").matcher(Files.readString(classes.resolve((String) e.getValue())));
            while (cases.find()) mod.addAll(quoted(cases.group(1)));
            Set<String> editor = new TreeSet<>();
            for (Object value : (List<?>) enums.get(e.getKey())) editor.add((String) value);
            for (String value : mod) if (!editor.contains(value)) errors.add("Enum " + e.getKey() + ": \"" + value + "\" is in the mod, not in the editor");
            // "stone" is the resolvers' default branch, so it has no case of its own.
            for (String value : editor) if (!mod.contains(value) && !value.equals("stone")) errors.add("Enum " + e.getKey() + ": \"" + value + "\" is in the editor, not in the mod");
        }
    }

    static List<String> strings(Object list) {
        return ((List<?>) list).stream().map(String.class::cast).toList();
    }

    static List<String> quoted(String text) {
        List<String> values = new ArrayList<>();
        Matcher m = Pattern.compile("\"([^\"]+)\"").matcher(text);
        while (m.find()) values.add(m.group(1));
        return values;
    }

    // ------------------------------------------------------------------ texts

    static final Path LOCALES = Paths.get("app/locales");

    /** What the keys that the code names itself start with; the others are made from the schema. */
    static final String CODE_KEYS = "(?:page|action|picker|form|grid|problems|pack|notice|check)\\.[\\w.]+";

    /**
     * English must have every text that the schema and the code ask for, and no
     * other. Spanish must have them all too. Other languages may miss some.
     */
    static void checkTexts(Map<String, Object> schema, String listMissing) throws IOException {
        Map<String, Object> english = locale("en");
        Set<String> needed = new TreeSet<>(), optional = new HashSet<>();
        schemaTexts(schema, english.keySet(), needed, optional);
        codeTexts(needed);
        for (String key : needed) if (!english.containsKey(key)) errors.add("en.js: missing \"" + key + "\"");
        for (String key : english.keySet()) {
            if (!needed.contains(key) && !optional.contains(key)) errors.add("en.js: nothing uses \"" + key + "\"");
        }

        String i18n = Files.readString(Paths.get("app/i18n.js"));
        Matcher menu = Pattern.compile("LOCALES = \\{([^}]*)}").matcher(i18n);
        if (!menu.find()) throw new IllegalStateException("i18n.js: cannot find LOCALES");
        Set<String> codes = new TreeSet<>();
        try (var list = Files.list(LOCALES)) {
            list.map(p -> p.getFileName().toString().replaceFirst("\\.js$", "")).forEach(codes::add);
        }
        for (String code : codes) {
            Matcher name = Pattern.compile("import (\\w+) from \"\\./locales/" + Pattern.quote(code) + "\\.js\"").matcher(i18n);
            if (!name.find() || !Pattern.compile("\\b" + name.group(1) + "\\b").matcher(menu.group(1)).find()) {
                errors.add(code + ".js is not in app/i18n.js: import it, and add it to LOCALES");
            }
            if (code.equals("en")) continue;
            Map<String, Object> translated = locale(code);
            for (Map.Entry<String, Object> e : translated.entrySet()) {
                Object text = english.get(e.getKey());
                if (text == null) errors.add(code + ".js: en.js has no \"" + e.getKey() + "\"");
                else if (!placeholders((String) text).equals(placeholders((String) e.getValue()))) {
                    errors.add(code + ".js: \"" + e.getKey() + "\" must keep " + placeholders((String) text));
                }
            }
            List<String> missing = new ArrayList<>(english.keySet());
            missing.removeIf(key -> !((String) translated.getOrDefault(key, "")).isBlank());
            if (code.equals("es")) for (String key : missing) errors.add("es.js: missing \"" + key + "\"");
            System.out.println(code + ".js: " + (english.size() - missing.size()) + " of " + english.size() + " texts translated.");
            if (code.equals(listMissing)) {
                for (String key : missing) System.out.println("    " + quote(key) + ": " + quote((String) english.get(key)) + ",");
            }
        }
        if (listMissing != null && !codes.contains(listMissing)) errors.add("There is no app/locales/" + listMissing + ".js");
    }

    /** The keys that app/texts.js, form.js and page.js make from the names in the schema. */
    static void schemaTexts(Map<String, Object> schema, Set<String> english, Set<String> needed, Set<String> optional) {
        for (Object group : (List<?>) schema.get("groups")) needed.add("group." + group);
        for (Object family : (List<?>) schema.get("families")) needed.add("family." + family);
        object(schema.get("keySets")).forEach((set, keys) -> ((List<?>) keys).forEach(key -> needed.add("keySet." + set + "." + key)));
        // An option without a text shows its own name.
        object(schema.get("enums")).forEach((name, values) -> ((List<?>) values).forEach(value -> optional.add("enum." + name + "." + value)));
        object(schema.get("types")).forEach((name, value) -> {
            needed.add("type." + name);
            Map<String, Object> type = object(value);
            if (type.get("textures") != null) ((List<?>) type.get("textures")).forEach(key -> needed.add("texture." + key));
            if (type.get("texturesBy") != null) object(type.get("texturesBy")).values().forEach(keys -> {
                if (keys instanceof List<?> list) list.forEach(key -> needed.add("texture." + key));
            });
        });
        structs.forEach((name, value) -> {
            Map<String, Object> struct = object(value);
            if (struct.get("ignored") != null) ((List<?>) struct.get("ignored")).forEach(field -> needed.add("ignored." + name + "." + field));
            object(struct.get("fields")).forEach((field, def) -> {
                List<String> keys = textKeys(name, field);
                String own = keys.getFirst();
                optional.addAll(List.of(own, own + ".help", own + ".default"));
                if (keys.stream().noneMatch(english::contains)) needed.add(own);
                if (resolve(object(def)).get("choices") instanceof List<?> choices) for (Object choice : choices) {
                    String ending = ".choice." + ((Double) choice).intValue();
                    optional.add(own + ending);
                    if (keys.stream().noneMatch(key -> english.contains(key + ending))) needed.add(own + ending);
                }
            });
        });
    }

    /** Where a field's texts may be: under its own name, or that of the field it copies. */
    static List<String> textKeys(String struct, String field) {
        List<String> keys = new ArrayList<>(List.of("field." + struct + "." + field));
        String same = (String) object(object(object(structs.get(struct)).get("fields")).get(field)).get("same");
        if (same != null) keys.addAll(textKeys(same.split("\\.")[0], same.split("\\.")[1]));
        return keys;
    }

    static void codeTexts(Set<String> needed) throws IOException {
        List<Path> files = new ArrayList<>(List.of(Paths.get("index.html")));
        for (String folder : List.of("app", "src")) {
            try (var list = Files.list(Paths.get(folder))) {
                list.filter(p -> p.toString().endsWith(".js") && !p.endsWith("schema.js") && !p.endsWith("vanilla.js")).forEach(files::add);
            }
        }
        for (Path file : files) {
            for (Matcher m = Pattern.compile("\"(" + CODE_KEYS + ")\"").matcher(Files.readString(file)); m.find(); ) needed.add(m.group(1));
        }
    }

    /**
     * The texts of a language. The file may only hold comments and one JSON
     * object: the page runs it as code, so a contributed translation must not be
     * able to bring any along.
     */
    static Map<String, Object> locale(String code) throws IOException {
        String file = code + ".js";
        Map<String, Object> read = module(LOCALES.resolve(file));
        if (!read.keySet().equals(Set.of("lang", "name", "strings"))) throw new IllegalStateException(file + " must have lang, name and strings");
        if (!code.equals(read.get("lang"))) errors.add(file + ": \"lang\" must be \"" + code + "\"");
        for (Object value : object(read.get("strings")).values()) {
            if (!(value instanceof String)) throw new IllegalStateException(file + ": every value must be a text");
        }
        return object(read.get("strings"));
    }

    /** Reads a module that is only "export default", one JSON object and comments. */
    static Map<String, Object> module(Path path) throws IOException {
        String file = path.getFileName().toString();
        String text = Files.readString(path).replace("\r\n", "\n").replaceFirst("^(\\s*//[^\\n]*\\n)*\\s*", "");
        if (!text.startsWith("export default {")) throw new IllegalStateException(file + " must start with: export default {");
        Json json = new Json(file, text.substring("export default ".length()));
        Map<String, Object> read = object(json.read());
        if (!json.s.substring(json.i).strip().equals(";")) throw new IllegalStateException(file + ": only ; may follow the last }");
        return read;
    }

    static Set<String> placeholders(String text) {
        Set<String> found = new TreeSet<>();
        for (Matcher m = Pattern.compile("\\{\\w+}").matcher(text); m.find(); ) found.add(m.group());
        return found;
    }

    static String quote(String text) {
        return "\"" + text.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }

    // ------------------------------------------------------------------- JSON

    @SuppressWarnings("unchecked")
    static Map<String, Object> object(Object value) {
        return (Map<String, Object>) value;
    }

    /** Just enough of a JSON reader, which skips // comments; numbers are doubles. Stops after the first value. */
    static class Json {
        final String s;
        int i = 0;

        final String file;

        Json(String file, String s) {
            this.file = file;
            this.s = s;
        }

        char next() {
            while (true) {
                while (Character.isWhitespace(s.charAt(i))) i++;
                if (!s.startsWith("//", i)) break;
                i = s.indexOf("\n", i);
            }
            return s.charAt(i);
        }

        void expect(char c) {
            if (next() != c) {
                throw new IllegalStateException(file + " is not plain JSON: expected '" + c + "' before: "
                        + s.substring(i, Math.min(s.length(), i + 60)));
            }
            i++;
        }

        Object read() {
            char c = next();
            if (c == '{') {
                Map<String, Object> map = new LinkedHashMap<>();
                i++;
                if (next() == '}') { i++; return map; }
                while (true) {
                    next();
                    String key = string();
                    expect(':');
                    if (map.put(key, read()) != null) throw new IllegalStateException(file + ": \"" + key + "\" is twice in the same object");
                    if (next() == '}') { i++; return map; }
                    expect(',');
                }
            }
            if (c == '[') {
                List<Object> list = new ArrayList<>();
                i++;
                if (next() == ']') { i++; return list; }
                while (true) {
                    list.add(read());
                    if (next() == ']') { i++; return list; }
                    expect(',');
                }
            }
            if (c == '"') return string();
            Matcher m = Pattern.compile("true|false|-?\\d[\\d.eE+-]*").matcher(s).region(i, s.length());
            if (!m.lookingAt()) expect('{');
            i = m.end();
            return m.group().equals("true") ? Boolean.TRUE : m.group().equals("false") ? Boolean.FALSE : Double.valueOf(m.group());
        }

        String string() {
            expect('"');
            StringBuilder out = new StringBuilder();
            while (s.charAt(i) != '"') {
                if (s.charAt(i) == '\\') i++;
                out.append(s.charAt(i++));
            }
            i++;
            return out.toString();
        }
    }
}
