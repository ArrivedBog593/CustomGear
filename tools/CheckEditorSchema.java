import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

/**
 * Verifies that editor/schema.js, which the JSON editor builds its forms from,
 * still matches the mod: every content type, every field of the data classes
 * with its kind and default, and the values of the enums that name a source.
 * Also checks the translations in editor/lang: Spanish must be complete, and any
 * other language may miss texts, which show in English.
 * <p>
 * Usage: {@code java tools/CheckEditorSchema.java}, from the repository root. With a
 * language code after it, prints the texts that language still misses.
 * Like CheckDocsParity, it needs no compilation step and exits 1 on any error.
 * <p>
 * The classes are read as text, not compiled: they need Gson and Minecraft.
 */
public class CheckEditorSchema {

    static final Path SCHEMA = Paths.get("editor/schema.js");
    static final Path MOD = Paths.get("common/src/main/java/com/github/arrivedbog593/customgear");

    static final List<String> errors = new ArrayList<>();

    static Map<String, Object> structs;

    /** A field of a data class. {@code initial} is its literal default, or null. */
    record Field(String type, String initial) {}

    public static void main(String[] args) throws IOException {
        if (!Files.isRegularFile(SCHEMA) || !Files.isDirectory(MOD)) {
            System.err.println("Cannot find " + SCHEMA + " and " + MOD + ". Run this from the repository root.");
            System.exit(1);
        }
        String text = Files.readString(SCHEMA);
        int start = text.indexOf("window.CG_SCHEMA = ");
        Map<String, Object> schema = object(new Json("schema.js", text.substring(start + "window.CG_SCHEMA = ".length())).read());
        structs = object(schema.get("structs"));

        int fields = 0;
        for (String name : structs.keySet()) fields += checkStruct(name);
        checkTypes(schema);
        checkEnums(schema);
        try {
            checkLanguages(schema, args.length > 0 ? args[0] : null);
        } catch (IllegalStateException e) {
            errors.add(e.getMessage());
        }

        errors.forEach(e -> System.out.println("ERROR  " + e));
        System.out.println(errors.isEmpty()
                ? "The editor matches the mod: " + object(schema.get("types")).size() + " types, " + fields + " fields."
                : errors.size() + " error(s). Update editor/schema.js (see editor/README.md).");
        System.exit(errors.isEmpty() ? 0 : 1);
    }

    // ----------------------------------------------------------------- fields

