package com.github.arrivedbog593.customgear.client.render;

import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import org.jetbrains.annotations.NotNull;

/**
 * Vanilla's shulker box mesh (ModelLayers.SHULKER_BOX) and lid animation, as
 * ShulkerBoxRenderer's own model has them. That one is not public, and it is
 * only drawn from an atlas Material; this one takes any texture.
 * <p>
 * entityCutout (both faces drawn) and not entityCutoutCull, because the lid turns 270 degrees as it
 * rises and shows its own inner faces on the way.
 */
public class ContainerShulkerModel extends Model<Float> {

    private final ModelPart lid;

    public ContainerShulkerModel(EntityModelSet models) {
        this(models.bakeLayer(ModelLayers.SHULKER_BOX));
    }

    private ContainerShulkerModel(ModelPart root) {
        super(root, RenderTypes::entityCutout);
        this.lid = root.getChild("lid");
    }

    /** The lid rises eight pixels AND turns 270 degrees on the way: not a hinge like the chest's. */
    @Override
    public void setupAnim(@NotNull Float progress) {
        super.setupAnim(progress);
        this.lid.setPos(0.0F, 24.0F - progress * 0.5F * 16.0F, 0.0F);
        this.lid.yRot = 270.0F * progress * ((float) Math.PI / 180.0F);
    }
}
