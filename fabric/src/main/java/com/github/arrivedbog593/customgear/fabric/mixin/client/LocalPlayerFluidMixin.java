package com.github.arrivedbog593.customgear.fabric.mixin.client;

import com.github.arrivedbog593.customgear.fabric.FluidImmersion;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The player's own controls in a "swim" mod fluid, which the client decides
 * from its water checks: starting and keeping a sprint-swim, and sneaking to
 * go down. A swimmable mod fluid counts as water there, and one over the
 * eyes as being under water.
 */
@Mixin(LocalPlayer.class)
public abstract class LocalPlayerFluidMixin {

    @WrapOperation(method = "aiStep", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;isInWater()Z"))
    private boolean customgear$inSwimmableFluid(LocalPlayer self, Operation<Boolean> original) {
        return original.call(self) || FluidImmersion.swimmable(self) != null;
    }

    @WrapOperation(method = "aiStep", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;isUnderWater()Z"))
    private boolean customgear$underSwimmableFluid(LocalPlayer self, Operation<Boolean> original) {
        return original.call(self) || FluidImmersion.underSwimmable(self);
    }
}
