package com.github.arrivedbog593.customgear.mixin;

import com.github.arrivedbog593.customgear.data.GearData;
import com.github.arrivedbog593.customgear.items.weapons.CustomShieldItem;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.ShieldDecorationRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Lets this mod's shields take a banner in the crafting grid, as vanilla's
 * shield does. Vanilla's recipe (minecraft:crafting_special_shielddecoration)
 * asks for exactly Items.SHIELD, in matches and again in assemble; neither
 * loader changes that. Everything else stays vanilla's: one banner, one shield
 * with no patterns yet, and the result is the shield with the banner's
 * patterns and base color, which ShieldItemRenderer already draws. Only for a
 * shield whose definition says "accepts_banners": true (off by default, like
 * trimmable), read live so /customgear reload changes it.
 */
@Mixin(ShieldDecorationRecipe.class)
public abstract class ShieldDecorationRecipeMixin {

    @WrapOperation(
            method = {
                    "matches(Lnet/minecraft/world/item/crafting/CraftingInput;Lnet/minecraft/world/level/Level;)Z",
                    "assemble(Lnet/minecraft/world/item/crafting/CraftingInput;Lnet/minecraft/core/HolderLookup$Provider;)Lnet/minecraft/world/item/ItemStack;"
            },
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z"),
            require = 2)
    private boolean customgear$anyShield(ItemStack stack, Item item, Operation<Boolean> original) {
        return original.call(stack, item)
                || (item == Items.SHIELD && stack.getItem() instanceof CustomShieldItem shield
                        && customgear$acceptsBanners(shield));
    }

    @Unique
    private static boolean customgear$acceptsBanners(CustomShieldItem shield) {
        GearData data = shield.getGearData();
        return data != null && data.acceptsBanners;
    }
}
