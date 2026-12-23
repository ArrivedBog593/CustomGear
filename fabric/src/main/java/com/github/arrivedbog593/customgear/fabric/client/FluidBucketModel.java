package com.github.arrivedbog593.customgear.fabric.client;

import com.github.arrivedbog593.customgear.Constants;
import com.github.arrivedbog593.customgear.client.FluidBucketTint;
import com.github.arrivedbog593.customgear.data.FluidData;
import com.github.arrivedbog593.customgear.registry.FluidRegistry;
import com.github.arrivedbog593.customgear.resources.ModelConstants;
import com.mojang.math.Quadrant;
import com.mojang.math.Transformation;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.color.item.Constant;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockElement;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import net.minecraft.client.renderer.block.model.FaceBakery;
import net.minecraft.client.renderer.block.model.ItemModelGenerator;
import net.minecraft.client.renderer.block.model.TextureSlots;
import net.minecraft.client.renderer.item.BlockModelWrapper;
import net.minecraft.client.renderer.item.CompositeModel;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ModelRenderProperties;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelDebugName;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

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
    private static final Function<ItemStack, RenderType> ITEM_ATLAS = stack -> Sheets.translucentItemSheet();
    private static final Function<ItemStack, RenderType> BLOCK_ATLAS = stack -> Sheets.translucentBlockItemSheet();

    @Override
    public @NotNull MapCodec<FluidBucketModel> type() {
        return MAP_CODEC;
    }

    @Override
    public void resolveDependencies(Resolver resolver) {
        resolver.markDependency(model);
    }

    @Override
    public @NotNull ItemModel bake(ItemModel.@NotNull BakingContext context) {
        ItemModel flat = new BlockModelWrapper.Unbaked(model, List.of(
                new Constant(-1), new FluidBucketTint(fluid, false))).bake(context);
        FluidData data = FluidRegistry.FLUID_MAP.get(fluid);
        if (data == null) return flat;
        try {
            ModelBaker baker = context.blockModelBaker();
            ResolvedModel resolved = baker.getModel(model);
            TextureSlots slots = resolved.getTopTextureSlots();
            // Only the default bucket: a model a resource pack replaced has no mask.
            Material maskMaterial = slots.getMaterial(MASK_LAYER);
            if (maskMaterial == null || !maskMaterial.texture().equals(MASK)) return flat;
            TextureAtlasSprite mask = baker.sprites().get(maskMaterial, DEBUG_NAME);
            TextureAtlasSprite sprite = baker.sprites().get(
                    new Material(Sheets.BLOCKS_MAPPER.sheet(), FluidRegistry.resolveStillTexture(data)), DEBUG_NAME);
            if (isMissing(mask) || isMissing(sprite)) return flat;

            ModelRenderProperties properties = ModelRenderProperties.fromResolvedModel(baker, resolved, slots);
            List<BakedQuad> bucket = new ArrayList<>();
            for (BakedQuad quad : resolved.bakeTopGeometry(slots, baker, BlockModelRotation.IDENTITY).getAll()) {
                if (quad.tintIndex() != MASK_TINT_INDEX) bucket.add(quad);
            }
            ItemModel bucketLayer = new BlockModelWrapper(List.of(), bucket, properties, ITEM_ATLAS);
            List<ItemTintSource> tint = List.of(new FluidBucketTint(fluid, true));
            return new Baked(fluid,
                    new CompositeModel(List.of(bucketLayer, new BlockModelWrapper(
                            tint, liquid(baker, mask, sprite, false), properties, BLOCK_ATLAS))),
                    new CompositeModel(List.of(bucketLayer, new BlockModelWrapper(
                            tint, liquid(baker, mask, sprite, true), properties, BLOCK_ATLAS))));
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
     */
    private static List<BakedQuad> liquid(ModelBaker baker, TextureAtlasSprite mask,
                                          TextureAtlasSprite sprite, boolean glowing) {
        // Vanilla's shape of the mask, for its edges only: its front and back
        // (the one element with a SOUTH face) are a full square, which the
        // sprite's own transparency has to cut, and a fluid's has none.
        List<BlockElement> elements = new ArrayList<>(ItemModelGenerator.processFrames(0, MASK_LAYER, mask.contents()));
        elements.removeIf(element -> element.faces().containsKey(Direction.SOUTH));
        elements.addAll(strips(mask.contents()));

        List<BakedQuad> quads = new ArrayList<>();
        for (BlockElement element : elements) {
            element.faces().forEach((side, face) -> quads.add(FaceBakery.bakeQuad(baker.parts(),
                    element.from(), element.to(), face, sprite, side, IN_FRONT, null,
                    !glowing, glowing ? Level.MAX_BRIGHTNESS : 0)));
        }
        return quads;
    }

    /** Front and back of the mask: one strip per run of opaque pixels in a row. */
    private static List<BlockElement> strips(SpriteContents mask) {
        float sx = 16.0F / mask.width();
        float sy = 16.0F / mask.height();
        // No UVs: FaceBakery takes them from the strip's own position.
        BlockElementFace face = new BlockElementFace(null, 0, MASK_LAYER, null, Quadrant.R0);
        Map<Direction, BlockElementFace> faces = Map.of(Direction.SOUTH, face, Direction.NORTH, face);
        List<BlockElement> elements = new ArrayList<>();
        for (int y = 0; y < mask.height(); y++) {
            int start = -1;
            for (int x = 0; x <= mask.width(); x++) {
                boolean opaque = x < mask.width() && !mask.isTransparent(0, x, y);
                if (opaque && start < 0) {
                    start = x;
                } else if (!opaque && start >= 0) {
                    elements.add(new BlockElement(
                            new Vector3f(start * sx, 16.0F - (y + 1) * sy, 7.5F),
                            new Vector3f(x * sx, 16.0F - y * sy, 8.5F), faces));
                    start = -1;
                }
            }
        }
        return elements;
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
