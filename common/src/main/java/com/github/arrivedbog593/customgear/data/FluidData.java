package com.github.arrivedbog593.customgear.data;

import com.google.gson.JsonElement;
import com.google.gson.annotations.SerializedName;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class FluidData {

    /** Unique fluid ID, e.g. "liquid_ruby" */
    public String id;

    /** Type: must be "fluid" */
    public String type;

    /** Light emission of the fluid block (0-15). */
    @SerializedName("light_level")
    public int lightLevel = 0;

    /**
     * Translatable names by language code.
     * e.g. {"en_us": "Liquid Ruby", "es_mx": "Rubí Líquido"}
     */
    public Map<String, String> names;

    /**
     * Translatable bucket names by language code.
     * Supports {fluid_name} placeholder.
     * e.g. {"en_us": "{fluid_name} Bucket", "es_mx": "Cubeta de {fluid_name}"}
     */
    @SerializedName("bucket_names")
    public Map<String, String> bucketNames;

    /**
     * If true, the ITEM survives fire and lava when dropped (like netherite).
     *  Does NOT make the wearer fire-immune (use fire_resistance effects for that). */
    @SerializedName("fire_resistant")
    public boolean fireResistant = false;

    /**
     * Tags this content belongs to, without the '#' prefix
     * (e.g. "c:ingots", "c:ingots/ruby", "minecraft:planks").
     * Lets other mods' recipes — and your own — accept this via #tag.
     */
    @SerializedName("tags")
    public List<String> tags;

    /**
     * Tint the fluid's sprites are multiplied by: "0xAARRGGBB", or "0xRRGGBB"
     * / "#RRGGBB" for an opaque one. Only applied when allow_tint is true.
     * Default: none (water's blue on a water reskin, untinted otherwise).
     */
    public String color;

    /**
     * Applies {@link #color}. Off by default so a color left over from a copied
     * example cannot stain a fluid that brings its own colored textures.
     */
    @SerializedName("allow_tint")
    public boolean allowTint = false;

    /**
     * Fluid textures: "still", "flowing" and "bucket".
     * <p>
     * Declaring neither still nor flowing makes this a water reskin, which is
     * also what gives it water's blue tint. Declaring one and not the other is
     * rejected: the fluid would draw its own still texture and water's flowing
     * one.
     * <p>
     * Values take the SHORT form — minecraft:block/lava_still — because a fluid
     * sprite is addressed that way by the atlas.
     */
    public TextureData texture;

    // ── Fluid behavior ────────────────────────────────────────────────────────

    /**
     * Seconds between each spread step, like every other time in these files.
     * Lower = faster spreading. Water = 0.25, Lava = 1.5 (0.5 in the Nether).
     * The game counts in ticks, so it is rounded to 0.05 s. Default: 0.25
     */
    @SerializedName("flow_delay")
    public float flowDelay = 0.25f;

    /** flow_delay in game ticks (20 per second), at least 1. */
    public int flowDelayTicks() {
        return Math.max(1, Math.round(flowDelay * 20));
    }

    /** Largest spread_distance (see CustomFluid.DISTANCE). */
    public static final int MAX_SPREAD = 32;

    /**
     * How many blocks the fluid covers on flat ground, counting the source:
     * water = 8, lava = 4. Any value from 2 to MAX_SPREAD is exact.
     * Default: 8
     */
    @SerializedName("spread_distance")
    public int spreadDistance = 8;

    /**
     * If true, a flowing block between two sources becomes a source, as water
     * does, so the fluid can be farmed from two buckets. Still subject to the
     * waterSourceConversion game rule.
     * Default: false (like lava)
     */
    @SerializedName("infinite_source")
    public boolean infiniteSource = false;

    /**
     * If true, the fluid sets entities on fire when they touch it, like lava.
     * Default: the behavior's (true for "lava"). Read through {@link #behavior()}.
     */
    @SerializedName("burns_entities")
    public Boolean burnsEntities;

    // ── How entities fare inside (see FluidBehavior) ──────────────────────────

    /** Preset for the fields below: "water" (default) or "lava". */
    public String behavior;

    /** "swim", "lava" or "sink". Default: the behavior's. */
    public String movement;

    /** Whether entities under the surface lose air. Default: the behavior's. */
    @SerializedName("can_drown")
    public Boolean canDrown;

    /** Whether the current carries entities. Default: true. */
    @SerializedName("pushes_entities")
    public Boolean pushesEntities;

    /** Whether it puts out burning entities. Default: the behavior's. */
    @SerializedName("extinguishes_fire")
    public Boolean extinguishesFire;

    /** "water", "lava", "none" or a depth in blocks. Default: the behavior's. */
    @SerializedName("fall_damage")
    public JsonElement fallDamage;

    /** Resolved by UniversalParser, which reports what it cannot read. */
    private transient FluidBehavior resolvedBehavior;

    /** The fields above, resolved once; warnings go to {@code warn}. */
    public FluidBehavior resolveBehavior(Consumer<String> warn) {
        resolvedBehavior = FluidBehavior.resolve(this, warn);
        return resolvedBehavior;
    }

    public FluidBehavior behavior() {
        return resolvedBehavior != null ? resolvedBehavior : resolveBehavior(message -> {});
    }

    // ── Contact effects ───────────────────────────────────────────────────────

    /**
     * Effects applied while an entity is submerged in this fluid.
     * Applied every contact_effect_interval seconds.
     * e.g. poison, night_vision, slowness
     */
    @SerializedName("contact_effects")
    public List<ContactEffectData> contactEffects;

    /**
     * How often (in seconds) the contact effects are reapplied while in the fluid.
     * Default: 1 (every second)
     */
    @SerializedName("contact_effect_interval")
    public float contactEffectInterval = 1.0f;

    /**
     * Seconds the entity burns after touching the fluid.
     * Only used if the fluid burns. Default: 5
     */
    @SerializedName("burn_duration")
    public float burnDuration = 5;

    /**
     * Reads a color as ARGB. Six digits are taken as opaque: read literally
     * their alpha would be 0, and NeoForge draws the fluid with that alpha.
     *
     * @return the color, or null if it is not 6 or 8 hex digits
     */
    public static Integer parseArgb(String value) {
        if (value == null) return null;
        String hex = value.trim();
        if (hex.startsWith("#")) hex = hex.substring(1);
        else if (hex.startsWith("0x") || hex.startsWith("0X")) hex = hex.substring(2);
        if (!hex.matches("[0-9a-fA-F]{6}|[0-9a-fA-F]{8}")) return null;
        int argb = (int) Long.parseLong(hex, 16);
        return hex.length() == 6 ? 0xFF000000 | argb : argb;
    }

    public static class ContactEffectData {
        /** Effect ID, e.g. "minecraft:poison" */
        public String effect;

        /** Effect level minus 1. 0 = Level I, 1 = Level II, etc. */
        public int amplifier = 0;

        /**
         * Duration in seconds for each application.
         * Should be about 2 seconds longer than contact_effect_interval,
         * or the effect runs out between applications. Default: 3
         */
        public float duration = 3;
    }

}