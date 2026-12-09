package com.github.arrivedbog593.customgear.resources;

import net.minecraft.resources.Identifier;

/**
 * Shared constants and path helper methods used by all model generators.
 */
public final class ModelConstants {

    private ModelConstants() {}

    // ── Namespace ─────────────────────────────────────────────────────────────
    public static final String NAMESPACE = "customgear";

    // ── Path constants ────────────────────────────────────────────────────────
    /** Where a worn layer's texture goes: textures/entity/equipment/<layer type>/<name>.png. */
    public static final String EQUIPMENT_TEXTURE_PATH = "textures/entity/equipment/";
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
    /** What a shield breaks into without its own: vanilla's shield model's particle. */
    public static final String DEFAULT_SHIELD_PARTICLE = "minecraft:block/dark_oak_planks";
    /**
     * A backpack's default look: vanilla's bundle, closed and tied, and open
     * while its screen is. Since 1.21.2 the open bundle is two models, back
     * and front, drawn together as vanilla's own bundle item draws them
     * (1.21.1's "bundle_filled" is gone; its "bundle" was the open sack).
     */
    public static final String DEFAULT_BACKPACK = "minecraft:item/bundle";
    public static final String[] DEFAULT_BACKPACK_OPEN = {
            "minecraft:item/bundle_open_back", "minecraft:item/bundle_open_front"};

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
     * Vanilla's trim materials, as in its own armor item definitions
     * (1.21.11): a trimmable piece's icon gets one overlay model per
     * material, chosen by the trim_material property (minecraft:&lt;material&gt;).
     * The "_darker" palettes vanilla uses when armor and trim share a
     * material are left out: they only exist for vanilla's own armor materials.
     */
    public static final String[] TRIM_MATERIALS = {
            "quartz", "iron", "netherite", "redstone", "copper",
            "gold", "emerald", "diamond", "lapis", "amethyst", "resin"};
    /**
     * The conditional item model property a backpack's definition switches
     * on: true while that stack's screen is open (client.BackpackOpen).
     */
    public static final String BACKPACK_OPEN_PROPERTY = "customgear:backpack_open";
    /** The item tint source that colors a fluid's default bucket (client.FluidBucketTint). */
    public static final String FLUID_BUCKET_TINT = "customgear:fluid_bucket";
    /**
     * The item model type that draws a fluid's default bucket on Fabric
     * (fabric.client.FluidBucketModel); NeoForge uses its fluid_container.
     */
    public static final String FLUID_BUCKET_MODEL = "customgear:fluid_bucket";
    /** The special model renderer that draws this mod's shields (client.render.ShieldItemRenderer). */
    public static final String SHIELD_RENDERER = "customgear:shield";
    /** The special model renderer that draws chest- and shulker-shaped containers' items. */
    public static final String CONTAINER_RENDERER = "customgear:container";
    public static final String[] TOOL_TYPES   = {"pickaxe", "axe", "shovel", "hoe"};
    public static final String[] WEAPON_TYPES = {"sword", "bow", "crossbow", "shield"};
    public static final String[] LANGS        = {"en_us", "es_mx", "es_es"};

    // ── Path helper methods ───────────────────────────────────────────────────

    /**
     * This mod's copy of a worn layer, where the equipment asset reads it
     * (see ArmorLayers): layer_1 is the "humanoid" layer type, layer_2
     * "humanoid_leggings".
     */
    public static Identifier armorTextureLoc(String gearId, String layer) {
        String type = ArmorLayers.LAYER_2.equals(layer) ? "humanoid_leggings" : "humanoid";
        return Identifier.fromNamespaceAndPath(
                NAMESPACE, EQUIPMENT_TEXTURE_PATH + type + "/" + gearId + ".png");
    }

    /** The equipment asset of an armor set with layers of its own (see ArmorLayers). */
    public static Identifier equipmentAssetLoc(String gearId) {
        return Identifier.fromNamespaceAndPath(NAMESPACE, "equipment/" + gearId + ".json");
    }

    public static Identifier itemTextureLoc(String itemId) {
        return Identifier.fromNamespaceAndPath(
                NAMESPACE, ITEM_TEXTURE_PATH + itemId + ".png");
    }

    /**
     * Where a shield's own texture lands in the dynamic pack. NOT under
     * entity/shield/: vanilla's shield_patterns atlas stitches that whole
     * directory, in every namespace, as banner patterns.
     */
    public static Identifier shieldTextureLoc(String itemId) {
        return Identifier.fromNamespaceAndPath(
                NAMESPACE, "textures/entity/custom_shield/" + itemId + ".png");
    }

    /**
     * A helmet's screen overlay from a file of the pack, drawn straight from
     * the PNG over the whole screen like vanilla's pumpkin blur (in misc/ as
     * that one is), never stitched into an atlas.
     */
    public static Identifier helmetOverlayLoc(String itemId) {
        return Identifier.fromNamespaceAndPath(
                NAMESPACE, "textures/misc/helmet_overlay/" + itemId + ".png");
    }

    public static Identifier blockTextureLoc(String blockId) {
        return Identifier.fromNamespaceAndPath(
                NAMESPACE, BLOCK_TEXTURE_PATH + blockId + ".png");
    }

    public static Identifier itemModelLoc(String itemId) {
        return Identifier.fromNamespaceAndPath(
                NAMESPACE, MODELS_ITEM_PATH + itemId + ".json");
    }

    public static Identifier blockModelLoc(String blockId) {
        return Identifier.fromNamespaceAndPath(
                NAMESPACE, BLOCK_MODEL_PATH + blockId + ".json");
    }

    public static Identifier blockStateLoc(String blockId) {
        return Identifier.fromNamespaceAndPath(
                NAMESPACE, "blockstates/" + blockId + ".json");
    }

    public static Identifier langLoc(String lang) {
        return Identifier.fromNamespaceAndPath(
                NAMESPACE, LANG_PATH + lang + ".json");
    }

    // ── Default texture locs ───────────────────────────────────────────────────

    /** Vanilla's single chest unwrap, used when a chest declares no texture. */
    public static final String DEFAULT_CHEST_TEXTURE =
            "minecraft:textures/entity/chest/normal.png";
}