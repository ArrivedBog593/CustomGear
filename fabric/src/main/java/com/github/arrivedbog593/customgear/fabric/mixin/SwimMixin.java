package com.github.arrivedbog593.customgear.fabric.mixin;

import com.github.arrivedbog593.customgear.fabric.FluidImmersion;
import com.github.arrivedbog593.customgear.items.fluids.FluidPhysics;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.behavior.Swim;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * FloatGoalMixin for mobs run by a brain instead of goals (villagers, piglins,
 * axolotls…): their Swim behavior keeps them afloat in a "swim" mod fluid as
 * in water. NeoForge patches Swim the same way through FluidType.canSwim.
 */
@Mixin(Swim.class)
public abstract class SwimMixin {

    @Inject(method = "shouldSwim", at = @At("RETURN"), cancellable = true)
    private static void customgear$swimInModFluid(Mob mob, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() || FluidImmersion.swimmable(mob) == null) return;
        FluidPhysics.Immersion immersion = FluidImmersion.of(mob);
        if (immersion != null && immersion.height() > mob.getFluidJumpThreshold()) {
            cir.setReturnValue(true);
        }
    }
}
