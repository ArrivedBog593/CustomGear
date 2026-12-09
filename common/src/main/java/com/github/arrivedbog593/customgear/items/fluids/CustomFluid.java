package com.github.arrivedbog593.customgear.items.fluids;

import com.github.arrivedbog593.customgear.Constants;
import com.github.arrivedbog593.customgear.data.FluidBehavior;
import com.github.arrivedbog593.customgear.data.FluidData;
import com.github.arrivedbog593.customgear.registry.FluidRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;
import java.util.function.Supplier;

/**
 * The source and flowing pair generated from one FluidData.
 * <p>
 * Built on vanilla's FlowingFluid, so it runs on every loader, with infinite
 * sources only when the definition asks for them. NeoForge additionally needs
 * each fluid to report a FluidType, which its loader module adds by
 * subclassing {@link Source} and {@link Flowing} (see IFluidHelper).
 * <p>
 * REACH IS NOT VANILLA'S. Vanilla spends one value, the level (1-8), on two
 * jobs: how far the fluid still goes and how high its surface is drawn. A
 * fluid loses a fixed amount of level per block, so it can only reach 8, 4,
 * 3 or 2 blocks. Here a flowing block also stores its {@link #DISTANCE} from
 * the source: reach comes from that, and the level is only spread over the
 * reach for the surface's slope. Any spread_distance from 2 to
 * {@link #MAX_SPREAD} is exact.
 */
public abstract class CustomFluid extends FlowingFluid {

    /** Largest spread_distance: each step is one more state per block. */
    public static final int MAX_SPREAD = FluidData.MAX_SPREAD;

    /**
     * Blocks from the source (or from a falling column), on the flowing fluid
     * and on the liquid block that stores it. The source itself is 0.
     */
    public static final IntegerProperty DISTANCE =
            IntegerProperty.create("distance", 0, MAX_SPREAD - 1);

    protected final Properties properties;

    protected CustomFluid(Properties properties) {
        this.properties = properties;
    }

    public Properties properties() {
        return properties;
    }

    /** The source variant, which stands for the whole fluid (source and flowing). */
    public CustomFluid source() {
        return (CustomFluid) properties.source.get();
    }

    @Override
    public @NotNull Fluid getFlowing() {
        return properties.flowing.get();
    }

    @Override
    public @NotNull Fluid getSource() {
        return properties.source.get();
    }

    /**
     * The one place both loaders ask: NeoForge's FluidState hook ends in
     * FlowingFluid.canConvertToSource(state, level, pos), which calls this.
     * The game rule is water's, so a server that turns water infinity off gets
     * the same from these fluids.
     */
    @Override
    protected boolean canConvertToSource(@NotNull ServerLevel level) {
        return properties.infiniteSource
                && level.getGameRules().get(GameRules.WATER_SOURCE_CONVERSION);
    }

    // ── Reach ────────────────────────────────────────────────────────────────

