package com.github.arrivedbog593.customgear.resources;

import com.github.arrivedbog593.customgear.data.GearData;
import com.google.gson.JsonObject;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import static com.github.arrivedbog593.customgear.resources.ModelConstants.*;

/**
 * Generates item models for all gear types: armor sets, tool sets, weapon sets,
 * and individual weapons and tools.
 * <p>
 * NO TEXTURE MODE. What a value is gets deduced from the value itself — a
 * resource location if it contains a colon, a file in the content root if it
 * ends in an extension — so a single set can mix its own textures with another
 * mod's, which one shared 'mode' per object made impossible.
 * <p>
 * WHAT A REFERENCE MEANS DEPENDS ON THE SLOT, and that is not arbitrary:
 * <ul>
 *   <li>A TOOL or WEAPON reference names a MODEL. Inheriting it brings that
 *       item's display transforms along, which is the point of pointing at
 *       one.</li>
 *   <li>An ARMOR PIECE or a BOW's base reference names a TEXTURE, used as
 *       layer0 under the type's own parent.</li>
 *   <li>An ARMOR LAYER reference names a texture the armor renderer reads
 *       directly — nothing is copied and no model is generated.</li>
 * </ul>
 * Every one of them takes the SHORT form: the model system adds 'textures/'
 * and '.png' itself, so a long path there would resolve to nothing.
 */
public final class GearModelGenerator {

    private static final Logger LOGGER = LoggerFactory.getLogger("CustomGear");

    private GearModelGenerator() {}

    private static final String ERROR_LAYER_NOT_FOUND   = "[CustomGear] Layer {} not found: {}";
    private static final String ERROR_LAYER_NOT_DEFINED = "[CustomGear] 'layer_{}' not defined in armor_layers for: {}";

    // ── Public entry point ────────────────────────────────────────────────────

    public static void load(PackSink pack, GearData data) {
        // A .geo.json has no reference form, so the 3D assets are copied
        // whenever they are declared. The old code skipped them in reference
        // mode, which meant an armor could not have vanilla-referenced icons
        // and its own GeckoLib model at the same time.
        if ("armor_set".equals(data.type)
                && data.texture != null
                && data.texture.armor3d != null
                && data.texture.armor3d.isComplete()) {
            loadArmor3D(pack, data);
        }
        if ("armor_set".equals(data.type)) {
            loadHelmetOverlay(pack, data);
        }

        // An armor whose refs only name its helmet overlay still takes the
        // default icons, not an error per missing piece.
        if (!hasRefs(data) || ("armor_set".equals(data.type) && !hasPieceRefs(data))) {
            generateDefaultModels(pack, data);
            // Layers are independent of refs: an armor may rely on armor_3d or
            // on vanilla's iron layers while its icons fall back.
            loadArmorLayers(pack, data);
            return;
        }

        switch (data.type) {
            case "armor_set"  -> loadArmorSet(pack, data);
            case "tool_set"   -> loadToolSet(pack, data);
            case "weapon_set" -> loadWeaponSet(pack, data);
            case "bow", "crossbow", "shield" -> loadWeapon(pack, data, data.type, data.id);
            default           -> loadToolItem(pack, data, data.type, data.id);
        }
    }

    // ── Resolution ────────────────────────────────────────────────────────────

    /** What a resolved gear value turned out to be, and what to use for it. */
    private record Resolved(TextureRef.Kind kind, String value) {}

    /**
     * Resolves one key, copying the file into the pack when it is one.
     * <p>
     * The KIND comes back with the value because the caller still needs it: a
     * reference and a file produce different JSON, so collapsing them into one
     * string here would lose the distinction two lines later.
     *
     * @param texId        the id a copied file lands under, usually the item id
     * @param expectsModel true where a reference names a model rather than a
     *                     texture, which only changes the wording of the error
     */
    private static Resolved resolveGearValue(PackSink pack, String owner, String slot,
                                             String value, String texId, boolean expectsModel) {
        if (value == null) {
            LOGGER.error("[CustomGear] {}: 'refs' has no '{}' key.", owner, slot);
            return new Resolved(TextureRef.Kind.INVALID, null);
        }

        switch (TextureRef.kindOf(value)) {
            case REFERENCE -> {
                // Both a model and a layer0 texture are addressed in the short
                // form. A long path here resolves to nothing, and silently, so
                // it is worth naming what was expected instead.
                if (value.contains("textures/") || value.endsWith(".png")) {
                    LOGGER.error("[CustomGear] {}: '{}' in '{}' is a full asset path, but this key "
                                    + "takes the short form of {} — write it as '{}'.",
                            owner, value, slot,
                            expectsModel ? "a MODEL" : "a texture",
                            expectsModel ? "minecraft:item/diamond_pickaxe" : "minecraft:item/diamond_helmet");
                    return new Resolved(TextureRef.Kind.INVALID, null);
                }
                return new Resolved(TextureRef.Kind.REFERENCE, value);
            }
            case FILE -> {
                Optional<Path> path = TextureLoader.resolveUserResource(value);
                if (path.isEmpty()) {
                    LOGGER.error("[CustomGear] {}: '{}' file not found in the config folder or any "
                            + "pack zip: {}", owner, slot, value);
                    return new Resolved(TextureRef.Kind.INVALID, null);
                }
                pack.addTextureWithMeta(itemTextureLoc(texId), path.get());
                return new Resolved(TextureRef.Kind.FILE, NAMESPACE + ":item/" + texId);
            }
            default -> {
                TextureRef.reportInvalid(owner, slot, value);
                return new Resolved(TextureRef.Kind.INVALID, null);
            }
        }
    }