    /** @return how many fields the struct declares itself */
    static int checkStruct(String name) throws IOException {
        Map<String, Object> struct = object(structs.get(name));
        Map<String, Field> java = javaFields((String) struct.get("java"));
        Map<String, Object> own = object(struct.get("fields"));
        Set<String> ignored = struct.containsKey("ignored") ? object(struct.get("ignored")).keySet() : Set.of();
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
        String source = Files.readString(MOD.resolve("data").resolve(names[0] + ".java"));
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
        String parser = Files.readString(MOD.resolve("parser/UniversalParser.java"));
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
            if (ignored != null) hidden.removeAll(object(ignored).keySet());
            for (String field : hidden) errors.add(struct + "." + field + ": no type lists it in its \"fields\"");
        });
    }

    static void checkEnums(Map<String, Object> schema) throws IOException {
        Map<String, Object> enums = object(schema.get("enums"));
        for (Map.Entry<String, Object> e : object(schema.get("enumSources")).entrySet()) {
            Set<String> mod = new TreeSet<>();
            Matcher cases = Pattern.compile("case\\s+(\"[^>]*?)\\s*->").matcher(Files.readString(MOD.resolve((String) e.getValue())));
            while (cases.find()) mod.addAll(quoted(cases.group(1)));
            Set<String> editor = new TreeSet<>();
            for (Object value : (List<?>) enums.get(e.getKey())) editor.add((String) value);
            for (String value : mod) if (!editor.contains(value)) errors.add("Enum " + e.getKey() + ": \"" + value + "\" is in the mod, not in the editor");
            // "stone" is the resolvers' default branch, so it has no case of its own.
            for (String value : editor) if (!mod.contains(value) && !value.equals("stone")) errors.add("Enum " + e.getKey() + ": \"" + value + "\" is in the editor, not in the mod");
        }
    }

    static List<String> quoted(String text) {
        List<String> values = new ArrayList<>();
        Matcher m = Pattern.compile("\"([^\"]+)\"").matcher(text);
        while (m.find()) values.add(m.group(1));
        return values;
    }

    // -------------------------------------------------------------- languages

    static final Path LANG = Paths.get("editor/lang");
    static final String STRING = "\"((?:\\\\.|[^\"\\\\])*)\"";

    /** The schema's keys whose value is a text to translate. */
    static final Set<String> TEXT_KEYS = Set.of("label", "help", "defaultLabel");

    static void checkLanguages(Map<String, Object> schema, String listMissing) throws IOException {
        Set<String> texts = new LinkedHashSet<>();
        for (String key : List.of("groups", "families", "textureKeys")) texts.addAll(strings(schema.get(key)));
        for (String key : List.of("enumLabels", "keySets")) {
            for (Object group : object(schema.get(key)).values()) texts.addAll(strings(group));
        }
        collectTexts(schema.get("types"), texts);
        collectTexts(schema.get("structs"), texts);
        String app = Files.readString(Paths.get("editor/app.js"));
        Matcher ui = Pattern.compile("(?s)const UI = \\{(.*?)\\n};").matcher(app);
        if (!ui.find()) throw new IllegalStateException("app.js: cannot find the UI texts");
        for (Matcher m = Pattern.compile(STRING).matcher(ui.group(1)); m.find(); ) texts.add(unescape(m.group(1)));
        for (Matcher m = Pattern.compile("\\bT\\(" + STRING).matcher(app); m.find(); ) texts.add(unescape(m.group(1)));

        Map<String, Object> menu = script(LANG.resolve("languages.js"), "window.CG_LANGUAGES = ", ";\nwindow.CG_TEXTS = {};");
        Set<String> files = new TreeSet<>();
        try (var list = Files.list(LANG)) {
            list.map(p -> p.getFileName().toString()).filter(n -> !n.equals("languages.js")).forEach(files::add);
        }
        for (String code : menu.keySet()) {
            if (!code.equals("en") && !files.contains(code + ".js")) errors.add("languages.js lists \"" + code + "\", but there is no " + code + ".js");
        }
        for (String file : files) {
            String code = file.replaceFirst("\\.js$", "");
            if (!menu.containsKey(code)) errors.add(file + " is not in languages.js");
            Map<String, Object> translated = script(LANG.resolve(file), "CG_TEXTS[\"" + code + "\"] = ", ";");
            for (Map.Entry<String, Object> e : translated.entrySet()) {
                if (!texts.contains(e.getKey())) {
                    errors.add(file + ": the editor no longer has the text \"" + e.getKey() + "\"");
                } else if (!placeholders(e.getKey()).equals(placeholders((String) e.getValue()))) {
                    errors.add(file + ": \"" + e.getValue() + "\" must keep " + placeholders(e.getKey()));
                }
            }
            List<String> missing = new ArrayList<>(texts);
            missing.removeIf(text -> !((String) translated.getOrDefault(text, "")).isBlank());
            if (code.equals("es")) {
                for (String text : missing) errors.add(file + ": missing \"" + text + "\"");
            } else {
                System.out.println(file + ": " + (texts.size() - missing.size()) + " of " + texts.size() + " texts translated.");
            }
            if (code.equals(listMissing)) {
                for (String text : missing) System.out.println("  \"" + text.replace("\"", "\\\"") + "\": \"\",");
            }
        }
    }

    static List<String> strings(Object map) {
        List<String> values = new ArrayList<>();
        for (Object value : object(map).values()) values.add((String) value);
        return values;
    }

    static void collectTexts(Object node, Set<String> texts) {
        if (node instanceof List<?> list) list.forEach(x -> collectTexts(x, texts));
        if (!(node instanceof Map<?, ?>)) return;
        object(node).forEach((key, value) -> {
            if (TEXT_KEYS.contains(key) && value instanceof String text) texts.add(text);
            else if (key.equals("ignored") || key.equals("choices")) texts.addAll(strings(value));
            else if (!key.equals("starter")) collectTexts(value, texts);
        });
    }

    static Set<String> placeholders(String text) {
        Set<String> found = new TreeSet<>();
        for (Matcher m = Pattern.compile("\\{\\w+}").matcher(text); m.find(); ) found.add(m.group());
        return found;
    }

    static String unescape(String text) {
        return text.replaceAll("\\\\(.)", "$1");
    }

    /**
     * Reads a language file, which may hold comments, {@code before}, one JSON
     * object and {@code after}, and nothing else: the page runs it as a script,
     * so a contributed translation must not be able to bring code along.
     */
    static Map<String, Object> script(Path path, String before, String after) throws IOException {
        String file = path.getFileName().toString();
        String text = Files.readString(path).replace("\r\n", "\n").replaceFirst("^(\\s*//[^\\n]*\\n)*", "");
        if (!text.startsWith(before)) throw new IllegalStateException(file + " must start with: " + before + "{");
        Json json = new Json(file, text.substring(before.length()));
        Map<String, Object> read = object(json.read());
        if (!json.s.substring(json.i).strip().equals(after)) throw new IllegalStateException(file + ": only " + after.strip() + " may follow the last }");
        for (Object value : read.values()) if (!(value instanceof String)) throw new IllegalStateException(file + ": every value must be a text");
        return read;
    }

    // ------------------------------------------------------------------- JSON

    @SuppressWarnings("unchecked")
    static Map<String, Object> object(Object value) {
        return (Map<String, Object>) value;
    }

    /** Just enough of a JSON reader; numbers are doubles. Stops after the first value. */
    static class Json {
        final String s;
        int i = 0;

        final String file;

        Json(String file, String s) {
            this.file = file;
            this.s = s;
        }

        char next() {
            while (Character.isWhitespace(s.charAt(i))) i++;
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
            return m.group().equals("true") ? Boolean.TRUE : m.group().equals("false") ? Boolean.FALSE : (Object) Double.valueOf(m.group());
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
