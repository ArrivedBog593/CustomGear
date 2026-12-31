package com.github.arrivedbog593.customgear.fabric.mixin;

import com.github.arrivedbog593.customgear.fabric.FluidImmersion;
import com.github.arrivedbog593.customgear.items.fluids.FluidPhysics;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Items float in the mod fluids as in water. Vanilla only asks its water and
 * lava; NeoForge asks the FluidType, whose default is water's movement.
 */
@Mixin(ItemEntity.class)
public abstract class ItemEntityFluidMixin {

    @Shadow
    private void setUnderwaterMovement() {
        throw new AssertionError();
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/item/ItemEntity;applyGravity()V"))
    private void customgear$floatInModFluid(ItemEntity self, Operation<Void> original) {
        FluidPhysics.Immersion immersion = FluidImmersion.of(self);
        if (immersion != null && immersion.height() > 0.1) {
            setUnderwaterMovement();
        } else {
            original.call(self);
        }
    }
}
