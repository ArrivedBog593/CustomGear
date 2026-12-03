package com.github.arrivedbog593.customgear.mixin;

import com.github.arrivedbog593.customgear.items.fluids.FluidPhysics;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * A walking mob in a mod fluid finds its way out as it does from water.
 * Neither loader does this: NeoForge's patches leave these water checks as
 * they are.
 */
@Mixin(GroundPathNavigation.class)
public abstract class GroundPathNavigationMixin extends PathNavigation {

    private GroundPathNavigationMixin(Mob mob, Level level) {
        super(mob, level);
    }

    /**
     * Vanilla only lets a walking mob follow its path on the ground or in
     * water or lava, so one afloat in a mod fluid never moved.
     */
    @Inject(method = "canUpdatePath", at = @At("RETURN"), cancellable = true)
    private void customgear$pathInModFluid(CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() && FluidPhysics.isInModFluid(this.mob)) {
            cir.setReturnValue(true);
        }
    }

    /**
     * A mob afloat in water is measured from the water's surface, not from
     * where it bobs. The same in a "swim" mod fluid, or it aims below itself.
     */
    @WrapOperation(method = "getSurfaceY", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Mob;isInWater()Z"))
    private boolean customgear$afloatInSwimFluid(Mob mob, Operation<Boolean> original) {
        return original.call(mob) || FluidPhysics.isInSwimmableFluid(mob);
    }

    @WrapOperation(method = "getSurfaceY", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z"))
    private boolean customgear$swimFluidBlock(BlockState state, Block block, Operation<Boolean> original) {
        return original.call(state, block) || FluidPhysics.isSwimmable(state.getFluidState());
    }
}
