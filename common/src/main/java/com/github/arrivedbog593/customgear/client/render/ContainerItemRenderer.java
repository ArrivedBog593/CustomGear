package com.github.arrivedbog593.customgear.client.render;

import com.github.arrivedbog593.customgear.resources.ContainerTextures;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.object.chest.ChestModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3fc;

import java.util.function.Consumer;

/**
 * customgear:container, the special renderer a chest's or shulker's item is
 * drawn by (BlockModelGenerator writes the item definitions): the same mesh
 * and texture as the placed block (ContainerRenderer), closed. It took over
 * from the item renderers (BEWLR) of before 1.21.4.
 * <p>
 * The item carries no definition, so the texture comes from the block it
 * places. A chest broken before its JSON changed therefore shows the NEW
 * texture, which is the same rule the placed block follows.
 */
public class ContainerItemRenderer implements SpecialModelRenderer<Identifier> {

    public enum Shape implements StringRepresentable {
        CHEST, SHULKER;

        public static final Codec<Shape> CODEC = StringRepresentable.fromEnum(Shape::values);

        @Override
        public @NotNull String getSerializedName() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    private static final Identifier VANILLA_CHEST = Identifier.withDefaultNamespace("textures/entity/chest/normal.png");
    private static final Identifier VANILLA_SHULKER = Identifier.withDefaultNamespace("textures/entity/shulker/shulker.png");

    private final Shape shape;
    private final Model<Float> model;

    public ContainerItemRenderer(Shape shape, Model<Float> model) {
        this.shape = shape;
        this.model = model;
    }

    @Override
    public @Nullable Identifier extractArgument(ItemStack stack) {
        if (!(stack.getItem() instanceof BlockItem item)) {
            return shape == Shape.SHULKER ? VANILLA_SHULKER : VANILLA_CHEST;
        }
        return shape == Shape.SHULKER
                ? ContainerTextures.forShulker(item.getBlock())
                : ContainerTextures.forBlock(item.getBlock());
    }

    @Override
    public void submit(@Nullable Identifier texture, @NotNull ItemDisplayContext context, @NotNull PoseStack pose,
                       @NotNull SubmitNodeCollector collector, int light, int overlay, boolean hasFoil, int outline) {
        if (texture == null) return;
        pose.pushPose();
        place(pose);
        model.setupAnim(0.0F);
        collector.submitModelPart(model.root(), pose,
                shape == Shape.SHULKER ? RenderTypes.entityCutoutNoCull(texture) : RenderTypes.entityCutout(texture),
                light, overlay, null, false, hasFoil, -1, null, outline);
        pose.popPose();
    }

    /**
     * As the block renderer, minus the facing: an item has no direction. The
     * chest needs nothing; the shulker, the flip its entity-space mesh needs.
     */
    private void place(PoseStack pose) {
        if (shape != Shape.SHULKER) return;
        pose.translate(0.5F, 0.5F, 0.5F);
        pose.scale(0.9995F, 0.9995F, 0.9995F);
        pose.scale(1.0F, -1.0F, -1.0F);
        pose.translate(0.0F, -1.0F, 0.0F);
    }

    @Override
    public void getExtents(@NotNull Consumer<Vector3fc> output) {
        PoseStack pose = new PoseStack();
        place(pose);
        model.setupAnim(0.0F);
        model.root().getExtentsForGui(pose, output);
    }

    /** The JSON side: {"type": "customgear:container", "shape": "chest" | "shulker"}. */
    public record Unbaked(Shape shape) implements SpecialModelRenderer.Unbaked {
        public static final MapCodec<Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Shape.CODEC.fieldOf("shape").forGetter(Unbaked::shape)
        ).apply(instance, Unbaked::new));

        @Override
        public SpecialModelRenderer<?> bake(SpecialModelRenderer.@NotNull BakingContext context) {
            Model<Float> model = shape == Shape.SHULKER
                    ? new ContainerShulkerModel(context.entityModelSet())
                    : new ChestModel(context.entityModelSet().bakeLayer(ModelLayers.CHEST));
            return new ContainerItemRenderer(shape, model);
        }

        @Override
        public @NotNull MapCodec<Unbaked> type() {
            return MAP_CODEC;
        }
    }
}
