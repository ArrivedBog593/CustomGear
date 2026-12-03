package arrivedbog593.customgear.items.fluids;

import arrivedbog593.customgear.data.FluidBehavior;
import arrivedbog593.customgear.registry.FluidRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Predicate;

/**
 * The parts of a fluid's {@link FluidBehavior} that vanilla has no code for,
 * written once for both loaders: each loader only decides when to call them.
 */
public final class FluidPhysics {

    private FluidPhysics() {}

    // ── Current ──────────────────────────────────────────────────────────────

    /** Vanilla's current strengths: water, lava, and lava in the Nether. */
    private static final double WATER_PUSH = 0.014;
    private static final double LAVA_PUSH = 0.0023333333333333335;
    private static final double LAVA_PUSH_ULTRA_WARM = 0.007;

    /** How hard the current pushes, as vanilla's water or lava would. */
    public static double pushStrength(FluidBehavior behavior, Entity entity) {
        if (behavior.preset() == FluidBehavior.Preset.WATER) return WATER_PUSH;
        // The entity's own level, not something this method opens and must close.
        //noinspection resource
        return entity.level().dimensionType().ultraWarm() ? LAVA_PUSH_ULTRA_WARM : LAVA_PUSH;
    }

    // ── Breathing ────────────────────────────────────────────────────────────

    /**
     * Whether the entity loses air under the surface. Mobs that breathe under
     * water in vanilla (#minecraft:can_breathe_under_water: the undead,
     * axolotls, turtles…) breathe in these fluids too: NeoForge only asks
     * that tag for vanilla water, and in any other fluid it would drown a
     * skeleton. Water Breathing and conduits are checked by the loader.
     */
    public static boolean canDrown(FluidBehavior behavior, LivingEntity entity) {
        return behavior.canDrown() && !entity.getType().is(EntityTypeTags.CAN_BREATHE_UNDER_WATER);
    }

    // ── Movement ─────────────────────────────────────────────────────────────

    /**
     * Extra downward pull per tick in a "sink" fluid, added before the
     * water-like movement runs. Holding jump in a fluid adds 0.04 a tick, and
     * that movement keeps 80% of the vertical speed and takes 0.005 for
     * gravity: anything above 0.034 outweighs the jump. At 0.045 an entity
     * holding jump still sinks at about 0.9 blocks a second, and one that does
     * not, at about 4.
     */
    private static final double SINK_PULL = 0.045;

    /** "sink": runs just before the water-like movement, which still handles the shore. */
    public static void pullDown(LivingEntity entity) {
        entity.setDeltaMovement(entity.getDeltaMovement().add(0.0, -SINK_PULL, 0.0));
    }

    /**
     * "lava": vanilla's movement in lava (LivingEntity.travel), for a fluid
     * that is not in the lava tag.
     *
     * @param gravity     the gravity travel worked out, slow falling included
     * @param fluidHeight how deep the entity stands in the fluid
     */
    public static void moveLikeLava(LivingEntity entity, Vec3 travelVector, double gravity,
                                    double fluidHeight) {
        boolean falling = entity.getDeltaMovement().y <= 0.0;
        double startY = entity.getY();
        entity.moveRelative(0.02F, travelVector);
        entity.move(MoverType.SELF, entity.getDeltaMovement());
        if (fluidHeight <= entity.getFluidJumpThreshold()) {
            entity.setDeltaMovement(entity.getDeltaMovement().multiply(0.5, 0.8F, 0.5));
            entity.setDeltaMovement(entity.getFluidFallingAdjustedMovement(
                    gravity, falling, entity.getDeltaMovement()));
        } else {
            entity.setDeltaMovement(entity.getDeltaMovement().scale(0.5));
        }
        if (gravity != 0.0) {
            entity.setDeltaMovement(entity.getDeltaMovement().add(0.0, -gravity / 4.0, 0.0));
        }
        Vec3 motion = entity.getDeltaMovement();
        if (entity.horizontalCollision
                && entity.isFree(motion.x, motion.y + 0.6F - entity.getY() + startY, motion.z)) {
            entity.setDeltaMovement(motion.x, 0.3F, motion.z);
        }
    }

    // ── Fall damage ──────────────────────────────────────────────────────────

    /** Vanilla lava keeps half the fall distance every tick. */
    private static final float LAVA_FALL_KEPT = 0.5F;

    /**
     * The last tick each entity was seen falling inside a "blocks" or "none"
     * fluid, so its fall is only judged once per dive. Weak, so a dead entity
     * leaves on its own; synchronized, because in single player the client
     * and the server tick their own copies of the player on different threads.
     */
    private static final Map<Entity, Integer> DIVES = Collections.synchronizedMap(new WeakHashMap<>());

