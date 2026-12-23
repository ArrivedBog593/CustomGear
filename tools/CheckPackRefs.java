import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;
import java.util.stream.*;
import java.util.zip.*;

/**
 * Checks that every id a Custom Gear content pack names exists in a modpack:
 * textures, models (tools, weapons and their bow/crossbow frames inherit a
 * model, not a texture), armor_3d files, items, item tags, effects, damage types and their
 * tags, entities and their tags, and the recipe ids a recipe_patch removes.
 * <p>
 * Usage, from the repository root (JDK 21, no compilation step, no libraries):
 * <pre>
 *   java tools/CheckPackRefs.java &lt;pack folder&gt; &lt;jar or folder of jars&gt;...
 *   java tools/CheckPackRefs.java testpack/bmc3/customgear "C:/.../Instances/BMC3/mods" \
 *        "C:/.../minecraft/Install/versions/1.21.1/1.21.1.jar"
 * </pre>
 * Give it the instance's mods folder, the vanilla client jar and, on NeoForge,
 * the loader's universal jar (libraries/net/neoforged/neoforge/&lt;v&gt;/): NeoForge
 * ships the common tags (#c:ingots/iron...) itself, and without its jar they
 * read as missing. Fabric's come with Fabric API, already in mods.
 * It indexes every file of every jar (nested jars included), then walks the
 * pack's JSON. Exits 1 on any problem.
 * <p>
 * WHAT COUNTS AS PROOF. Files are checked by path. Effects and modded entities
 * are registered in code, so they are checked by their translation key
 * (effect.ns.id / entity.ns.id) in the mod's en_us.json: an id with no name in
 * the game is almost always a typo. Recipe types (inside "passthrough") are not
 * checked: copy their format from one of that mod's own recipes.
 * Items are found by their item model (models/item or items/).
 * Tags and ids the pack defines itself (customgear:..., an item's "tags", a
 * tag_patch's "tag") count as present.
 */
public class CheckPackRefs {

    static final Set<String> files = new HashSet<>();
    static final Map<String, String> fileJar = new HashMap<>();
    /** Indexed jar name → where it is on disk (outer jars only). */
    static final Map<String, Path> jarPaths = new HashMap<>();
    static final Map<String, Set<String>> langKeys = new HashMap<>();
    static final Set<String> packIds = new HashSet<>();
    static final Set<String> packTags = new HashSet<>();
    static int problems = 0;
    static int checked = 0;

    public static void main(String[] args) throws Exception {
        if (args.length < 2) {
            System.err.println("Usage: java tools/CheckPackRefs.java <pack folder> <jar or folder of jars>...");
            System.exit(2);
        }
        Path pack = Path.of(args[0]);

        for (int i = 1; i < args.length; i++) {
            Path p = Path.of(args[i]);
            if (Files.isDirectory(p)) {
                try (DirectoryStream<Path> jars = Files.newDirectoryStream(p, "*.jar")) {
                    for (Path jar : jars) indexJar(jar);
                }
            } else {
                indexJar(p);
            }
        }
        System.out.println("Indexed " + files.size() + " files.");

        List<Path> jsons;
        try (Stream<Path> s = Files.walk(pack)) {
            jsons = s.filter(p -> p.toString().endsWith(".json")).sorted().toList();
        }
        Map<Path, Object> parsed = new LinkedHashMap<>();
        for (Path p : jsons) {
            String rel = pack.relativize(p).toString().replace('\\', '/');
            try {
                parsed.put(p, new Json(Files.readString(p)).parse());
            } catch (RuntimeException e) {
                report(rel, "invalid JSON: " + e.getMessage());
            }
        }
        // First pass: what the pack defines itself.
        for (Object root : parsed.values()) collectDefinitions(root);
        for (Map.Entry<Path, Object> e : parsed.entrySet()) {
            walk(pack.relativize(e.getKey()).toString().replace('\\', '/'), "", null, e.getValue());
        }
        System.out.println("Checked " + checked + " references: "
                + (problems == 0 ? "all found." : problems + " problem(s)."));
        System.exit(problems == 0 ? 0 : 1);
    }

