package com.github.arrivedbog593.customgear.fabric.client;

import com.github.arrivedbog593.customgear.Constants;
import com.github.arrivedbog593.customgear.client.FluidBucketTint;
import com.github.arrivedbog593.customgear.data.FluidData;
import com.github.arrivedbog593.customgear.registry.FluidRegistry;
import com.github.arrivedbog593.customgear.resources.ModelConstants;
import com.mojang.blaze3d.platform.Transparency;
import com.mojang.math.Quadrant;
import com.mojang.math.Transformation;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.color.item.Constant;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.dispatch.BlockModelRotation;
import net.minecraft.client.renderer.block.dispatch.ModelState;
import net.minecraft.client.renderer.item.CuboidItemModelWrapper;
import net.minecraft.client.renderer.item.CompositeModel;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ModelRenderProperties;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelDebugName;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.client.resources.model.cuboid.CuboidFace;
import net.minecraft.client.resources.model.cuboid.FaceBakery;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.client.resources.model.sprite.MaterialBaker;
import net.minecraft.client.resources.model.sprite.TextureSlots;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

/**
 * customgear:fluid_bucket, a fluid's default bucket on Fabric with the
 * fluid's own still sprite in it: the item model type that took over from the
 * baked-model wrapper 1.21.4 removed. Rebuilt after NeoForge's fluid_container
 * (DynamicFluidContainerModel), which Fabric has no equivalent of: the empty
 * bucket as one layer, then the fluid's sprite in the shape of the mask as
 * another, a hair in front of it, tinted, and fully lit and unshaded while the
 * fluid gives off light.
 * <p>
 * The model it names (BlockModelGenerator.writeDefaultBucket) is an empty
 * bucket (layer0) plus a white mask of the liquid (layer1). The bucket draws
 * from the item atlas and the fluid's sprite from the block atlas, so they
 * cannot share a layer; the item atlas's buffer is drawn first, so the
 * translucent liquid always blends over the bucket's gray inside. The block
 * atlas animates the sprite with no help.
 * <p>
 * If anything is off (a missing sprite, a resource pack that changed the
 * model), the model is drawn as it is, the mask tinted with a flat color.
 *
 * @param model the bucket's model, customgear:item/&lt;fluid&gt;_bucket
 * @param fluid the fluid, customgear:&lt;id&gt;
 */
public record FluidBucketModel(Identifier model, Identifier fluid) implements ItemModel.Unbaked {

