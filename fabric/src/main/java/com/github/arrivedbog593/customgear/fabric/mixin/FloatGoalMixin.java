package com.github.arrivedbog593.customgear.fabric.mixin;

import com.github.arrivedbog593.customgear.fabric.FluidImmersion;
import com.github.arrivedbog593.customgear.items.fluids.FluidPhysics;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Mobs keep afloat in a "swim" mod fluid as they do in water, instead of
 * walking the floor until they drown. In "lava" and "sink" fluids they do
 * not, as on NeoForge, where the same answer comes from FluidType.canSwim.
 */
@Mixin(FloatGoal.class)
public abstract class FloatGoalMixin {

    @Shadow
    @Final
    private Mob mob;

    @Inject(method = "canUse", at = @At("RETURN"), cancellable = true)
    private void customgear$floatInModFluid(CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() || FluidImmersion.swimmable(mob) == null) return;
        FluidPhysics.Immersion immersion = FluidImmersion.of(mob);
        if (immersion != null && immersion.height() > mob.getFluidJumpThreshold()) {
            cir.setReturnValue(true);
        }
    }
}