    private static String owner(GearData data) {
        return "Gear '" + data.id + "'";
    }

    // ── Armor ─────────────────────────────────────────────────────────────────

    private static void loadArmorSet(PackSink pack, GearData data) {
        loadArmorLayers(pack, data);
        for (String piece : ARMOR_PIECES) {
            if (!hasPiece(data, piece)) continue;
            loadArmorPiece(pack, data, piece);
        }
    }

    /**
     * 'helmet_overlay': a texture drawn over the whole screen while the helmet
     * is worn, in first person, like the carved pumpkin's blur. Only a file is
     * copied here; a reference is resolved by client.HelmetOverlays, which can
     * see the resources.
     */
    private static void loadHelmetOverlay(PackSink pack, GearData data) {
        if (data.texture == null || data.texture.refs == null) return;
        String value = data.texture.refs.get(HELMET_OVERLAY);
        if (value == null) return;
        if (!hasPiece(data, "helmet")) {
            LOGGER.warn("[CustomGear] {}: '{}' does nothing without a helmet in 'pieces'.",
                    owner(data), HELMET_OVERLAY);
            return;
        }
        switch (TextureRef.kindOf(value)) {
            case FILE -> {
                Optional<Path> path = TextureLoader.resolveUserResource(value);
                if (path.isPresent()) {
                    pack.addTexture(helmetOverlayLoc(data.id + "_helmet"), path.get());
                } else {
                    LOGGER.error("[CustomGear] {}: '{}' file not found in the config folder or "
                            + "any pack zip: {}", owner(data), HELMET_OVERLAY, value);
                }
            }
            case INVALID -> TextureRef.reportInvalid(owner(data), HELMET_OVERLAY, value);
            case REFERENCE -> { }
        }
    }

    private static boolean hasPieceRefs(GearData data) {
        for (String piece : ARMOR_PIECES) {
            if (data.texture.refs.containsKey(piece)) return true;
        }
        return false;
    }

    private static void loadArmorPiece(PackSink pack, GearData data, String piece) {
        String itemId = data.id + "_" + piece;
        Resolved r = resolveGearValue(pack, owner(data), piece,
                data.texture.refs.get(piece), itemId, false);

        String icon = switch (r.kind()) {
            case REFERENCE -> r.value();
            case FILE      -> NAMESPACE + ":item/" + itemId;
            case INVALID   -> getDefaultArmorTexture(piece);
        };
        generateArmorPieceModel(pack, data, itemId, piece, icon);
    }

    /**
     * An armor piece's icon. A trimmable piece also gets vanilla's trim
     * overlay: one extra model per trim material, the icon plus that
     * material's coloured trim pattern on top, picked in the item definition
     * by the trim_material property, as vanilla's own armor does. The pattern
     * is drawn for vanilla's armor shapes, so on an icon of a different shape
     * it can look out of place: that is the cost of reusing vanilla's trim
     * textures.
     */
    private static void generateArmorPieceModel(PackSink pack, GearData data, String itemId,
                                                String piece, String icon) {
        if (!data.trimmable) {
            generateItemModelWithRef(pack, itemId, icon);
            return;
        }
        Map<String, JsonObject> cases = new LinkedHashMap<>();
        for (String material : TRIM_MATERIALS) {
            String trimModel = itemId + "_" + material + "_trim";
            String json = """
                {
                  "parent": "%s",
                  "textures": {
                    "layer0": "%s",
                    "layer1": "minecraft:trims/items/%s_trim_%s"
                  }
                }
                """.formatted(GENERATED_PARENT, icon, piece, material);
            pack.addRaw(itemModelLoc(trimModel), json.getBytes(StandardCharsets.UTF_8));
            cases.put("minecraft:" + material, ItemDefinitions.model(NAMESPACE + ":item/" + trimModel));
        }
        writeModel(pack, itemId, """
            {
              "parent": "%s",
              "textures": { "layer0": "%s" }
            }
            """.formatted(GENERATED_PARENT, icon));
        ItemDefinitions.write(pack, itemId, ItemDefinitions.select("minecraft:trim_material", cases,
                ItemDefinitions.model(NAMESPACE + ":item/" + itemId)));
    }