    // ---------------------------------------------------------------- index

    static void indexJar(Path jar) throws IOException {
        String name = jar.getFileName().toString();
        jarPaths.put(name, jar);
        index(name, Files.newInputStream(jar));
    }

    static void index(String name, InputStream in) throws IOException {
        try (ZipInputStream zip = new ZipInputStream(new BufferedInputStream(in))) {
            ZipEntry e;
            while ((e = zip.getNextEntry()) != null) {
                if (e.isDirectory()) continue;
                files.add(e.getName());
                fileJar.putIfAbsent(e.getName(), name);
                if (e.getName().endsWith(".jar")) {
                    index(name + "!" + e.getName(), new ByteArrayInputStream(zip.readAllBytes()));
                }
            }
        } catch (ZipException ex) {
            System.err.println("Skipped " + name + ": " + ex.getMessage());
        }
    }

    static byte[] read(String path) throws IOException {
        String jar = fileJar.get(path);
        if (jar == null) return null;
        String[] chain = jar.split("!");
        byte[] data = Files.readAllBytes(jarPaths.get(chain[0]));
        for (int i = 1; i <= chain.length; i++) {
            String want = i < chain.length ? chain[i] : path;
            data = entry(data, want);
            if (data == null) return null;
        }
        return data;
    }

    static byte[] entry(byte[] zipBytes, String name) throws IOException {
        try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(zipBytes))) {
            ZipEntry e;
            while ((e = zip.getNextEntry()) != null) {
                if (e.getName().equals(name)) return zip.readAllBytes();
            }
        }
        return null;
    }

    // ---------------------------------------------------------- definitions

    @SuppressWarnings("unchecked")
    static void collectDefinitions(Object root) {
        if (!(root instanceof Map<?, ?> m)) return;
        Map<String, Object> o = (Map<String, Object>) m;
        if (o.get("id") instanceof String id) {
            packIds.add(id);
            for (String s : List.of("helmet", "chestplate", "leggings", "boots",
                    "pickaxe", "axe", "shovel", "hoe", "sword", "bow", "crossbow", "shield")) {
                packIds.add(id + "_" + s);
            }
            packIds.add(id + "_bucket");
        }
        if (o.get("tags") instanceof List<?> tags) for (Object t : tags) packTags.add(String.valueOf(t));
        if ("tag_patch".equals(o.get("type")) && o.get("tag") instanceof String t) packTags.add(t);
    }

    // ----------------------------------------------------------------- walk

    @SuppressWarnings("unchecked")
    static void walk(String file, String key, Map<String, Object> parent, Object node) throws IOException {
        if (node instanceof List<?> list) {
            for (Object x : list) walk(file, key, parent, x);
            return;
        }
        if (!(node instanceof Map<?, ?> m)) return;
        Map<String, Object> o = (Map<String, Object>) m;
        for (Map.Entry<String, Object> en : o.entrySet()) {
            String k = en.getKey();
            Object v = en.getValue();
            switch (k) {
                case "armor_layers" -> {
                    if (v instanceof Map<?, ?> refs) {
                        for (Map.Entry<?, ?> r : refs.entrySet()) armorLayer(file, (String) r.getKey(), String.valueOf(r.getValue()));
                    }
                }
                case "refs" -> {
                    if (v instanceof Map<?, ?> refs) {
                        for (Map.Entry<?, ?> r : refs.entrySet()) texture(file, (String) r.getKey(), String.valueOf(r.getValue()));
                    }
                }
                case "armor_3d" -> {
                    if (v instanceof Map<?, ?> refs) {
                        for (Map.Entry<?, ?> r : refs.entrySet()) {
                            String[] p = split(String.valueOf(r.getValue()));
                            need(file, "armor_3d " + r.getKey(), String.valueOf(r.getValue()), "assets/" + p[0] + "/" + p[1]);
                        }
                    }
                }
                case "effect" -> { if (v instanceof String s) effect(file, s); }
                case "damage_resistances" -> {
                    if (v instanceof Map<?, ?> d) for (Object id : d.keySet()) damage(file, (String) id);
                }
                case "attacker_resistances" -> {
                    if (v instanceof Map<?, ?> a) for (Object id : a.keySet()) entity(file, (String) id);
                }
                case "attacker" -> { if (v instanceof String s) entity(file, s); }
                case "damage" -> { if (v instanceof String s) damage(file, s); }
                case "entities" -> {
                    if (v instanceof List<?> l) for (Object x : l) entity(file, String.valueOf(x));
                }
                case "item", "template", "base", "addition" -> {
                    if (v instanceof String s) item(file, s); else walk(file, k, o, v);
                }
                case "id" -> {
                    // A top-level "id" is the pack's own definition, not a reference.
                    if (!key.isEmpty() && v instanceof String s) item(file, s);
                }
                case "tag" -> {
                    if (!key.isEmpty() && v instanceof String s && !"tag_patch".equals(o.get("type"))) itemTag(file, s);
                }
                case "key", "ingredients", "ingredient" -> ingredients(file, k, o, v);
                case "remove" -> { if (v instanceof List<?> l) for (Object x : l) recipe(file, String.valueOf(x)); }
                case "remove_output" -> { if (v instanceof List<?> l) for (Object x : l) item(file, String.valueOf(x)); }
                case "add", "replace" -> {
                    if (v instanceof Map<?, ?> targets && "recipe_patch".equals(o.get("type"))) {
                        for (Object target : targets.keySet()) item(file, (String) target);
                    }
                    walk(file, k, o, v);
                }
                case "values" -> {
                    if (v instanceof List<?> l) {
                        Object registry = o.get("registry");
                        for (Object x : l) {
                            String id = String.valueOf(x);
                            if ("entity_type".equals(registry)) entity(file, id);
                            else if ("damage_type".equals(registry)) damage(file, id);
                            else if ("item".equals(registry)) item(file, id);
                        }
                    }
                }
                default -> walk(file, k, o, v);
            }
        }
    }

    @SuppressWarnings("unchecked")
    static void ingredients(String file, String k, Map<String, Object> o, Object v) throws IOException {
        if (v instanceof String s) {
            if (s.startsWith("#")) itemTag(file, s.substring(1)); else item(file, s);
        } else if (v instanceof List<?> l) {
            for (Object x : l) ingredients(file, k, o, x);
        } else if (v instanceof Map<?, ?> m && k.equals("key")) {
            for (Object x : m.values()) ingredients(file, "ingredient", o, x);
        } else {
            walk(file, k, o, v);
        }
    }

    // --------------------------------------------------------------- checks

    /**
     * Keys in "refs" that name a MODEL to inherit, not a texture: tools and
     * weapons, and the bow's and crossbow's frames. Everything else in refs
     * (items, armor, blocks, the shield template...) is a texture.
     */
    static boolean isModelKey(String slot) {
        return switch (slot) {
            case "sword", "bow", "crossbow", "pickaxe", "axe", "shovel", "hoe" -> true;
            default -> slot.startsWith("bow_pulling_") || slot.startsWith("crossbow_");
        };
    }

    /**
     * A worn armor texture, by its bare name or by either version's path, as
     * the mod reads it. Looked up where the indexed jars keep them:
     * models/armor/<name>_layer_N up to 1.21.1, entity/equipment/ since 1.21.2.
     */
    static void armorLayer(String file, String slot, String ref) {
        if (ref.equals("transparent")) return;
        if (!ref.contains(":")) { checked++; return; } // a file inside the pack
        String[] p = split(ref);
        String name = p[1].replaceFirst("^textures/", "").replaceFirst("^models/armor/", "")
                .replaceFirst("^entity/equipment/humanoid(_leggings)?/", "")
                .replaceFirst("\\.png$", "").replaceFirst("_layer_[12]$", "");
        boolean legs = slot.equals("layer_2");
        String textures = "assets/" + p[0] + "/textures/";
        String current = textures + "entity/equipment/" + (legs ? "humanoid_leggings/" : "humanoid/") + name + ".png";
        String old = textures + "models/armor/" + name + (legs ? "_layer_2" : "_layer_1") + ".png";
        need(file, "armor layer " + slot, ref, files.contains(current) ? current : old);
    }

    static void texture(String file, String slot, String ref) throws IOException {
        if (ref.equals("transparent")) return;
        checked++;
        if (!ref.contains(":")) return; // a file inside the pack
        checked--;
        String[] p = split(ref);
        if (isModelKey(slot)) {
            need(file, "model " + slot, ref, "assets/" + p[0] + "/models/" + p[1] + ".json");
            return;
        }
        String path = "assets/" + p[0] + "/textures/" + p[1] + ".png";
        need(file, "texture " + slot, ref, path);
        if (slot.equals("shield") && files.contains(path)) {
            int[] size = pngSize(path);
            if (size == null || size[0] != size[1] || size[0] % 64 != 0) {
                report(file, "shield texture " + ref + " is " + Arrays.toString(size)
                        + ", not a square multiple of 64 (vanilla's shield layout)");
            }
        }
    }

    static void item(String file, String id) {
        if (id.startsWith("#")) { itemTag(file, id.substring(1)); return; }
        String[] p = split(id);
        if (p[0].equals("customgear")) {
            checked++;
            if (!packIds.contains(p[1])) report(file, "customgear id not defined in this pack: " + id);
            return;
        }
        if (files.contains("assets/" + p[0] + "/models/item/" + p[1] + ".json")) { checked++; return; }
        need(file, "item", id, "assets/" + p[0] + "/items/" + p[1] + ".json");
    }

    static void itemTag(String file, String tag) {
        String[] p = split(tag);
        if (p[0].equals("customgear") || packTags.contains(tag)) { checked++; return; }
        need(file, "item tag", "#" + tag, "data/" + p[0] + "/tags/item/" + p[1] + ".json");
    }

    static void damage(String file, String id) {
        if (id.startsWith("#")) {
            String tag = id.substring(1);
            String[] p = split(tag);
            if (p[0].equals("customgear") || packTags.contains(tag)) { checked++; return; }
            need(file, "damage type tag", id, "data/" + p[0] + "/tags/damage_type/" + p[1] + ".json");
            return;
        }
        String[] p = split(id);
        need(file, "damage type", id, "data/" + p[0] + "/damage_type/" + p[1] + ".json");
    }

    static void recipe(String file, String id) {
        String[] p = split(id);
        need(file, "recipe", id, "data/" + p[0] + "/recipe/" + p[1] + ".json");
    }

    static void entity(String file, String id) throws IOException {
        checked++;
        if (id.startsWith("#")) {
            String tag = id.substring(1);
            String[] p = split(tag);
            if (p[0].equals("customgear") || packTags.contains(tag)) return;
            checked--;
            need(file, "entity tag", id, "data/" + p[0] + "/tags/entity_type/" + p[1] + ".json");
            return;
        }
        if (id.startsWith("player:")) return;
        String[] p = split(id);
        if (p[1].equals("*")) {
            if (langKeys(p[0]).isEmpty()) report(file, "no mod with the namespace " + p[0] + " (" + id + ")");
            return;
        }
        if (p[0].equals("minecraft")) return; // vanilla's lang file is not in the client jar
        if (!langKeys(p[0]).contains("entity." + p[0] + "." + p[1])) report(file, "entity not found: " + id);
    }

    static void effect(String file, String id) throws IOException {
        checked++;
        String[] p = split(id);
        if (p[0].equals("minecraft")) return;
        if (!langKeys(p[0]).contains("effect." + p[0] + "." + p[1])) report(file, "effect not found: " + id);
    }

    static Set<String> langKeys(String ns) throws IOException {
        Set<String> cached = langKeys.get(ns);
        if (cached != null) return cached;
        Set<String> keys = new HashSet<>();
        byte[] data = read("assets/" + ns + "/lang/en_us.json");
        if (data != null) {
            // A regex, not the parser: lang files come with comments and duplicate keys.
            Matcher m = Pattern.compile("\"([^\"\\\\]+)\"\\s*:").matcher(new String(data, StandardCharsets.UTF_8));
            while (m.find()) keys.add(m.group(1));
        }
        langKeys.put(ns, keys);
        return keys;
    }

    static int[] pngSize(String path) throws IOException {
        byte[] d = read(path);
        if (d == null || d.length < 24) return null;
        return new int[]{readInt(d, 16), readInt(d, 20)};
    }

    static int readInt(byte[] d, int at) {
        return ((d[at] & 255) << 24) | ((d[at + 1] & 255) << 16) | ((d[at + 2] & 255) << 8) | (d[at + 3] & 255);
    }

    static String[] split(String id) {
        int colon = id.indexOf(':');
        return colon < 0 ? new String[]{"minecraft", id} : new String[]{id.substring(0, colon), id.substring(colon + 1)};
    }

    static void need(String file, String what, String ref, String path) {
        checked++;
        if (!files.contains(path)) report(file, what + " not found: " + ref + "  (" + path + ")");
    }

    static void report(String file, String msg) {
        problems++;
        System.out.println(file + ": " + msg);
    }

    // ----------------------------------------------------------------- json

    /** Just enough JSON: objects, arrays, strings, numbers, true/false/null. */
    static final class Json {
        private final String s;
        private int i;

        Json(String s) { this.s = s; }

        Object parse() {
            Object v = value();
            space();
            if (i != s.length()) throw error("trailing text");
            return v;
        }

        private Object value() {
            space();
            if (i >= s.length()) throw error("unexpected end");
            char c = s.charAt(i);
            return switch (c) {
                case '{' -> object();
                case '[' -> array();
                case '"' -> string();
                case 't' -> literal("true", Boolean.TRUE);
                case 'f' -> literal("false", Boolean.FALSE);
                case 'n' -> literal("null", null);
                default -> number();
            };
        }

        private Map<String, Object> object() {
            Map<String, Object> m = new LinkedHashMap<>();
            i++;
            space();
            if (peek('}')) { i++; return m; }
            while (true) {
                space();
                String k = string();
                space();
                expect(':');
                m.put(k, value());
                space();
                if (peek(',')) { i++; continue; }
                expect('}');
                return m;
            }
        }

        private List<Object> array() {
            List<Object> l = new ArrayList<>();
            i++;
            space();
            if (peek(']')) { i++; return l; }
            while (true) {
                l.add(value());
                space();
                if (peek(',')) { i++; continue; }
                expect(']');
                return l;
            }
        }

        private String string() {
            expect('"');
            StringBuilder b = new StringBuilder();
            while (i < s.length()) {
                char c = s.charAt(i++);
                if (c == '"') return b.toString();
                if (c == '\\') {
                    char e = s.charAt(i++);
                    switch (e) {
                        case 'n' -> b.append('\n');
                        case 't' -> b.append('\t');
                        case 'r' -> b.append('\r');
                        case 'b' -> b.append('\b');
                        case 'f' -> b.append('\f');
                        case 'u' -> { b.append((char) Integer.parseInt(s.substring(i, i + 4), 16)); i += 4; }
                        default -> b.append(e);
                    }
                } else {
                    b.append(c);
                }
            }
            throw error("unterminated string");
        }

        private Object number() {
            int start = i;
            while (i < s.length() && "+-0123456789.eE".indexOf(s.charAt(i)) >= 0) i++;
            if (start == i) throw error("unexpected '" + s.charAt(i) + "'");
            return Double.parseDouble(s.substring(start, i));
        }

        private Object literal(String word, Object v) {
            if (!s.startsWith(word, i)) throw error("unexpected text");
            i += word.length();
            return v;
        }

        private void space() {
            while (i < s.length() && Character.isWhitespace(s.charAt(i))) i++;
        }

        private boolean peek(char c) { return i < s.length() && s.charAt(i) == c; }

        private void expect(char c) {
            if (!peek(c)) throw error("expected '" + c + "'");
            i++;
        }

        private RuntimeException error(String msg) {
            int line = 1;
            for (int k = 0; k < Math.min(i, s.length()); k++) if (s.charAt(k) == '\n') line++;
            return new IllegalArgumentException(msg + " at line " + line);
        }
    }
}
