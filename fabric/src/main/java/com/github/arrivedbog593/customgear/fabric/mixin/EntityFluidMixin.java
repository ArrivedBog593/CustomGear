package com.github.arrivedbog593.customgear.fabric.mixin;

import com.github.arrivedbog593.customgear.fabric.FluidImmersion;
import com.github.arrivedbog593.customgear.items.fluids.CustomFluid;
import com.github.arrivedbog593.customgear.items.fluids.FluidPhysics;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.level.material.FluidState;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The mod fluids' state on every entity, worked out where vanilla works out
 * its water and lava, since Fabric has nothing like NeoForge's FluidType:
 * how deep the entity is and the current that pushes it, what covers its
 * eyes, the fall it keeps, and the swimming pose.
 */
@Mixin(Entity.class)
public abstract class EntityFluidMixin implements FluidImmersion {

    @Shadow
    public double fallDistance;

    @Unique
    private FluidPhysics.Immersion customgear$immersion;

    @Unique
    private CustomFluid customgear$fluidAtEyes;

    @Unique
    private boolean customgear$wasSwimming;

    @Unique
    private int customgear$lastScan = -1;

    @Override
    public @Nullable FluidPhysics.Immersion customgear$immersion() {
        return customgear$immersion;
    }

    @Override
    public @Nullable CustomFluid customgear$fluidAtEyes() {
        return customgear$fluidAtEyes;
    }

    /**
     * After vanilla's water and lava: depth, eyes, current, and the fall kept
     * this tick. Once a tick for a living entity: since 26.1 vanilla runs this
     * again from checkFallDamage on every move outside water, which would push
     * it twice.
     */
    @Inject(method = "updateFluidInteraction", at = @At("RETURN"))
    private void customgear$modFluids(CallbackInfoReturnable<Boolean> cir) {
        Entity self = (Entity) (Object) this;
        if (self instanceof LivingEntity) {
            if (customgear$lastScan == self.tickCount) return;
            customgear$lastScan = self.tickCount;
        }
        customgear$fluidAtEyes = FluidPhysics.fluidAtEyes(self);
        customgear$immersion = FluidPhysics.scanAndPush(self);
        if (customgear$immersion != null && fallDistance > 0 && !(self.getVehicle() instanceof AbstractBoat)) {
            CustomFluid fluid = customgear$immersion.fluid();
            fallDistance = FluidPhysics.fallDistanceKept(FluidPhysics.behaviorOf(fluid).fallDamage(),
                    self, (FluidState state) -> fluid.isSame(state.getType()));
        }
    }

    /**
     * Swimming in a "swim" mod fluid is not crawling, which would slow the
     * player down to sneaking speed.
     */
    @WrapOperation(method = "isVisuallyCrawling", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;isInWater()Z"))
    private boolean customgear$notCrawling(Entity self, Operation<Boolean> original) {
        return original.call(self) || FluidImmersion.swimmable(self) != null;
    }

    @Inject(method = "updateSwimming", at = @At("HEAD"))
    private void customgear$rememberSwimming(CallbackInfo ci) {
        customgear$wasSwimming = ((Entity) (Object) this).isSwimming();
    }

    /**
     * Vanilla's rule for water, in a "swim" mod fluid: keep swimming while
     * sprinting inside it, start only with the eyes under its surface.
     */
    @Inject(method = "updateSwimming", at = @At("TAIL"))
    private void customgear$swimInModFluid(CallbackInfo ci) {
        Entity self = (Entity) (Object) this;
        CustomFluid fluid = FluidImmersion.swimmable(self);
        if (fluid == null) return;
        boolean sprinting = self.isSprinting() && !self.isPassenger();
        if (customgear$wasSwimming) {
            self.setSwimming(sprinting);
        } else {
            // The entity's own level, not something this method opens and must close.
            //noinspection resource
            FluidState feet = self.level().getFluidState(self.blockPosition());
            self.setSwimming(sprinting && FluidImmersion.underSwimmable(self) && fluid.isSame(feet.getType()));
        }
    }
}
