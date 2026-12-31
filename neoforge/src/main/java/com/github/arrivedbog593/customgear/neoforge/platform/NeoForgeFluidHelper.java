package com.github.arrivedbog593.customgear.neoforge.platform;

import com.github.arrivedbog593.customgear.Constants;
import com.github.arrivedbog593.customgear.data.FluidBehavior;
import com.github.arrivedbog593.customgear.data.FluidData;
import com.github.arrivedbog593.customgear.items.fluids.CustomFluid;
import com.github.arrivedbog593.customgear.items.fluids.FluidPhysics;
import com.github.arrivedbog593.customgear.mixin.LivingEntityInvoker;
import com.github.arrivedbog593.customgear.platform.services.IFluidHelper;
import com.github.arrivedbog593.customgear.registry.FluidRegistry;
import com.github.arrivedbog593.customgear.util.LiveNames;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.common.SoundAction;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Gives every fluid the FluidType NeoForge requires: its name, its light, and
 * how entities fare inside, from the fluid's {@link FluidBehavior}. How it
 * draws is attached on the client (NeoForgeClient).
 * <p>
 * Everything an entity asks is read from the data /customgear reload last
 * loaded, so a change applies without restarting. What the type is built
 * with (light, path type, density) is fixed at startup.
 */
public class NeoForgeFluidHelper implements IFluidHelper {

    private DeferredRegister<FluidType> fluidTypes;

    @Override
    public void prepare(CustomFluid.Properties properties) {
        FluidData data = properties.data;
        properties.platformData = fluidTypes().register(data.id, () -> buildFluidType(data));
    }

    @Override
    public CustomFluid.Source createSource(CustomFluid.Properties properties) {
        return new CustomFluid.Source(properties) {
            @Override
            public @NotNull FluidType getFluidType() {
                return typeOf(properties);
            }
        };
    }

    @Override
    public CustomFluid.Flowing createFlowing(CustomFluid.Properties properties) {
        return new CustomFluid.Flowing(properties) {
            @Override
            public @NotNull FluidType getFluidType() {
                return typeOf(properties);
            }
        };
    }

    public static FluidType typeOf(CustomFluid.Properties properties) {
        return (FluidType) properties.platformData.get();
    }

    /** Created on first use, while the mod is being constructed. */
    private DeferredRegister<FluidType> fluidTypes() {
        if (fluidTypes == null) {
            IEventBus bus = ModList.get().getModContainerById(Constants.MOD_ID).orElseThrow().getEventBus();
            if (bus == null) {
                throw new IllegalStateException("Mod " + Constants.MOD_ID + " has no event bus");
            }
            fluidTypes = DeferredRegister.create(NeoForgeRegistries.FLUID_TYPES, Constants.MOD_ID);
            fluidTypes.register(bus);
        }
        return fluidTypes;
    }

    private static FluidType buildFluidType(FluidData data) {
        FluidBehavior initial = data.behavior();

        FluidType.Properties props = FluidType.Properties.create()
                .descriptionId("fluid.customgear." + data.id);

        if (data.lightLevel > 0) {
            props.lightLevel(Math.clamp(data.lightLevel, 0, 15));
        }
        // Only other mods read these (vanilla does not): lava's, so a
        // lava-like fluid counts as hot and heavy to them.
        if (initial.preset() == FluidBehavior.Preset.LAVA) {
            props.density(3000).viscosity(6000).temperature(1300);
        }
        // Mobs keep out of a fluid that burns, as they do out of lava.
        if (initial.burnsEntities()) {
            props.pathType(PathType.LAVA).adjacentPathType(null);
        }

        return new FluidType(props) {
            private FluidBehavior live() {
                return FluidRegistry.liveData(data).behavior();
            }

            private boolean lavaLike() {
                return live().preset() == FluidBehavior.Preset.LAVA;
            }

            // Live data, like items: read the startup copy, a renamed fluid
            // kept its old name until restart.
            @Override
            public @NotNull Component getDescription() {
                return LiveNames.fluid(data);
            }

            /** What a FluidStack shows (JEI, tanks): the same live name. */
            @Override
            public @NotNull Component getDescription(@NotNull FluidStack stack) {
                return LiveNames.fluid(data);
            }

            /** Bucket sounds; filling also goes through CustomFluid.getPickupSound. */
            @Override
            public @Nullable SoundEvent getSound(@NotNull SoundAction action) {
                if (action == SoundActions.BUCKET_EMPTY) {
                    return lavaLike() ? SoundEvents.BUCKET_EMPTY_LAVA : SoundEvents.BUCKET_EMPTY;
                }
                if (action == SoundActions.BUCKET_FILL) {
                    return lavaLike() ? SoundEvents.BUCKET_FILL_LAVA : SoundEvents.BUCKET_FILL;
                }
                return super.getSound(action);
            }

            /**
             * The swimming pose and sprint-swimming. Holding jump still rises
             * in any fluid on NeoForge; "sink" outweighs it in move().
             */
            @Override
            public boolean canSwim(@NotNull Entity entity) {
                return live().movement() == FluidBehavior.Movement.SWIM;
            }

            @Override
            public boolean canDrownIn(@NotNull LivingEntity entity) {
                return FluidPhysics.canDrown(live(), entity);
            }

            @Override
            public boolean canPushEntity(@NotNull Entity entity) {
                return live().pushesEntities();
            }

            @Override
            public boolean canExtinguish(@NotNull Entity entity) {
                return live().extinguishesFire();
            }

            /**
             * NeoForge multiplies the fall distance by this once a tick while
             * the entity is inside, so it returns whatever multiplier leaves
             * the fall distance FluidPhysics works out.
             */
            @Override
            public float getFallDistanceModifier(@NotNull Entity entity) {
                float before = (float) entity.fallDistance;
                if (before <= 0) return 1;
                float kept = FluidPhysics.fallDistanceKept(live().fallDamage(), entity,
                        state -> state.getFluidType() == this);
                return kept / before;
            }

            /**
             * Water's or lava's current, halved for living entities, because
             * NeoForge pushes them twice a tick in any fluid but water:
             * LivingEntity.checkFallDamage, which every move() runs, repeats
             * the current push whenever the entity is not in water, and
             * NeoForge's push covers every fluid type. Halved, the total
             * matches vanilla's, which is pushed once.
             */
            @Override
            public double motionScale(@NotNull Entity entity) {
                double scale = FluidPhysics.pushStrength(live(), entity);
                return entity instanceof LivingEntity ? scale / 2 : scale;
            }

            /**
             * Moves the entity itself in every fluid: NeoForge's own movement
             * is only for a "water-like" type, which would also count as water
             * for falls, splashes, breathing and mobs. Where the entity is in
             * water or lava too, theirs wins, as on Fabric.
             */
            @Override
            public boolean move(@NotNull LivingEntity entity, @NotNull Vec3 movementVector, double gravity) {
                if (entity.isInWater() || entity.isInLava()) return false;
                FluidBehavior.Movement movement = live().movement();
                if (movement == FluidBehavior.Movement.LAVA) {
                    FluidPhysics.moveLikeLava(entity, movementVector, gravity,
                            entity.getFluidTypeHeight(this));
                    return true;
                }
                if (movement == FluidBehavior.Movement.SINK) FluidPhysics.pullDown(entity);
                FluidPhysics.moveLikeWater(entity, movementVector, gravity,
                        ((LivingEntityInvoker) entity).customgear$getWaterSlowDown(),
                        (float) entity.getAttributeValue(NeoForgeMod.SWIM_SPEED));
                return true;
            }
        };
    }
}
