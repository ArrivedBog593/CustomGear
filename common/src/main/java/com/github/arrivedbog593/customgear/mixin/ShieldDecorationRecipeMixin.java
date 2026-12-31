package com.github.arrivedbog593.customgear.mixin;

import com.github.arrivedbog593.customgear.data.GearData;
import com.github.arrivedbog593.customgear.items.weapons.CustomShieldItem;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShieldDecorationRecipe;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Lets this mod's shields take a banner in the crafting grid, as vanilla's
 * shield does. Vanilla's recipe (minecraft:shield_decoration) names the shield
 * it takes and the one it gives, both minecraft:shield since 26.1. A recipe
 * that takes the vanilla shield also takes the mod's, and gives that same
 * shield back. Everything else stays vanilla's: one banner, one shield with no
 * patterns yet, and the result has the banner's patterns and base color, which
 * ShieldItemRenderer already draws. Only for a shield whose definition says
 * "accepts_banners": true (off by default, like trimmable), read live so
 * /customgear reload changes it.
 */
@Mixin(ShieldDecorationRecipe.class)
public abstract class ShieldDecorationRecipeMixin {

    @Shadow
    @Final
    private Ingredient target;

    @WrapOperation(
            method = {
                    "matches(Lnet/minecraft/world/item/crafting/CraftingInput;Lnet/minecraft/world/level/Level;)Z",
                    "assemble(Lnet/minecraft/world/item/crafting/CraftingInput;)Lnet/minecraft/world/item/ItemStack;"
            },
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/item/crafting/Ingredient;test(Lnet/minecraft/world/item/ItemStack;)Z"),
            require = 4)
    private boolean customgear$anyShield(Ingredient asked, ItemStack stack, Operation<Boolean> original) {
        return original.call(asked, stack) || (asked == target && customgear$standsForShield(stack));
    }

    @WrapOperation(
            method = "assemble(Lnet/minecraft/world/item/crafting/CraftingInput;)Lnet/minecraft/world/item/ItemStack;",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/item/crafting/TransmuteRecipe;createWithOriginalComponents(Lnet/minecraft/world/item/ItemStackTemplate;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack customgear$sameShield(ItemStackTemplate result, ItemStack shield,
                                            Operation<ItemStack> original) {
        return customgear$standsForShield(shield)
                ? shield.copyWithCount(result.count())
                : original.call(result, shield);
    }

    /** One of the mod's shields that takes banners, where the recipe asks for vanilla's and not for it. */
    @Unique
    private boolean customgear$standsForShield(ItemStack stack) {
        if (!(stack.getItem() instanceof CustomShieldItem shield)) return false;
        GearData data = shield.getGearData();
        return data != null && data.acceptsBanners
                && !target.test(stack) && target.test(Items.SHIELD.getDefaultInstance());
    }
}
