package com.github.arrivedbog593.customgear.data;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import java.util.Locale;
import java.util.function.Consumer;

/**
 * How a fluid treats the entities inside it, resolved from a fluid's JSON:
 * the "behavior" preset fills every field, and each field the JSON declares
 * overrides it. Both loaders read this one answer — NeoForge through its
 * FluidType, Fabric through its own hooks — so a fluid behaves the same on
 * either.
 *
 * @param preset           "water" or "lava"; also picks the bucket sounds,
 *                         the strength of the current and the values other
 *                         mods read (density, temperature)
 * @param movement         how entities move inside
 * @param canDrown         whether an entity under the surface loses air
 * @param pushesEntities   whether the current carries entities
 * @param extinguishesFire whether it puts out burning entities
 * @param burnsEntities    whether it sets entities on fire
 * @param fallDamage       how it protects from fall damage
 */
public record FluidBehavior(Preset preset, Movement movement, boolean canDrown,
                            boolean pushesEntities, boolean extinguishesFire,
                            boolean burnsEntities, FallDamage fallDamage) {

    public enum Preset { WATER, LAVA }

    public enum Movement {
        /** Like water: swim, sprint-swim, rise by holding jump. */
        SWIM,
        /** Like lava: slow and thick, rise by holding jump, no swimming pose. */
        LAVA,
        /** Nobody rises: entities sink and walk out at the shore. */
        SINK
    }

    public enum FallMode {
        /** Touching it cancels the fall, like water. */
        WATER,
        /** Halves the fall distance every tick inside, like lava. */
        LAVA,
        /** No protection at all. */
        NONE,
        /** Cancels the fall over {@link FallDamage#blocks()} blocks of depth. */
        BLOCKS
    }

    /** @param blocks depth that cancels the whole fall; only used by BLOCKS */
    public record FallDamage(FallMode mode, float blocks) {
        static final FallDamage WATER = new FallDamage(FallMode.WATER, 0);
        static final FallDamage LAVA = new FallDamage(FallMode.LAVA, 0);
        static final FallDamage NONE = new FallDamage(FallMode.NONE, 0);
    }

    /**
     * Resolves the fields of a fluid. A value it cannot read is reported
     * through {@code warn} and replaced by the preset's, so a typo never
     * keeps the fluid from loading.
     */
    public static FluidBehavior resolve(FluidData data, Consumer<String> warn) {
        Preset preset = readPreset(data.behavior, warn);
        boolean water = preset == Preset.WATER;
        Movement movement = readMovement(data.movement, water ? Movement.SWIM : Movement.LAVA, warn);

        boolean burns = data.burnsEntities != null ? data.burnsEntities : !water;

        // A fluid that sets you on fire cannot also put you out: burning wins.
        boolean extinguishes;
        if (data.extinguishesFire == null) {
            extinguishes = water && !burns;
        } else if (data.extinguishesFire && burns) {
            warn.accept("extinguishes_fire and burns_entities are both true — it burns");
            extinguishes = false;
        } else {
            extinguishes = data.extinguishesFire;
        }

        boolean canDrown = data.canDrown != null ? data.canDrown : water;
        boolean pushes = data.pushesEntities == null || data.pushesEntities;

        FallDamage presetFall = water ? FallDamage.WATER : FallDamage.LAVA;
        FallDamage fall = readFallDamage(data.fallDamage, presetFall, warn);

        return new FluidBehavior(preset, movement, canDrown, pushes, extinguishes, burns, fall);
    }

    private static Preset readPreset(String value, Consumer<String> warn) {
        if (value == null) return Preset.WATER;
        return switch (value.toLowerCase(Locale.ROOT)) {
            case "water" -> Preset.WATER;
            case "lava" -> Preset.LAVA;
            default -> {
                warn.accept("unknown behavior '" + value
                        + "' — use \"water\" or \"lava\". Using \"water\"");
                yield Preset.WATER;
            }
        };
    }

    private static Movement readMovement(String value, Movement presetMovement,
                                         Consumer<String> warn) {
        if (value == null) return presetMovement;
        return switch (value.toLowerCase(Locale.ROOT)) {
            case "swim" -> Movement.SWIM;
            case "lava" -> Movement.LAVA;
            case "sink" -> Movement.SINK;
            default -> {
                warn.accept("unknown movement '" + value
                        + "' — use \"swim\", \"lava\" or \"sink\". Using the behavior's");
                yield presetMovement;
            }
        };
    }

    /** "water", "lava", "none" or a depth in blocks (0 is "water"). */
    private static FallDamage readFallDamage(JsonElement value, FallDamage presetFall,
                                             Consumer<String> warn) {
        if (value == null || value.isJsonNull()) return presetFall;
        if (value instanceof JsonPrimitive primitive) {
            if (primitive.isNumber()) {
                float blocks = primitive.getAsFloat();
                if (blocks == 0) return FallDamage.WATER;
                if (blocks > 0 && Float.isFinite(blocks)) return new FallDamage(FallMode.BLOCKS, blocks);
            } else if (primitive.isString()) {
                switch (primitive.getAsString().toLowerCase(Locale.ROOT)) {
                    case "water" -> { return FallDamage.WATER; }
                    case "lava" -> { return FallDamage.LAVA; }
                    case "none" -> { return FallDamage.NONE; }
                    default -> { }
                }
            }
        }
        warn.accept("fall_damage " + value + " is not \"water\", \"lava\", \"none\" or a depth "
                + "in blocks above 0. Using the behavior's");
        return presetFall;
    }
}
