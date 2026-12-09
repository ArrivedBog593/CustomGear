package com.github.arrivedbog593.customgear.resources;

import com.github.arrivedbog593.customgear.data.*;
import com.github.arrivedbog593.customgear.util.ContentRoots;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static com.github.arrivedbog593.customgear.resources.ModelConstants.*;

/**
 * Public coordinator for all resource generation.
 * <p>
 * Delegates to:
 *   - GearModelGenerator  → armor, tools, weapons, bows, shields
 *   - BlockModelGenerator → blocks and fluid buckets
 *   - LangGenerator       → lang files for all types
 * <p>
 * This class only contains the public API used by CustomGear.
 * <p>
 * NOTE: custom texture paths are resolved through {@link ContentRoots},
 * which searches the loose config folder AND every mounted content zip —
 * a JSON inside a zip can reference textures inside the same zip. This also
 * fixed a legacy bug where custom textures resolved against "./customgear"
 * (the mod's OLD folder name) instead of the real config folder.
 */
public final class TextureLoader {

    private static final Logger LOGGER = LoggerFactory.getLogger("CustomGear");

    private TextureLoader() {}

    /**
     * Loads all textures and models into the dynamic resource pack.
     * Must be called while a ContentRoots session is open (see
     * CustomGear / the reload command).
     */
    public static void loadAll(PackSink pack, List<GearData> gearList,
                               List<ItemData> itemList, List<BlockData> blockList,
                               List<FluidData> fluidList, List<ContainerContentData> backpacks) {

        // Gear (armor, tools, weapons and individual items)
        for (GearData data : gearList) {
            GearModelGenerator.load(pack, data);
        }

        // Simple items and food items
        for (ItemData data : itemList) {
            loadItem(pack, data);
        }

        // Blocks
        for (BlockData data : blockList) {
            BlockModelGenerator.loadBlock(pack, data);
        }
        BlockModelGenerator.generateContainerParticleAtlas(pack, blockList);

        for (ContainerContentData data : backpacks) {
            loadBackpack(pack, data);
        }

        // Fluids: their textures, the bucket, and the block's blockstate
        for (FluidData data : fluidList) {
            BlockModelGenerator.loadFluidTextures(pack, data);
            BlockModelGenerator.generateBucketModel(pack, data);
            BlockModelGenerator.generateFluidBlockModel(pack, data);
        }

        // Pack logo
        loadPackIcon(pack);
    }

    /**
     * A backpack's two textures: "item", and "item_open" for while its screen
     * is open. Declaring neither gives vanilla's bundle, closed and open.
     * Declaring only "item" keeps the backpack the same when opened.
     */
    private static void loadBackpack(PackSink pack, ContainerContentData data) {
        String closed = data.texture != null && data.texture.refs != null
                ? data.texture.refs.get("item") : null;
        String open = data.texture != null && data.texture.refs != null
                ? data.texture.refs.get("item_open") : null;
        if (closed == null && open == null) {
            GearModelGenerator.generateDefaultBackpackModels(pack, data.id);
            return;
        }

        String closedTexture = closed != null
                ? backpackTexture(pack, data, "item", closed, data.id)
                : DEFAULT_BACKPACK;
        String openTexture = open != null
                ? backpackTexture(pack, data, "item_open", open, "open/" + data.id)
                : null;
        GearModelGenerator.generateBackpackModels(pack, data.id,
                closedTexture != null ? closedTexture : DEFAULT_BACKPACK, openTexture);
    }

    /**
     * The texture id to draw one backpack texture with, copying a file into
     * the pack first. Null, after reporting why, when it cannot be used.
     */
    private static String backpackTexture(PackSink pack, ContainerContentData data,
                                          String key, String value, String textureName) {
        return switch (TextureRef.kindOf(value)) {
            case REFERENCE -> value;
            case FILE -> {
                Optional<Path> texPath = resolveUserResource(value);
                if (texPath.isPresent()) {
                    pack.addTextureWithMeta(itemTextureLoc(textureName), texPath.get());
                    yield NAMESPACE + ":item/" + textureName;
                }
                LOGGER.error("[CustomGear] Container '{}': '{}' texture file not found in the "
                        + "config folder or any pack zip: {}", data.id, key, value);
                yield null;
            }
            case INVALID -> {
                TextureRef.reportInvalid("Container '" + data.id + "'", key, value);
                yield null;
            }
        };
    }

