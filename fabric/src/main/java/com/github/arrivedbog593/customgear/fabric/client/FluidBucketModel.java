package com.github.arrivedbog593.customgear.fabric.client;

import com.github.arrivedbog593.customgear.Constants;
import com.github.arrivedbog593.customgear.client.FluidBucketColors;
import com.github.arrivedbog593.customgear.data.FluidData;
import com.github.arrivedbog593.customgear.registry.FluidRegistry;
import com.mojang.datafixers.util.Either;
import com.mojang.math.Transformation;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelModifier;
import net.fabricmc.fabric.api.renderer.v1.Renderer;
import net.fabricmc.fabric.api.renderer.v1.RendererAccess;
import net.fabricmc.fabric.api.renderer.v1.material.RenderMaterial;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockElement;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import net.minecraft.client.renderer.block.model.BlockFaceUV;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.FaceBakery;
import net.minecraft.client.renderer.block.model.ItemModelGenerator;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * A fluid's default bucket on Fabric with the fluid's own still sprite in it,
 * rebuilt after NeoForge's fluid_container (DynamicFluidContainerModel): the
 * empty bucket, then the fluid in the shape of a mask, a hair in front of it,
 * animated, tinted, and fully lit and unshaded when the fluid gives off light.
 * <p>
 * BlockModelGenerator.defaultBucketModel gives Fabric an empty bucket (layer0)
 * plus a white mask of the liquid (layer1). Once that model is baked, this
 * replaces the mask's quads with ones in the same shape that sample the
 * fluid's sprite at the same pixels. The sprite lives in the block atlas like
 * the bucket, so the atlas animates it with no help.
 * <p>
 * Draw order is the hard part. NeoForge draws both with a translucent render
 * type that does not sort, so the bucket always goes first and the
 * translucent fluid blends over its gray inside. Vanilla's item render type
 * sorts quads back to front by their centers, which the Fabric renderer API
 * cannot turn off: a strip of liquid whose center lay farther than the
 * bucket's one big square went first, took the depth, and the bucket's inside
 * never drew under it (the liquid showed the world through it). So the
 * bucket's front and back are cut into strips too, at the mask's edges: under
 * every strip of liquid lies a strip of bucket with the same center, a hair
 * farther away, and sorting always draws it first.
 * <p>
 * The liquid takes tint index FluidBucketColors.SPRITE_TINT_INDEX, which asks
 * only for the fluid's tint: the sprite brings its own colors. If anything is
 * off (a missing sprite, a resource pack that changed the model), the baked
 * mask model stays, tinted with a flat color.
 */
public final class FluidBucketModel implements BakedModel {

    private static final Logger LOGGER = LoggerFactory.getLogger("CustomGear");
    private static final ResourceLocation MASK = Constants.id("item/bucket_fluid_mask");
    private static final String BUCKET_LAYER = "layer0";
    private static final String MASK_LAYER = "layer1";
    private static final String BUCKET_SUFFIX = "_bucket";
    private static final int BUCKET_TINT_INDEX = 0;
    private static final float MIN_Z = 7.5F;
    private static final float MAX_Z = 8.5F;
    /** NeoForge's FLUID_TRANSFORM: 1.002 in z about the model's center. */
    private static final Transformation FLUID_DEPTH = new Transformation(
            new Vector3f(), new Quaternionf(), new Vector3f(1.0F, 1.0F, 1.002F), new Quaternionf());

    private final BakedModel wrapped;
    private final ResourceLocation fluidId;
    private final List<BakedQuad> bucket;
    private final List<BakedQuad> liquid;
    private final List<BakedQuad> all;
    private @Nullable RenderMaterial standard;
    private @Nullable RenderMaterial glowing;

    private FluidBucketModel(BakedModel wrapped, ResourceLocation fluidId, List<BakedQuad> bucket, List<BakedQuad> liquid) {
        this.wrapped = wrapped;
        this.fluidId = fluidId;
        this.bucket = bucket;
        this.liquid = liquid;
        this.all = new ArrayList<>(bucket);
        this.all.addAll(liquid);
    }

