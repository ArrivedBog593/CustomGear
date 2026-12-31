package com.github.arrivedbog593.customgear.datapack;

import com.github.arrivedbog593.customgear.data.AccessorySlotEntry;
import com.github.arrivedbog593.customgear.data.AccessorySlots;
import com.github.arrivedbog593.customgear.data.ContainerContentData;
import com.github.arrivedbog593.customgear.data.ItemData;
import com.github.arrivedbog593.customgear.platform.Services;
import com.github.arrivedbog593.customgear.resources.PackSink;
import com.github.arrivedbog593.customgear.resources.TextureLoader;
import com.github.arrivedbog593.customgear.resources.TextureRef;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Wires backpacks and worn items into the accessory mods: Curios (NeoForge),
 * Trinkets and Curios Fabric (Fabric) and Accessories (both). For each, which
 * slots the player gets and which items fit in them.
 * <p>
 * DATAPACK, NOT CODE. All of them accept either an item implementing their API
 * or datapack files, and the datapack route keeps every reference to an API
 * out of the item — which matters because all are optional. It also means a
 * pack author declares this in JSON like everything else.
 * <p>
 * CURIOS AND TRINKETS take two files each, and both are needed. Each mod
 * DEFINES its preset slots but enables none of them, so without the second
 * file the first has nowhere to appear:
 * <ul>
 *   <li>Curios: {@code data/curios/tags/item/<slot>.json} (what fits) and
 *       {@code data/customgear/curios/entities/entities.json} (the player has it).</li>
 *   <li>Trinkets: {@code data/trinkets/tags/item/<group>/<slot>.json} and
 *       {@code data/trinkets/entities/customgear.json}.</li>
 * </ul>
 * A third for a slot with a "size", or one this mod creates because that mod
 * lacks it: {@code data/customgear/curios/slots/<slot>.json} and
 * {@code data/trinkets/slots/<group>/<slot>.json} (see {@link AccessorySlots}).
 * <p>
 * CURIOS FABRIC is Curios under another name, so it gets every Curios file
 * again with "curiosfabric" for "curios" ({@link #CURIOS_MODS}). It already
 * gives players its nine slots; asking for them again changes nothing.
 * <p>
 * ACCESSORIES only takes the tag, {@code data/accessories/tags/item/<slot>.json}:
 * its twelve slots are given to every player already. Its sizes cannot be
 * asked for in data without lowering or overshooting another mod's, so they
 * are kept here ({@link #accessoriesMinimums}) and applied in game by the
 * accessory helper.
 * <p>
 * Every mod's files are emitted on both loaders, installed or not. Files
 * nobody reads cost nothing, and generating them conditionally would make the
 * pack differ between installs for no gain. The one exception is Curios Fabric
 * Compat, which reads the other mods' files too and would make a second slot of
 * each (see {@link #loadAll}).
 */
public final class AccessorySlotLoader {

    private static final Logger LOGGER = LoggerFactory.getLogger("CustomGear");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    // A change here takes effect in the datapack reload /customgear reload
    // triggers: the files are data, so the command sees them change and runs
    // it. Curios also needs CuriosCompat's nudge on NeoForge (see there).

    private static final String CURIOS_FABRIC = "curiosfabric";

    /**
     * Accessories slot → the fewest the player should have, from the last
     * load. Read by the accessory helper whenever it tops a player up.
     */
    private static volatile Map<String, Integer> accessoriesMinimums = Map.of();

    /** Curios and its Fabric port: the same files, each under its own id. */
    private static final List<String> CURIOS_MODS = List.of("curios", CURIOS_FABRIC);

    private AccessorySlotLoader() {}

    /** Accessories slot → the fewest the player should have (see the class doc). */
    public static Map<String, Integer> accessoriesMinimums() {
        return accessoriesMinimums;
    }

    /**
     * @param items plain items and food with their own accessory_slots
     *              (amulets, rings...), wired the same way as backpacks
     */
    public static void loadAll(PackSink pack, TagFileBuilder tags,
                               List<ContainerContentData> containers, List<ItemData> items) {
        // Sorted: the pack must not depend on the order definitions happened
        // to load in.
        // Accessories' compatibility layer would turn a Trinkets slot it does
        // not know into a second generic slot, so with it installed
        // trinket/trinket is not created on Trinkets. It brings its own "pocket"
        // only from its Curios module, which runs when "curios" is loaded
        // (not on Fabric): then this mod does not create pocket either.
        // Known here because the pack is generated in game, on the install
        // that will read it.
        boolean compatLayer = Services.PLATFORM.isModLoaded("accessories_compat_layer")
                || Services.PLATFORM.isModLoaded("tclayer")
                || Services.PLATFORM.isModLoaded("cclayer");
        boolean layerPocket = compatLayer && Services.PLATFORM.isModLoaded("curios");
        // Curios Fabric Compat turns the slots of Curios, Trinkets and Accessories
        // into Curios Fabric's, by pairs of its own (Trinkets' face is a head
        // there), and adds the ones it does not know as new slots. With it, an
        // item is only wired to Curios Fabric (see addSlots).
        boolean curiosFabricOnly = Services.PLATFORM.isModLoaded(CURIOS_FABRIC)
                && Services.PLATFORM.isModLoaded("curiosfabric-compat");
        Slots out = new Slots(new TreeSet<>(), new TreeSet<>(), new TreeSet<>(),
                new TreeMap<>(), new TreeMap<>(), new TreeMap<>(), new TreeMap<>(), new TreeSet<>(),
                new TreeMap<>(), new TreeMap<>(),
                compatLayer, layerPocket, curiosFabricOnly);

        for (ContainerContentData data : containers) {
            if (data.container == null) continue;
            addSlots(pack, tags, data.id, data.container.accessorySlotEntries(), out);
        }
        for (ItemData data : items) {
            addSlots(pack, tags, data.id, data.accessorySlotEntries(), out);
        }

        // Under OUR namespace for Curios, which scans every namespace for these;
        // under trinkets' for Trinkets, where its loader looks.
        for (String mod : out.curiosMods()) {
            writeEntitySlots(pack, out.curios(), "minecraft:player",
                    ResourceLocation.fromNamespaceAndPath("customgear", mod + "/entities/entities.json"));
        }
        writeEntitySlots(pack, out.trinkets(), "player",
                ResourceLocation.fromNamespaceAndPath("trinkets", "entities/customgear.json"));

        addGenericTags(tags, out);

        Set<String> created = new TreeSet<>();
        writeCuriosSlots(pack, out, created);
        writeTrinketsSlots(pack, out, created);
        writeAccessoriesSlots(pack, out, created);
        writeSlotNames(pack, out);
        accessoriesMinimums = Map.copyOf(out.accessoriesSizes());

        if (!out.curios().isEmpty() || !out.trinkets().isEmpty() || !out.accessories().isEmpty()) {
            LOGGER.info("[CustomGear] Gave the player accessory slots — Curios: {}; Trinkets: {}; Accessories: {}",
                    describe(out.curios(), out.curiosSizes()),
                    describe(out.trinkets(), out.trinketsSizes()),
                    describe(out.accessories(), out.accessoriesSizes()));
        }
        if (!created.isEmpty()) {
            LOGGER.info("[CustomGear] Created the accessory slots these mods do not ship: {}",
                    String.join(", ", created));
        }
    }

    /**
     * What one load collects, so the per-item step takes one argument and not
     * twelve. {@code names}: language file ("curios:lang/en_us.json") → key → text.
     * {@code namedTrinkets}: Trinkets slots a pack invents and names.
     * {@code curiosIcons}, {@code trinketsIcons}: slot → the icon its entry
     * gives, resolved (see resolveIcon).
     */
    private record Slots(Set<String> curios, Set<String> trinkets, Set<String> accessories,
                         Map<String, Integer> curiosSizes, Map<String, Integer> trinketsSizes,
                         Map<String, Integer> accessoriesSizes,
                         Map<ResourceLocation, Map<String, String>> names, Set<String> namedTrinkets,
                         Map<String, String> curiosIcons, Map<String, String> trinketsIcons,
                         boolean compatLayer, boolean layerPocket, boolean curiosFabricOnly) {

        List<String> curiosMods() {
            return curiosFabricOnly ? List.of(CURIOS_FABRIC) : CURIOS_MODS;
        }
    }

    /**
     * Puts one item in each mod's tag for every slot it declares, and records
     * the sizes it asks for.
     * <p>
     * A size is a minimum, merged with Math.max: across our own items here, and
     * against other mods by Curios and Trinkets themselves, which both keep the
     * largest size declared for a slot unless a file says "replace".
     * Accessories gets it in game instead (see the class doc).
     * <p>
     * ONE CURIOS SLOT, TWO TRINKETS SLOTS. Curios' ring, hands and bracelet
     * belong to no hand; Trinkets has one of each per hand. The player gets as
     * many in total as on Curios, the main hand first: no size or 1 is the
     * main hand only, 2 is one per hand, 3 is two and one. The item still goes
     * in the tags of both hands, so it fits a slot another mod gives the off
     * hand. Accessories, like Curios, has one slot for both hands.
     * <p>
     * WITH CURIOS FABRIC COMPAT an item with a Curios slot goes in no other mod's
     * files. One with none (another mod's "group/slot" or "aether:ring") keeps
     * them: Compat shows that slot in Curios Fabric.
     */
    private static void addSlots(PackSink pack, TagFileBuilder tags, String id, List<AccessorySlotEntry> entries,
                                 Slots out) {
        boolean curiosOnly = out.curiosFabricOnly() && entries.stream().anyMatch(entry -> entry != null
                && entry.slot() != null && !entry.slot().isBlank() && !AccessorySlots.isMalformed(entry.slot())
                && AccessorySlots.toCurios(entry.slot()) != null);
        for (AccessorySlotEntry entry : entries) {
            if (entry == null) continue;
            String slot = entry.slot();
            if (slot == null || slot.isBlank() || AccessorySlots.isMalformed(slot)) continue;
            Integer size = entry.size() != null && entry.size() >= 1 ? entry.size() : null;

            // Declaring the generic slot means "fits every slot", on every mod:
            // Curios' curios:curio already does that (its tag validator takes
            // a slot's own tag or curio's), and Trinkets and Accessories have
            // a tag that does the same. The generic slot's own tag is still
            // written below, so the slot itself exists and takes the item.
            if (!curiosOnly && AccessorySlots.GENERIC_ACCESSORIES.equals(AccessorySlots.toAccessories(slot))) {
                tags.add("item", ResourceLocation.parse(AccessorySlots.WILDCARD_TRINKETS),
                        "customgear:" + id, true);
                tags.add("item", ResourceLocation.parse(AccessorySlots.WILDCARD_ACCESSORIES),
                        "customgear:" + id, true);
            }

            String curios = AccessorySlots.toCurios(slot);
            if (curios != null) {
                out.curios().add(curios);
                for (String mod : out.curiosMods()) {
                    tags.add("item", ResourceLocation.fromNamespaceAndPath(mod, curios),
                            "customgear:" + id, true);
                }
                if (size != null) out.curiosSizes().merge(curios, size, Math::max);
            }

            String accessories = curiosOnly ? null : AccessorySlots.toAccessories(slot);
            if (accessories != null) {
                out.accessories().add(accessories);
                // An Accessories slot from another mod can carry a namespace
                // ("aether:ring"); its tag lives under that namespace.
                ResourceLocation tag = accessories.contains(":")
                        ? ResourceLocation.parse(accessories)
                        : ResourceLocation.fromNamespaceAndPath("accessories", accessories);
                tags.add("item", tag, "customgear:" + id, true);
                if (size != null) out.accessoriesSizes().merge(accessories, size, Math::max);
            }

            // In Curios' order of hands: main hand first (see the method doc).
            List<String> trinketsSlots = curiosOnly ? List.of() : AccessorySlots.toTrinkets(slot);
            if (out.compatLayer() && trinketsSlots.contains(AccessorySlots.GENERIC_TRINKETS)) {
                trinketsSlots = List.of(); // the layer's pocket stands for it (see loadAll)
            }
            int hands = trinketsSlots.size();
            for (int i = 0; i < hands; i++) {
                String trinkets = trinketsSlots.get(i);
                tags.add("item", ResourceLocation.fromNamespaceAndPath("trinkets", trinkets),
                        "customgear:" + id, true);
                if (size == null) {
                    if (i == 0) out.trinkets().add(trinkets);
                    continue;
                }
                int share = size / hands + (i < size % hands ? 1 : 0);
                if (share == 0) continue;
                out.trinkets().add(trinkets);
                out.trinketsSizes().merge(trinkets, share, Math::max);
            }

            // Known slots already have a name in all three (UniversalParser warns).
            if (entry.names() != null && !AccessorySlots.isKnown(slot)) {
                addNames(id, slot, entry.names(), curios, trinketsSlots, accessories, out);
            }
            // Only a size makes this mod write the slot, so only then an icon
            // (UniversalParser warns otherwise).
            if (entry.icon() != null && size != null && !AccessorySlots.isKnown(slot)) {
                String icon = resolveIcon(pack, id, slot, entry.icon());
                if (icon != null) {
                    if (curios != null) out.curiosIcons().putIfAbsent(curios, icon);
                    for (String trinkets : trinketsSlots) out.trinketsIcons().putIfAbsent(trinkets, icon);
                }
            }
        }
    }

    /**
     * The name of a slot the pack invents, under the language key each mod
     * draws it with: Curios {@code curios.identifier.<slot>} (Curios Fabric
     * {@code curiosfabric.identifier.<slot>}; without one it
     * shows the id, capitalized), Trinkets {@code trinkets.slot.<group>.<slot>}
     * and Accessories {@code accessories.slot.<slot>}, with ':' as '.'.
     * <p>
     * The one place a name goes through a language file: the mods draw these
     * themselves, so a literal from the JSON cannot reach them. The text still
     * comes from the JSON, in any language. When two items name the same slot
     * differently, the first one loaded wins.
     */
    private static void addNames(String id, String slot, Map<String, String> names, @Nullable String curios,
                                 List<String> trinketsSlots, @Nullable String accessories, Slots out) {
        List<String[]> keys = new ArrayList<>(); // {namespace, key}
        if (curios != null) {
            for (String mod : out.curiosMods()) keys.add(new String[]{mod, mod + ".identifier." + curios});
        }
        for (String trinkets : trinketsSlots) {
            keys.add(new String[]{"trinkets", "trinkets.slot." + trinkets.replace('/', '.')});
            // Accessories' compatibility layer turns a Trinkets slot it does not
            // know into the Accessories slot "trinket_group_<group>-<slot>"
            // (TrinketsWrappingUtils.trinketsToAccessories_SlotEither), named
            // by that slot's own key. Written always: without the layer nobody
            // reads it.
            String[] groupAndSlot = trinkets.split("/", 2);
            keys.add(new String[]{"accessories", "accessories.slot.trinket_group_"
                    + groupAndSlot[0] + "-" + groupAndSlot[1]});
            out.namedTrinkets().add(trinkets);
        }
        if (accessories != null) {
            keys.add(new String[]{"accessories", "accessories.slot." + accessories.replace(':', '.')});
        }
        names.forEach((lang, text) -> {
            if (lang == null || text == null) return;
            String code = lang.toLowerCase(java.util.Locale.ROOT);
            for (String[] key : keys) {
                ResourceLocation file = ResourceLocation.fromNamespaceAndPath(key[0], "lang/" + code + ".json");
                String previous = out.names().computeIfAbsent(file, f -> new TreeMap<>()).putIfAbsent(key[1], text);
                if (previous != null && !previous.equals(text)) {
                    LOGGER.warn("[CustomGear] Item '{}': slot '{}' is already named \"{}\" in {} by "
                            + "another item; \"{}\" is ignored.", id, slot, previous, code, text);
                    return;
                }
            }
        });
    }

    /**
     * An entry's icon as Curios and Trinkets name it: a reference as written
     * ("minecraft:item/rabbit_hide"; Curios looks it up in the block atlas,
     * which holds every block/ and item/ texture, Trinkets reads the PNG), or a
     * file of the pack, copied into textures/gui/slots/curios/, which this
     * mod's atlases/blocks.json adds to the block atlas for Curios. Null when
     * it cannot be used; the reason is logged.
     */
    private static @Nullable String resolveIcon(PackSink pack, String id, String slot, String value) {
        switch (TextureRef.kindOf(value)) {
            case REFERENCE -> {
                if (value.contains("textures/") || value.endsWith(".png")) {
                    LOGGER.error("[CustomGear] Item '{}': icon '{}' of slot '{}' is a full asset path, "
                            + "but it takes the short form of a texture — write it as "
                            + "'minecraft:item/rabbit_hide'.", id, value, slot);
                    return null;
                }
                return value;
            }
            case FILE -> {
                Optional<Path> path = TextureLoader.resolveUserResource(value);
                if (path.isEmpty()) {
                    LOGGER.error("[CustomGear] Item '{}': icon of slot '{}' not found in the config "
                            + "folder or any pack zip: {}", id, slot, value);
                    return null;
                }
                String name = "custom_" + slot.replace('/', '_').replace(':', '_');
                pack.addTexture(ResourceLocation.fromNamespaceAndPath("customgear",
                        "textures/gui/slots/curios/" + name + ".png"), path.get());
                return "customgear:gui/slots/curios/" + name;
            }
            default -> {
                return null; // UniversalParser already said why
            }
        }
    }

    /** One language file per mod and language, beside the mods' own (all of them load). */
    private static void writeSlotNames(PackSink pack, Slots out) {
        out.names().forEach((file, entries) -> {
            JsonObject root = new JsonObject();
            entries.forEach(root::addProperty);
            write(pack, file, root);
        });
    }

    /**
     * One file per slot this mod has a say in. A slot Curios ships gets
     * nothing but its size, so the icon, order and rules stay Curios' own; a
     * slot this mod creates gets the whole definition. Curios reads
     * curios/slots/&lt;slot&gt;.json in any namespace, and Curios Fabric
     * curiosfabric/slots/ the same way.
     */
    private static void writeCuriosSlots(PackSink pack, Slots out, Set<String> created) {
        for (String mod : out.curiosMods()) writeCuriosSlots(pack, out, created, mod);
    }

    private static void writeCuriosSlots(PackSink pack, Slots out, Set<String> created, String mod) {
        for (String slot : out.curios()) {
            AccessorySlots.Created own = AccessorySlots.CURIOS_CREATED.get(slot);
            Integer size = out.curiosSizes().get(slot);
            if (own == null && size == null) continue;

            JsonObject root = new JsonObject();
            if (own != null) {
                root.addProperty("order", own.order());
                root.addProperty("icon", own.icon());
                JsonArray validators = new JsonArray();
                validators.add(mod + ":tag");
                root.add("validators", validators);
                created.add("Curios " + slot);
            }
            if (own == null && out.curiosIcons().containsKey(slot)) {
                // Without one, Curios draws its own generic slot icon.
                root.addProperty("icon", out.curiosIcons().get(slot));
            }
            if (size != null) root.addProperty("size", size);
            write(pack, ResourceLocation.fromNamespaceAndPath("customgear", mod + "/slots/" + slot + ".json"), root);
        }
    }

    /**
     * As for Curios, under trinkets' own namespace, where its loader reads
     * slots/&lt;group&gt;/&lt;slot&gt;.json from every pack in turn. A slot in a group
     * Trinkets does not have also needs the group's own file.
     */
    private static void writeTrinketsSlots(PackSink pack, Slots out, Set<String> created) {
        Set<String> newGroups = new TreeSet<>();
        for (String slot : out.trinkets()) {
            AccessorySlots.Created own = AccessorySlots.TRINKETS_CREATED.get(slot);
            Integer size = out.trinketsSizes().get(slot);
            if (own == null && size == null) continue;

            JsonObject root = new JsonObject();
            if (own != null) {
                root.addProperty("icon", own.icon());
                root.addProperty("order", own.order());
                JsonArray validators = new JsonArray();
                // The generic slot also takes what another slot accepts in
                // code, not by tag (Inmis' backpacks): see AccessorySlots.ANY_SLOT.
                if (slot.equals(AccessorySlots.GENERIC_TRINKETS)) validators.add(AccessorySlots.ANY_SLOT);
                validators.add("trinkets:tag");
                root.add("validator_predicates", validators);
                created.add("Trinkets " + slot);
                String group = slot.substring(0, slot.indexOf('/'));
                if (AccessorySlots.TRINKETS_NEW_GROUPS.containsKey(group)) newGroups.add(group);
            } else {
                // A slot the pack invents, created by this size file (no own
                // definition, so there is a size: see the continue above). Trinkets'
                // default icon is "", which it draws as the missing-texture
                // checkerboard ("Failed to load texture: minecraft:textures/.png"),
                // so: the entry's own icon, or, when the pack named the slot,
                // this mod's generic one, as Curios falls back to its own. Not
                // for a slot with a size alone: it may be another mod's, and
                // this pack, on top of all others, would replace that icon.
                String icon = out.trinketsIcons().get(slot);
                if (icon == null && out.namedTrinkets().contains(slot)) {
                    icon = AccessorySlots.TRINKETS_CREATED.get(AccessorySlots.GENERIC_TRINKETS).icon();
                }
                if (icon != null) root.addProperty("icon", icon);
            }
            if (size != null) root.addProperty("amount", size);
            write(pack, ResourceLocation.fromNamespaceAndPath("trinkets", "slots/" + slot + ".json"), root);
        }
        for (String group : newGroups) {
            JsonObject root = new JsonObject();
            root.addProperty("order", AccessorySlots.TRINKETS_NEW_GROUPS.get(group));
            write(pack, ResourceLocation.fromNamespaceAndPath("trinkets", "slots/" + group + "/group.json"), root);
        }
    }

    /**
     * THE GENERIC SLOT TAKES WHAT FITS ANY OTHER. Curios' curio does it in
     * code; here the generic slot's tag lists every other slot's tag (as
     * optional "#tag" entries), so an amulet or another mod's ring fits it
     * too. Only when some item declared the generic slot.
     */
    private static void addGenericTags(TagFileBuilder tags, Slots out) {
        if (out.trinkets().contains(AccessorySlots.GENERIC_TRINKETS)) {
            ResourceLocation generic = ResourceLocation.fromNamespaceAndPath(
                    "trinkets", AccessorySlots.GENERIC_TRINKETS);
            for (String slot : AccessorySlots.TRINKETS_SLOTS) {
                if (slot.equals(AccessorySlots.GENERIC_TRINKETS)) continue;
                tags.add("item", generic, "#trinkets:" + slot, false);
            }
        }
        if (out.accessories().contains(AccessorySlots.GENERIC_ACCESSORIES)) {
            ResourceLocation generic = ResourceLocation.fromNamespaceAndPath(
                    "accessories", AccessorySlots.GENERIC_ACCESSORIES);
            for (String slot : AccessorySlots.ACCESSORIES_SLOTS) {
                if (slot.equals(AccessorySlots.GENERIC_ACCESSORIES)) continue;
                tags.add("item", generic, "#accessories:" + slot, false);
            }
        }
    }

    /**
     * Accessories gives every player its slots already, so only a slot this
     * mod creates there needs files: its definition, the player getting it,
     * and a place in Accessories' "misc" group, as its compatibility layer
     * does for the same slot. Not when that layer brings it (see loadAll).
     * Not even when the layer's own data pack for it fails to load (seen in
     * Better MC BMC5, NeoForge): with the layer, Curios' inventory is a view
     * of Accessories' containers, and a "pocket" from this mod there made
     * Curios throw when Inmis read it at login, so the player could not join.
     */
    private static void writeAccessoriesSlots(PackSink pack, Slots out, Set<String> created) {
        if (out.layerPocket()) return;
        Set<String> slots = new TreeSet<>();
        for (String slot : out.accessories()) {
            AccessorySlots.Created own = AccessorySlots.ACCESSORIES_CREATED.get(slot);
            if (own == null) continue;
            slots.add(slot);

            JsonObject root = new JsonObject();
            root.addProperty("replace", false);
            root.addProperty("amount", 1);
            root.addProperty("operation", "set");
            root.addProperty("order", own.order());
            // The layer ships the pocket icon whether or not it brings the slot
            // (on Fabric it never does), so with it installed the slot shows
            // the layer's own file and not this mod's copy.
            boolean layerIcon = out.compatLayer() && slot.equals(AccessorySlots.GENERIC_ACCESSORIES);
            root.addProperty("icon", layerIcon ? AccessorySlots.LAYER_POCKET_ICON : own.icon());
            JsonArray validators = new JsonArray();
            if (slot.equals(AccessorySlots.GENERIC_ACCESSORIES)) validators.add(AccessorySlots.ANY_SLOT);
            validators.add("accessories:tag");
            validators.add("accessories:component");
            root.add("validators", validators);
            write(pack, ResourceLocation.fromNamespaceAndPath("customgear", "accessories/slot/" + slot + ".json"), root);
            created.add("Accessories " + slot);
        }
        if (slots.isEmpty()) return;

        JsonObject entity = new JsonObject();
        entity.addProperty("replace", false);
        JsonArray entities = new JsonArray();
        entities.add("minecraft:player");
        entity.add("entities", entities);
        JsonArray slotArray = new JsonArray();
        slots.forEach(slotArray::add);
        entity.add("slots", slotArray);
        write(pack, ResourceLocation.fromNamespaceAndPath("customgear", "accessories/entity/customgear.json"), entity);

        JsonObject group = new JsonObject();
        group.addProperty("replace", false);
        group.add("slots", slotArray.deepCopy());
        write(pack, ResourceLocation.fromNamespaceAndPath("customgear", "accessories/group/misc.json"), group);
    }

    private static void write(PackSink pack, ResourceLocation location, JsonObject root) {
        pack.addRaw(location, GSON.toJson(root).getBytes(StandardCharsets.UTF_8));
    }

    /** "ring (2), necklace" for the log line. */
    private static String describe(Set<String> slots, Map<String, Integer> sizes) {
        if (slots.isEmpty()) return "none";
        List<String> parts = new ArrayList<>(slots.size());
        for (String slot : slots) {
            Integer size = sizes.get(slot);
            parts.add(size == null ? slot : slot + " (" + size + ")");
        }
        return String.join(", ", parts);
    }

    /** Assigns the slots to the player. Defining them is the slot files' job. */
    private static void writeEntitySlots(PackSink pack, Set<String> slots, String player,
                                         ResourceLocation location) {
        if (slots.isEmpty()) return;

        JsonObject root = new JsonObject();
        JsonArray entities = new JsonArray();
        entities.add(player);
        root.add("entities", entities);

        JsonArray slotArray = new JsonArray();
        slots.forEach(slotArray::add);
        root.add("slots", slotArray);

        write(pack, location, root);
    }
}
