package com.github.arrivedbog593.customgear.fabric.mixin.client;

import com.github.arrivedbog593.customgear.fabric.FluidImmersion;
import com.github.arrivedbog593.customgear.fabric.client.BowLike;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Third person: a player holds the mod's loaded crossbows raised, as vanilla's (see BowLike). */
@Mixin(PlayerRenderer.class)
public abstract class PlayerRendererMixin {

    @WrapOperation(method = "getArmPose", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z"))
    private static boolean customgear$bowLike(ItemStack stack, Item item, Operation<Boolean> original) {
        return BowLike.is(stack, item, original.call(stack, item));
    }

    /** Drawn swimming, not crawling, in a "swim" mod fluid: the body follows where the player looks. */
    @WrapOperation(method = "setupRotations(Lnet/minecraft/client/player/AbstractClientPlayer;Lcom/mojang/blaze3d/vertex/PoseStack;FFFF)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/AbstractClientPlayer;isInWater()Z"))
    private boolean customgear$swimInModFluid(AbstractClientPlayer player, Operation<Boolean> original) {
        return original.call(player) || FluidImmersion.swimmable(player) != null;
    }
}