    /**
     * For ModelModifier.AfterBake: the item model of a fluid's default bucket
     * becomes this; every other model is returned as it came.
     */
    public static @Nullable BakedModel wrap(@Nullable BakedModel model, ModelModifier.AfterBake.Context context) {
        ModelResourceLocation top = context.topLevelId();
        if (model == null || top == null || !ModelResourceLocation.INVENTORY_VARIANT.equals(top.variant())) return model;
        ResourceLocation item = top.id();
        if (!item.getNamespace().equals(Constants.MOD_ID) || !item.getPath().endsWith(BUCKET_SUFFIX)) return model;
        ResourceLocation fluidId = item.withPath(path -> path.substring(0, path.length() - BUCKET_SUFFIX.length()));
        FluidData data = FluidRegistry.FLUID_MAP.get(fluidId);
        // Only the default bucket: one with refs.bucket, or a model a resource
        // pack replaced, has no mask layer.
        if (data == null || !(context.sourceModel() instanceof BlockModel source)
                || !source.hasTexture(BUCKET_LAYER) || !source.hasTexture(MASK_LAYER)
                || !source.getMaterial(MASK_LAYER).texture().equals(MASK)) {
            return model;
        }
        try {
            Function<Material, TextureAtlasSprite> sprites = context.textureGetter();
            Material maskMaterial = source.getMaterial(MASK_LAYER);
            TextureAtlasSprite mask = sprites.apply(maskMaterial);
            TextureAtlasSprite bucketSprite = sprites.apply(source.getMaterial(BUCKET_LAYER));
            TextureAtlasSprite fluid = sprites.apply(new Material(InventoryMenu.BLOCK_ATLAS,
                    FluidRegistry.resolveStillTexture(data)));
            if (isMissing(mask) || isMissing(bucketSprite) || isMissing(fluid)) return model;

            ModelState state = context.settings();
            FaceBakery bakery = new FaceBakery();
            List<BakedQuad> bucket = new ArrayList<>();
            // The bucket's edges as vanilla baked them; its front and back,
            // the one big square, are rebuilt as strips cut at the mask.
            for (BakedQuad quad : allQuads(model)) {
                if (quad.getTintIndex() == BUCKET_TINT_INDEX && quad.getDirection().getAxis() != Direction.Axis.Z) {
                    bucket.add(quad);
                }
            }
            bake(bakery, strips(bucketSprite.contents(), mask.contents(), BUCKET_TINT_INDEX), bucketSprite, state, bucket);

            List<BakedQuad> liquid = new ArrayList<>();
            ModelState inFront = inFront(state);
            bake(bakery, strips(mask.contents(), mask.contents(), FluidBucketColors.SPRITE_TINT_INDEX), fluid, inFront, liquid);
            bake(bakery, maskEdges(maskMaterial, mask), fluid, inFront, liquid);
            return new FluidBucketModel(model, fluidId, bucket, liquid);
        } catch (RuntimeException e) {
            LOGGER.warn("[CustomGear] Could not draw the fluid in {}'s bucket; it keeps a flat color: {}",
                    fluidId, e.toString());
            return model;
        }
    }

    // The sprite's contents belong to the atlas, which closes them: only read here.
    @SuppressWarnings("resource")
    private static boolean isMissing(TextureAtlasSprite sprite) {
        return sprite.contents().name().equals(MissingTextureAtlasSprite.getLocation());
    }

    private static List<BakedQuad> allQuads(BakedModel model) {
        RandomSource random = RandomSource.create(42L);
        List<BakedQuad> quads = new ArrayList<>(model.getQuads(null, null, random));
        for (Direction side : Direction.values()) {
            quads.addAll(model.getQuads(null, side, random));
        }
        return quads;
    }

    /**
     * Front and back of a layer: one strip per run of opaque pixels in a row,
     * cut wherever the mask starts or ends, so a strip of bucket lies exactly
     * under each strip of liquid. The back's UVs run right to left, as
     * vanilla's do. The two textures may differ in size (a high-resolution
     * bucket): each pixel asks the mask pixel it falls in.
     */
    private static List<BlockElement> strips(SpriteContents layer, SpriteContents mask, int tintIndex) {
        int width = layer.width();
        int height = layer.height();
        float sx = 16.0F / width;
        float sy = 16.0F / height;
        List<BlockElement> elements = new ArrayList<>();
        for (int y = 0; y < height; y++) {
            int start = -1;
            boolean startInMask = false;
            for (int x = 0; x <= width; x++) {
                boolean opaque = x < width && !layer.isTransparent(0, x, y);
                boolean inMask = opaque && !mask.isTransparent(0,
                        x * mask.width() / width, y * mask.height() / height);
                if (start >= 0 && (!opaque || inMask != startInMask)) {
                    float x0 = start * sx, x1 = x * sx, v0 = y * sy, v1 = (y + 1) * sy;
                    elements.add(new BlockElement(
                            new Vector3f(x0, 16.0F - v1, MIN_Z), new Vector3f(x1, 16.0F - v0, MAX_Z),
                            Map.of(Direction.SOUTH, face(new float[]{x0, v0, x1, v1}, tintIndex),
                                    Direction.NORTH, face(new float[]{x1, v0, x0, v1}, tintIndex)),
                            null, true));
                    start = -1;
                }
                if (opaque && start < 0) {
                    start = x;
                    startInMask = inMask;
                }
            }
        }
        return elements;
    }

