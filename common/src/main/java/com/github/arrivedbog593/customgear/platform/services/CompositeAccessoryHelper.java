package com.github.arrivedbog593.customgear.platform.services;

import com.github.arrivedbog593.customgear.items.containers.BackpackAnchor;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/**
 * Several accessory mods at once: Accessories next to Curios or Trinkets, or
 * Curios Fabric next to Trinkets.
 * <p>
 * Each loader builds one of these with the helpers that apply (see the loader's
 * own subclass). With Accessories' compatibility layer installed, Curios and
 * Trinkets are only views of Accessories and are left out, so nothing is seen
 * twice; without it they are separate inventories and all are asked.
 * <p>
 * Seeing the same stack twice would be harmless anyway: worn effects merge by
 * the highest level, and the first backpack anchor that opens wins.
 */
public class CompositeAccessoryHelper implements IAccessoryHelper {

    private final List<IAccessoryHelper> helpers;

    protected CompositeAccessoryHelper(List<IAccessoryHelper> helpers) {
        this.helpers = List.copyOf(helpers);
    }

    /**
     * Each helper answers only for the slot ids it hands out (an Accessories
     * one starts with {@link #ACCESSORIES_PREFIX}), and EMPTY for the rest.
     */
    @Override
    public ItemStack stackIn(Player player, String slot, int index) {
        for (IAccessoryHelper helper : helpers) {
            ItemStack stack = helper.stackIn(player, slot, index);
            if (!stack.isEmpty()) return stack;
        }
        return ItemStack.EMPTY;
    }

    @Override
    public List<BackpackAnchor> equippedBackpacks(Player player) {
        if (helpers.size() == 1) return helpers.getFirst().equippedBackpacks(player);
        List<BackpackAnchor> found = new ArrayList<>();
        for (IAccessoryHelper helper : helpers) found.addAll(helper.equippedBackpacks(player));
        return found;
    }

    @Override
    public List<ItemStack> wornStacks(Player player, Predicate<ItemStack> filter) {
        if (helpers.size() == 1) return helpers.getFirst().wornStacks(player, filter);
        List<ItemStack> found = new ArrayList<>();
        for (IAccessoryHelper helper : helpers) found.addAll(helper.wornStacks(player, filter));
        return found;
    }

    @Override
    public void applySlotMinimums(Player player, Map<String, Integer> minimums) {
        for (IAccessoryHelper helper : helpers) helper.applySlotMinimums(player, minimums);
    }
}