    private static void loadArmorLayers(PackSink pack, GearData data) {
        if (!hasArmorLayers(data)) {
            if (data.texture != null && data.texture.armor3d == null) {
                LOGGER.warn("[CustomGear] Armor '{}' has no armor_layers and no armor_3d — "
                        + "the worn armor will use the vanilla iron layers", data.id);
            }
            return;
        }
        loadArmorLayer(pack, data, ArmorLayers.LAYER_1);
        loadArmorLayer(pack, data, ArmorLayers.LAYER_2);
        writeEquipmentAsset(pack, data);
    }

    /**
     * The equipment asset the pieces of this set name (ArmorLayers.assetId):
     * one texture per layer type, this mod's copy of a file or another mod's
     * texture. Without a usable layer_1 the pieces name vanilla's iron
     * instead, and nothing is written.
     */
    private static void writeEquipmentAsset(PackSink pack, GearData data) {
        if (!ArmorLayers.hasOwnAsset(data)) return;
        String json = """
            {
              "layers": {
                "humanoid": [ { "texture": "%s" } ],
                "humanoid_leggings": [ { "texture": "%s" } ]
              }
            }
            """.formatted(ArmorLayers.texture(data, ArmorLayers.LAYER_1),
                ArmorLayers.texture(data, ArmorLayers.LAYER_2));
        pack.addRaw(equipmentAssetLoc(data.id), json.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * A worn layer, which the equipment asset names directly rather than
     * through a model — so a reference is left alone and only a file is copied.
     */
    private static void loadArmorLayer(PackSink pack, GearData data, String layerKey) {
        String layerNum = layerKey.split("_")[1];
        String value = data.texture.armorLayers.get(layerKey);
        if (value == null) {
            LOGGER.error(ERROR_LAYER_NOT_DEFINED, layerNum, data.id);
            return;
        }
        // A keyword, not a path: it makes the worn armor invisible.
        if (value.equals(ArmorLayers.TRANSPARENT)) {
            pack.addRaw(armorTextureLoc(data.id, layerKey), TRANSPARENT_LAYER_PNG);
            return;
        }

        switch (TextureRef.kindOf(value)) {
            case FILE -> {
                Optional<Path> texPath = TextureLoader.resolveUserResource(value);
                if (texPath.isPresent()) {
                    pack.addTextureWithMeta(armorTextureLoc(data.id, layerKey), texPath.get());
                } else {
                    LOGGER.error(ERROR_LAYER_NOT_FOUND, layerNum, value);
                }
            }
            case REFERENCE -> { /* another mod's layer: nothing to copy */ }
            case INVALID   -> TextureRef.reportInvalid(owner(data), layerKey, value);
        }
    }

    /**
     * Copies the user's GeckoLib assets into the dynamic pack, or leaves them
     * where they are when they point at another mod's.
     */
    private static void loadArmor3D(PackSink pack, GearData data) {
        GearData.Armor3DData armor3d = data.texture.armor3d;
        copy3DAsset(pack, armor3d.model,     "geckolib/models/armor/" + data.id + ".geo.json",  "model",     data.id);
        copy3DAsset(pack, armor3d.texture,   "textures/armor/" + data.id + ".png",              "texture",   data.id);
        copy3DAsset(pack, armor3d.animation, "geckolib/animations/armor/" + data.id + ".animation.json", "animation", data.id);
    }

    /**
     * Copies one 3D asset, unless it is a reference.
     * <p>
     * A REFERENCE points at a file already inside another mod's jar, and
     * GeckoLib loads it by Identifier just the same — so copying it would
     * only duplicate it, and redistributing someone else's model is a licensing
     * question this mod has no business answering. The item reads the reference
     * directly; see GeckoArmorItem.
     * <p>
     * The cost is a hard dependency the JSON does not declare: without that mod
     * installed the armor has no model at all. Worth it against shipping copies
     * of assets that are not yours.
     */
    private static void copy3DAsset(PackSink pack, String value, String targetPath,
                                    String fieldName, String gearId) {
        // animation is optional: a null value is not an error
        if (value == null || value.isBlank()) return;

        switch (TextureRef.kindOf(value)) {
            case REFERENCE -> { /* another mod's asset: GeckoLib reads it in place */ }
            case FILE -> {
                Optional<Path> resolved = TextureLoader.resolveUserResource(value);
                if (resolved.isEmpty()) {
                    LOGGER.error("[CustomGear] armor_3d.{} not found in the config folder or any "
                            + "pack zip for '{}': {}", fieldName, gearId, value);
                    return;
                }
                try {
                    pack.addRaw(Identifier.fromNamespaceAndPath(NAMESPACE, targetPath),
                            Files.readAllBytes(resolved.get()));
                } catch (IOException e) {
                    LOGGER.error("[CustomGear] Could not read armor_3d.{} for '{}': {}",
                            fieldName, gearId, e.getMessage());
                }
            }
            case INVALID -> TextureRef.reportInvalid(
                    "Gear '" + gearId + "'", "armor_3d." + fieldName, value);
        }
    }

    // ── Tools ─────────────────────────────────────────────────────────────────

    private static void loadToolSet(PackSink pack, GearData data) {
        if (data.tools == null) return;
        for (String toolType : TOOL_TYPES) {
            if (!hasTool(data, toolType)) continue;
            loadToolItem(pack, data, toolType, data.id + "_" + toolType);
        }
    }

    /**
     * A tool: a reference is a model to inherit, a file is a texture to hang on
     * layer0 under the handheld parent.
     */
    private static void loadToolItem(PackSink pack, GearData data, String slot, String itemId) {
        Resolved r = resolveGearValue(pack, owner(data), slot,
                data.texture.refs.get(slot), itemId, true);

        switch (r.kind()) {
            case REFERENCE -> generateParentOnlyModel(pack, itemId, r.value());
            case FILE      -> generateToolItemModel(pack, itemId);
            case INVALID   -> generateParentOnlyModel(pack, itemId, getDefaultToolModelPath(slot));
        }
    }

    // ── Weapons ───────────────────────────────────────────────────────────────

    private static void loadWeaponSet(PackSink pack, GearData data) {
        if (data.weapons == null) return;
        for (String weaponType : WEAPON_TYPES) {
            if (!data.weapons.containsKey(weaponType)) continue;
            loadWeapon(pack, data, weaponType, data.id + "_" + weaponType);
        }
    }

    private static void loadWeapon(PackSink pack, GearData data, String slot, String itemId) {
        switch (slot) {
            case "bow"      -> loadBow(pack, data, itemId);
            case "crossbow" -> loadCrossbow(pack, data, itemId);
            case "shield"   -> loadShield(pack, data, itemId);
            default         -> loadToolItem(pack, data, slot, itemId);
        }
    }

    /**
     * A shield. Its look is NOT in the model: its special renderer draws vanilla's shield
     * mesh with the texture 'shield' names (client.ShieldTextures), so a file
     * is only copied here and a reference is left for the renderer to resolve.
     * The model carries the display transforms and what the shield breaks into.
     * <p>
     * Unlike every other weapon, 'shield' names a TEXTURE laid out like
     * vanilla's entity/shield_base_nopattern, not a model: there is no item
     * model a shield could inherit its look from.
     */
    private static void loadShield(PackSink pack, GearData data, String itemId) {
        String value = data.texture.refs.get("shield");
        if (value != null) {
            switch (TextureRef.kindOf(value)) {
                case FILE -> {
                    Optional<Path> path = TextureLoader.resolveUserResource(value);
                    if (path.isPresent()) {
                        pack.addTextureWithMeta(shieldTextureLoc(itemId), path.get());
                    } else {
                        LOGGER.error("[CustomGear] {}: 'shield' file not found in the config folder "
                                + "or any pack zip: {}", owner(data), value);
                    }
                }
                case INVALID -> TextureRef.reportInvalid(owner(data), "shield", value);
                case REFERENCE -> { }   // resolved by the renderer, which can see resources
            }
        }
        generateShieldFlatModel(pack, itemId, shieldParticle(pack, data, itemId));
    }

    /**
     * The sprite a shield breaks into, from 'shield_particle', or vanilla's
     * dark oak planks. Item break particles come from the blocks atlas, which
     * holds every block/ and item/ texture, so a reference takes the short
     * form of one of those and a file is copied in as an item texture.
     */
    private static String shieldParticle(PackSink pack, GearData data, String itemId) {
        String value = data.texture.refs.get("shield_particle");
        if (value == null) return DEFAULT_SHIELD_PARTICLE;

        switch (TextureRef.kindOf(value)) {
            case REFERENCE -> {
                if (value.contains("textures/") || value.endsWith(".png")) {
                    LOGGER.error("[CustomGear] {}: '{}' in 'shield_particle' is a full asset path, "
                            + "but this key takes the short form of a texture — write it as "
                            + "'minecraft:block/iron_block'.", owner(data), value);
                    return DEFAULT_SHIELD_PARTICLE;
                }
                return value;
            }
            case FILE -> {
                Optional<Path> path = TextureLoader.resolveUserResource(value);
                if (path.isEmpty()) {
                    LOGGER.error("[CustomGear] {}: 'shield_particle' file not found in the config "
                            + "folder or any pack zip: {}", owner(data), value);
                    return DEFAULT_SHIELD_PARTICLE;
                }
                String texId = itemId + "_particle";
                pack.addTextureWithMeta(itemTextureLoc(texId), path.get());
                return NAMESPACE + ":item/" + texId;
            }
            default -> {
                TextureRef.reportInvalid(owner(data), "shield_particle", value);
                return DEFAULT_SHIELD_PARTICLE;
            }
        }
    }

    /**
     * A bow: the base value plus three pulling frames.
     * <p>
     * The parent is DEFAULT_BOW, never HANDHELD_PARENT. That parent is where
     * the bow's display transforms live — with the handheld one the bow renders
     * at tool scale and fills a quarter of the screen in first person.
     * <p>
     * Frames fall back INDIVIDUALLY. One missing texture dropping all three
     * overrides freezes the animation with no visible cause.
     */
    private static void loadBow(PackSink pack, GearData data, String itemId) {
        Resolved base = resolveGearValue(pack, owner(data), "bow",
                data.texture.refs.get("bow"), itemId, true);
        if (base.kind() == TextureRef.Kind.INVALID) {
            generateDefaultBow(pack, itemId, chargeSpeed(data));
            return;
        }

        Map<String, String> refs = data.texture.refs;
        String p0 = frame(pack, itemId, "_pulling_0", refs, "bow_pulling_0",
                DEFAULT_BOW_PULLING_0, DEFAULT_BOW, owner(data));
        String p1 = frame(pack, itemId, "_pulling_1", refs, "bow_pulling_1",
                DEFAULT_BOW_PULLING_1, DEFAULT_BOW, owner(data));
        String p2 = frame(pack, itemId, "_pulling_2", refs, "bow_pulling_2",
                DEFAULT_BOW_PULLING_2, DEFAULT_BOW, owner(data));

        writeModel(pack, itemId, "{\n  " + rangedBase(base, DEFAULT_BOW) + "\n}\n");
        writeBowDefinition(pack, itemId, p0, p1, p2, chargeSpeed(data));
    }

    /**
     * A crossbow: its loaded frames first (vanilla's charge_type), then the
     * pulling frames while it is being drawn, then the base.
     */
    private static void loadCrossbow(PackSink pack, GearData data, String itemId) {
        Resolved base = resolveGearValue(pack, owner(data), "crossbow",
                data.texture.refs.get("crossbow"), itemId, true);
        if (base.kind() == TextureRef.Kind.INVALID) {
            generateDefaultCrossbow(pack, itemId);
            return;
        }

        Map<String, String> refs = data.texture.refs;
        String p0 = frame(pack, itemId, "_pulling_0", refs, "crossbow_pulling_0",
                DEFAULT_CROSSBOW_PULLING_0, DEFAULT_CROSSBOW, owner(data));
        String p1 = frame(pack, itemId, "_pulling_1", refs, "crossbow_pulling_1",
                DEFAULT_CROSSBOW_PULLING_1, DEFAULT_CROSSBOW, owner(data));
        String p2 = frame(pack, itemId, "_pulling_2", refs, "crossbow_pulling_2",
                DEFAULT_CROSSBOW_PULLING_2, DEFAULT_CROSSBOW, owner(data));
        String arrow = frame(pack, itemId, "_arrow", refs, "crossbow_arrow",
                DEFAULT_CROSSBOW_ARROW, DEFAULT_CROSSBOW, owner(data));
        String firework = frame(pack, itemId, "_firework", refs, "crossbow_firework",
                DEFAULT_CROSSBOW_FIREWORK, DEFAULT_CROSSBOW, owner(data));

        writeModel(pack, itemId, "{\n  " + rangedBase(base, DEFAULT_CROSSBOW) + "\n}\n");
        writeCrossbowDefinition(pack, itemId, p0, p1, p2, arrow, firework);
    }

    /**
     * A bow's charge_speed: its own in a weapon_set (the data handed here is
     * the set's), or the bow's. A faster bow reaches each frame sooner.
     */
    private static float chargeSpeed(GearData data) {
        float speed = data.weapons != null && data.weapons.containsKey("bow")
                ? data.weapons.get("bow").chargeSpeed
                : data.chargeSpeed;
        return speed > 0 ? speed : 1.0f;
    }

    /**
     * The bow's frames, as vanilla's own definition picks them: while it is
     * being drawn, by use_duration in seconds (scale 0.05), pulling_1 from
     * 0.65 and pulling_2 from 0.9. charge_speed scales the seconds, as the
     * "pull" predicate it replaces did: CustomBowItem draws in 1/charge_speed
     * of the time.
     */
    private static void writeBowDefinition(PackSink pack, String itemId,
                                           String p0, String p1, String p2, float chargeSpeed) {
        Map<Float, JsonObject> frames = new LinkedHashMap<>();
        frames.put(0.65f, ItemDefinitions.model(p1));
        frames.put(0.9f, ItemDefinitions.model(p2));
        ItemDefinitions.write(pack, itemId, ItemDefinitions.condition("minecraft:using_item",
                ItemDefinitions.rangeDispatch("minecraft:use_duration", 0.05f * chargeSpeed,
                        frames, ItemDefinitions.model(p0)),
                ItemDefinitions.model(NAMESPACE + ":item/" + itemId)));
    }

    /**
     * The crossbow's frames, as vanilla's own definition picks them: loaded
     * with an arrow or a rocket by charge_type; otherwise, while it is being
     * drawn, by crossbow/pull (the charge, from 0 to 1), pulling_1 from 0.58
     * and pulling_2 from 1.0.
     */
    private static void writeCrossbowDefinition(PackSink pack, String itemId, String p0, String p1,
                                                String p2, String arrow, String firework) {
        Map<Float, JsonObject> frames = new LinkedHashMap<>();
        frames.put(0.58f, ItemDefinitions.model(p1));
        frames.put(1.0f, ItemDefinitions.model(p2));
        JsonObject drawing = ItemDefinitions.condition("minecraft:using_item",
                ItemDefinitions.rangeDispatch("minecraft:crossbow/pull", 1.0f,
                        frames, ItemDefinitions.model(p0)),
                ItemDefinitions.model(NAMESPACE + ":item/" + itemId));
        Map<String, JsonObject> loaded = new LinkedHashMap<>();
        loaded.put("arrow", ItemDefinitions.model(arrow));
        loaded.put("rocket", ItemDefinitions.model(firework));
        ItemDefinitions.write(pack, itemId, ItemDefinitions.select("minecraft:charge_type", loaded, drawing));
    }

    /**
     * The head of a bow or crossbow model.
     * <p>
     * A REFERENCE names a model, as for every weapon and tool, and becomes the
     * parent: the item looks and sits in the hand like the one referenced.
     * Reading it as a texture only worked for the bow by coincidence —
     * item/bow is both a model and a texture — while the crossbow's texture is
     * item/crossbow_standby, so its base showed the missing texture. A FILE is
     * a texture, laid on vanilla's model so the display transforms stay right.
     */
    private static String rangedBase(Resolved base, String vanillaModel) {
        return base.kind() == TextureRef.Kind.REFERENCE
                ? "\"parent\": \"" + base.value() + "\""
                : "\"parent\": \"" + vanillaModel + "\",\n  \"textures\": { \"layer0\": \"" + base.value() + "\" }";
    }

    /**
     * One animation frame, returning the MODEL reference the overrides array
     * needs.
     * <p>
     * A reference here already names a model and goes straight in. A file is a
     * texture, so it gets copied and wrapped in a generated child model — which
     * is what makes the two forms interchangeable from the author's side.
     * Anything missing falls back to the vanilla frame, so a partial set still
     * animates.
     */
    private static String frame(PackSink pack, String itemId, String suffix,
                                Map<String, String> refs, String refKey,
                                String vanilla, String parent, String owner) {
        String value = refs.get(refKey);
        if (value == null || value.isBlank()) return vanilla;

        switch (TextureRef.kindOf(value)) {
            case REFERENCE -> {
                return value;
            }
            case FILE -> {
                Optional<Path> path = TextureLoader.resolveUserResource(value);
                if (path.isEmpty()) {
                    LOGGER.error("[CustomGear] {}: '{}' file not found in the config folder or any "
                            + "pack zip: {}", owner, refKey, value);
                    return vanilla;
                }
                String childId = itemId + suffix;
                pack.addTextureWithMeta(itemTextureLoc(childId), path.get());

                String childJson = """
                {
                  "parent": "%s",
                  "textures": { "layer0": "%s:item/%s" }
                }
                """.formatted(parent, NAMESPACE, childId);
                pack.addRaw(itemModelLoc(childId), childJson.getBytes(StandardCharsets.UTF_8));
                return NAMESPACE + ":item/" + childId;
            }
            default -> {
                TextureRef.reportInvalid(owner, refKey, value);
                return vanilla;
            }
        }
    }

    // ── Default models ────────────────────────────────────────────────────────

    public static void generateDefaultModels(PackSink pack, GearData data) {
        switch (data.type) {
            case "armor_set" -> {
                for (String piece : ARMOR_PIECES) {
                    if (!hasPiece(data, piece)) continue;
                    generateArmorPieceModel(pack, data, data.id + "_" + piece, piece,
                            getDefaultArmorTexture(piece));
                }
            }
            case "tool_set" -> {
                if (data.tools == null) return;
                for (String toolType : TOOL_TYPES) {
                    if (!hasTool(data, toolType)) continue;
                    generateParentOnlyModel(pack, data.id + "_" + toolType, getDefaultToolModelPath(toolType));
                }
            }
            case "weapon_set" -> {
                if (data.weapons == null) return;
                for (String weaponType : WEAPON_TYPES) {
                    if (!data.weapons.containsKey(weaponType)) continue;
                    String itemId = data.id + "_" + weaponType;
                    switch (weaponType) {
                        case "shield"   -> generateShieldFlatModel(pack, itemId);
                        case "bow"      -> generateDefaultBow(pack, itemId, chargeSpeed(data));
                        case "crossbow" -> generateDefaultCrossbow(pack, itemId);
                        default         -> generateParentOnlyModel(pack, itemId, DEFAULT_SWORD);
                    }
                }
            }
            case "bow"      -> generateDefaultBow(pack, data.id, chargeSpeed(data));
            case "crossbow" -> generateDefaultCrossbow(pack, data.id);
            case "shield"   -> generateShieldFlatModel(pack, data.id);
            case "sword"    -> generateParentOnlyModel(pack, data.id, DEFAULT_SWORD);
            default         -> generateParentOnlyModel(pack, data.id, getDefaultToolModelPath(data.type));
        }
    }

    /** Fully transparent 64x32 PNG, generated once — used for "transparent" armor layers. */
    private static final byte[] TRANSPARENT_LAYER_PNG = createTransparentLayerPng();

    private static byte[] createTransparentLayerPng() {
        try {
            java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(
                    64, 32, java.awt.image.BufferedImage.TYPE_INT_ARGB);
            java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
            javax.imageio.ImageIO.write(img, "png", out);
            return out.toByteArray();
        } catch (IOException e) {
            LOGGER.error("[CustomGear] Could not generate transparent layer PNG: {}", e.getMessage());
            return new byte[0];
        }
    }

    // ── JSON model generation ─────────────────────────────────────────────────

    /** models/item/&lt;itemId&gt;.json alone: a model some definition picks, not an item of its own. */
    private static void writeModel(PackSink pack, String itemId, String json) {
        pack.addRaw(itemModelLoc(itemId), json.getBytes(StandardCharsets.UTF_8));
    }

    public static void generateToolItemModel(PackSink pack, String itemId) {
        writeModel(pack, itemId, """
            {
              "parent": "%s",
              "textures": { "layer0": "%s:item/%s" }
            }
            """.formatted(HANDHELD_PARENT, NAMESPACE, itemId));
        ItemDefinitions.writeOwnModel(pack, itemId);
    }

    public static void generateGeneratedItemModel(PackSink pack, String itemId) {
        writeModel(pack, itemId, """
            {
              "parent": "%s",
              "textures": { "layer0": "%s:item/%s" }
            }
            """.formatted(GENERATED_PARENT, NAMESPACE, itemId));
        ItemDefinitions.writeOwnModel(pack, itemId);
    }

    public static void generateItemModelWithRef(PackSink pack, String itemId, String ref) {
        writeModel(pack, itemId, flatModel(ref));
        ItemDefinitions.writeOwnModel(pack, itemId);
    }

    private static String flatModel(String texture) {
        return """
            {
              "parent": "%s",
              "textures": { "layer0": "%s" }
            }
            """.formatted(GENERATED_PARENT, texture);
    }

    /**
     * A backpack: drawn with {@code closed}, and with {@code open} while its
     * screen is open, through the customgear:backpack_open property (see
     * client.BackpackOpen). Without an open texture it never changes.
     * The open model lives under item/open/ so it cannot collide with an item
     * whose id happens to end in "_open".
     */
    public static void generateBackpackModels(PackSink pack, String itemId,
                                              String closed, String open) {
        if (open == null) {
            generateItemModelWithRef(pack, itemId, closed);
            return;
        }
        writeModel(pack, "open/" + itemId, flatModel(open));
        writeModel(pack, itemId, flatModel(closed));
        ItemDefinitions.write(pack, itemId, ItemDefinitions.condition(BACKPACK_OPEN_PROPERTY,
                ItemDefinitions.model(NAMESPACE + ":item/open/" + itemId),
                ItemDefinitions.model(NAMESPACE + ":item/" + itemId)));
    }

    /**
     * A backpack that declares no texture: vanilla's bundle, tied shut, and
     * open (its two open models, as vanilla's bundle item) while its screen is.
     */
    public static void generateDefaultBackpackModels(PackSink pack, String itemId) {
        writeModel(pack, itemId, flatModel(DEFAULT_BACKPACK));
        JsonObject[] open = new JsonObject[DEFAULT_BACKPACK_OPEN.length];
        for (int i = 0; i < open.length; i++) open[i] = ItemDefinitions.model(DEFAULT_BACKPACK_OPEN[i]);
        ItemDefinitions.write(pack, itemId, ItemDefinitions.condition(BACKPACK_OPEN_PROPERTY,
                ItemDefinitions.composite(open),
                ItemDefinitions.model(NAMESPACE + ":item/" + itemId)));
    }

    public static void generateParentOnlyModel(PackSink pack, String itemId, String parent) {
        writeModel(pack, itemId, """
            {
              "parent": "%s"
            }
            """.formatted(parent));
        ItemDefinitions.writeOwnModel(pack, itemId);
    }

    public static void generateShieldFlatModel(PackSink pack, String itemId) {
        generateShieldFlatModel(pack, itemId, DEFAULT_SHIELD_PARTICLE);
    }

    /**
     * A shield is drawn by its special renderer (customgear:shield, the
     * texture from client.ShieldTextures), as vanilla's by minecraft:shield.
     * These models are its "base": what they still decide is how it sits in
     * each view and the particle it breaks into. Both carry it: the blocking
     * model is the one in use when a shield breaks blocking a hit. The item
     * definition switches to the blocking one while the shield is in use.
     */
    public static void generateShieldFlatModel(PackSink pack, String itemId, String particle) {
        String blockingModelId = itemId + "_blocking";
        String json = """
        {
          "gui_light": "front",
          "textures": { "particle": "%s" },
          "display": {
            "thirdperson_righthand": { "rotation": [0,90,0],   "translation": [10,6,-4],     "scale": [1,1,1] },
            "thirdperson_lefthand":  { "rotation": [0,90,0],    "translation": [10,6,12],     "scale": [1,1,1] },
            "firstperson_righthand": { "rotation": [0,180,5],   "translation": [-10,2,-10],   "scale": [1.25,1.25,1.25] },
            "firstperson_lefthand":  { "rotation": [0,180,5],   "translation": [10,0,-10],    "scale": [1.25,1.25,1.25] },
            "gui":                   { "rotation": [15,-25,-5],  "translation": [2,3,0],       "scale": [0.65,0.65,0.65] },
            "fixed":                 { "rotation": [0,180,0],   "translation": [-4.5,4.5,-5], "scale": [0.55,0.55,0.55] },
            "ground":                { "rotation": [0,0,0],     "translation": [2,4,2],        "scale": [0.25,0.25,0.25] }
          }
        }
        """.formatted(particle);

        String blockingJson = """
        {
          "gui_light": "front",
          "textures": { "particle": "%s" },
          "display": {
            "thirdperson_righthand": { "rotation": [45,155,0],  "translation": [-3.49,11,-2],  "scale": [1,1,1] },
            "thirdperson_lefthand":  { "rotation": [45,155,0],  "translation": [11.51,7,2.5],  "scale": [1,1,1] },
            "firstperson_righthand": { "rotation": [0,180,-5],  "translation": [-15,5,-11],    "scale": [1.25,1.25,1.25] },
            "firstperson_lefthand":  { "rotation": [0,180,-5],  "translation": [5,5,-11],      "scale": [1.25,1.25,1.25] },
            "gui":                   { "rotation": [15,-25,-5], "translation": [2,3,0],        "scale": [0.65,0.65,0.65] }
          }
        }
        """.formatted(particle);

        writeModel(pack, itemId, json);
        writeModel(pack, blockingModelId, blockingJson);
        JsonObject renderer = new JsonObject();
        renderer.addProperty("type", SHIELD_RENDERER);
        ItemDefinitions.write(pack, itemId, ItemDefinitions.condition("minecraft:using_item",
                special(NAMESPACE + ":item/" + blockingModelId, renderer),
                special(NAMESPACE + ":item/" + itemId, renderer)));
    }

    /** A "minecraft:special" model: drawn by a special renderer, posed by its base model. */
    private static JsonObject special(String base, JsonObject renderer) {
        JsonObject o = new JsonObject();
        o.addProperty("type", "minecraft:special");
        o.addProperty("base", base);
        o.add("model", renderer.deepCopy());
        return o;
    }

    /** A bow with vanilla's look: vanilla's models, this bow's charge speed. */
    private static void generateDefaultBow(PackSink pack, String itemId, float chargeSpeed) {
        writeModel(pack, itemId, "{ \"parent\": \"" + DEFAULT_BOW + "\" }\n");
        writeBowDefinition(pack, itemId,
                DEFAULT_BOW_PULLING_0, DEFAULT_BOW_PULLING_1, DEFAULT_BOW_PULLING_2, chargeSpeed);
    }

    /** A crossbow with vanilla's look: vanilla's models and frames. */
    private static void generateDefaultCrossbow(PackSink pack, String itemId) {
        writeModel(pack, itemId, "{ \"parent\": \"" + DEFAULT_CROSSBOW + "\" }\n");
        writeCrossbowDefinition(pack, itemId, DEFAULT_CROSSBOW_PULLING_0, DEFAULT_CROSSBOW_PULLING_1,
                DEFAULT_CROSSBOW_PULLING_2, DEFAULT_CROSSBOW_ARROW, DEFAULT_CROSSBOW_FIREWORK);
    }

    // ── Validation helpers ────────────────────────────────────────────────────

    private static boolean hasArmorLayers(GearData data) {
        return data.texture != null && data.texture.armorLayers != null && !data.texture.armorLayers.isEmpty();
    }

    private static boolean hasRefs(GearData data) {
        return data.texture != null && data.texture.refs != null && !data.texture.refs.isEmpty();
    }

    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    private static boolean hasPiece(GearData data, String piece) {
        return data.pieces != null && data.pieces.containsKey(piece);
    }

    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    private static boolean hasTool(GearData data, String toolType) {
        return data.tools != null && data.tools.containsKey(toolType);
    }

    // ── Default name helpers ──────────────────────────────────────────────────

    private static String getDefaultArmorTexture(String piece) {
        return switch (piece) {
            case "chestplate" -> DEFAULT_CHESTPLATE;
            case "leggings"   -> DEFAULT_LEGGINGS;
            case "boots"      -> DEFAULT_BOOTS;
            default           -> DEFAULT_HELMET;
        };
    }

    private static String getDefaultToolModelPath(String type) {
        return switch (type) {
            case "axe"    -> DEFAULT_AXE;
            case "shovel" -> DEFAULT_SHOVEL;
            case "hoe"    -> DEFAULT_HOE;
            default       -> DEFAULT_PICKAXE;
        };
    }

}