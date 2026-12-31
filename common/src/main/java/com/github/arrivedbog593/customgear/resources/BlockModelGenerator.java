package com.github.arrivedbog593.customgear.resources;

import com.github.arrivedbog593.customgear.data.BlockData;
import com.github.arrivedbog593.customgear.data.ContainerContentData;
import com.github.arrivedbog593.customgear.data.ContainerData;
import com.github.arrivedbog593.customgear.data.FluidData;
import com.github.arrivedbog593.customgear.platform.Services;
import com.github.arrivedbog593.customgear.registry.FluidRegistry;
import com.google.gson.JsonObject;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

import static com.github.arrivedbog593.customgear.resources.ModelConstants.*;

/**
 * Generates block models, blockstates, block item models and fluid bucket models.
 * <p>
 * Supports three block shapes, all declared in texture.refs:
 *  1. Simple (cube_all)     — refs.all, the same texture on every face
 *  2. Per-face (cube)       — the face keys (top, bottom, north..., side)
 *  3. Directional (cube)    — rotates when placed, the front is refs.north
 * <p>
 * Custom texture paths are resolved through TextureLoader.resolveUserResource,
 * which searches the loose config folder AND every mounted content zip —
 * never a hardcoded working-directory path.
 */
public final class BlockModelGenerator {

    private static final Logger LOGGER = LoggerFactory.getLogger("CustomGear");

    private BlockModelGenerator() {}

    // ── Public entry points ───────────────────────────────────────────────────

    public static void loadBlock(PackSink pack, BlockData data) {
        LOGGER.info("[CustomGear] Loading block: {}", data.id);

        // Containers have their own model shapes and blockstate properties, so
        // they never go through the plain cube path below.
        if (data instanceof ContainerContentData c && c.container != null) {
            loadContainer(pack, c);
            return;
        }

        // Per-face if refs declares any face key.
        BlockData.BlockFaces faces = data.texture != null ? data.texture.resolveFaces() : null;
        if (faces != null) {
            loadFacesBlock(pack, data, faces);
            return;
        }

        // Single-texture block: the value says whether it is a reference or a file.
        String all = data.texture != null ? data.texture.allRef() : null;
        // Null keeps cube_all's own particle: the texture on every face.
        String particle = particle(pack, data, null);
        if (all == null) {
            generateBlockWithRef(pack, data.id, DEFAULT_BLOCK, particle);
            return;
        }

        switch (TextureRef.kindOf(all)) {
            case REFERENCE -> generateBlockWithRef(pack, data.id, all, particle);
            case FILE -> {
                java.util.Optional<Path> texPath = TextureLoader.resolveUserResource(all);
                if (texPath.isPresent()) {
                    pack.addTextureWithMeta(blockTextureLoc(data.id), texPath.get());
                    generateBlockWithRef(pack, data.id, NAMESPACE + ":block/" + data.id, particle);
                } else {
                    LOGGER.error("[CustomGear] Block '{}': texture file not found in the config "
                            + "folder or any pack zip: {}", data.id, all);
                    generateBlockWithRef(pack, data.id, DEFAULT_BLOCK, particle);
                }
            }
            case INVALID -> {
                TextureRef.reportInvalid("Block '" + data.id + "'", "all", all);
                generateBlockWithRef(pack, data.id, DEFAULT_BLOCK, particle);
            }
            default -> generateBlockWithRef(pack, data.id, DEFAULT_BLOCK, particle);
        }
    }

    /**
     * The texture a block breaks into, from texture.particle, or the fallback
     * when it declares none or an unusable one. Resolved like a face: a
     * reference is used as written, a file is copied into the pack.
     *
     * @param fallback the sprite to use without one; null leaves the model's
     *                 parent to choose
     */
    private static String particle(PackSink pack, BlockData data, String fallback) {
        String value = data.texture != null ? data.texture.particleRef() : null;
        if (value == null) return fallback;

        return switch (TextureRef.kindOf(value)) {
            case REFERENCE -> value;
            case FILE -> {
                String texId = data.id + "_particle";
                java.util.Optional<Path> texPath = TextureLoader.resolveUserResource(value);
                if (texPath.isPresent()) {
                    pack.addTextureWithMeta(blockTextureLoc(texId), texPath.get());
                    yield NAMESPACE + ":block/" + texId;
                }
                LOGGER.error("[CustomGear] Block '{}': particle file not found in the config "
                        + "folder or any pack zip: {}", data.id, value);
                yield fallback;
            }
            case INVALID -> {
                TextureRef.reportInvalid("Block '" + data.id + "'", "particle", value);
                yield fallback;
            }
        };
    }

