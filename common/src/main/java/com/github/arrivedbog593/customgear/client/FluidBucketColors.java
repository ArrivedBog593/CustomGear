package com.github.arrivedbog593.customgear.client;

import com.github.arrivedbog593.customgear.Constants;
import com.github.arrivedbog593.customgear.data.FluidData;
import com.github.arrivedbog593.customgear.registry.FluidRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The color of the liquid in a fluid's default bucket (see
 * BlockModelGenerator.defaultBucketModel), for each loader's item color
 * handler. Layer 1 is the liquid; layer 0, the bucket, is left alone.
 * <p>
 * Read from the live definition on every call, so /customgear reload changes
 * it; a bucket that names its own texture has no layer 1 and never asks.
 */
public final class FluidBucketColors {

    private static final Logger LOGGER = LoggerFactory.getLogger("CustomGear");
    private static final int WHITE = 0xFFFFFFFF;

    /** Layer 1 of the default bucket: the liquid, or on Fabric its white mask. */
    public static final int MASK_TINT_INDEX = 1;

    /**
     * Fabric: the liquid drawn with the fluid's own sprite (FluidBucketModel)
     * in place of the mask. A tint index of its own, so the same handler
     * colors either: the sprite only needs the tint, the mask the whole color.
     */
    public static final int SPRITE_TINT_INDEX = 2;

    /** Average color of a still sprite, per sprite, read once. */
    private static final Map<ResourceLocation, Integer> AVERAGES = new ConcurrentHashMap<>();

    private FluidBucketColors() {}

    /**
     * NeoForge: the bucket shows the sprite itself, so only the fluid's tint is
     * missing — the blue of water's gray sprite, or the color allow_tint gives.
     */
    public static int dynamicModel(String fluidId, int tintIndex) {
        return tintIndex == MASK_TINT_INDEX ? tint(fluidId) : WHITE;
    }

    /**
     * Fabric: the liquid is the fluid's sprite (SPRITE_TINT_INDEX), which only
     * needs the tint, or, when that model could not be built, a white mask
     * (MASK_TINT_INDEX), which takes the whole color — the tint when there is
     * one, else the average of the sprite's own colors.
     */
    public static int fabric(String fluidId, int tintIndex) {
        if (tintIndex == SPRITE_TINT_INDEX) return tint(fluidId);
        if (tintIndex != MASK_TINT_INDEX) return WHITE;
        FluidData data = FluidRegistry.FLUID_MAP.get(Constants.id(fluidId));
        if (data == null) return WHITE;
        int tint = FluidRegistry.tintColor(data);
        if (tint != WHITE) return tint;
        return AVERAGES.computeIfAbsent(FluidRegistry.resolveStillTexture(data),
                FluidBucketColors::average);
    }

    private static int tint(String fluidId) {
        FluidData data = FluidRegistry.FLUID_MAP.get(Constants.id(fluidId));
        return data == null ? WHITE : FluidRegistry.tintColor(data);
    }

    /** A resource reload may bring other sprites; /customgear reload, other fluids. */
    public static void clearCache() {
        AVERAGES.clear();
    }

    /**
     * Mean of the opaque pixels, over every frame of an animated strip. Read
     * straight from the resource with ImageIO rather than from the atlas,
     * whose pixel access differs between versions.
     */
    private static int average(ResourceLocation sprite) {
        ResourceLocation file = sprite.withPath(path -> "textures/" + path + ".png");
        Optional<Resource> resource = Minecraft.getInstance().getResourceManager().getResource(file);
        if (resource.isEmpty()) return WHITE;
        try (InputStream in = resource.get().open()) {
            BufferedImage image = ImageIO.read(in);
            if (image == null) return WHITE;
            long r = 0, g = 0, b = 0, n = 0;
            for (int y = 0; y < image.getHeight(); y++) {
                for (int x = 0; x < image.getWidth(); x++) {
                    int argb = image.getRGB(x, y);
                    if ((argb >>> 24) < 128) continue;
                    r += (argb >> 16) & 0xFF;
                    g += (argb >> 8) & 0xFF;
                    b += argb & 0xFF;
                    n++;
                }
            }
            if (n == 0) return WHITE;
            return 0xFF000000 | (int) (r / n) << 16 | (int) (g / n) << 8 | (int) (b / n);
        } catch (Exception e) {
            LOGGER.warn("[CustomGear] Could not read {} to color a bucket: {}", file, e.toString());
            return WHITE;
        }
    }
}
