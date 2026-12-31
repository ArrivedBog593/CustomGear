package com.github.arrivedbog593.customgear.platform.services;

import com.github.arrivedbog593.customgear.items.containers.BackpackAnchor;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.function.Predicate;

/**
 * Accessory slots added by another mod (Curios on NeoForge, Trinkets and Curios
 * Fabric on Fabric), where a player can wear a backpack or an amulet. Every
 * method answers as if no such mod were installed when it is not, so callers
 * never check for it themselves.
 */
public interface IAccessoryHelper {

    /** The stack in one accessory slot, or EMPTY when it is gone or there is no accessory mod. */
    ItemStack stackIn(Player player, String slot, int index);

    /** Every worn accessory that is one of this mod's backpacks. */
    List<BackpackAnchor> equippedBackpacks(Player player);

    /** Every worn accessory stack that matches, in no particular order. */
    List<ItemStack> wornStacks(Player player, Predicate<ItemStack> filter);
}
