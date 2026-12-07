package com.github.arrivedbog593.customgear.resources;

import net.minecraft.resources.ResourceLocation;

/**
 * Shared constants and path helper methods used by all model generators.
 */
public final class ModelConstants {

    private ModelConstants() {}

    // ── Namespace ─────────────────────────────────────────────────────────────
    public static final String NAMESPACE = "customgear";

    // ── Path constants ────────────────────────────────────────────────────────
    public static final String ARMOR_TEXTURE_PATH = "textures/models/armor/";
    public static final String ITEM_TEXTURE_PATH  = "textures/item/";
    public static final String BLOCK_TEXTURE_PATH = "textures/block/";
    public static final String MODELS_ITEM_PATH   = "models/item/";
    public static final String BLOCK_MODEL_PATH   = "models/block/";
    public static final String LANG_PATH          = "lang/";

    // ── JSON model parents ────────────────────────────────────────────────────
    public static final String HANDHELD_PARENT  = "minecraft:item/handheld";
    public static final String GENERATED_PARENT = "minecraft:item/generated";

    // ── Default item textures ─────────────────────────────────────────────────
    public static final String DEFAULT_HELMET     = "minecraft:item/iron_helmet";
    public static final String DEFAULT_CHESTPLATE = "minecraft:item/iron_chestplate";
    public static final String DEFAULT_LEGGINGS   = "minecraft:item/iron_leggings";
    public static final String DEFAULT_BOOTS      = "minecraft:item/iron_boots";
    public static final String DEFAULT_SWORD      = "minecraft:item/iron_sword";
    public static final String DEFAULT_PICKAXE    = "minecraft:item/iron_pickaxe";
    public static final String DEFAULT_AXE        = "minecraft:item/iron_axe";
    public static final String DEFAULT_SHOVEL     = "minecraft:item/iron_shovel";
    public static final String DEFAULT_HOE        = "minecraft:item/iron_hoe";
    public static final String DEFAULT_ITEM       = "minecraft:item/paper";
    public static final String DEFAULT_BLOCK      = "minecraft:block/stone";
    public static final String DEFAULT_BOW        = "minecraft:item/bow";
    public static final String DEFAULT_CROSSBOW   = "minecraft:item/crossbow";
    public static final String DEFAULT_SHIELD     = "minecraft:item/shield";
    /** What a shield breaks into without its own: vanilla's shield model's particle. */
    public static final String DEFAULT_SHIELD_PARTICLE = "minecraft:block/dark_oak_planks";
    /**
     * Default textures for a backpack: vanilla's bundle, closed and tied, and
     * open while its screen is. The names mislead: in 1.21.1 "bundle" is the
     * open sack and "bundle_filled" the closed one.
     */
    public static final String DEFAULT_BACKPACK      = "minecraft:item/bundle_filled";
    public static final String DEFAULT_BACKPACK_OPEN = "minecraft:item/bundle";

    // ── Default pulling/charged model constants ───────────────────────────────
    public static final String DEFAULT_BOW_PULLING_0      = "minecraft:item/bow_pulling_0";
    public static final String DEFAULT_BOW_PULLING_1      = "minecraft:item/bow_pulling_1";
    public static final String DEFAULT_BOW_PULLING_2      = "minecraft:item/bow_pulling_2";
    public static final String DEFAULT_CROSSBOW_PULLING_0 = "minecraft:item/crossbow_pulling_0";
    public static final String DEFAULT_CROSSBOW_PULLING_1 = "minecraft:item/crossbow_pulling_1";
    public static final String DEFAULT_CROSSBOW_PULLING_2 = "minecraft:item/crossbow_pulling_2";
    public static final String DEFAULT_CROSSBOW_ARROW     = "minecraft:item/crossbow_arrow";
    public static final String DEFAULT_CROSSBOW_FIREWORK  = "minecraft:item/crossbow_firework";

