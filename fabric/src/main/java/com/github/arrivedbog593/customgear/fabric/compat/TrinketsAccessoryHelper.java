package com.github.arrivedbog593.customgear.fabric.compat;

import com.github.arrivedbog593.customgear.items.containers.BackpackAnchor;
import com.github.arrivedbog593.customgear.items.containers.CustomBackpackItem;
import com.github.arrivedbog593.customgear.platform.services.IAccessoryHelper;
import eu.pb4.trinkets.api.TrinketInventory;
import eu.pb4.trinkets.api.TrinketSlotAccess;
import eu.pb4.trinkets.api.TrinketsApi;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * THE ONLY CLASS, WITH TrinketsAnySlot, THAT TOUCHES THE TRINKETS API.
 * <p>
 * Trinkets is an optional dependency, so FabricAccessoryHelper only creates
 * this when it is loaded, and nothing else may refer to its API. For 26.x that
 * is Trinkets Updated, which keeps the mod id "trinkets" as an alias and reads
 * the same data files.
 * <p>
 * Slots are addressed as Trinkets names them, group/slot ("chest/back"): the
 * anchors this hands out carry that id, and {@link #stackIn} reads it back.
 * Its cosmetic slots, new in Trinkets Updated, only change what is drawn, so
 * an item in one is not worn.
 */
public final class TrinketsAccessoryHelper implements IAccessoryHelper {

    @Override
    public ItemStack stackIn(Player player, String slot, int index) {
        TrinketInventory inventory = TrinketsApi.getAttachment(player).getInventory(slot);
        return inventory != null && index >= 0 && index < inventory.getContainerSize()
                ? inventory.getItem(index) : ItemStack.EMPTY;
    }

    /** Anchors, not stacks: the menu asks for that position again every tick. */
    @Override
    public List<BackpackAnchor> equippedBackpacks(Player player) {
        List<BackpackAnchor> found = new ArrayList<>();
        for (TrinketSlotAccess slot : worn(player, stack -> stack.getItem() instanceof CustomBackpackItem)) {
            found.add(new BackpackAnchor.AccessorySlot(slot.slotType().getId(), slot.index()));
        }
        return found;
    }

    @Override
    public List<ItemStack> wornStacks(Player player, Predicate<ItemStack> filter) {
        return worn(player, filter).stream().map(TrinketSlotAccess::get).toList();
    }

    private static List<TrinketSlotAccess> worn(Player player, Predicate<ItemStack> filter) {
        return TrinketsApi.getAttachment(player).equipped(filter, false).stream()
                .filter(slot -> !slot.cosmetic()).toList();
    }
}
