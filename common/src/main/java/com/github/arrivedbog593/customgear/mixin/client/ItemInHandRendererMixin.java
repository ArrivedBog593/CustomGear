package com.github.arrivedbog593.customgear.mixin.client;

import com.github.arrivedbog593.customgear.client.BowLike;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * First person: which hands show while one of the mod's bows or crossbows is
 * drawn, and whether a held crossbow is loaded (see BowLike).
 */
@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {

    @WrapOperation(method = {"evaluateWhichHandsToRender", "selectionUsingItemWhileHoldingBowLike",
            "isChargedCrossbow"},
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/item/ItemStack;is(Ljava/lang/Object;)Z"))
    private static boolean customgear$bowLikeHands(ItemStack stack, Object item, Operation<Boolean> original) {
        return BowLike.is(stack, item, original.call(stack, item));
    }
}
