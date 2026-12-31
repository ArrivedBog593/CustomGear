package com.github.arrivedbog593.customgear.fabric.mixin;

import com.github.arrivedbog593.customgear.fabric.FluidImmersion;
import com.github.arrivedbog593.customgear.items.fluids.CustomFluid;
import com.github.arrivedbog593.customgear.items.fluids.FluidPhysics;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.FlyingAnimal;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * How living entities move, jump, breathe and land in the mod fluids on
 * Fabric, which vanilla only does for its water and lava tags. Each hook asks
 * the fluid's behavior through FluidPhysics, the same code NeoForge's
 * FluidType uses.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityFluidMixin {

    @Shadow
    protected abstract float getWaterSlowDown();

    @Shadow
    public abstract boolean isAffectedByFluids();

    /**
     * The "swim", "lava" or "sink" movement, in the place vanilla's travel
     * moves an entity through water or lava. Water and lava themselves keep
     * vanilla's own movement.
     */
    @Inject(method = "travel", at = @At("HEAD"), cancellable = true)
    private void customgear$moveInModFluid(Vec3 travelVector, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (!self.canSimulateMovement() || self.isInWater() || self.isInLava()
                || !isAffectedByFluids()) {
            return;
        }
        FluidPhysics.Immersion immersion = FluidImmersion.of(self);
        if (immersion == null) return;
        // The entity's own level, not something this method opens and must close.
        //noinspection resource
        FluidState feet = self.level().getFluidState(self.blockPosition());
        if (self.canStandOnFluid(feet)) return;
        double gravity = self.getGravity();
        if (self.getDeltaMovement().y <= 0.0 && self.hasEffect(MobEffects.SLOW_FALLING)) {
            gravity = Math.min(gravity, 0.01);
        }
        switch (FluidPhysics.behaviorOf(immersion.fluid()).movement()) {
            case SWIM -> FluidPhysics.moveLikeWater(self, travelVector, gravity, getWaterSlowDown(), 1.0F);
            case SINK -> {
                FluidPhysics.pullDown(self);
                FluidPhysics.moveLikeWater(self, travelVector, gravity, getWaterSlowDown(), 1.0F);
            }
            case LAVA -> FluidPhysics.moveLikeLava(self, travelVector, gravity, immersion.height());
        }
        self.calculateEntityAnimation(self instanceof FlyingAnimal);
        ci.cancel();
    }

    /**
     * Holding jump inside a mod fluid rises as in lava: vanilla's aiStep only
     * checks water and lava, so a mod fluid answers to its lava check, which
     * jumps from the floor where the fluid is shallow and rises 0.04 a tick
     * where it is not (as water does too). "sink" outweighs that rise.
     */
    @WrapOperation(method = "aiStep", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;isInLava()Z"))
    private boolean customgear$jumpInModFluid(LivingEntity self, Operation<Boolean> original) {
        return original.call(self) || FluidImmersion.of(self) != null;
    }

    @WrapOperation(method = "aiStep", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;getFluidHeight(Lnet/minecraft/tags/TagKey;)D"))
    private double customgear$modFluidHeight(LivingEntity self, TagKey<Fluid> tag, Operation<Double> original) {
        FluidPhysics.Immersion immersion = FluidImmersion.of(self);
        if (tag == FluidTags.LAVA && immersion != null && !self.isInLava()) {
            return immersion.height();
        }
        return original.call(self, tag);
    }

    /**
     * Losing air: vanilla's water check, also true under a mod fluid that
     * drowns. The checks after it (water breathing, creative) stay vanilla's.
     */
    @ModifyExpressionValue(method = "baseTick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;isEyeInFluid(Lnet/minecraft/tags/TagKey;)Z"))
    private boolean customgear$drownInModFluid(boolean underWater) {
        if (underWater) return true;
        LivingEntity self = (LivingEntity) (Object) this;
        CustomFluid fluid = ((FluidImmersion) self).customgear$fluidAtEyes();
        return fluid != null && FluidPhysics.canDrown(FluidPhysics.behaviorOf(fluid), self);
    }

    /** A fall that reaches a mod fluid's floor within one tick (see FluidPhysics). */
    @ModifyVariable(method = "causeFallDamage", at = @At("HEAD"), argsOnly = true, name = "fallDistance")
    private double customgear$landInModFluid(double fallDistance) {
        return FluidPhysics.fallDistanceOnLanding((LivingEntity) (Object) this, (float) fallDistance);
    }
}
