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
 * Two mods, two vocabularies: Curios names a slot with one word
 * ({@code bracelet}), Trinkets with a group and a slot ({@code hand/wrist}).
 * A pack writes either and the same JSON works on both loaders: the known
 * slots are translated here, and anything else is used as written for the
 * mod whose form it is in.
 * <p>
 * WHERE A MOD LACKS ONE, THIS MOD CREATES IT, but only when some item declares
 * it: Curios ships no face, anklet or feet slot, Trinkets no wrist or charm.
 * See {@link #CURIOS_CREATED} and {@link #TRINKETS_CREATED}.
 */
public final class AccessorySlots {

    /** One slot as the two mods name it. Trinkets lists the main hand first. */
    public record Slot(String curios, List<String> trinkets) {}

    /** A slot this mod defines itself on a mod that does not ship it. */
    public record Created(int order, String icon) {}

    /** Curios' own generic slot, which takes anything valid in some other Curios slot. */
    public static final String GENERIC_CURIOS = "curio";

    /**
     * The tag that fits an item in every Trinkets slot. Curios' tag validator
     * takes an item in a slot's own tag OR in curios:curio, so declaring
     * "curio" there means "any slot"; Trinkets does the same with
     * trinkets:all. An item that declares the generic slot goes in both, so
     * it means "any slot" on either mod.
     */
    public static final String WILDCARD_TRINKETS = "trinkets:all";

    /**
     * The generic slot as this mod creates it in Trinkets. Its tag takes in
     * every other Trinkets slot's tag, which is how Curios' curio behaves.
     */
    public static final String GENERIC_TRINKETS = "trinket/trinket";

    /**
     * The validator of the generic slot this mod creates in Trinkets: an item
     * fits if any other Trinkets slot would take it. Its tag already takes in
     * every other slot's tag; this catches what a slot accepts in code
     * instead, as Inmis' backpacks on Trinkets' back. Registered by the
     * Trinkets helper (Fabric).
     */
    public static final String ANY_SLOT = "customgear:any_slot";

    private static final List<Slot> SLOTS = List.of(
            new Slot("head", List.of("head/hat")),
            new Slot("face", List.of("head/face")),
            new Slot("necklace", List.of("chest/necklace")),
            new Slot("body", List.of("chest/cape")),
            new Slot("back", List.of("chest/back")),
            new Slot("hands", List.of("hand/glove", "offhand/glove")),
            new Slot("ring", List.of("hand/ring", "offhand/ring")),
            new Slot("bracelet", List.of("hand/wrist", "offhand/wrist")),
            new Slot("belt", List.of("legs/belt")),
            new Slot("anklet", List.of("feet/aglet")),
            new Slot("feet", List.of("feet/shoes")),
            new Slot("charm", List.of("charm/charm")),
            // The generic slot: takes anything that fits any other one.
            // Curios ships it; Trinkets has none, so this mod creates one.
            new Slot(GENERIC_CURIOS, List.of(GENERIC_TRINKETS)));

    /**
     * Slots Curios does not ship, defined by this mod when an item declares
     * them. Icons are this mod's own, in textures/gui/slots/curios/: Curios
     * draws icons as GUI sprites (blitSprite, so the gui atlas), and this mod's
     * assets/minecraft/atlases/gui.json adds that folder to it (Curios
     * itself only adds textures/slot/). Order places them among Curios' own:
     * head 40, necklace 60 ... belt 180, charm 200.
     */
    public static final Map<String, Created> CURIOS_CREATED = Map.of(
            "face", new Created(50, "customgear:gui/slots/curios/face"),
            "anklet", new Created(185, "customgear:gui/slots/curios/anklet"),
            "feet", new Created(190, "customgear:gui/slots/curios/feet"));

    /**
     * Slots Trinkets does not ship, defined the same way. Trinkets draws
     * icons as GUI sprites too since 26.1, so gui.json adds textures/gui/slots/trinkets/
     * as well; it ships a charm icon of its own. Order places wrist between the glove and
     * the ring of each hand.
     */
    public static final Map<String, Created> TRINKETS_CREATED = Map.of(
            "hand/wrist", new Created(-768, "customgear:gui/slots/trinkets/wrist"),
            "offhand/wrist", new Created(-768, "customgear:gui/slots/trinkets/wrist_mirrored"),
            "charm/charm", new Created(0, "trinkets:container/slots/charm"),
            GENERIC_TRINKETS, new Created(0, "customgear:gui/slots/trinkets/trinket"));

    /** Trinkets groups that do not exist until this mod creates a slot in them. */
    public static final Map<String, Integer> TRINKETS_NEW_GROUPS = Map.of("charm", 0, "trinket", 10);

    private static final Map<String, Slot> BY_CURIOS = new HashMap<>();
    private static final Map<String, Slot> BY_TRINKETS = new HashMap<>();

    /** The slots each mod ships or this mod creates, for the log. */
    public static final Set<String> CURIOS_SLOTS = new TreeSet<>();
    public static final Set<String> TRINKETS_SLOTS = new TreeSet<>();

    static {
        for (Slot slot : SLOTS) {
            BY_CURIOS.put(slot.curios(), slot);
            CURIOS_SLOTS.add(slot.curios());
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
     * Whether the entry carries a namespace ("aether:ring"). Neither mod names
     * a slot that way, so such an entry is skipped (UniversalParser says so).
     */
    public static boolean isNamespaced(String slot) {
        return slot.contains(":");
    }

    /** The known slot this entry names, in either form, or null. */
    public static @Nullable Slot find(String slot) {
        return isTrinketsForm(slot) ? BY_TRINKETS.get(slot) : BY_CURIOS.get(slot);
    }

    /** Whether either mod (or this mod, filling a gap) has this slot. */
    public static boolean isKnown(String slot) {
        return find(slot) != null;
    }

    /** The Curios slot for this entry, or null when Curios has nothing that matches. */
    public static @Nullable String toCurios(String slot) {
        Slot known = find(slot);
        if (known != null) return known.curios();
        return isTrinketsForm(slot) ? null : slot;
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
}
