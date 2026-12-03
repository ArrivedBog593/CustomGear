package com.github.arrivedbog593.customgear.fabric;

import com.github.arrivedbog593.customgear.data.FluidBehavior;
import com.github.arrivedbog593.customgear.items.fluids.CustomFluid;
import com.github.arrivedbog593.customgear.items.fluids.FluidPhysics;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

/**
 * What an entity knows about the mod fluids around it on Fabric, which has
 * no FluidType to ask: filled every tick by EntityFluidMixin, the way vanilla
 * keeps its water and lava state, and read by the other fluid mixins.
 */
public interface FluidImmersion {

    /** The mod fluid the entity is deepest in, and how deep; null if none. */
    @Nullable
    FluidPhysics.Immersion customgear$immersion();

    /** The mod fluid over the entity's eyes; null if none. */
    @Nullable
    CustomFluid customgear$fluidAtEyes();

    @Nullable
    static FluidPhysics.Immersion of(Entity entity) {
        return ((FluidImmersion) entity).customgear$immersion();
    }

    /** The mod fluid the entity is in, if it can swim there ("movement": "swim"). */
    @Nullable
    static CustomFluid swimmable(Entity entity) {
        FluidPhysics.Immersion immersion = of(entity);
        if (immersion == null) return null;
        boolean swim = FluidPhysics.behaviorOf(immersion.fluid()).movement() == FluidBehavior.Movement.SWIM;
        return swim ? immersion.fluid() : null;
    }

    /** Whether a swimmable mod fluid also covers the entity's eyes. */
    static boolean underSwimmable(Entity entity) {
        CustomFluid fluid = swimmable(entity);
        return fluid != null && fluid == ((FluidImmersion) entity).customgear$fluidAtEyes();
    }
}
