package com.github.arrivedbog593.customgear.client.render;

import com.github.arrivedbog593.customgear.client.ShieldTextures;
import com.github.arrivedbog593.customgear.items.weapons.CustomShieldItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.object.equipment.ShieldModel;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.ShieldSpecialRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3fc;

import java.util.Objects;
import java.util.function.Consumer;

/**
 * customgear:shield, the special renderer this mod's shields are drawn by
 * (their item definitions: GearModelGenerator.generateShieldFlatModel). It
 * took over from the item renderer (BEWLR) of before 1.21.4.
 * <p>
 * Vanilla's shield mesh, with the shield's own texture when it names one
 * (ShieldTextures). Without one it is vanilla's own renderer, atlas and all.
 */
public class ShieldItemRenderer implements SpecialModelRenderer<ShieldItemRenderer.Argument> {

    /** What one stack is drawn with: its texture (null for vanilla's) and its banner. */
    public record Argument(@Nullable Identifier texture, DataComponentMap components) {}

    private final SpriteGetter sprites;
    private final ShieldModel model;
    private final ShieldSpecialRenderer vanilla;

    public ShieldItemRenderer(SpriteGetter sprites, ShieldModel model) {
        this.sprites = sprites;
        this.model = model;
        this.vanilla = new ShieldSpecialRenderer(sprites, model);
    }

    @Override
    public @Nullable Argument extractArgument(ItemStack stack) {
        Identifier texture = stack.getItem() instanceof CustomShieldItem shield ? ShieldTextures.forItem(shield) : null;
        return new Argument(texture, stack.immutableComponents());
    }

    @Override
    public void submit(@Nullable Argument argument, @NotNull PoseStack pose,
                       @NotNull SubmitNodeCollector collector, int light, int overlay, boolean hasFoil, int outline) {
        pose.pushPose();
        place(pose);
        if (argument == null || argument.texture() == null) {
            vanilla.submit(argument == null ? null : argument.components(), pose, collector,
                    light, overlay, hasFoil, outline);
        } else {
            submitTextured(argument, argument.texture(), pose, collector, light, overlay, hasFoil, outline);
        }
        pose.popPose();
    }

    /**
     * The flip the entity-space mesh needs. Vanilla's shield has it in its item
     * definition since 26.1 ("transformation"); here it stays with the mesh, so
     * the definitions this mod writes need not know about it.
     */
    private static void place(PoseStack pose) {
        pose.scale(1.0F, -1.0F, -1.0F);
    }

    private void submitTextured(Argument argument, Identifier texture, PoseStack pose, SubmitNodeCollector collector,
                                int light, int overlay, boolean hasFoil, int outline) {
        DataComponentMap components = argument.components();
        BannerPatternLayers patterns = components.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY);
        DyeColor baseColor = components.get(DataComponents.BASE_COLOR);

        // Cutout rather than vanilla's solid, so transparent pixels leave holes
        // instead of turning black. No sprite: the PNG is not in an atlas.
        submitPart(collector, model.handle(), pose, RenderTypes.entityCutoutCull(texture),
                light, overlay, hasFoil, -1, null, outline);
        submitPart(collector, model.plate(), pose, RenderTypes.entityCutoutCull(texture),
                light, overlay, hasFoil, -1, null, outline);
        if (!patterns.layers().isEmpty() || baseColor != null) {
            // Banner layers go on top as vanilla lays them (BannerRenderer),
            // on the plate only: the base-color layer covers the face inside
            // the rim, so a decorated shield keeps the texture's rim and back,
            // as vanilla keeps the rim of shield_base.
            submitPattern(collector, pose, light, overlay, Sheets.SHIELD_PATTERN_BASE,
                    Objects.requireNonNullElse(baseColor, DyeColor.WHITE));
            // Vanilla's own cap on drawn layers.
            for (int i = 0; i < 16 && i < patterns.layers().size(); i++) {
                BannerPatternLayers.Layer layer = patterns.layers().get(i);
                submitPattern(collector, pose, light, overlay, Sheets.getShieldSprite(layer.pattern()), layer.color());
            }
        }
    }

    private void submitPattern(SubmitNodeCollector collector, PoseStack pose, int light, int overlay,
                               SpriteId sprite, DyeColor color) {
        submitPart(collector, model.plate(), pose, sprite.renderType(RenderTypes::bannerPattern),
                light, overlay, false, color.getTextureDiffuseColor(), sprites.get(sprite), 0);
    }

    private static void submitPart(SubmitNodeCollector collector, net.minecraft.client.model.geom.ModelPart part,
                                   PoseStack pose, net.minecraft.client.renderer.rendertype.RenderType type,
                                   int light, int overlay, boolean hasFoil, int tint,
                                   net.minecraft.client.renderer.texture.@Nullable TextureAtlasSprite sprite,
                                   int outline) {
        collector.submitModelPart(part, pose, type, light, overlay, sprite, false, hasFoil, tint, null, outline);
    }

    @Override
    public void getExtents(@NotNull Consumer<Vector3fc> output) {
        PoseStack pose = new PoseStack();
        place(pose);
        model.root().getExtentsForGui(pose, output);
    }

    /** The JSON side: {"type": "customgear:shield"}, no fields. */
    public record Unbaked() implements SpecialModelRenderer.Unbaked<Argument> {
        public static final MapCodec<Unbaked> MAP_CODEC = MapCodec.unit(new Unbaked());

        @Override
        public SpecialModelRenderer<Argument> bake(SpecialModelRenderer.BakingContext context) {
            return new ShieldItemRenderer(context.sprites(),
                    new ShieldModel(context.entityModelSet().bakeLayer(ModelLayers.SHIELD)));
        }

        @Override
        public @NotNull MapCodec<Unbaked> type() {
            return MAP_CODEC;
        }
    }
}
