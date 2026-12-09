package com.github.arrivedbog593.customgear.mixin;

import com.github.arrivedbog593.customgear.events.RecipePatchHandler;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeMap;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Applies recipe_patch to every recipe load, on both loaders: the recipes a
 * load read are handed over here before the manager keeps them, so the
 * recipe book, the stonecutter and the ingredient sets that
 * finalizeRecipeLoading builds from them afterwards already see the patch.
 * Patching any later (as before 1.21.2) would leave those stale.
 */
@Mixin(RecipeManager.class)
public abstract class RecipeManagerMixin {

    @Shadow
    @Final
    private HolderLookup.Provider registries;

    @ModifyVariable(method = "apply(Lnet/minecraft/world/item/crafting/RecipeMap;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V",
            at = @At("HEAD"), argsOnly = true)
    private RecipeMap customgear$patchRecipes(RecipeMap recipes) {
        return RecipePatchHandler.patch(recipes, registries);
    }
}