    /**
     * The fall distance an entity keeps after one more tick in the fluid.
     * Called once a tick, at the start of it, while the entity is inside.
     *
     * @param isThisFluid tells this fluid's states apart from any other
     */
    public static float fallDistanceKept(FluidBehavior.FallDamage fallDamage, Entity entity,
                                         Predicate<FluidState> isThisFluid) {
        return switch (fallDamage.mode()) {
            case WATER -> 0;
            case LAVA -> entity.fallDistance * LAVA_FALL_KEPT;
            case NONE -> hitSurface(entity, 0, isThisFluid);
            case BLOCKS -> hitSurface(entity, fallDamage.blocks(), isThisFluid);
        };
    }

    /**
     * "blocks" and "none" deal the whole fall as the entity meets the surface,
     * then keep its fall distance at 0 for as long as it stays inside.
     * <p>
     * Dealing it on landing instead would go wrong two ways. An entity that
     * never reaches the floor (it swims up first) would carry the fall to the
     * shore and take it there. And sinking or swimming down inside would add
     * to it, as vanilla counts every block descended as falling: diving twenty
     * blocks down a "none" fluid would hurt like a twenty-block fall.
     * <p>
     * The damage is the fall the entity had at the surface, shrunk with the
     * depth of the fluid under it (see {@link #shrink}); "none" never shrinks it.
     */
    private static float hitSurface(Entity entity, float blocks, Predicate<FluidState> isThisFluid) {
        Integer lastTick = DIVES.get(entity);
        boolean diving = lastTick != null
                && (lastTick == entity.tickCount || lastTick == entity.tickCount - 1);
        DIVES.put(entity, entity.tickCount);
        if (diving) return 0;

        Level level = entity.level();
        BlockPos feet = entity.blockPosition();
        if (!isThisFluid.test(level.getFluidState(feet))) {
            DIVES.remove(entity);
            return entity.fallDistance;
        }
        BlockPos top = surfaceBlock(level, feet, isThisFluid);
        double surface = top.getY() + level.getFluidState(top).getHeight(level, top);
        // What it already fell inside the fluid, on the tick it went in, is
        // not part of the fall the fluid has to judge.
        double fallenInside = Math.max(0.0, surface - entity.getY());
        float fall = (float) Math.max(0.0, entity.fallDistance - fallenInside);
        if (blocks > 0) {
            fall = shrink(fall, columnDepth(level, feet, isThisFluid), blocks);
        }
        if (fall > 0 && !level.isClientSide()) {
            entity.causeFallDamage(fall, 1.0F, entity.damageSources().fall());
        }
        return 0;
    }

    /**
     * Squared, so the cushion grows fastest near the end, as in lava:
     * {@code blocks} deep always saves, and one block short leaves 1/blocks²
     * of the fall (1% for 10), which a fall from any height the world allows
     * survives without damage once blocks reaches 12.
     */
    private static float shrink(float fall, int depth, float blocks) {
        double left = Math.max(0.0, 1.0 - depth / blocks);
        return (float) (fall * left * left);
    }

    /**
     * The fall distance a landing keeps when the entity went from above the
     * surface to the floor of one of this mod's fluids within a single tick,
     * so {@link #fallDistanceKept} never saw it inside. Vanilla water covers
     * that case by checking for water again as the entity lands; this is the
     * same check for these fluids, called from each loader's fall hook.
     */
    public static float fallDistanceOnLanding(Entity entity, float distance) {
        Integer lastTick = DIVES.get(entity);
        if (lastTick != null && lastTick == entity.tickCount) return distance;

        Level level = entity.level();
        BlockPos feet = entity.blockPosition();
        if (!(level.getFluidState(feet).getType() instanceof CustomFluid fluid)) return distance;
        Predicate<FluidState> isThisFluid = state -> fluid.isSame(state.getType());
        FluidBehavior.FallDamage fallDamage =
                FluidRegistry.liveData(fluid.properties().data).behavior().fallDamage();
        return switch (fallDamage.mode()) {
            case WATER -> 0;
            case LAVA, NONE -> distance;
            case BLOCKS -> shrink(distance, columnDepth(level, feet, isThisFluid), fallDamage.blocks());
        };
    }

    private static BlockPos surfaceBlock(Level level, BlockPos inside, Predicate<FluidState> isThisFluid) {
        BlockPos top = inside;
        while (isThisFluid.test(level.getFluidState(top.above()))) {
            top = top.above();
        }
        return top;
    }

    /**
     * Fluid blocks in the column, surface to floor. Whole blocks, as the JSON
     * counts them: a source is only 8/9 of a block tall, so measured from its
     * surface a 10-block pool would be 9.9 deep.
     */
    private static int columnDepth(Level level, BlockPos inside, Predicate<FluidState> isThisFluid) {
        BlockPos floor = inside;
        while (isThisFluid.test(level.getFluidState(floor.below()))) {
            floor = floor.below();
        }
        return surfaceBlock(level, inside, isThisFluid).getY() - floor.getY() + 1;
    }
}
