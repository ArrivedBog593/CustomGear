package com.github.arrivedbog593.customgear.client;

import com.github.arrivedbog593.customgear.items.weapons.CustomShieldItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ShieldModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BannerRenderer;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

/**
 * Draws the mod's shields: vanilla's shield mesh, with the shield's own
 * texture when it names one (ShieldTextures) and vanilla's atlas materials
 * otherwise.
 */
public class CustomShieldBEWLR extends BlockEntityWithoutLevelRenderer {

    private ShieldModel shieldModel;

    public CustomShieldBEWLR() {
        super(
                Minecraft.getInstance().getBlockEntityRenderDispatcher(),
                Minecraft.getInstance().getEntityModels()
        );
    }

    @Override
    public void onResourceManagerReload(@NotNull ResourceManager resourceManager) {
        super.onResourceManagerReload(resourceManager);
        this.shieldModel = new ShieldModel(
                Minecraft.getInstance().getEntityModels().bakeLayer(ModelLayers.SHIELD)
        );
    }

    @Override
    public void renderByItem(@NotNull ItemStack stack, @NotNull ItemDisplayContext displayContext,
                             @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer,
                             int packedLight, int packedOverlay) {
        if (shieldModel == null) {
            shieldModel = new ShieldModel(
                    Minecraft.getInstance().getEntityModels().bakeLayer(ModelLayers.SHIELD)
            );
        }
        if (!(stack.getItem() instanceof CustomShieldItem shield)) {
            super.renderByItem(stack, displayContext, poseStack, buffer, packedLight, packedOverlay);
            return;
        }

        BannerPatternLayers patterns = stack.getOrDefault(
                DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY);
        DyeColor baseColor = stack.get(DataComponents.BASE_COLOR);
        boolean hasPattern = !patterns.layers().isEmpty() || baseColor != null;

        poseStack.pushPose();
        poseStack.scale(1.0F, -1.0F, -1.0F);

        ResourceLocation texture = ShieldTextures.forItem(shield);
        if (texture != null) {
            renderOwnTexture(stack, poseStack, buffer, packedLight, packedOverlay,
                    texture, hasPattern, baseColor, patterns);
        } else {
            renderVanilla(stack, poseStack, buffer, packedLight, packedOverlay,
                    hasPattern, baseColor, patterns);
        }

        poseStack.popPose();
    }

    /** Exactly like vanilla's shield. */
    private void renderVanilla(ItemStack stack, PoseStack poseStack, MultiBufferSource buffer,
                               int packedLight, int packedOverlay, boolean hasPattern,
                               DyeColor baseColor, BannerPatternLayers patterns) {
        Material material = hasPattern
                ? ModelBakery.SHIELD_BASE
                : ModelBakery.NO_PATTERN_SHIELD;

        VertexConsumer vertexConsumer = material.sprite().wrap(
                ItemRenderer.getFoilBufferDirect(
                        buffer,
                        this.shieldModel.renderType(material.atlasLocation()),
                        true,
                        stack.hasFoil()
                )
        );

        this.shieldModel.handle().render(poseStack, vertexConsumer, packedLight, packedOverlay);

        if (hasPattern) {
            BannerRenderer.renderPatterns(poseStack, buffer, packedLight, packedOverlay,
                    this.shieldModel.plate(), material, false,
                    Objects.requireNonNullElse(baseColor, DyeColor.WHITE),
                    patterns, stack.hasFoil());
        } else {
            this.shieldModel.plate().render(poseStack, vertexConsumer, packedLight, packedOverlay);
        }
    }

    /**
     * The shield's own texture on vanilla's mesh. Cutout rather than vanilla's
     * solid, so transparent pixels leave holes instead of turning black.
     * <p>
     * Banner layers go on top as vanilla lays them (BannerRenderer.renderPatterns),
     * which cannot be called here: it draws the plate from an atlas Material
     * and this texture is not in one. The base-color layer covers the plate's
     * face inside the rim, so a decorated shield keeps the texture's rim and
     * back, as vanilla keeps the rim of shield_base.
     */
    private void renderOwnTexture(ItemStack stack, PoseStack poseStack, MultiBufferSource buffer,
                                  int packedLight, int packedOverlay, ResourceLocation texture,
                                  boolean hasPattern, DyeColor baseColor,
                                  BannerPatternLayers patterns) {
        VertexConsumer vertexConsumer = ItemRenderer.getFoilBufferDirect(
                buffer, RenderType.entityCutout(texture), true, stack.hasFoil());

        this.shieldModel.handle().render(poseStack, vertexConsumer, packedLight, packedOverlay);
        this.shieldModel.plate().render(poseStack, vertexConsumer, packedLight, packedOverlay);
        if (!hasPattern) return;

        renderPatternLayer(poseStack, buffer, packedLight, packedOverlay, Sheets.SHIELD_BASE,
                Objects.requireNonNullElse(baseColor, DyeColor.WHITE));
        // Vanilla's own cap on drawn layers.
        for (int i = 0; i < 16 && i < patterns.layers().size(); i++) {
            BannerPatternLayers.Layer layer = patterns.layers().get(i);
            renderPatternLayer(poseStack, buffer, packedLight, packedOverlay,
                    Sheets.getShieldMaterial(layer.pattern()), layer.color());
        }
    }

    private void renderPatternLayer(PoseStack poseStack, MultiBufferSource buffer,
                                    int packedLight, int packedOverlay,
                                    Material material, DyeColor color) {
        this.shieldModel.plate().render(poseStack,
                material.buffer(buffer, RenderType::entityNoOutline),
                packedLight, packedOverlay, color.getTextureDiffuseColor());
    }
}
