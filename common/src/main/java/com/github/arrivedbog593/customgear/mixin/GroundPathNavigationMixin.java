package com.github.arrivedbog593.customgear.mixin;

import com.github.arrivedbog593.customgear.items.fluids.FluidPhysics;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * A walking mob follows its path while it is in a mod fluid, as it does in
 * water or lava. Vanilla only lets it on the ground or in those two, so one
 * afloat in a mod fluid never moved toward the shore. NeoForge does not patch
 * this either.
 */
@Mixin(GroundPathNavigation.class)
public abstract class GroundPathNavigationMixin extends PathNavigation {

    private GroundPathNavigationMixin(Mob mob, Level level) {
        super(mob, level);
    }

    @Inject(method = "canUpdatePath", at = @At("RETURN"), cancellable = true)
    private void customgear$pathInModFluid(CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() && FluidPhysics.isInModFluid(this.mob)) {
            cir.setReturnValue(true);
        }
    }
}
