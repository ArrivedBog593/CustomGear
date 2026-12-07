package com.github.arrivedbog593.customgear.data;

import com.google.gson.annotations.SerializedName;

import java.util.List;
import java.util.Map;
import java.util.Set;

public class BlockData {

    /** Unique block ID, e.g. "ruby_ore" */
    public String id;

    /** Type: must be "block" */
    public String type;

    /**
     * Light emitted by this block (0-15).
     * Default: 0 (no light)
     */
    @SerializedName("light_level")
    public int lightLevel = 0;

    /**
     * Hardness: vanilla's destroy time, not seconds. Breaking takes about
     * hardness × 1.5 / tool speed seconds with the right tool.
     * Vanilla reference: stone=1.5, iron_ore=3.0, obsidian=50, bedrock=-1 (unbreakable)
     * Null until resolved: {@link #destroyTime()} gives 3.0, and a container
     * gets its vanilla counterpart's instead (see UniversalParser).
     */
    @SerializedName("destroy_time")
    public Float destroyTime;

    /**
     * Resistance to explosions. Higher = more resistant.
     * Vanilla reference: stone=6.0, obsidian=1200.0, bedrock=3600000.0
     * Null until resolved, like destroyTime. Default: 3.0
     */
    @SerializedName("explosion_resistance")
    public Float explosionResistance;

    public float destroyTime() {
        return destroyTime != null ? destroyTime : 3.0f;
    }

    public float explosionResistance() {
        return explosionResistance != null ? explosionResistance : 3.0f;
    }

    /**
     * Sound type when placing, breaking or walking on the block.
     * Vanilla values: stone, wood, gravel, grass, sand, metal, glass,
     *   wool, leaves, deepslate, amethyst, netherite, ancient_debris, etc.
     * Default: "stone"
     */
    public String sound = "stone";

    /**
     * If true, the block rotates to face the player when placed,
     * like a furnace or dispenser. Requires texture.faces.north to be defined
     * as the face that will point toward the player.
     * Only the 4 horizontal directions are supported (north, south, east, west).
     */
    public boolean directional = false;

    /**
     * If true, the block falls when it has no support below, like sand or gravel.
     * Cannot be combined with directional.
     */
    public boolean gravity = false;

    @SerializedName("map_color")
    public String mapColor;

    @SerializedName("required_tool")
    public String requiredTool;

    @SerializedName("harvest_level")
    public int harvestLevel = 0;

    /**
     * Tags this content belongs to, without the '#' prefix
     * (e.g. "c:ingots", "c:ingots/ruby", "minecraft:planks").
     * Lets other mods' recipes — and your own — accept this via #tag.
     */
    @SerializedName("tags")
    public List<String> tags;

    /** If true, the ITEM survives fire and lava when dropped (like netherite).
     *  Does NOT make the wearer fire-immune (use fire_resistance effects for that). */
    @SerializedName("fire_resistant")
    public boolean fireResistant = false;

    /** Where this block's textures come from. */
    public BlockTextureData texture;

    /**
     * Translatable names by language code.
     * e.g. {"en_us": "Ruby Ore", "es_mx": "Mineral de Rubí"}
     */
    public Map<String, String> names;

    public List<RecipeData> recipe;

    // --- Internal classes ---

    /**
     * Block textures: either one for the whole cube (refs.all), or one per face
     * (the face keys in refs).
     * <p>
     * Until 1.1.0 the faces could also go in a separate "faces" object, and
     * refs.block was another name for refs.all. Both are gone; the parser
     * names them when a JSON still uses them (UniversalParser
     * .reportRemovedTextureKeys), and the block falls back to the default.
     */
    public static class BlockTextureData extends TextureData {

        /**
         * Removed in 1.1.0. Read only so the parser can say so: as an unknown
         * field Gson would drop it, and the block would turn to stone silently.
         */
        public com.google.gson.JsonElement faces;

        /** Face keys recognized inside refs. */
        private static final Set<String> FACE_KEYS = Set.of(
                "top", "bottom", "north", "south", "east", "west", "side", "top_open");

        /**
         * The per-face config, or null when refs declares no face — which means
         * a single-texture block, handled through refs.all.
         */
        public BlockFaces resolveFaces() {
            if (refs == null) return null;

            boolean hasFaceKey = refs.keySet().stream().anyMatch(FACE_KEYS::contains);
            if (!hasFaceKey) return null;

            BlockFaces f = new BlockFaces();
            f.top     = refs.get("top");
            f.bottom  = refs.get("bottom");
            f.north   = refs.get("north");
            f.south   = refs.get("south");
            f.east    = refs.get("east");
            f.west    = refs.get("west");
            f.side    = refs.get("side");
            f.topOpen = refs.get("top_open");
            return f;
        }

        /**
         * The texture the block breaks into, or null to keep the default: the
         * single texture, the north face (the front of a directional block),
         * a barrel's side, a piece of a chest's or shulker's own texture.
         * Never a face, so it does not make refs a per-face declaration.
         */
        public String particleRef() {
            return refs != null ? refs.get("particle") : null;
        }

        /** The single texture for a whole-cube block. */
        public String allRef() {
            return refs != null ? refs.get("all") : null;
        }
    }

    /** The per-face textures, resolved from the face keys in refs. Never read from JSON. */
    public static class BlockFaces {
        public String top;
        public String bottom;
        public String north;
        public String south;
        public String east;
        public String west;
        /** Shortcut: applies to north/south/east/west if not individually defined */
        public String side;
        /**
         * Barrel only: the top face while the barrel is open. Falls back to
         * {@code top}, which simply means the barrel does not change appearance
         * when opened.
         */
        public String topOpen;
    }
}