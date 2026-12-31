package com.github.arrivedbog593.customgear.platform.services;

import com.github.arrivedbog593.customgear.items.containers.BackpackAnchor;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * Several accessory mods at once: Curios Fabric next to Trinkets. The loader
 * builds one of these with the helpers that apply (see its own subclass); they
 * are separate inventories, so all are asked.
 * <p>
 * Seeing the same stack twice would be harmless anyway: worn effects merge by
 * the highest level, and the first backpack anchor that opens wins.
 */
public class CompositeAccessoryHelper implements IAccessoryHelper {

    private final List<IAccessoryHelper> helpers;

    protected CompositeAccessoryHelper(List<IAccessoryHelper> helpers) {
        this.helpers = List.copyOf(helpers);
    }

    /** Each helper answers only for the slot ids it hands out, and EMPTY for the rest. */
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
}