    /**
     * What a block becomes given its neighbors. Vanilla still decides the two
     * cases reach has nothing to do with: a new source between two sources
     * (with NeoForge's hook, where it exists), and a column falling from above.
     * Everything else is one block further than the nearest neighbor, or
     * nothing past the reach.
     */
    @Override
    protected @NotNull FluidState getNewLiquid(@NotNull ServerLevel level, @NotNull BlockPos pos,
                                               @NotNull BlockState blockState) {
        FluidState vanilla = super.getNewLiquid(level, pos, blockState);
        if (vanilla.isSource() || (!vanilla.isEmpty() && vanilla.getValue(FALLING))) {
            return vanilla;
        }

        int nearest = Integer.MAX_VALUE;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos neighborPos = pos.relative(direction);
            BlockState neighbor = level.getBlockState(neighborPos);
            FluidState fluid = neighbor.getFluidState();
            if (fluid.getType().isSame(this)
                    && !faceBlocked(direction, level, pos, blockState, neighborPos, neighbor)) {
                nearest = Math.min(nearest, distanceOf(fluid));
            }
        }
        if (nearest == Integer.MAX_VALUE || nearest + 1 > properties.maxDistance) {
            return Fluids.EMPTY.defaultFluidState();
        }
        return flowingAt(nearest + 1);
    }

    /**
     * The current that pushes entities and animates the surface. Vanilla's
     * comes from the drawn height of each neighbor, and with a long reach the
     * 8 levels are spread so thin that several blocks in a row share one:
     * between them there is no current at all. This is vanilla's method with
     * {@link #flowHeight}, which drops a little on every block, in place of
     * the drawn height. Only the direction matters: the result is normalized.
     */
    // blocksMotion() is deprecated, but vanilla's getFlow makes this same check
    // with it; anything else would let the current behave unlike water's.
    @SuppressWarnings("deprecation")
    @Override
    public @NotNull Vec3 getFlow(@NotNull BlockGetter level, @NotNull BlockPos pos,
                                 @NotNull FluidState state) {
        double x = 0.0;
        double z = 0.0;
        float own = flowHeight(state);
        BlockPos.MutableBlockPos neighborPos = new BlockPos.MutableBlockPos();

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            neighborPos.setWithOffset(pos, direction);
            FluidState neighbor = level.getFluidState(neighborPos);
            if (!affectsFlow(neighbor)) continue;

            float height = flowHeight(neighbor);
            float difference = 0.0F;
            if (height == 0.0F) {
                // An empty neighbor: the current heads for it if the fluid
                // pours down through it, as it does over an edge.
                if (!level.getBlockState(neighborPos).blocksMotion()) {
                    FluidState below = level.getFluidState(neighborPos.below());
                    if (affectsFlow(below)) {
                        float belowHeight = flowHeight(below);
                        if (belowHeight > 0.0F) {
                            difference = own - (belowHeight - 0.8888889F);
                        }
                    }
                }
            } else {
                difference = own - height;
            }
            x += direction.getStepX() * difference;
            z += direction.getStepZ() * difference;
        }

        Vec3 flow = new Vec3(x, 0.0, z);
        if (state.getValue(FALLING)) {
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                neighborPos.setWithOffset(pos, direction);
                if (isSolidFace(level, neighborPos, direction)
                        || isSolidFace(level, neighborPos.above(), direction)) {
                    flow = flow.normalize().add(0.0, -6.0, 0.0);
                    break;
                }
            }
        }
        return flow.normalize();
    }

    private boolean affectsFlow(FluidState state) {
        return state.isEmpty() || state.getType().isSame(this);
    }

    /**
     * A height for the current only: 8/9 (a full source) at the source, one
     * even step lower per block, never 0 inside the reach. Empty is 0.
     */
    private float flowHeight(FluidState state) {
        if (state.isEmpty()) return 0.0F;
        int steps = properties.maxDistance + 1;
        return 0.8888889F * (steps - distanceOf(state)) / steps;
    }

    /** The flowing state this many blocks from the source. */
    public FluidState flowingAt(int distance) {
        return getFlowing().defaultFluidState()
                .setValue(LEVEL, amountAt(distance))
                .setValue(FALLING, false)
                .setValue(DISTANCE, Math.min(distance, MAX_SPREAD - 1));
    }

    /**
     * The level drawn at this distance: 8 at the source down to 1 at the edge.
     * Every block short of the edge stays at 2 or more, because vanilla only
     * lets a block spread sideways while level minus drop-off (1) is above 0.
     * With a reach of 7 this is exactly water's 7, 6 … 1.
     */
    private int amountAt(int distance) {
        int max = properties.maxDistance;
        if (distance >= max) return 1;
        return 8 - (int) Math.ceil(6.0 * distance / (max - 1));
    }

    private static int distanceOf(FluidState state) {
        if (state.isSource() || state.getValue(FALLING)) return 0;
        return state.hasProperty(DISTANCE) ? state.getValue(DISTANCE) : 8 - state.getAmount();
    }

    /**
     * Whether a wall (a slab, stairs…) stands between the two blocks. Vanilla's
     * own check is private; this is it without its cache.
     */
    private static boolean faceBlocked(Direction direction, BlockGetter level,
                                       BlockPos pos, BlockState state,
                                       BlockPos neighborPos, BlockState neighbor) {
        return Shapes.mergedFaceOccludes(state.getCollisionShape(level, pos),
                neighbor.getCollisionShape(level, neighborPos), direction);
    }

    @Override
    protected void beforeDestroyingBlock(@NotNull LevelAccessor level, @NotNull BlockPos pos,
                                         BlockState state) {
        BlockEntity blockEntity = state.hasBlockEntity() ? level.getBlockEntity(pos) : null;
        Block.dropResources(state, level, pos, blockEntity);
    }

    @Override
    protected int getSlopeFindDistance(@NotNull LevelReader level) {
        return 4;
    }

    @Override
    protected int getDropOff(@NotNull LevelReader level) {
        // Reach is decided by DISTANCE in getNewLiquid. This only has to let a
        // block spread sideways while its level is above 1, which amountAt
        // guarantees for every block short of the edge.
        return 1;
    }

    @Override
    public @NotNull Item getBucket() {
        return properties.bucket != null ? properties.bucket.get() : Items.AIR;
    }

    /** Filling a bucket sounds like water or lava, by the behavior; vanilla's default is silence. */
    @Override
    public @NotNull Optional<SoundEvent> getPickupSound() {
        return Optional.of(isLavaLike() ? SoundEvents.BUCKET_FILL_LAVA : SoundEvents.BUCKET_FILL);
    }

    /** Whether the "behavior" preset is lava, as /customgear reload last read it. */
    public boolean isLavaLike() {
        return FluidRegistry.liveData(properties.data).behavior().preset() == FluidBehavior.Preset.LAVA;
    }

    /**
     * Another fluid never takes this one's place, not even falling onto it.
     * Water's rule (a different fluid from above replaces it) only works in
     * vanilla because water and lava always react into stone; between fluids
     * with no reaction it just erases one of them. They stop at each other
     * instead.
     */
    @Override
    protected boolean canBeReplacedWith(@NotNull FluidState state, @NotNull BlockGetter level,
                                        @NotNull BlockPos pos, @NotNull Fluid fluid,
                                        @NotNull Direction direction) {
        return false;
    }

    /**
     * The other half of the rule above: this fluid does not flow into another
     * one either. Water, for one, would let it in from above. Every spread,
     * down or sideways, ends here (canSpreadTo, which did this before 1.21.2,
     * is private now).
     */
    @Override
    protected void spreadTo(@NotNull LevelAccessor level, @NotNull BlockPos pos, @NotNull BlockState blockState,
                            @NotNull Direction direction, @NotNull FluidState fluidState) {
        FluidState there = blockState.getFluidState();
        if (!there.isEmpty() && !isSame(there.getType())) return;
        super.spreadTo(level, pos, blockState, direction, fluidState);
    }

    @Override
    public int getTickDelay(@NotNull LevelReader level) {
        return properties.tickRate;
    }

    @Override
    protected float getExplosionResistance() {
        return 1.0F;
    }

    @Override
    protected @NotNull BlockState createLegacyBlock(@NotNull FluidState state) {
        return properties.block.get().defaultBlockState()
                .setValue(LiquidBlock.LEVEL, getLegacyLevel(state))
                .setValue(DISTANCE, state.hasProperty(DISTANCE) ? state.getValue(DISTANCE) : 0);
    }

    @Override
    public boolean isSame(@NotNull Fluid fluid) {
        return fluid == getSource() || fluid == getFlowing();
    }

    // ── Source (still block) ─────────────────────────────────────────────────

    public static class Source extends CustomFluid {

        public Source(Properties properties) {
            super(properties);
        }

        @Override
        public int getAmount(@NotNull FluidState state) {
            return 8;
        }

        @Override
        public boolean isSource(@NotNull FluidState state) {
            return true;
        }
    }

    // ── Flowing (moving fluid) ───────────────────────────────────────────────

    public static class Flowing extends CustomFluid {

        public Flowing(Properties properties) {
            super(properties);
        }

        @Override
        protected void createFluidStateDefinition(
                @NotNull StateDefinition.Builder<Fluid, FluidState> builder) {
            super.createFluidStateDefinition(builder);
            builder.add(LEVEL, DISTANCE);
        }

        @Override
        public int getAmount(@NotNull FluidState state) {
            return state.getValue(LEVEL);
        }

        @Override
        public boolean isSource(@NotNull FluidState state) {
            return false;
        }
    }

    // ── Shared definition of one fluid ───────────────────────────────────────

    /**
     * Everything the source and the flowing variant share. The links to the
     * other registered objects are suppliers because they reference each other:
     * the source needs its block and bucket, which need the source.
     */
    public static final class Properties {

        public final FluidData data;
        public final Supplier<? extends Fluid> source;
        public final Supplier<? extends Fluid> flowing;
        public final Supplier<? extends LiquidBlock> block;
        public final Supplier<? extends Item> bucket;
        public final int tickRate;
        /**
         * The farthest DISTANCE a flowing block may have: spread_distance
         * counts the source, so water (8) is 7 and lava (4) is 3.
         */
        public final int maxDistance;
        /** Two sources make a third, as with water. */
        public final boolean infiniteSource;

        /** Whatever the loader attaches to the fluid (NeoForge: its FluidType). */
        public Supplier<?> platformData = () -> null;

        public Properties(FluidData data,
                          Supplier<? extends Fluid> source,
                          Supplier<? extends Fluid> flowing,
                          Supplier<? extends LiquidBlock> block,
                          Supplier<? extends Item> bucket) {
            this.data = data;
            this.source = source;
            this.flowing = flowing;
            this.block = block;
            this.bucket = bucket;
            this.tickRate = data.flowDelayTicks();
            this.maxDistance = Math.clamp(data.spreadDistance, 2, MAX_SPREAD) - 1;
            this.infiniteSource = data.infiniteSource;
        }
    }

    // ── Fluid block (with optional light emission) ───────────────────────────

    public static LiquidBlock createBlock(Supplier<? extends FlowingFluid> fluid, FluidData data) {
        BlockBehaviour.Properties props = BlockBehaviour.Properties.of()
                .setId(ResourceKey.create(Registries.BLOCK, Constants.id(data.id)))
                .replaceable()      // place blocks into the fluid, like water/lava
                .liquid()           // liquid material semantics
                .noCollision()
                .strength(100f)
                .noLootTable()
                .pushReaction(PushReaction.DESTROY);

        if (data.lightLevel > 0) {
            int clamped = Math.clamp(data.lightLevel, 0, 15);
            props = props.lightLevel(state -> clamped);
        }

        return new CustomLiquidBlock(fluid.get(), props, data.id);
    }
}
