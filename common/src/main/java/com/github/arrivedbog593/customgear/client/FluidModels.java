package com.github.arrivedbog593.customgear.client;

import com.github.arrivedbog593.customgear.data.FluidData;
import com.github.arrivedbog593.customgear.registry.FluidRegistry;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.resources.model.sprite.Material;

/**
 * How a fluid of this mod is drawn in the world: vanilla's own fluid model
 * since 26.1, which each loader registers its own way.
 */
public final class FluidModels {

    private FluidModels() {}

    /**
     * Both sprites and the tint. Always drawn in the translucent layer, as
     * water: left alone, vanilla would take the layer from the sprites' pixels.
     */
    public static FluidModel.Unbaked of(FluidData data) {
        BlockTintSource tint = _ -> FluidRegistry.tintColor(data);
        return new FluidModel.Unbaked(
                new Material(FluidRegistry.resolveStillTexture(data), true),
                new Material(FluidRegistry.resolveFlowingTexture(data), true),
                null, tint);
    }
}