    public static void generateBucketModel(PackSink pack, FluidData data) {
        String value = data.texture != null && data.texture.refs != null
                ? data.texture.refs.get("bucket") : null;

        // Null means the default: the fluid itself drawn in the bucket.
        String bucketTexture = null;
        if (value != null) {
            switch (TextureRef.kindOf(value)) {
                case REFERENCE -> bucketTexture = value;
                case FILE -> {
                    java.util.Optional<Path> texPath = TextureLoader.resolveUserResource(value);
                    if (texPath.isPresent()) {
                        pack.addTextureWithMeta(itemTextureLoc(data.id + "_bucket"), texPath.get());
                        bucketTexture = NAMESPACE + ":item/" + data.id + "_bucket";
                    } else {
                        LOGGER.error("[CustomGear] Fluid '{}': bucket texture file not found: {}",
                                data.id, value);
                    }
                }
                default -> TextureRef.reportInvalid("Fluid '" + data.id + "'", "bucket", value);
            }
        }

        String itemId = data.id + "_bucket";
        if (bucketTexture != null) {
            String json = """
                {
                  "parent": "minecraft:item/generated",
                  "textures": {
                    "layer0": "%s"
                  }
                }
                """.formatted(bucketTexture);
            pack.addRaw(itemModelLoc(itemId), json.getBytes(StandardCharsets.UTF_8));
            ItemDefinitions.writeOwnModel(pack, itemId);
        } else {
            writeDefaultBucket(pack, data, itemId);
        }
    }

    /**
     * A bucket holding this fluid, unless the definition names its own.
     * <p>
     * NEOFORGE draws the fluid's own still sprite inside an empty bucket
     * with its fluid_container item model, the way mods with their own
     * fluids do; it tints it itself, from the fluid the bucket holds (its
     * fluid capability, which CustomGearNeoForge gives the bucket).
     * <p>
     * FABRIC has no such model: an empty bucket plus a mask of the liquid's
     * shape, layer1, drawn by the Fabric client's own item model type,
     * customgear:fluid_bucket (FluidBucketModel), which puts the fluid's
     * sprite in the mask's shape. If it cannot, the mask stays, colored with
     * the fluid's tint or, for a sprite with colors of its own, their
     * average: a flat color, but the right one. Both colors come from the
     * customgear:fluid_bucket tint source (client.FluidBucketTint), which
     * reads the live definition.
     */
    private static void writeDefaultBucket(PackSink pack, FluidData data, String itemId) {
        String fluid = NAMESPACE + ":" + data.id;
        if (Services.PLATFORM.hasDynamicBucketModel()) {
            JsonObject textures = new JsonObject();
            textures.addProperty("base", "minecraft:item/bucket");
            textures.addProperty("fluid", "neoforge:item/mask/bucket_fluid");
            JsonObject model = new JsonObject();
            model.addProperty("type", "neoforge:fluid_container");
            model.add("textures", textures);
            model.addProperty("fluid", fluid);
            // Since 26.1 it draws the sprite opaque unless told otherwise.
            model.addProperty("force_opaque_fluid", false);
            ItemDefinitions.write(pack, itemId, model);
            return;
        }
        String json = """
            {
              "parent": "minecraft:item/generated",
              "textures": {
                "layer0": "minecraft:item/bucket",
                "layer1": "%s:item/bucket_fluid_mask"
              }
            }
            """.formatted(NAMESPACE);
        pack.addRaw(itemModelLoc(itemId), json.getBytes(StandardCharsets.UTF_8));

        JsonObject model = new JsonObject();
        model.addProperty("type", FLUID_BUCKET_MODEL);
        model.addProperty("model", NAMESPACE + ":item/" + itemId);
        model.addProperty("fluid", fluid);
        ItemDefinitions.write(pack, itemId, model);
    }

