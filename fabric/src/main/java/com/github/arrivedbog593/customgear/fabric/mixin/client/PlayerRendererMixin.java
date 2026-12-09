package com.github.arrivedbog593.customgear.fabric.mixin.client;

import com.github.arrivedbog593.customgear.fabric.client.BowLike;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Third person: a player holds the mod's loaded crossbows raised, as vanilla's (see BowLike). */
@Mixin(AvatarRenderer.class)
public abstract class PlayerRendererMixin {

    // The overload that looks at one hand's item; AvatarRenderer (PlayerRenderer
    // before 1.21.9) has a second getArmPose that only calls this one.
    @WrapOperation(method = "getArmPose(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/client/model/HumanoidModel$ArmPose;",
            at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z"))
    private static boolean customgear$bowLike(ItemStack stack, Item item, Operation<Boolean> original) {
        return BowLike.is(stack, item, original.call(stack, item));
    }
}
