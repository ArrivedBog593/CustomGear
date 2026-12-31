package com.github.arrivedbog593.customgear.platform.services;

import com.github.arrivedbog593.customgear.items.containers.BackpackAnchor;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/**
 * Accessory slots added by another mod (Curios on NeoForge, Trinkets and Curios
 * Fabric on Fabric, Accessories on both), where a player can wear a backpack or an
 * amulet. Every method answers as if no such mod were installed when it is
 * not, so callers never check for it themselves.
 */
public interface IAccessoryHelper {

    /**
     * Starts the slot id of an anchor in an Accessories slot, so a helper that
     * serves several mods knows which one to ask. A character no mod uses in
     * a slot name: Accessories' own can hold ':' and Trinkets' a '/'.
     */
    String ACCESSORIES_PREFIX = "accessories|";

    /** The stack in one accessory slot, or EMPTY when it is gone or there is no accessory mod. */
    ItemStack stackIn(Player player, String slot, int index);

    /** Every worn accessory that is one of this mod's backpacks. */
    List<BackpackAnchor> equippedBackpacks(Player player);

    /** Every worn accessory stack that matches, in no particular order. */
    List<ItemStack> wornStacks(Player player, Predicate<ItemStack> filter);

    /**
     * Gives the player at least this many of each slot (slot name → count),
     * on a mod where sizes cannot be asked for in data the way this mod
     * needs. Only Accessories: Curios and Trinkets keep the largest size
     * any pack declares, so the data files already do it.
     */
    default void applySlotMinimums(Player player, Map<String, Integer> minimums) {}
}
