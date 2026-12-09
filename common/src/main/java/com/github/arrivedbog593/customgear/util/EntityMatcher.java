package com.github.arrivedbog593.customgear.util;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import java.util.List;

/**
 * Shared entity-key matching for every feature that filters by entity:
 * mob drops ("which mobs drop this") and attacker resistances ("which
 * attackers this armor resists").
 * <p>
 * Key grammar — the same one used across the mod:
 * <ul>
 *   <li>{@code "all"} — any entity</li>
 *   <li>{@code "minecraft:zombie"} — exact entity type id (any mod)</li>
 *   <li>{@code "#minecraft:undead"} — entity type tag</li>
 *   <li>{@code "mekanism:*"} — every entity from that mod</li>
 *   <li>{@code "player:Steve"} — a specific player by name (case-insensitive)</li>
 * </ul>
 * Unknown or malformed keys simply never match; they are validated at parse
 * time instead of failing at runtime.
 */
public final class EntityMatcher {

    private static final String PLAYER_PREFIX = "player:";

    private EntityMatcher() {}

    /**
     * Whether a key has one of the forms {@link #matches} understands: "all",
     * "player:Name" or "player:*", "#namespace:tag", "namespace:*" or an
     * exact "namespace:id". Says nothing about whether the entity exists.
     */
    public static boolean isWellFormed(String key) {
        if (key == null || key.isBlank()) return false;
        if (key.equals("all")) return true;
        if (key.startsWith(PLAYER_PREFIX)) return key.length() > PLAYER_PREFIX.length();
        if (key.startsWith("#")) return Identifier.tryParse(key.substring(1)) != null;
        if (key.endsWith(":*")) return Identifier.isValidNamespace(key.substring(0, key.length() - 2));
        return Identifier.tryParse(key) != null;
    }

    /** True if the entity matches the given key. */
    public static boolean matches(String key, Entity entity) {
        if (key == null || key.isBlank() || entity == null) return false;

        if (key.equals("all")) return true;

        if (key.startsWith(PLAYER_PREFIX)) {
            if (!(entity instanceof Player player)) return false;
            String name = key.substring(PLAYER_PREFIX.length());
            if (name.equals("*")) return true;              // ← any player
            return player.getGameProfile().name().equalsIgnoreCase(name);
        }

        if (key.startsWith("#")) {
            Identifier tagRl = Identifier.tryParse(key.substring(1));
            // IntelliJ reads the wildcard in Mojang's own TagKey<EntityType<?>>
            // as nullable against its @NullMarked parameter: a false alarm.
            //noinspection NullableProblems
            return tagRl != null
                    && entity.getType().is(TagKey.create(Registries.ENTITY_TYPE, tagRl));
        }

        Identifier entityId = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());

        if (key.endsWith(":*")) {
            return entityId.getNamespace().equals(key.substring(0, key.length() - 2));
        }
        return entityId.toString().equals(key);
    }

    // ── Specificity: lower picks the entity out more closely ─────────────────

    /** An exact id ("minecraft:zombie_villager") or player name. */
    public static final int EXACT = 0;
    /** An entity tag ("#minecraft:undead"). */
    public static final int TAG = 1;
    /** Every entity of a mod ("mekanism:*"), or any player ("player:*"). */
    public static final int MOD = 2;
    /** "all". */
    public static final int ANY = 3;
    /** The key does not match the entity at all. */
    public static final int NO_MATCH = Integer.MAX_VALUE;

    /** How closely the key picks this entity out, or NO_MATCH. */
    public static int specificity(String key, Entity entity) {
        if (!matches(key, entity)) return NO_MATCH;
        if (key.equals("all")) return ANY;
        if (key.startsWith("#")) return TAG;
        if (key.endsWith(":*")) return MOD;
        return EXACT;
    }

    /** The most specific way any key in the list matches the entity, or NO_MATCH. */
    public static int bestSpecificity(List<String> keys, Entity entity) {
        int best = NO_MATCH;
        if (keys == null || entity == null) return best;
        for (String key : keys) {
            best = Math.min(best, specificity(key, entity));
        }
        return best;
    }
}