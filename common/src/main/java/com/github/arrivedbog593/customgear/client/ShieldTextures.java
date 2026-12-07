package com.github.arrivedbog593.customgear.client;

import com.github.arrivedbog593.customgear.data.GearData;
import com.github.arrivedbog593.customgear.items.weapons.CustomShieldItem;
import com.github.arrivedbog593.customgear.resources.ModelConstants;
import com.github.arrivedbog593.customgear.resources.TextureRef;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Resolves the texture a shield's BEWLR draws vanilla's shield mesh with, or
 * null to keep vanilla's own atlas materials.
 * <p>
 * THE LAYOUT IS VANILLA'S. The mesh is ModelLayers.SHIELD, a 64x64 unwrap of
 * the plate and the handle, so the texture is drawn like
 * minecraft:entity/shield_base_nopattern. A larger square PNG works too: the
 * UVs are fractions of the declared 64x64.
 * <p>
 * NOT AN ATLAS, same as ContainerTextures: entityCutout straight at the PNG.
 * <p>
 * CHECKED AGAINST THE RESOURCES. Before this existed the 'shield' ref was
 * ignored, and the docs showed "minecraft:item/shield" there: a MODEL, which
 * has no texture behind it. Drawing a missing texture would turn those shields
 * into the magenta checkerboard, so a value with nothing behind it keeps
 * vanilla's look instead, with a warning. That needs the client's resource
 * manager, hence this lives in client/.
 * <p>
 * CACHED PER ITEM, cleared on /customgear reload (the definition may name
 * another texture) and on every client resource reload, through a listener
 * each loader registers. The second one matters: after /customgear reload a
 * new PNG only exists once F3+T reloads resources, so a lookup in between
 * caches "vanilla" — the BEWLRs are not reload listeners themselves, so their
 * onResourceManagerReload never runs.
 */
public final class ShieldTextures {

    private static final Logger LOGGER = LoggerFactory.getLogger("CustomGear");

    /** The value the docs once showed. It never named a texture: it means vanilla's. */
    private static final String LEGACY_VANILLA = "minecraft:item/shield";

    private static final Map<Item, Optional<ResourceLocation>> CACHE = new ConcurrentHashMap<>();

    private ShieldTextures() {}

    /** The shield's own texture, or null to draw vanilla's. */
    public static ResourceLocation forItem(CustomShieldItem item) {
        return CACHE.computeIfAbsent(item, i -> Optional.ofNullable(resolve(item))).orElse(null);
    }

    public static void clearCache() {
        CACHE.clear();
    }

    private static ResourceLocation resolve(CustomShieldItem item) {
        GearData data = item.getGearData();
        if (data == null || data.texture == null || data.texture.refs == null) return null;
        String value = data.texture.refs.get("shield");
        if (value == null || value.equals(LEGACY_VANILLA)) return null;

        TextureRef.Kind kind = TextureRef.kindOf(value);
        ResourceLocation location = switch (kind) {
            case REFERENCE -> ResourceLocation.tryParse(TextureRef.expandTexturePath(value));
            case FILE -> ModelConstants.shieldTextureLoc(BuiltInRegistries.ITEM.getKey(item).getPath());
            // The generator already said why.
            case INVALID -> null;
        };
        if (location == null) {
            if (kind == TextureRef.Kind.REFERENCE) {
                LOGGER.error("[CustomGear] Gear '{}': '{}' in 'shield' is not a valid resource "
                        + "location — drawing vanilla's shield.", data.id, value);
            }
            return null;
        }

        if (Minecraft.getInstance().getResourceManager().getResource(location).isEmpty()) {
            // A missing file was reported when the pack was built.
            if (kind == TextureRef.Kind.REFERENCE) {
                LOGGER.warn("[CustomGear] Gear '{}': no texture at '{}' for 'shield' — drawing "
                        + "vanilla's. It takes a texture laid out like "
                        + "minecraft:entity/shield_base_nopattern, not an item model.", data.id, value);
            }
            return null;
        }
        return location;
    }
}