    /**
     * The liquid's edges: vanilla's, from a model whose only layer is the
     * mask, minus its full front and back (the only element with a SOUTH face).
     */
    private static List<BlockElement> maskEdges(Material maskMaterial, TextureAtlasSprite mask) {
        BlockModel maskOnly = new BlockModel(null, List.of(), Map.of("layer0", Either.left(maskMaterial)),
                null, null, ItemTransforms.NO_TRANSFORMS, List.of());
        List<BlockElement> elements = new ArrayList<>();
        for (BlockElement element : new ItemModelGenerator().generateBlockModel(m -> mask, maskOnly).getElements()) {
            if (element.faces.containsKey(Direction.SOUTH)) continue;
            Map<Direction, BlockElementFace> faces = new EnumMap<>(Direction.class);
            element.faces.forEach((side, face) -> faces.put(side,
                    face(face.uv().uvs, FluidBucketColors.SPRITE_TINT_INDEX)));
            elements.add(new BlockElement(element.from, element.to, faces, null, true));
        }
        return elements;
    }

    private static BlockElementFace face(float[] uvs, int tintIndex) {
        return new BlockElementFace(null, tintIndex, "layer", new BlockFaceUV(uvs, 0));
    }

    /** The model's own state, a hair larger in z: the liquid sits in front of the bucket. */
    private static ModelState inFront(ModelState state) {
        Transformation rotation = state.getRotation().compose(FLUID_DEPTH);
        return new ModelState() {
            @Override
            public @NotNull Transformation getRotation() {
                return rotation;
            }

            @Override
            public boolean isUvLocked() {
                return state.isUvLocked();
            }
        };
    }

    private static void bake(FaceBakery bakery, List<BlockElement> elements, TextureAtlasSprite sprite,
                             ModelState state, List<BakedQuad> out) {
        for (BlockElement element : elements) {
            element.faces.forEach((side, face) -> out.add(
                    bakery.bakeQuad(element.from, element.to, face, sprite, side, state, null, true)));
        }
    }

    // ── Rendering ───────────────────────────────────────────────────────────

    @Override
    public @NotNull List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, @NotNull RandomSource random) {
        return side == null ? all : List.of();
    }

    /** Through the Fabric renderer, the liquid also glows when the fluid gives off light. */
    @Override
    public boolean isVanillaAdapter() {
        return false;
    }

    @Override
    public void emitItemQuads(ItemStack stack, Supplier<RandomSource> randomSupplier, RenderContext context) {
        if (standard == null) {
            // Never null here: only a renderer calls emitItemQuads.
            Renderer renderer = RendererAccess.INSTANCE.getRenderer();
            if (renderer == null) return;
            standard = renderer.materialFinder().find();
            // NeoForge's emissive fluid: full light and its unlit shader, so
            // no side of it is shaded darker.
            glowing = renderer.materialFinder().emissive(true).disableDiffuse(true).find();
        }
        QuadEmitter emitter = context.getEmitter();
        for (BakedQuad quad : bucket) {
            emitter.fromVanilla(quad, standard, null).emit();
        }
        // Read live, so /customgear reload changes it.
        FluidData data = FluidRegistry.FLUID_MAP.get(fluidId);
        RenderMaterial material = data != null && data.lightLevel > 0 ? glowing : standard;
        for (BakedQuad quad : liquid) {
            emitter.fromVanilla(quad, material, null).emit();
        }
    }

    @Override
    public boolean useAmbientOcclusion() {
        return wrapped.useAmbientOcclusion();
    }

    @Override
    public boolean isGui3d() {
        return wrapped.isGui3d();
    }

    @Override
    public boolean usesBlockLight() {
        return wrapped.usesBlockLight();
    }

    @Override
    public boolean isCustomRenderer() {
        return false;
    }

    @Override
    public @NotNull TextureAtlasSprite getParticleIcon() {
        return wrapped.getParticleIcon();
    }

    @Override
    public @NotNull ItemTransforms getTransforms() {
        return wrapped.getTransforms();
    }

    @Override
    public @NotNull ItemOverrides getOverrides() {
        return wrapped.getOverrides();
    }
}
