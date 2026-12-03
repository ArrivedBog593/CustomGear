package com.github.arrivedbog593.customgear.mixin;

import com.github.arrivedbog593.customgear.items.fluids.FluidPhysics;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * A mob that wanders but avoids water (cows, pigs and most land animals)
 * heads for land when it is in a mod fluid, as it does in water, instead of
 * picking its next spot anywhere, the fluid included.
 */
@Mixin(WaterAvoidingRandomStrollGoal.class)
public abstract class WaterAvoidingRandomStrollGoalMixin extends RandomStrollGoal {

    private WaterAvoidingRandomStrollGoalMixin(PathfinderMob mob, double speedModifier) {
        super(mob, speedModifier);
    }

    @Inject(method = "getPosition", at = @At("HEAD"), cancellable = true)
    private void customgear$leaveModFluid(CallbackInfoReturnable<Vec3> cir) {
        if (this.mob.isInWaterOrBubble() || !FluidPhysics.isInModFluid(this.mob)) return;
        Vec3 land = LandRandomPos.getPos(this.mob, 15, 7);
        if (land != null) cir.setReturnValue(land);
    }
}
