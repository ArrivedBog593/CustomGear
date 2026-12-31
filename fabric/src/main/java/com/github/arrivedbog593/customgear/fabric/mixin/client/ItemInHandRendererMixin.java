package com.github.arrivedbog593.customgear.fabric.mixin.client;

import com.github.arrivedbog593.customgear.client.BowLike;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * First person: the mod's crossbows charge and stay raised like vanilla's.
 * NeoForge's patch already does this one for any crossbow; the rest is in
 * common's mixin of the same name.
 */
@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {

    @WrapOperation(method = "renderArmWithItem", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;is(Ljava/lang/Object;)Z"))
    private boolean customgear$bowLikeArm(ItemStack stack, Object item, Operation<Boolean> original) {
        return BowLike.is(stack, item, original.call(stack, item));
    }
}
