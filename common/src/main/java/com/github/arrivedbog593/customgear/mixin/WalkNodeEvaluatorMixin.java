package com.github.arrivedbog593.customgear.mixin;

import com.github.arrivedbog593.customgear.items.fluids.FluidPhysics;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Paths for a mob that floats treat a "swim" mod fluid as water: they start
 * at its surface and run along it, where the mob is, instead of along the
 * floor under it. That is what lets a mob afloat in water reach the shore;
 * without it, one in a mod fluid circled in place. Neither loader does this.
 */
@Mixin(WalkNodeEvaluator.class)
public abstract class WalkNodeEvaluatorMixin {

    @WrapOperation(method = "getStart", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Mob;isInWater()Z"))
    private boolean customgear$startAfloat(Mob mob, Operation<Boolean> original) {
        return original.call(mob) || FluidPhysics.isInSwimmableFluid(mob);
    }

    @WrapOperation(method = "getStart", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z"))
    private boolean customgear$startAtSurface(BlockState state, Block block, Operation<Boolean> original) {
        return original.call(state, block) || FluidPhysics.isSwimmable(state.getFluidState());
    }

    @WrapOperation(method = "getFloorLevel(Lnet/minecraft/core/BlockPos;)D", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/material/FluidState;is(Lnet/minecraft/tags/TagKey;)Z"))
    private boolean customgear$floorAtSurface(FluidState state, TagKey<Fluid> tag, Operation<Boolean> original) {
        return original.call(state, tag) || (tag == FluidTags.WATER && FluidPhysics.isSwimmable(state));
    }
}
