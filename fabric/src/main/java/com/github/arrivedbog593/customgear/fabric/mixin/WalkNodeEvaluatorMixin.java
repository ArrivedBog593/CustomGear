package com.github.arrivedbog593.customgear.fabric.mixin;

import com.github.arrivedbog593.customgear.items.fluids.CustomFluid;
import com.github.arrivedbog593.customgear.items.fluids.FluidPhysics;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * How mobs see a mod fluid when they plan a path: as lava, which they keep
 * out of, if it burns, and as water otherwise. Vanilla only knows its own
 * two tags and would take a mod fluid for open ground; NeoForge reads the
 * FluidType's path type, set the same way.
 */
@Mixin(WalkNodeEvaluator.class)
public abstract class WalkNodeEvaluatorMixin {

    @Inject(method = "getPathTypeFromState", at = @At("HEAD"), cancellable = true)
    private static void customgear$modFluidPathType(BlockGetter level, BlockPos pos,
                                                    CallbackInfoReturnable<PathType> cir) {
        FluidState state = level.getFluidState(pos);
        if (state.getType() instanceof CustomFluid fluid) {
            cir.setReturnValue(FluidPhysics.behaviorOf(fluid).burnsEntities() ? PathType.LAVA : PathType.WATER);
        }
    }
}
