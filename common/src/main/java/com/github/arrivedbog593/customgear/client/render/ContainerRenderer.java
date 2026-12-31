package com.github.arrivedbog593.customgear.client.render;

import com.github.arrivedbog593.customgear.items.containers.CustomChestBlock;
import com.github.arrivedbog593.customgear.items.containers.CustomChestBlockEntity;
import com.github.arrivedbog593.customgear.items.containers.CustomContainerBlockEntity;
import com.github.arrivedbog593.customgear.items.containers.CustomShulkerBlock;
import com.github.arrivedbog593.customgear.items.containers.CustomShulkerBlockEntity;
import com.github.arrivedbog593.customgear.resources.ContainerTextures;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.object.chest.ChestModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

/**
 * Draws the chest- and shulker-shaped containers and animates their lids.
 * ONE renderer for the shared block entity type: it looks at the block, and a
 * barrel, whose model is baked, draws nothing here at all.
 * <p>
 * VANILLA'S MESHES. The chest is vanilla's ChestModel on its own layers
 * (single, and each half of a double), the shulker vanilla's shulker box
 * (ContainerShulkerModel), so the lids open exactly as vanilla's do.
 * <p>
 * NO ATLAS. Vanilla draws these from an atlas Material; this draws the PNG
 * the definition names (ContainerTextures) straight, with no sprite, so the
 * UVs of the 64x64 layer map to the whole file — exactly vanilla's unwrap —
 * and a texture needs no atlas definition.
 */
public class ContainerRenderer implements BlockEntityRenderer<CustomContainerBlockEntity, ContainerRenderState> {

    private final Map<ChestType, ChestModel> chests;
    private final ContainerShulkerModel shulker;

    public ContainerRenderer(BlockEntityRendererProvider.Context context) {
        this.chests = Map.of(
                ChestType.SINGLE, new ChestModel(context.bakeLayer(ModelLayers.CHEST)),
                ChestType.LEFT,   new ChestModel(context.bakeLayer(ModelLayers.DOUBLE_CHEST_LEFT)),
                ChestType.RIGHT,  new ChestModel(context.bakeLayer(ModelLayers.DOUBLE_CHEST_RIGHT)));
        this.shulker = new ContainerShulkerModel(context.entityModelSet());
    }

    @Override
    public @NotNull ContainerRenderState createRenderState() {
        return new ContainerRenderState();
    }

    @Override
    public void extractRenderState(@NotNull CustomContainerBlockEntity be, @NotNull ContainerRenderState state, float partialTick,
                                   @NotNull Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTick, cameraPosition, breakProgress);
        BlockState block = be.getBlockState();
        state.shape = ContainerRenderState.Shape.NONE;

        if (be instanceof CustomShulkerBlockEntity box && block.getBlock() instanceof CustomShulkerBlock) {
            state.shape = ContainerRenderState.Shape.SHULKER;
            state.facing = block.hasProperty(CustomShulkerBlock.FACING)
                    ? block.getValue(CustomShulkerBlock.FACING) : Direction.UP;
            state.openness = box.getProgress(partialTick);
            state.texture = ContainerTextures.forShulker(block.getBlock());
        } else if (block.getBlock() instanceof CustomChestBlock) {
            state.shape = ContainerRenderState.Shape.CHEST;
            state.chestType = block.getValue(CustomChestBlock.TYPE);
            state.yRot = block.getValue(CustomChestBlock.FACING).toYRot();
            // The lid lives on the chest's own block entity, not on the shared base.
            float open = be instanceof CustomChestBlockEntity chest ? chest.getOpenNess(partialTick) : 0.0F;
            // 1 - (1-x)^3: the lid slows as it reaches the top instead of
            // stopping dead. Vanilla's easing.
            open = 1.0F - open;
            state.openness = 1.0F - open * open * open;
            state.texture = ContainerTextures.forBlock(block.getBlock(), state.chestType);
        }
    }

    @Override
    public void submit(@NotNull ContainerRenderState state, @NotNull PoseStack pose, @NotNull SubmitNodeCollector collector,
                       @NotNull CameraRenderState camera) {
        if (state.texture == null) return;
        switch (state.shape) {
            case CHEST -> {
                pose.pushPose();
                // Centre, turn, un-centre, as vanilla's ChestRenderer: no scale
                // and no flip, the mesh is authored in the space it draws in.
                pose.translate(0.5F, 0.5F, 0.5F);
                pose.mulPose(Axis.YP.rotationDegrees(-state.yRot));
                pose.translate(-0.5F, -0.5F, -0.5F);
                collector.submitModel(chests.get(state.chestType), state.openness, pose,
                        RenderTypes.entityCutoutCull(state.texture), state.lightCoords, OverlayTexture.NO_OVERLAY,
                        -1, null, 0, state.breakProgress);
                pose.popPose();
            }
            case SHULKER -> {
                pose.pushPose();
                // As vanilla's ShulkerBoxRenderer: the mesh comes from entity
                // rendering, where Y grows downward, hence the flip. The 0.9995
                // keeps its faces off the neighbouring blocks' pixels.
                pose.translate(0.5F, 0.5F, 0.5F);
                pose.scale(0.9995F, 0.9995F, 0.9995F);
                pose.mulPose(state.facing.getRotation());
                pose.scale(1.0F, -1.0F, -1.0F);
                pose.translate(0.0F, -1.0F, 0.0F);
                collector.submitModel(shulker, state.openness, pose,
                        RenderTypes.entityCutout(state.texture), state.lightCoords, OverlayTexture.NO_OVERLAY,
                        -1, null, 0, state.breakProgress);
                pose.popPose();
            }
            case NONE -> { }
        }
    }
}
