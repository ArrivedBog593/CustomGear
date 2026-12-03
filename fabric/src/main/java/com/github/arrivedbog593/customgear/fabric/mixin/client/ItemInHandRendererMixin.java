package com.github.arrivedbog593.customgear.fabric.mixin.client;

import com.github.arrivedbog593.customgear.fabric.client.BowLike;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * First person: the mod's crossbows charge and stay raised like vanilla's,
 * and drawing one of its bows or crossbows shows only that hand (see BowLike).
 */
@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {

    /** Which hands show, and whether a held crossbow is loaded. */
    @WrapOperation(method = {"evaluateWhichHandsToRender", "selectionUsingItemWhileHoldingBowLike",
            "isChargedCrossbow"},
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z"))
    private static boolean customgear$bowLikeHands(ItemStack stack, Item item, Operation<Boolean> original) {
        return BowLike.is(stack, item, original.call(stack, item));
    }

    /** The crossbow's own way of being held: charging, then raised. */
    @WrapOperation(method = "renderArmWithItem", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z"))
    private boolean customgear$bowLikeArm(ItemStack stack, Item item, Operation<Boolean> original) {
        return BowLike.is(stack, item, original.call(stack, item));
    }
}
