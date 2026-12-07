package com.github.arrivedbog593.customgear.data;

import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * One "accessory_slots" entry, as each accessory mod names it.
 * <p>
 * Three mods, three vocabularies: Curios names a slot with one word
 * ({@code bracelet}), Trinkets with a group and a slot ({@code hand/wrist}),
 * Accessories with one word of its own ({@code wrist}). A pack writes any of
 * them and the same JSON works everywhere: the known slots are translated
 * here, and anything else is used as written for the mod whose form it is in.
 * <p>
 * ACCESSORIES IS THE HUB. Its twelve slots are the union of the other two, and
 * its compatibility layer already pairs them this way (head ↔ hat,
 * bracelet ↔ wrist, feet ↔ shoes, charm ↔ charm/charm...), so a slot this mod
 * creates under these names is paired by that layer too.
 * <p>
 * WHERE A MOD LACKS ONE, THIS MOD CREATES IT, but only when some item declares
 * it: Curios ships no face, anklet or shoes slot, Trinkets no wrist or charm.
 * See {@link #CURIOS_CREATED} and {@link #TRINKETS_CREATED}.
 */
public final class AccessorySlots {

    /** One slot as the three mods name it. Trinkets lists the main hand first. */
    public record Slot(@Nullable String accessories, @Nullable String curios, List<String> trinkets) {}

    /** A slot this mod defines itself on a mod that does not ship it. */
    public record Created(int order, String icon) {}

    /** The generic slot as Accessories names it (its compatibility layer's name). */
    public static final String GENERIC_ACCESSORIES = "pocket";

    /** Curios' own generic slot, which takes anything valid in some other Curios slot. */
    public static final String GENERIC_CURIOS = "curio";

    /**
     * The tags that fit an item in every slot. Curios' tag validator takes an
     * item in a slot's own tag OR in curios:curio, so declaring "curio" there
     * means "any slot"; Trinkets does the same with trinkets:all and
     * Accessories with accessories:any. An item that declares the generic slot
     * goes in all three, so it means "any slot" on every mod.
     */
    public static final String WILDCARD_TRINKETS = "trinkets:all";
    public static final String WILDCARD_ACCESSORIES = "accessories:any";

    /**
     * The generic slot as this mod creates it in Trinkets. Its tag takes in
     * every other Trinkets slot's tag, which is how Curios' curio behaves.
     */
    public static final String GENERIC_TRINKETS = "trinket/trinket";

    /**
     * The validator of the generic slots this mod creates (Trinkets and
     * Accessories): an item fits if any other slot of that mod would take it.
     * Their tags already take in every other slot's tag; this catches what a
     * slot accepts in code instead, as Inmis' backpacks on Trinkets' back.
     * Registered by each loader's helper for that mod.
     */
    public static final String ANY_SLOT = "customgear:any_slot";

    private static final List<Slot> SLOTS = List.of(
            new Slot("hat", "head", List.of("head/hat")),
            new Slot("face", "face", List.of("head/face")),
            new Slot("necklace", "necklace", List.of("chest/necklace")),
            new Slot("cape", "body", List.of("chest/cape")),
            new Slot("back", "back", List.of("chest/back")),
            new Slot("hand", "hands", List.of("hand/glove", "offhand/glove")),
            new Slot("ring", "ring", List.of("hand/ring", "offhand/ring")),
            new Slot("wrist", "bracelet", List.of("hand/wrist", "offhand/wrist")),
            new Slot("belt", "belt", List.of("legs/belt")),
            new Slot("anklet", "anklet", List.of("feet/aglet")),
            new Slot("shoes", "feet", List.of("feet/shoes")),
            new Slot("charm", "charm", List.of("charm/charm")),
            // The generic slot: takes anything that fits any other one.
            // Curios ships it; Accessories' compatibility layer names its own
            // copy "pocket"; Trinkets has none, so this mod creates one.
            new Slot(GENERIC_ACCESSORIES, GENERIC_CURIOS, List.of(GENERIC_TRINKETS)));

    /**
     * Slots Curios does not ship, defined by this mod when an item declares
     * them. Icons are this mod's own, in textures/gui/slots/curios/: Curios
     * looks icons up in the block atlas, and this mod's
     * assets/minecraft/atlases/blocks.json adds that folder to it (Curios
     * itself only adds textures/slot/). Order places them among Curios' own:
     * head 40, necklace 60 ... belt 180, charm 200.
     */
    public static final Map<String, Created> CURIOS_CREATED = Map.of(
            "face", new Created(50, "customgear:gui/slots/curios/face"),
            "anklet", new Created(185, "customgear:gui/slots/curios/anklet"),
            "feet", new Created(190, "customgear:gui/slots/curios/feet"));

    /**
     * Slots Trinkets does not ship, defined the same way. Trinkets reads the
     * icon from textures/&lt;path&gt;.png as given, so any folder works; it
     * ships a charm icon of its own. textures/gui/slots/trinkets/ is in the
     * block atlas all the same (assets/minecraft/atlases/blocks.json): with
     * Accessories' compatibility layer the slot becomes an Accessories slot,
     * and Accessories looks icons up in that atlas. Order places wrist between
     * the glove and the ring of each hand.
     */
    public static final Map<String, Created> TRINKETS_CREATED = Map.of(
            "hand/wrist", new Created(-768, "customgear:gui/slots/trinkets/wrist"),
            "offhand/wrist", new Created(-768, "customgear:gui/slots/trinkets/wrist_mirrored"),
            "charm/charm", new Created(0, "trinkets:gui/slots/charm"),
            GENERIC_TRINKETS, new Created(0, "customgear:gui/slots/trinkets/trinket"));

    /** Trinkets groups that do not exist until this mod creates a slot in them. */
    public static final Map<String, Integer> TRINKETS_NEW_GROUPS = Map.of("charm", 0, "trinket", 10);

    /**
     * Slots Accessories does not ship, defined the same way: only the generic
     * one, and only when its compatibility layer does not bring it (it does
     * with Curios, see AccessorySlotLoader). The icon is in
     * textures/gui/slots/accessories/, added to the block atlas by this mod's
     * atlases/blocks.json, as for Curios (Accessories itself only adds
     * textures/gui/slot/); order 500 is the layer's. This mod's icon is a copy
     * of the layer's (THIRD_PARTY_LICENSES), used when the layer is not
     * installed.
     */
    public static final Map<String, Created> ACCESSORIES_CREATED = Map.of(
            GENERIC_ACCESSORIES, new Created(500, "customgear:gui/slots/accessories/pocket"));

    /** The layer's own pocket icon, used instead of this mod's copy when the layer is installed. */
    public static final String LAYER_POCKET_ICON = "accessories_compat_layer:gui/slot/pocket";

    private static final Map<String, Slot> BY_ACCESSORIES = new HashMap<>();
    private static final Map<String, Slot> BY_CURIOS = new HashMap<>();
    private static final Map<String, Slot> BY_TRINKETS = new HashMap<>();

    /** The slots each mod ships or this mod creates, for the log. */
    public static final Set<String> CURIOS_SLOTS = new TreeSet<>();
    public static final Set<String> TRINKETS_SLOTS = new TreeSet<>();
    public static final Set<String> ACCESSORIES_SLOTS = new TreeSet<>();

    static {
        for (Slot slot : SLOTS) {
            if (slot.accessories() != null) {
                BY_ACCESSORIES.put(slot.accessories(), slot);
                ACCESSORIES_SLOTS.add(slot.accessories());
            }
            if (slot.curios() != null) {
                BY_CURIOS.put(slot.curios(), slot);
                CURIOS_SLOTS.add(slot.curios());
            }
            for (String trinkets : slot.trinkets()) {
                BY_TRINKETS.put(trinkets, slot);
                TRINKETS_SLOTS.add(trinkets);
            }
        }
    }

    private AccessorySlots() {}

    /** Whether the entry is written the Trinkets way, as group/slot. */
    public static boolean isTrinketsForm(String slot) {
        return slot.contains("/");
    }

    /** Whether a group/slot entry lacks its single slash or one of its halves. */
    public static boolean isMalformed(String slot) {
        if (!isTrinketsForm(slot)) return false;
        String[] parts = slot.split("/", -1);
        return parts.length != 2 || parts[0].isBlank() || parts[1].isBlank();
    }

    /**
     * The known slot this entry names, in any of the three forms, or null.
     * One word is looked up as Accessories names it first, then as Curios
     * does: the two agree wherever they share a word (ring, back, charm...),
     * and differ only in words the other one does not use (hat/head,
     * wrist/bracelet, shoes/feet, hand/hands).
     */
    public static @Nullable Slot find(String slot) {
        if (isTrinketsForm(slot)) return BY_TRINKETS.get(slot);
        Slot found = BY_ACCESSORIES.get(slot);
        return found != null ? found : BY_CURIOS.get(slot);
    }

    /** Whether any of the three mods (or this mod, filling a gap) has this slot. */
    public static boolean isKnown(String slot) {
        return find(slot) != null;
    }

    /**
     * Whether the entry names another mod's Accessories slot with its
     * namespace ("aether:ring"): only Accessories names slots that way.
     */
    public static boolean isNamespaced(String slot) {
        return slot.contains(":");
    }

    /** The Curios slot for this entry, or null when Curios has nothing that matches. */
    public static @Nullable String toCurios(String slot) {
        Slot known = find(slot);
        if (known != null) return known.curios();
        return isTrinketsForm(slot) || isNamespaced(slot) ? null : slot;
    }

    /**
     * The Trinkets slots (group/slot) for this entry, main hand first: the
     * entry itself in Trinkets form, one per hand for a slot Trinkets keeps
     * per hand, and empty when nothing matches.
     */
    public static List<String> toTrinkets(String slot) {
        if (isTrinketsForm(slot)) return List.of(slot);
        Slot known = find(slot);
        return known != null ? known.trinkets() : List.of();
    }

    /**
     * The Accessories slot for this entry, or null when nothing matches. An
     * unknown one-word name is passed on as written: Accessories' layer gives
     * other mods' Curios slots the same name there.
     */
    public static @Nullable String toAccessories(String slot) {
        Slot known = find(slot);
        if (known != null) return known.accessories();
        return isTrinketsForm(slot) ? null : slot;
    }
}
