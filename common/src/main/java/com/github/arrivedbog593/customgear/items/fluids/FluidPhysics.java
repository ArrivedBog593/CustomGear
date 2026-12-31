package com.github.arrivedbog593.customgear.items.fluids;

import com.github.arrivedbog593.customgear.data.FluidBehavior;
import com.github.arrivedbog593.customgear.registry.FluidRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Collections;
import java.util.LinkedHashMap;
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
        return entity.level().environmentAttributes().getDimensionValue(EnvironmentAttributes.FAST_LAVA)
                ? LAVA_PUSH_ULTRA_WARM : LAVA_PUSH;
    }

    // ── Breathing ────────────────────────────────────────────────────────────

    /**
     * Whether the entity loses air under the surface. Mobs that breathe under
     * water in vanilla (LivingEntity.canBreatheUnderwater: the tag
     * #minecraft:can_breathe_under_water, with the undead, axolotls,
     * turtles…, and a baby happy ghast) breathe in these fluids too: NeoForge
     * only asks that for vanilla water, and in any other fluid it would drown
     * a skeleton. Water Breathing and conduits are checked by the loader.
     */
    public static boolean canDrown(FluidBehavior behavior, LivingEntity entity) {
        return behavior.canDrown() && !entity.canBreatheUnderwater();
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

    /**
     * "swim" (and "sink", after {@link #pullDown}): vanilla's movement in
     * water (LivingEntity.travel), for a loader that only moves entities this
     * way in the water tag. Both do: since 26.1 NeoForge only runs its own
     * copy for a FluidType that is water in everything else too.
     *
     * @param gravity        the gravity travel worked out, slow falling included
     * @param waterSlowDown  the entity's LivingEntity.getWaterSlowDown()
     * @param swimSpeed      multiplies the swimming speed (NeoForge's attribute; 1 without it)
     */
    public static void moveLikeWater(LivingEntity entity, Vec3 travelVector, double gravity,
                                     float waterSlowDown, float swimSpeed) {
        boolean falling = entity.getDeltaMovement().y <= 0.0;
        double startY = entity.getY();
        float slowDown = entity.isSprinting() ? 0.9F : waterSlowDown;
        float speed = 0.02F;
        float efficiency = (float) entity.getAttributeValue(Attributes.WATER_MOVEMENT_EFFICIENCY);
        if (!entity.onGround()) {
            efficiency *= 0.5F;
        }
        if (efficiency > 0.0F) {
            slowDown += (0.54600006F - slowDown) * efficiency;
            speed += (entity.getSpeed() - speed) * efficiency;
        }
        if (entity.hasEffect(MobEffects.DOLPHINS_GRACE)) {
            slowDown = 0.96F;
        }
        entity.moveRelative(speed * swimSpeed, travelVector);
        entity.move(MoverType.SELF, entity.getDeltaMovement());
        Vec3 motion = entity.getDeltaMovement();
        if (entity.horizontalCollision && entity.onClimbable()) {
            motion = new Vec3(motion.x, 0.2, motion.z);
        }
        entity.setDeltaMovement(motion.multiply(slowDown, 0.8F, slowDown));
        Vec3 adjusted = entity.getFluidFallingAdjustedMovement(gravity, falling, entity.getDeltaMovement());
        entity.setDeltaMovement(adjusted);
        if (entity.horizontalCollision
                && entity.isFree(adjusted.x, adjusted.y + 0.6F - entity.getY() + startY, adjusted.z)) {
            entity.setDeltaMovement(adjusted.x, 0.3F, adjusted.z);
        }
    }

    // ── Being inside (for a loader without NeoForge's FluidType) ─────────────

    /** The behavior a fluid of this mod has now, after the last reload. */
    public static FluidBehavior behaviorOf(CustomFluid fluid) {
        return FluidRegistry.liveData(fluid.properties().data).behavior();
    }

    /**
     * The mod fluid an entity is in and how deep, the deepest if it touches
     * more than one.
     */
    public record Immersion(CustomFluid fluid, double height) {}

    /**
     * Vanilla's Entity.updateFluidHeightAndDoFluidPushing for the fluids of
     * this mod: finds how deep the entity stands in each one it touches and,
     * for those that push, adds their current, each at its own strength.
     *
     * @return the fluid it is deepest in, or null if it touches none
     */
    public static Immersion scanAndPush(Entity entity) {
        if (entity.touchingUnloadedChunk()) return null;
        Level level = entity.level();
        AABB box = entity.getBoundingBox().deflate(0.001);
        int minX = Mth.floor(box.minX);
        int maxX = Mth.ceil(box.maxX);
        int minY = Mth.floor(box.minY);
        int maxY = Mth.ceil(box.maxY);
        int minZ = Mth.floor(box.minZ);
        int maxZ = Mth.ceil(box.maxZ);
        boolean pushed = entity.isPushedByFluid();

        Map<CustomFluid, Current> touched = new LinkedHashMap<>(2);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = minX; x < maxX; x++) {
            for (int y = minY; y < maxY; y++) {
                for (int z = minZ; z < maxZ; z++) {
                    pos.set(x, y, z);
                    FluidState state = level.getFluidState(pos);
                    if (!(state.getType() instanceof CustomFluid fluid)) continue;
                    double top = y + state.getHeight(level, pos);
                    if (top < box.minY) continue;
                    Current current = touched.computeIfAbsent(fluid.source(), _ -> new Current());
                    current.height = Math.max(top - box.minY, current.height);
                    if (pushed) {
                        Vec3 flow = state.getFlow(level, pos);
                        if (current.height < 0.4) {
                            flow = flow.scale(current.height);
                        }
                        current.flow = current.flow.add(flow);
                        current.count++;
                    }
                }
            }
        }

        Immersion deepest = null;
        for (Map.Entry<CustomFluid, Current> entry : touched.entrySet()) {
            Current current = entry.getValue();
            FluidBehavior behavior = behaviorOf(entry.getKey());
            if (behavior.pushesEntities()) {
                push(entity, current, pushStrength(behavior, entity));
            }
            if (deepest == null || current.height > deepest.height()) {
                deepest = new Immersion(entry.getKey(), current.height);
            }
        }
        return deepest;
    }

    private static final class Current {
        double height;
        Vec3 flow = Vec3.ZERO;
        int count;
    }

    /** The second half of vanilla's updateFluidHeightAndDoFluidPushing. */
    private static void push(Entity entity, Current current, double strength) {
        Vec3 flow = current.flow;
        if (flow.length() <= 0.0) return;
        if (current.count > 0) {
            flow = flow.scale(1.0 / current.count);
        }
        if (!(entity instanceof Player)) {
            flow = flow.normalize();
        }
        Vec3 motion = entity.getDeltaMovement();
        flow = flow.scale(strength);
        if (Math.abs(motion.x) < 0.003 && Math.abs(motion.z) < 0.003 && flow.length() < 0.0045000000000000005) {
            flow = flow.normalize().scale(0.0045000000000000005);
        }
        entity.setDeltaMovement(motion.add(flow));
    }

    /**
     * Whether the entity touches any of this mod's fluids, judged by its box
     * as vanilla judges being in water. Nothing is pushed: mob AI asks this
     * where it asks isInWater or isInLava.
     */
    public static boolean isInModFluid(Entity entity) {
        return isInModFluid(entity, _ -> true);
    }

    /** isInModFluid, only for fluids entities swim in: mob AI treats those as water. */
    public static boolean isInSwimmableFluid(Entity entity) {
        return isInModFluid(entity, FluidPhysics::isSwimmable);
    }

    /** Whether the state is a mod fluid with the "swim" movement. */
    public static boolean isSwimmable(FluidState state) {
        return state.getType() instanceof CustomFluid fluid
                && behaviorOf(fluid).movement() == FluidBehavior.Movement.SWIM;
    }

    private static boolean isInModFluid(Entity entity, Predicate<FluidState> which) {
        if (entity.touchingUnloadedChunk()) return false;
        Level level = entity.level();
        AABB box = entity.getBoundingBox().deflate(0.001);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = Mth.floor(box.minX); x < Mth.ceil(box.maxX); x++) {
            for (int y = Mth.floor(box.minY); y < Mth.ceil(box.maxY); y++) {
                for (int z = Mth.floor(box.minZ); z < Mth.ceil(box.maxZ); z++) {
                    pos.set(x, y, z);
                    FluidState state = level.getFluidState(pos);
                    if (state.getType() instanceof CustomFluid && which.test(state)
                            && y + state.getHeight(level, pos) >= box.minY) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /** The mod fluid covering the entity's eyes, as vanilla's updateFluidOnEyes judges water. */
    public static CustomFluid fluidAtEyes(Entity entity) {
        Level level = entity.level();
        double eyeY = entity.getEyeY();
        BlockPos pos = BlockPos.containing(entity.getX(), eyeY, entity.getZ());
        FluidState state = level.getFluidState(pos);
        if (state.getType() instanceof CustomFluid fluid && pos.getY() + state.getHeight(level, pos) > eyeY) {
            return fluid.source();
        }
        return null;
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
            case LAVA -> (float) (entity.fallDistance * LAVA_FALL_KEPT);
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
            return (float) entity.fallDistance;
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
