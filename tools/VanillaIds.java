import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;
import java.util.stream.Stream;
import java.util.zip.*;

/**
 * Writes src/vanilla.js: the ids and tags of the game that the JSON editor
 * suggests and checks spelling against. Run it when the mod supports another
 * Minecraft version, with every supported version in one call.
 * <p>
 * Usage: {@code java tools/VanillaIds.java 1.21.1=server.jar,tags.jar,tags.jar 1.21.11=...},
 * from the root of the editor's branch. For each version, first Mojang's server jar, whose own
 * data generator lists the ids, and then the jars that hold the loaders' common
 * tags: NeoForge's universal jar and Fabric's convention tags. Only the c: tags
 * that every one of them has are written, so that a pack works on both loaders.
 * <p>
 * On a computer that has built the mod, all of them are in Gradle's cache:
 * fabric-loom/VERSION/minecraft-server.jar, neoforge-*-universal.jar and
 * fabric-convention-tags-v2-*.jar.
 */
public class VanillaIds {

    /** Kind in the editor → name of the registry. */
    static final Map<String, String> KINDS = new LinkedHashMap<>();
    static {
        for (String same : List.of("item", "block", "fluid", "entity_type", "damage_type", "enchantment",
                "game_event", "banner_pattern", "instrument", "painting_variant", "point_of_interest_type",
                "recipe", "recipe_type")) KINDS.put(same, same);
        KINDS.put("effect", "mob_effect");
        KINDS.put("biome", "worldgen/biome");
    }

    /** "ids/item" or "tags/item" → id → the versions that have it. */
    static final Map<String, Map<String, List<String>>> found = new TreeMap<>();

    public static void main(String[] args) throws Exception {
        if (args.length == 0 || !Files.isRegularFile(Paths.get("src/schema.js"))) {
            System.err.println("Usage, from the root of the editor's branch: java tools/VanillaIds.java VERSION=server.jar,tags.jar,tags.jar ...");
            System.exit(1);
        }
        List<String> versions = new ArrayList<>();
        for (String arg : args) {
            String version = arg.substring(0, arg.indexOf('='));
            List<String> jars = List.of(arg.substring(version.length() + 1).split(","));
            versions.add(version);
            Path out = generate(Paths.get(jars.getFirst()).toAbsolutePath());
            readVanilla(version, out);
            readCommonTags(version, jars.subList(1, jars.size()));
        }
        write(versions);
    }

    /** Runs the game's data generator in a temporary folder, and returns what it wrote. */
    static Path generate(Path serverJar) throws Exception {
        Path dir = Files.createTempDirectory("vanilla-ids");
        String java = Paths.get(System.getProperty("java.home"), "bin", "java").toString();
        int exit = new ProcessBuilder(java, "-DbundlerMainClass=net.minecraft.data.Main", "-jar", serverJar.toString(),
                "--server", "--reports", "--output", "out")
                .directory(dir.toFile()).redirectErrorStream(true).redirectOutput(dir.resolve("log.txt").toFile())
                .start().waitFor();
        if (exit != 0) throw new IllegalStateException("The data generator failed, see " + dir.resolve("log.txt"));
        return dir.resolve("out");
    }

    static void readVanilla(String version, Path out) throws IOException {
        String registries = Files.readString(out.resolve("reports/registries.json"));
        Path data = out.resolve("data/minecraft");
        for (var kind : KINDS.entrySet()) {
            int before = count("ids/" + kind.getKey(), version);
            // Fixed registries are in the report; the ones a data pack can extend are folders.
            Matcher registry = Pattern.compile("(?s)\n {2}\"minecraft:" + kind.getValue() + "\": \\{(.*?)\n {2}}").matcher(registries);
            if (registry.find()) {
                for (Matcher id = Pattern.compile("\n {6}\"minecraft:([^\"]+)\": \\{").matcher(registry.group(1)); id.find(); ) {
                    if (!id.group(1).equals("air")) add("ids/" + kind.getKey(), id.group(1), version);
                }
            }
            for (String id : jsonFiles(data.resolve(kind.getValue()))) add("ids/" + kind.getKey(), id, version);
            for (String id : jsonFiles(data.resolve("tags").resolve(kind.getValue()))) add("tags/" + kind.getKey(), id, version);
            int read = count("ids/" + kind.getKey(), version) - before;
            if (read == 0) throw new IllegalStateException(version + " has no " + kind.getValue() + ": did the report change?");
            System.out.println(version + "  " + kind.getKey() + ": " + read);
        }
    }

    static void readCommonTags(String version, List<String> jars) throws IOException {
        Set<String> common = null;
        for (String jar : jars) {
            Set<String> tags = new TreeSet<>();
            try (ZipFile zip = new ZipFile(jar)) {
                zip.stream().map(ZipEntry::getName).filter(n -> n.startsWith("data/c/tags/") && n.endsWith(".json"))
                        .forEach(n -> tags.add(n.substring("data/c/tags/".length(), n.length() - ".json".length())));
            }
            if (common == null) common = tags; else common.retainAll(tags);
        }
        if (common == null) return;
        for (String tag : common) {
            for (var kind : KINDS.entrySet()) {
                if (tag.startsWith(kind.getValue() + "/")) add("tags/" + kind.getKey(), "c:" + tag.substring(kind.getValue().length() + 1), version);
            }
        }
        System.out.println(version + "  c: tags on every loader: " + common.size());
    }

    static List<String> jsonFiles(Path folder) throws IOException {
        if (!Files.isDirectory(folder)) return List.of();
        try (Stream<Path> files = Files.walk(folder)) {
            return files.map(f -> folder.relativize(f).toString().replace('\\', '/'))
                    .filter(n -> n.endsWith(".json")).map(n -> n.substring(0, n.length() - ".json".length())).toList();
        }
    }

    static void add(String list, String id, String version) {
        List<String> versions = found.computeIfAbsent(list, k -> new TreeMap<>()).computeIfAbsent(id, k -> new ArrayList<>());
        if (!versions.contains(version)) versions.add(version);
    }

    static int count(String list, String version) {
        return (int) found.getOrDefault(list, Map.of()).values().stream().filter(v -> v.contains(version)).count();
    }

    static void write(List<String> versions) throws IOException {
        StringBuilder js = new StringBuilder("""
                // Written by tools/VanillaIds.java: do not edit by hand. The game's ids and tags,
                // without "minecraft:". "id|1.21.11" is only in that version of those listed.
                
                export default {
                "versions": [""" + quoted(versions) + "]");
        for (var list : found.entrySet()) {
            js.append(",\n\"").append(list.getKey()).append("\": [\n");
            StringBuilder line = new StringBuilder();
            for (Iterator<Map.Entry<String, List<String>>> it = list.getValue().entrySet().iterator(); it.hasNext(); ) {
                var id = it.next();
                boolean all = id.getValue().size() == versions.size();
                String text = "\"" + id.getKey() + (all ? "" : "|" + String.join(", ", id.getValue())) + "\"" + (it.hasNext() ? "," : "");
                if (line.length() + text.length() > 118) {
                    js.append(line.toString().stripTrailing()).append('\n');
                    line.setLength(0);
                }
                line.append(text).append(' ');
            }
            js.append(line.toString().stripTrailing()).append("\n]");
        }
        Files.writeString(Paths.get("src/vanilla.js"), js.append("\n};\n"));
    }

    static String quoted(List<String> values) {
        return "\"" + String.join("\", \"", values) + "\"";
    }
}