    /**
     * The fluid block's blockstate and model. The block draws nothing itself
     * (the fluid renderer does), but without a blockstate the model loader
     * warns once per LEVEL value and its break particles use the missing
     * texture. One variant for every state, as minecraft:water does; the model
     * only names the particle: the still sprite the fluid draws with.
     */
    public static void generateFluidBlockModel(PackSink pack, FluidData data) {
        String model = """
            {
              "textures": {
                "particle": "%s"
              }
            }
            """.formatted(FluidRegistry.resolveStillTexture(data));
        pack.addRaw(blockModelLoc(data.id), model.getBytes(StandardCharsets.UTF_8));

        String blockstate = """
            {
              "variants": {
                "": { "model": "%s:block/%s" }
              }
            }
            """.formatted(NAMESPACE, data.id);
        pack.addRaw(blockStateLoc(data.id), blockstate.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Copies a fluid's own texture files into the pack.
     * <p>
     * NEEDED BECAUSE NOBODY DID IT. FluidRegistry has always pointed custom
     * fluids at customgear:fluid/&lt;id&gt;_still, but nothing ever put a file
     * there — the mode was wired up on the reading side only, so a fluid with
     * its own PNG rendered as a missing texture. This is the missing half.
     * <p>
     * The sprite path and the file path are NOT the same string: a fluid sprite
     * is addressed without 'textures/' and without '.png', while the file has to
     * land at assets/customgear/textures/fluid/&lt;id&gt;_still.png for the atlas
     * to pick it up.
     */
    public static void loadFluidTextures(PackSink pack, FluidData data) {
        if (data.texture == null || data.texture.refs == null) return;
        copyFluidTexture(pack, data.id, "still",   data.texture.refs.get("still"));
        copyFluidTexture(pack, data.id, "flowing", data.texture.refs.get("flowing"));
    }

    private static void copyFluidTexture(PackSink pack, String fluidId, String slot, String value) {
        // A reference points at a sprite already in the atlas; only a file needs
        // copying, and an unusable value is reported by FluidRegistry when it
        // resolves the sprite.
        if (value == null || TextureRef.kindOf(value) != TextureRef.Kind.FILE) return;

        java.util.Optional<Path> texPath = TextureLoader.resolveUserResource(value);
        if (texPath.isEmpty()) {
            LOGGER.error("[CustomGear] Fluid '{}': '{}' texture file not found in the config "
                    + "folder or any pack zip: {}", fluidId, slot, value);
            return;
        }

        pack.addTextureWithMeta(Identifier.fromNamespaceAndPath(
                NAMESPACE, "textures/block/" + fluidId + "_" + slot + ".png"), texPath.get());
    }

    /**
     * ONE path for both kinds, and mixing them is the point: a barrel with its
     * own top and vanilla sides was impossible while a single 'mode' decided for
     * the whole object.
     */
    private static void loadFacesBlock(PackSink pack, BlockData data, BlockData.BlockFaces f) {
        String id = data.id;

        String top    = face(pack, id, "top",    f.top,    null,   data.id);
        String bottom = face(pack, id, "bottom", f.bottom, null,   data.id);
        String north  = face(pack, id, "north",  f.north,  f.side, data.id);
        String south  = face(pack, id, "south",  f.south,  f.side, data.id);
        String east   = face(pack, id, "east",   f.east,   f.side, data.id);
        String west   = face(pack, id, "west",   f.west,   f.side, data.id);

        // Without one, the north face: the front of a directional block, which
        // is what vanilla's furnace and the like break into too.
        String particle = particle(pack, data, north);
        generateCubeModel(pack, id, particle, top, bottom, north, south, east, west);

        if (data.directional) {
            generateDirectionalBlockState(pack, id);
        } else {
            generateBlockState(pack, id);
        }
        generateBlockItemModel(pack, id);
    }

    /**
     * Resolves one face, falling back to the 'side' shortcut and then to the
     * default block texture.
     * <p>
     * A face that is simply ABSENT falls back quietly; one that is present but
     * unusable says so. Those two used to look the same from the outside, which
     * is how a typo could turn into a stone face with nothing in the log.
     */
    private static String face(PackSink pack, String blockId, String faceName,
                               String facePath, String sidePath, String owner) {
        String value = facePath != null ? facePath : sidePath;
        if (value == null) return DEFAULT_BLOCK;

        return switch (TextureRef.kindOf(value)) {
            case REFERENCE -> value;
            case FILE -> {
                String texId = blockId + "_" + faceName;
                java.util.Optional<Path> texPath = TextureLoader.resolveUserResource(value);
                if (texPath.isPresent()) {
                    pack.addTextureWithMeta(blockTextureLoc(texId), texPath.get());
                    yield NAMESPACE + ":block/" + texId;
                }
                LOGGER.error("[CustomGear] Block '{}': face '{}' file not found in the config "
                        + "folder or any pack zip: {}", owner, faceName, value);
                yield DEFAULT_BLOCK;
            }
            case INVALID -> {
                TextureRef.reportInvalid("Block '" + owner + "'", faceName, value);
                yield DEFAULT_BLOCK;
            }
        };
    }

    /**
     * Generates a cube model with different textures per face.
     * Uses minecraft:block/cube parent which allows per-face texture assignment.
     */
    public static void generateCubeModel(PackSink pack, String blockId, String particle,
                                         String top, String bottom,
                                         String north, String south,
                                         String east, String west) {
        String json = """
            {
              "parent": "minecraft:block/cube",
              "textures": {
                "particle": "%s",
                "up":    "%s",
                "down":  "%s",
                "north": "%s",
                "south": "%s",
                "east":  "%s",
                "west":  "%s"
              }
            }
            """.formatted(particle, top, bottom, north, south, east, west);
        pack.addRaw(blockModelLoc(blockId), json.getBytes(StandardCharsets.UTF_8));
    }

    /** Simple blockstate — no rotation */
    public static void generateBlockState(PackSink pack, String blockId) {
        String json = """
            {
              "variants": {
                "": { "model": "%s:block/%s" }
              }
            }
            """.formatted(NAMESPACE, blockId);
        pack.addRaw(blockStateLoc(blockId), json.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Directional blockstate — 4 horizontal variants with Y rotation.
     * "north" = 0°, "east" = 90°, "south" = 180°, "west" = 270°.
     * The front face defined in the model points toward the player when placed.
     */
    public static void generateDirectionalBlockState(PackSink pack, String blockId) {
        String json = """
            {
              "variants": {
                "facing=north": { "model": "%s:block/%s" },
                "facing=east":  { "model": "%s:block/%s", "y": 90 },
                "facing=south": { "model": "%s:block/%s", "y": 180 },
                "facing=west":  { "model": "%s:block/%s", "y": 270 }
              }
            }
            """.formatted(
                NAMESPACE, blockId,
                NAMESPACE, blockId,
                NAMESPACE, blockId,
                NAMESPACE, blockId);
        pack.addRaw(blockStateLoc(blockId), json.getBytes(StandardCharsets.UTF_8));
    }

    public static void generateBlockItemModel(PackSink pack, String blockId) {
        String json = """
            {
              "parent": "%s:block/%s"
            }
            """.formatted(NAMESPACE, blockId);
        pack.addRaw(itemModelLoc(blockId), json.getBytes(StandardCharsets.UTF_8));
        ItemDefinitions.writeOwnModel(pack, blockId);
    }

    public static void generateBlockWithRef(PackSink pack, String blockId, String ref) {
        generateBlockWithRef(pack, blockId, ref, null);
    }

    /** cube_all with this texture; a non-null particle replaces the one it implies (the same texture). */
    public static void generateBlockWithRef(PackSink pack, String blockId, String ref, String particle) {
        String particleLine = particle != null ? ",\n    \"particle\": \"" + particle + "\"" : "";
        String blockJson = """
            {
              "parent": "minecraft:block/cube_all",
              "textures": {
                "all": "%s"%s
              }
            }
            """.formatted(ref, particleLine);
        pack.addRaw(blockModelLoc(blockId), blockJson.getBytes(StandardCharsets.UTF_8));
        generateBlockState(pack, blockId);
        generateBlockItemModel(pack, blockId);
    }

    // ── Containers ────────────────────────────────────────────────────────────

    /**
     * Only the barrel exists so far; the parser rejects the other three, so
     * anything reaching here is one. The switch is written out anyway so adding
     * a subtype means adding a case, not finding this method.
     */
    private static void loadContainer(PackSink pack, ContainerContentData data) {
        if (ContainerData.KIND_BARREL.equals(data.container.kind())) {
            loadBarrel(pack, data);
        } else if (ContainerData.KIND_CHEST.equals(data.container.kind())) {
            loadChest(pack, data);
        } else if (ContainerData.KIND_SHULKER.equals(data.container.kind())) {
            loadShulker(pack, data);
        } else {
            LOGGER.error("[CustomGear] Container '{}': no model generator for type '{}' — "
                    + "falling back to a plain cube.", data.id, data.container.kind());
            generateBlockWithRef(pack, data.id, DEFAULT_BLOCK);
        }
    }

    /**
     * A chest generates almost nothing: the block model is never drawn, since
     * the block reports ENTITYBLOCK_ANIMATED. The blockstate still has to exist
     * and point somewhere, or the game logs a missing-model error for every
     * variant. The item is drawn by its special renderer (writeContainerItem).
     */
    private static void loadChest(PackSink pack, ContainerContentData data) {
        String id = data.id;
        ContainerTextures.inject(pack, data);
        String json = """
            {
              "variants": {
                "facing=north": { "model": "%s:block/%s" },
                "facing=east":  { "model": "%s:block/%s" },
                "facing=south": { "model": "%s:block/%s" },
                "facing=west":  { "model": "%s:block/%s" }
              }
            }
            """.formatted(NAMESPACE, id, NAMESPACE, id, NAMESPACE, id, NAMESPACE, id);
        pack.addRaw(blockStateLoc(id), json.getBytes(StandardCharsets.UTF_8));

        // Particles when the chest breaks come from this model, so it points at
        // a real texture even though its geometry is never drawn: its own
        // particle, else a piece of its texture, else vanilla's oak planks.
        String particle = particle(pack, data,
                ContainerTextures.particleSource(data) != null
                        ? particleSprite(id) : "minecraft:block/oak_planks");
        pack.addRaw(blockModelLoc(id), particleModel(particle));
        writeContainerItem(pack, id, "minecraft:item/template_chest", particle, "chest");
    }

    /** A model with no geometry, only the particle a chest or shulker breaks into. */
    private static byte[] particleModel(String sprite) {
        return """
            {
              "parent": "minecraft:block/block",
              "textures": { "particle": "%s" }
            }
            """.formatted(sprite).getBytes(StandardCharsets.UTF_8);
    }

    /** The break-particle sprite cut out of a chest's or shulker's texture. */
    private static String particleSprite(String containerId) {
        return NAMESPACE + ":particle/" + containerId;
    }

    /**
     * Cuts each chest's and shulker's break particle out of its own texture
     * and adds it to the blocks atlas, where particles are looked up.
     * <p>
     * NOT THE WHOLE TEXTURE. It is a 64x64 unwrap with transparent gaps, the
     * lock and the shulker's head in it, and a particle shows a random corner
     * of its sprite, so some particles came out as bits of head or as holes.
     * Vanilla's shulker boxes use a plain 16x16 block texture instead; this
     * makes one: a 16x16 square from the top of the lid, opaque in both
     * unwraps (a shulker's lid top is x16-32 y0-16; a chest's is x14-28 y0-14,
     * and the square reaching to x30 y16 takes in the lid's sides, still
     * opaque, and stays a power of two so the atlas keeps its mipmaps).
     * Coordinates are on the 64x64 grid, so an HD texture is cut the same way.
     * <p>
     * Atlas definitions from every pack are merged, so this only adds sprites.
     * One file for all containers: a second write to the same path would
     * replace the first.
     */
    public static void generateContainerParticleAtlas(PackSink pack, java.util.List<BlockData> blocks) {
        java.util.List<String> sources = new java.util.ArrayList<>();
        for (BlockData block : blocks) {
            if (!(block instanceof ContainerContentData c) || c.container == null) continue;
            String kind = c.container.kind();
            int x;
            if (ContainerData.KIND_SHULKER.equals(kind)) x = 16;
            else if (ContainerData.KIND_CHEST.equals(kind)) x = 14;
            else continue;
            // One that names its own particle never uses the cut-out piece.
            if (c.texture != null && c.texture.particleRef() != null) continue;
            String source = ContainerTextures.particleSource(c);
            if (source == null) continue;
            sources.add("""
                    { "type": "unstitch", "resource": "%s", "divisor_x": 64, "divisor_y": 64,
                      "regions": [ { "sprite": "%s", "x": %d, "y": 0, "width": 16, "height": 16 } ] }"""
                    .formatted(source, particleSprite(c.id), x));
        }
        if (sources.isEmpty()) return;
        // Sorted: the pack's content hash must not depend on load order.
        java.util.Collections.sort(sources);

        String json = "{\n  \"sources\": [\n" + String.join(",\n", sources) + "\n  ]\n}\n";
        pack.addRaw(Identifier.withDefaultNamespace("atlases/blocks.json"),
                json.getBytes(StandardCharsets.UTF_8));
    }

    private static void loadBarrel(PackSink pack, ContainerContentData data) {
        String id = data.id;
        BlockData.BlockFaces f = data.texture != null ? data.texture.resolveFaces() : null;

        if (f != null && (f.north != null || f.south != null || f.east != null || f.west != null)) {
            LOGGER.warn("[CustomGear] Container '{}' is a barrel: only 'top', 'bottom', 'side', "
                    + "'top_open' and 'particle' are used. The per-direction faces are ignored.", id);
        }

        String top    = barrelTexture(pack, id, "top",    f == null ? null : f.top,
                "minecraft:block/barrel_top");
        String bottom = barrelTexture(pack, id, "bottom", f == null ? null : f.bottom,
                "minecraft:block/barrel_bottom");
        String side   = barrelTexture(pack, id, "side",   f == null ? null : f.side,
                "minecraft:block/barrel_side");
        // Three steps, and the middle one is the reason this is not just `top`:
        // an author who supplied their own top but no open variant gets THEIR
        // top back, because dropping vanilla's open lid onto a custom barrel
        // would look wrong. An author who supplied neither gets vanilla's open
        // lid, so a barrel with no texture block at all still opens visibly.
        String topOpenFallback = (f != null && f.top != null)
                ? top
                : "minecraft:block/barrel_top_open";
        String topOpen = barrelTexture(pack, id, "top_open", f == null ? null : f.topOpen,
                topOpenFallback);

        // Without one, cube_bottom_top's own: the side, as vanilla's barrel.
        String particle = particle(pack, data, side);
        generateBarrelModel(pack, id,           particle, top,     bottom, side);
        generateBarrelModel(pack, id + "_open", particle, topOpen, bottom, side);
        generateBarrelBlockState(pack, id);
        generateBlockItemModel(pack, id);
    }

    /**
     * One barrel texture slot. A reference is used as written; a file is copied
     * into the pack under a name derived from the slot, so top and top_open
     * never collide.
     */
    private static String barrelTexture(PackSink pack, String blockId, String slot,
                                        String value, String fallback) {
        if (value == null) return fallback;

        return switch (TextureRef.kindOf(value)) {
            case REFERENCE -> value;
            case FILE -> {
                String texId = blockId + "_" + slot;
                java.util.Optional<Path> texPath = TextureLoader.resolveUserResource(value);
                if (texPath.isPresent()) {
                    pack.addTextureWithMeta(blockTextureLoc(texId), texPath.get());
                    yield NAMESPACE + ":block/" + texId;
                }
                LOGGER.error("[CustomGear] Container '{}': barrel texture '{}' file not found: {}",
                        blockId, slot, value);
                yield fallback;
            }
            case INVALID -> {
                TextureRef.reportInvalid("Container '" + blockId + "'", slot, value);
                yield fallback;
            }
        };
    }

    public static void generateBarrelModel(PackSink pack, String modelId, String particle,
                                           String top, String bottom, String side) {
        String json = """
            {
              "parent": "minecraft:block/cube_bottom_top",
              "textures": {
                "particle": "%s",
                "top":    "%s",
                "bottom": "%s",
                "side":   "%s"
              }
            }
            """.formatted(particle, top, bottom, side);
        pack.addRaw(blockModelLoc(modelId), json.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Twelve variants: six facings times open/closed. The rotations are vanilla's
     * own, taken from minecraft:blockstates/barrel.json — the model's top points
     * at +Y, so facing=up needs no rotation at all.
     */
    public static void generateBarrelBlockState(PackSink pack, String blockId) {
        // facing, x rotation, y rotation
        String[][] facings = {
                {"down",  "180", "0"},
                {"up",    "0",   "0"},
                {"north", "90",  "0"},
                {"south", "90",  "180"},
                {"east",  "90",  "90"},
                {"west",  "90",  "270"},
        };

        StringBuilder sb = new StringBuilder("{\n  \"variants\": {\n");
        boolean first = true;
        for (String[] fa : facings) {
            for (boolean open : new boolean[]{false, true}) {
                if (!first) sb.append(",\n");
                first = false;
                sb.append("    \"facing=").append(fa[0])
                        .append(",open=").append(open).append("\": { \"model\": \"")
                        .append(NAMESPACE).append(":block/").append(blockId)
                        .append(open ? "_open" : "").append('"');
                if (!"0".equals(fa[1])) sb.append(", \"x\": ").append(fa[1]);
                if (!"0".equals(fa[2])) sb.append(", \"y\": ").append(fa[2]);
                sb.append(" }");
            }
        }
        sb.append("\n  }\n}\n");
        pack.addRaw(blockStateLoc(blockId), sb.toString().getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Like the chest: the block model is never drawn, but the blockstate has to
     * exist and point somewhere or every variant logs a missing-model error.
     * Six facings, all the same model — the renderer does the rotating.
     */
    private static void loadShulker(PackSink pack, ContainerContentData data) {
        String id = data.id;
        ContainerTextures.inject(pack, data);

        StringBuilder sb = new StringBuilder("{\n  \"variants\": {\n");
        String[] facings = {"north", "east", "south", "west", "up", "down"};
        for (int i = 0; i < facings.length; i++) {
            if (i > 0) sb.append(",\n");
            sb.append("    \"facing=").append(facings[i])
                    .append("\": { \"model\": \"").append(NAMESPACE).append(":block/").append(id).append("\" }");
        }
        sb.append("\n  }\n}\n");
        pack.addRaw(blockStateLoc(id), sb.toString().getBytes(StandardCharsets.UTF_8));

        // Its own particle, else a piece of the shulker's texture, so a lime
        // shulker breaks into lime bits rather than vanilla's undyed purple.
        String particle = particle(pack, data,
                ContainerTextures.particleSource(data) != null
                        ? particleSprite(id) : "minecraft:block/shulker_box");
        pack.addRaw(blockModelLoc(id), particleModel(particle));
        writeContainerItem(pack, id, "minecraft:item/template_shulker_box", particle, "shulker");
    }

    /**
     * A chest's or shulker's item. Its special renderer (customgear:container,
     * client.render.ContainerItemRenderer) draws the same mesh and texture as
     * the placed block. The model is only its "base": how it sits in each view,
     * from vanilla's own template, and what it breaks into. Parenting to the
     * block model instead would draw the invisible placeholder the block uses.
     */
    private static void writeContainerItem(PackSink pack, String id, String template, String particle,
                                           String shape) {
        String json = """
            {
              "parent": "%s",
              "textures": { "particle": "%s" }
            }
            """.formatted(template, particle);
        pack.addRaw(itemModelLoc(id), json.getBytes(StandardCharsets.UTF_8));

        JsonObject renderer = new JsonObject();
        renderer.addProperty("type", CONTAINER_RENDERER);
        renderer.addProperty("shape", shape);
        JsonObject special = new JsonObject();
        special.addProperty("type", "minecraft:special");
        special.addProperty("base", NAMESPACE + ":item/" + id);
        special.add("model", renderer);
        ItemDefinitions.write(pack, id, special);
    }
}