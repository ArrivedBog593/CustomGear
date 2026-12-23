package com.github.arrivedbog593.customgear.mixin;

import com.github.arrivedbog593.customgear.items.DynamicDurability;
import com.github.arrivedbog593.customgear.items.RepairMaterial;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Lets {@link DynamicDurability} items answer for their own max damage and
 * for what repairs them at an anvil, the same way on every loader.
 */
@Mixin(ItemStack.class)
public abstract class ItemStackMixin {

    @Inject(method = "getMaxDamage", at = @At("HEAD"), cancellable = true)
    private void customgear$dynamicMaxDamage(CallbackInfoReturnable<Integer> cir) {
        ItemStack self = (ItemStack) (Object) this;
        if (self.getItem() instanceof DynamicDurability item) {
            int max = item.dynamicMaxDamage(self);
            if (max > 0) cir.setReturnValue(max);
        }
    }

    @Inject(method = "isValidRepairItem", at = @At("HEAD"), cancellable = true)
    private void customgear$repairMaterial(ItemStack material, CallbackInfoReturnable<Boolean> cir) {
        ItemStack self = (ItemStack) (Object) this;
        if (self.getItem() instanceof DynamicDurability && RepairMaterial.repairs(self, material)) {
            cir.setReturnValue(true);
        }
    }
}