    /**
     * Generates lang files for all registered types.
     */
    public static void generateLang(PackSink pack, List<GearData> gearList,
                                    List<ItemData> itemList, List<BlockData> blockList,
                                    List<FluidData> fluidList, List<ContainerContentData> backpacks) {
        LangGenerator.generateLang(pack, gearList, itemList, blockList, fluidList, backpacks);
    }

    /**
     * Resolves a user-referenced resource file (custom texture, etc.) against
     * the loose config folder and every mounted content zip, in precedence
     * order. Empty if no root contains it or no session is open.
     * <p>
     * Shared helper for this class and the model generators — every place
     * that used to do GEAR_FOLDER.resolve(path) + Files.exists should go
     * through here instead.
     */
    // The session is borrowed: whoever opened it closes it.
    @SuppressWarnings("resource")
    public static Optional<Path> resolveUserResource(String relativePath) {
        ContentRoots session = ContentRoots.current();
        if (session == null) {
            LOGGER.error("[CustomGear] resolveUserResource('{}') called outside a content session — "
                    + "this is a bug, falling back to defaults", relativePath);
            return Optional.empty();
        }
        return session.resolveResource(relativePath);
    }

    // ── Item loading ──────────────────────────────────────────────────────────

    private static void loadItem(PackSink pack, ItemData data) {
        LOGGER.info("[CustomGear] Loading item texture: {}", data.id);

        String value = data.texture != null && data.texture.refs != null
                ? data.texture.refs.get("item") : null;
        if (value == null) {
            GearModelGenerator.generateItemModelWithRef(pack, data.id, DEFAULT_ITEM);
            return;
        }

        switch (TextureRef.kindOf(value)) {
            case REFERENCE -> GearModelGenerator.generateItemModelWithRef(pack, data.id, value);
            case FILE -> {
                Optional<Path> texPath = resolveUserResource(value);
                if (texPath.isPresent()) {
                    pack.addTextureWithMeta(itemTextureLoc(data.id), texPath.get());
                    GearModelGenerator.generateGeneratedItemModel(pack, data.id);
                } else {
                    LOGGER.error("[CustomGear] Item '{}': texture file not found in the config "
                            + "folder or any pack zip: {}", data.id, value);
                    GearModelGenerator.generateItemModelWithRef(pack, data.id, DEFAULT_ITEM);
                }
            }
            case INVALID -> {
                TextureRef.reportInvalid("Item '" + data.id + "'", "item", value);
                GearModelGenerator.generateItemModelWithRef(pack, data.id, DEFAULT_ITEM);
            }
        }
    }

    // ── Pack logo ──────────────────────────────────────────────────────────────

    /**
     * Injects the dynamic pack's own pack.png — the icon shown next to
     * "CustomGear Dynamic Pack" in the resource pack screen.
     * <p>
     * Precedence: a pack.png in the user's customgear/ folder wins, so
     * a server owner can brand their content pack. Falling back to the icon
     * bundled in the jar otherwise, and to nothing at all if that is missing
     * too — a pack with no icon renders a default, it does not break.
     * <p>
     * Only the LOOSE config folder is checked, not pack zips: the icon belongs
     * to the whole dynamic pack, which merges every root, so picking one zip's
     * icon over another's would be arbitrary.
     */
    // The session is borrowed: whoever opened it closes it.
    @SuppressWarnings("resource")
    public static void loadPackIcon(PackSink pack) {
        // 1. User override
        ContentRoots session = ContentRoots.current();
        if (session != null) {
            Path userIcon = session.configFolder().resolve("dynamic_pack_icon.png");
            if (Files.isRegularFile(userIcon)) {
                try {
                    pack.addRootFile("pack.png", Files.readAllBytes(userIcon));
                    LOGGER.info("[CustomGear] Using custom dynamic_pack_icon.png from the config folder");
                    return;
                } catch (IOException e) {
                    LOGGER.warn("[CustomGear] Could not read dynamic_pack_icon.png: {} — "
                            + "falling back to the bundled icon", e.getMessage());
                }
            }
        }

        // 2. Bundled default
        try (InputStream in = TextureLoader.class.getResourceAsStream("/pack_icon.png")) {
            if (in == null) {
                LOGGER.debug("[CustomGear] No bundled pack_icon.png — dynamic pack will show "
                        + "the default icon");
                return;
            }
            pack.addRootFile("pack.png", in.readAllBytes());
        } catch (IOException e) {
            LOGGER.warn("[CustomGear] Could not load the bundled pack icon: {}", e.getMessage());
        }
    }
}