    // ── Array constants ───────────────────────────────────────────────────────
    public static final String[] ARMOR_PIECES = {"helmet", "chestplate", "leggings", "boots"};

    /** The armor_set refs key of a helmet's screen overlay (see GearModelGenerator). */
    public static final String HELMET_OVERLAY = "helmet_overlay";

    /**
     * Vanilla's trim materials and the trim_type value each one's item model
     * is chosen by, as in vanilla's own armor models (1.21.1). A trimmable
     * piece's icon gets one overlay model per material. The "_darker"
     * palettes vanilla uses when armor and trim share a material are left
     * out: they only exist for vanilla's own armor materials.
     */
    public static final String[] TRIM_MATERIALS = {
            "quartz", "iron", "netherite", "redstone", "copper",
            "gold", "emerald", "diamond", "lapis", "amethyst"};
    public static final String[] TRIM_INDEXES = {
            "0.1", "0.2", "0.3", "0.4", "0.5", "0.6", "0.7", "0.8", "0.9", "1.0"};
    public static final String[] TOOL_TYPES   = {"pickaxe", "axe", "shovel", "hoe"};
    public static final String[] WEAPON_TYPES = {"sword", "bow", "crossbow", "shield"};
    public static final String[] LANGS        = {"en_us", "es_mx", "es_es"};

    // ── Path helper methods ───────────────────────────────────────────────────

    public static ResourceLocation armorTextureLoc(String gearId, String layer) {
        return ResourceLocation.fromNamespaceAndPath(
                NAMESPACE, ARMOR_TEXTURE_PATH + gearId + "_" + layer + ".png");
    }

    public static ResourceLocation itemTextureLoc(String itemId) {
        return ResourceLocation.fromNamespaceAndPath(
                NAMESPACE, ITEM_TEXTURE_PATH + itemId + ".png");
    }

    /**
     * Where a shield's own texture lands in the dynamic pack. NOT under
     * entity/shield/: vanilla's shield_patterns atlas stitches that whole
     * directory, in every namespace, as banner patterns.
     */
    public static ResourceLocation shieldTextureLoc(String itemId) {
        return ResourceLocation.fromNamespaceAndPath(
                NAMESPACE, "textures/entity/custom_shield/" + itemId + ".png");
    }

    /**
     * A helmet's screen overlay from a file of the pack, drawn straight from
     * the PNG over the whole screen like vanilla's pumpkin blur (in misc/ as
     * that one is), never stitched into an atlas.
     */
    public static ResourceLocation helmetOverlayLoc(String itemId) {
        return ResourceLocation.fromNamespaceAndPath(
                NAMESPACE, "textures/misc/helmet_overlay/" + itemId + ".png");
    }

    public static ResourceLocation blockTextureLoc(String blockId) {
        return ResourceLocation.fromNamespaceAndPath(
                NAMESPACE, BLOCK_TEXTURE_PATH + blockId + ".png");
    }

    public static ResourceLocation itemModelLoc(String itemId) {
        return ResourceLocation.fromNamespaceAndPath(
                NAMESPACE, MODELS_ITEM_PATH + itemId + ".json");
    }

    public static ResourceLocation blockModelLoc(String blockId) {
        return ResourceLocation.fromNamespaceAndPath(
                NAMESPACE, BLOCK_MODEL_PATH + blockId + ".json");
    }

    public static ResourceLocation blockStateLoc(String blockId) {
        return ResourceLocation.fromNamespaceAndPath(
                NAMESPACE, "blockstates/" + blockId + ".json");
    }

    public static ResourceLocation langLoc(String lang) {
        return ResourceLocation.fromNamespaceAndPath(
                NAMESPACE, LANG_PATH + lang + ".json");
    }

    // ── Default texture locs ───────────────────────────────────────────────────

    /** Vanilla's single chest unwrap, used when a chest declares no texture. */
    public static final String DEFAULT_CHEST_TEXTURE =
            "minecraft:textures/entity/chest/normal.png";
}