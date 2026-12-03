package com.github.arrivedbog593.customgear.data;

import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * One "accessory_slots" entry, as each accessory mod names it.
 * <p>
 * Curios names a slot with one word ({@code back}); Trinkets with a group and
 * a slot ({@code chest/back}). A pack writes either form and the same JSON
 * works on both loaders: the slots the two mods ship are translated here, and
 * anything else is used as written for the mod whose form it is in.
 */
public final class AccessorySlots {

    /** The slot types Curios ships. Others may exist if another mod adds them. */
    public static final Set<String> CURIOS_SLOTS = Set.of(
            "back", "belt", "body", "bracelet", "charm",
            "curio", "hands", "head", "necklace", "ring");

    /** The slots Trinkets ships. Others may exist if another mod adds them. */
    public static final Set<String> TRINKETS_SLOTS = Set.of(
            "head/hat", "head/face", "chest/back", "chest/cape", "chest/necklace",
            "legs/belt", "feet/shoes", "feet/aglet",
            "hand/glove", "hand/ring", "offhand/glove", "offhand/ring");

    /**
     * Curios slot → the Trinkets slots that mean the same. bracelet, charm and
     * curio have none. Curios' hands and ring belong to neither hand, so they
     * stand for Trinkets' slot on each.
     */
    private static final Map<String, List<String>> CURIOS_TO_TRINKETS = Map.of(
            "back", List.of("chest/back"),
            "belt", List.of("legs/belt"),
            "body", List.of("chest/cape"),
            "hands", List.of("hand/glove", "offhand/glove"),
            "head", List.of("head/hat"),
            "necklace", List.of("chest/necklace"),
            "ring", List.of("hand/ring", "offhand/ring"));

    /** Trinkets slot → the Curios slot that means the same. face, shoes and aglet have none. */
    private static final Map<String, String> TRINKETS_TO_CURIOS = Map.of(
            "chest/back", "back",
            "legs/belt", "belt",
            "chest/cape", "body",
            "hand/glove", "hands",
            "offhand/glove", "hands",
            "head/hat", "head",
            "chest/necklace", "necklace",
            "hand/ring", "ring",
            "offhand/ring", "ring");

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

    /** The Curios slot for this entry, or null when Curios has nothing that matches. */
    public static @Nullable String toCurios(String slot) {
        return isTrinketsForm(slot) ? TRINKETS_TO_CURIOS.get(slot) : slot;
    }

    /**
     * The Trinkets slots (group/slot) for this entry: the entry itself in
     * Trinkets form, one per hand for Curios' hands and ring, and empty when
     * Trinkets has nothing that matches.
     */
    public static List<String> toTrinkets(String slot) {
        return isTrinketsForm(slot) ? List.of(slot) : CURIOS_TO_TRINKETS.getOrDefault(slot, List.of());
    }

    /** Whether one of the two mods ships this slot itself. */
    public static boolean isKnown(String slot) {
        return isTrinketsForm(slot) ? TRINKETS_SLOTS.contains(slot) : CURIOS_SLOTS.contains(slot);
    }
}