    public static final Identifier TYPE = Identifier.parse(ModelConstants.FLUID_BUCKET_MODEL);
    public static final MapCodec<FluidBucketModel> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Identifier.CODEC.fieldOf("model").forGetter(FluidBucketModel::model),
            Identifier.CODEC.fieldOf("fluid").forGetter(FluidBucketModel::fluid)
    ).apply(instance, FluidBucketModel::new));

    private static final Logger LOGGER = LoggerFactory.getLogger("CustomGear");
    private static final Identifier MASK = Constants.id("item/bucket_fluid_mask");
    private static final String MASK_LAYER = "layer1";
    /** The mask's quads: ItemModelGenerator gives layerN tint index N. */
    private static final int MASK_TINT_INDEX = 1;
    /** NeoForge's FLUID_TRANSFORM: 1.002 in z about the model's center. */
    private static final ModelState IN_FRONT = new ModelState() {
        private final Transformation depth = new Transformation(
                new Vector3f(), new Quaternionf(), new Vector3f(1.0F, 1.0F, 1.002F), new Quaternionf());

        @Override
        public @NotNull Transformation transformation() {
            return depth;
        }
    };
    private static final ModelDebugName DEBUG_NAME = () -> "customgear:fluid_bucket";

    @Override
    public @NotNull MapCodec<FluidBucketModel> type() {
        return MAP_CODEC;
    }

    @Override
    public void resolveDependencies(Resolver resolver) {
        resolver.markDependency(model);
    }

    @Override
    public @NotNull ItemModel bake(ItemModel.@NotNull BakingContext context, @NotNull Matrix4fc transformation) {
        ItemModel flat = new CuboidItemModelWrapper.Unbaked(model, Optional.empty(), List.of(
                new Constant(-1), new FluidBucketTint(fluid, false))).bake(context, transformation);
        FluidData data = FluidRegistry.FLUID_MAP.get(fluid);
        if (data == null) return flat;
        try {
            ModelBaker baker = context.blockModelBaker();
            MaterialBaker materials = baker.materials();
            ResolvedModel resolved = baker.getModel(model);
            TextureSlots slots = resolved.getTopTextureSlots();
            // Only the default bucket: a model a resource pack replaced has no mask.
            Material maskMaterial = slots.getMaterial(MASK_LAYER);
            if (maskMaterial == null || !maskMaterial.sprite().equals(MASK)) return flat;
            TextureAtlasSprite mask = materials.get(maskMaterial, DEBUG_NAME).sprite();
            Material.Baked sprite = materials.get(
                    new Material(FluidRegistry.resolveStillTexture(data), true), DEBUG_NAME);
            if (isMissing(mask) || isMissing(sprite.sprite())) return flat;

            ModelRenderProperties properties = ModelRenderProperties.fromResolvedModel(baker, resolved, slots);
            QuadCollection.Builder bucket = new QuadCollection.Builder();
            for (BakedQuad quad : resolved.bakeTopGeometry(slots, baker, BlockModelRotation.IDENTITY).getAll()) {
                if (quad.materialInfo().tintIndex() != MASK_TINT_INDEX) bucket.addUnculledFace(quad);
            }
            ItemModel bucketLayer = new CuboidItemModelWrapper(List.of(), bucket.build(), properties, transformation);
            List<ItemTintSource> tint = List.of(new FluidBucketTint(fluid, true));
            return new Baked(fluid,
                    new CompositeModel(List.of(bucketLayer, new CuboidItemModelWrapper(
                            tint, liquid(baker, mask.contents(), sprite, false), properties, transformation))),
                    new CompositeModel(List.of(bucketLayer, new CuboidItemModelWrapper(
                            tint, liquid(baker, mask.contents(), sprite, true), properties, transformation))));
        } catch (RuntimeException e) {
            LOGGER.warn("[CustomGear] Could not draw the fluid in {}'s bucket; it keeps a flat color: {}",
                    fluid, e.toString());
            return flat;
        }
    }

    /**
     * The liquid in the shape of the mask, baked with the fluid's sprite at
     * the same pixels. Glowing, it is fully lit and unshaded, as NeoForge's
     * emissive fluid.
     * <p>
     * Vanilla's generator takes the shape and the texture from one sprite, so
     * this builds the same quads from two: front and back as one strip per run
     * of opaque pixels in a row, and an edge wherever a pixel meets a
     * transparent one.
     */
    private static QuadCollection liquid(ModelBaker baker, SpriteContents mask, Material.Baked sprite,
                                         boolean glowing) {
        BakedQuad.MaterialInfo material = baker.interner().materialInfo(BakedQuad.MaterialInfo.of(sprite,
                Transparency.TRANSLUCENT, 0, !glowing, glowing ? Level.MAX_BRIGHTNESS : 0));
        Quads quads = new Quads(baker.interner(), material, 16.0F / mask.width(), 16.0F / mask.height(),
                new QuadCollection.Builder());
        for (int y = 0; y < mask.height(); y++) {
            int start = -1;
            for (int x = 0; x <= mask.width(); x++) {
                boolean opaque = isOpaque(mask, x, y);
                if (opaque && start < 0) {
                    start = x;
                } else if (!opaque && start >= 0) {
                    quads.add(start, y, x, y + 1, Direction.SOUTH, false);
                    quads.add(start, y, x, y + 1, Direction.NORTH, true);
                    start = -1;
                }
                if (!opaque) continue;
                // Left and right face the way vanilla's generator has them.
                if (!isOpaque(mask, x, y - 1)) quads.addEdge(x, y, x + 1, y, x, y, Direction.UP);
                if (!isOpaque(mask, x, y + 1)) quads.addEdge(x, y + 1, x + 1, y + 1, x, y, Direction.DOWN);
                if (!isOpaque(mask, x - 1, y)) quads.addEdge(x, y, x, y + 1, x, y, Direction.EAST);
                if (!isOpaque(mask, x + 1, y)) quads.addEdge(x + 1, y, x + 1, y + 1, x, y, Direction.WEST);
            }
        }
        return quads.builder().build();
    }

    private static boolean isOpaque(SpriteContents mask, int x, int y) {
        return x >= 0 && y >= 0 && x < mask.width() && y < mask.height() && !mask.isTransparent(0, x, y);
    }

    /** Takes positions in pixels of the mask, y down, and adds quads in the model's units, y up. */
    private record Quads(ModelBaker.Interner interner, BakedQuad.MaterialInfo material, float sx, float sy,
                         QuadCollection.Builder builder) {

        /** How far an edge's texture stays inside its pixel, as in vanilla's generator. */
        private static final float UV_SHRINK = 0.1F;

        void add(int x0, int y0, int x1, int y1, Direction side, boolean mirrored) {
            float u0 = (mirrored ? x1 : x0) * sx;
            float u1 = (mirrored ? x0 : x1) * sx;
            bake(x0, y0, x1, y1, new CuboidFace.UVs(u0, y0 * sy, u1, y1 * sy), side);
        }

        /** An edge between two corners, textured with the pixel (px, py) it belongs to. */
        void addEdge(int x0, int y0, int x1, int y1, int px, int py, Direction side) {
            boolean horizontal = side.getAxis().isVertical();
            float v0 = py + (horizontal ? UV_SHRINK : 1.0F - UV_SHRINK);
            float v1 = py + (horizontal ? 1.0F - UV_SHRINK : UV_SHRINK);
            bake(x0, y0, x1, y1, new CuboidFace.UVs((px + UV_SHRINK) * sx, v0 * sy,
                    (px + 1.0F - UV_SHRINK) * sx, v1 * sy), side);
        }

        private void bake(int x0, int y0, int x1, int y1, CuboidFace.UVs uvs, Direction side) {
            builder.addUnculledFace(FaceBakery.bakeQuad(interner,
                    new Vector3f(x0 * sx, 16.0F - y1 * sy, 7.5F),
                    new Vector3f(x1 * sx, 16.0F - y0 * sy, 8.5F),
                    uvs, Quadrant.R0, material, side, IN_FRONT, null));
        }
    }

    private static boolean isMissing(TextureAtlasSprite sprite) {
        return sprite.contents().name().equals(MissingTextureAtlasSprite.getLocation());
    }

    /** Picks the glowing liquid while the live definition gives off light (/customgear reload changes it). */
    private record Baked(Identifier fluid, ItemModel standard, ItemModel glowing) implements ItemModel {
        @Override
        public void update(@NotNull ItemStackRenderState state, @NotNull ItemStack stack, @NotNull ItemModelResolver resolver,
                           @NotNull ItemDisplayContext context, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
            FluidData data = FluidRegistry.FLUID_MAP.get(fluid);
            ItemModel model = data != null && data.lightLevel > 0 ? glowing : standard;
            state.appendModelIdentityElement(model);
            model.update(state, stack, resolver, context, level, owner, seed);
        }
    }
}
