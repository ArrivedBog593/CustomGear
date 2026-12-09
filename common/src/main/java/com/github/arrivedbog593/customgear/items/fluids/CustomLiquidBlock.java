package com.github.arrivedbog593.customgear.items.fluids;

import com.github.arrivedbog593.customgear.data.FluidBehavior;
import com.github.arrivedbog593.customgear.data.FluidData;
import com.github.arrivedbog593.customgear.registry.FluidRegistry;
import com.github.arrivedbog593.customgear.util.EffectUtils;
import com.github.arrivedbog593.customgear.util.LiveNames;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

/**
 * LiquidBlock that applies the fluid's contact behavior (fire and effects)
 * to EVERY entity touching it — players, mobs, dropped items, projectiles —
 * the same way vanilla lava and fire work.
 * <p>
 * This replaces the old FluidContactHandler, which ran on PlayerTickEvent
 * and therefore only ever affected players. Using {@code entityInside} means:
 * <ul>
 *   <li>Vanilla calls us automatically for each entity whose bounding box
 *       intersects the block — no per-tick scanning, no per-player state,
 *       no logout cleanup. Completely stateless.</li>
 *   <li>Dropped items in a burning fluid catch fire and are destroyed,
 *       like in lava. Mobs receive fire and contact effects.</li>
 *   <li>Both source and flowing blocks trigger it (same block instance).</li>
 * </ul>
 * FluidData is looked up per call through FLUID_MAP (never cached here), so
 * /customgear reload changes to contact effects apply immediately.
 * <p>
 * Effects: while the entity stays inside, each one is kept between its
 * duration and its duration minus contact_effect_interval, so a duration
 * above 10 seconds never reaches the point where vanilla blinks the icon and
 * flickers night vision. The top-up keeps the count in step with the
 * effect's rhythm (EffectUtils.topUp): resetting it to the same value would
 * keep poison, wither and regeneration from ever crossing the multiples of
 * 25/40/50 remaining ticks they act on. Once the entity leaves, the effect
 * runs out over its duration.
 */
public class CustomLiquidBlock extends LiquidBlock {

    private static final Logger LOGGER = LoggerFactory.getLogger("CustomGear");

    /** FLUID_MAP key for this fluid ("customgear:<id>"), fixed at registration. */
    private final Identifier fluidId;

    public CustomLiquidBlock(FlowingFluid fluid, Properties properties, String dataId) {
        super(fluid, properties);
        this.fluidId = Identifier.fromNamespaceAndPath("customgear", dataId);
    }

    /** The fluid's name from the JSON, like items: renamed at once on reload. */
    @Override
    public @NotNull MutableComponent getName() {
        return LiveNames.block(this);
    }

    /**
     * The block keeps the flowing fluid's DISTANCE too: in the world, a fluid's
     * state is read back from its block, and vanilla's block only stores the
     * level, which here is just how high the surface is drawn.
     */
    @Override
    protected void createBlockStateDefinition(@NotNull StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(CustomFluid.DISTANCE);
    }

    /** Source (0) and falling (8+) are vanilla's; flowing comes from DISTANCE. */
    @Override
    protected @NotNull FluidState getFluidState(@NotNull BlockState state) {
        int level = state.getValue(LEVEL);
        if (level == 0 || level >= 8 || !(fluid instanceof CustomFluid custom)) {
            return super.getFluidState(state);
        }
        return custom.flowingAt(state.getValue(CustomFluid.DISTANCE));
    }

    @Override
    protected void entityInside(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos,
                                @NotNull Entity entity, @NotNull InsideBlockEffectApplier applier,
                                boolean intersects) {
        if (!level.isClientSide()) {
            FluidData data = FluidRegistry.FLUID_MAP.get(fluidId);
            if (data != null) {
                applyContactBehavior(data, entity);
            }
        }
        super.entityInside(state, level, pos, entity, applier, intersects);
    }

    private static void applyContactBehavior(FluidData data, Entity entity) {
        // ── Fire: affects EVERY entity type, like lava ──────────────────────
        FluidBehavior behavior = data.behavior();
        if (behavior.burnsEntities()) {
            if (!entity.fireImmune()) {
                // max(): don't shorten an existing longer burn
                entity.setRemainingFireTicks(
                        Math.max(entity.getRemainingFireTicks(), Math.round(data.burnDuration * 20)));
            }
        } else if (behavior.extinguishesFire()) {
            entity.clearFire();
        }

        // ── Contact effects: living entities only (items can't have effects) ─
        if (data.contactEffects == null || data.contactEffects.isEmpty()) return;
        if (!(entity instanceof LivingEntity living)) return;

        int intervalTicks = Math.max(1, (int) (data.contactEffectInterval * 20));
        for (FluidData.ContactEffectData effectData : data.contactEffects) {
            applyEffect(living, effectData, intervalTicks);
        }
    }

    private static void applyEffect(LivingEntity entity, FluidData.ContactEffectData effectData,
                                    int intervalTicks) {
        if (effectData.effect == null || effectData.effect.isBlank()) return;
        try {
            Identifier rl = Identifier.parse(effectData.effect);
            Optional<Holder.Reference<MobEffect>> holder =
                    BuiltInRegistries.MOB_EFFECT.get(rl);
            if (holder.isEmpty()) {
                LOGGER.warn("[CustomGear] Contact effect not found: '{}'", effectData.effect);
                return;
            }

            // Back up to the full duration each time it has dropped by one
            // interval, in step with the effect's own rhythm (see class doc).
            int durationTicks = Math.round(effectData.duration * 20);
            EffectUtils.topUp(entity, holder.get(), effectData.amplifier,
                    durationTicks, durationTicks - intervalTicks, false, true);
        } catch (Exception e) {
            LOGGER.warn("[CustomGear] Invalid contact effect ID '{}': {}",
                    effectData.effect, e.getMessage());
        }
    }
}