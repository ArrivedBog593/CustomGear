package com.github.arrivedbog593.customgear.fabric.compat;

import com.github.arrivedbog593.customgear.items.containers.BackpackAnchor;
import com.github.arrivedbog593.customgear.items.containers.CustomBackpackItem;
import com.github.arrivedbog593.customgear.platform.services.IAccessoryHelper;
import dev.arakiel.curiosfabric.api.CuriosApi;
import dev.arakiel.curiosfabric.api.SlotResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * THE ONLY CLASS THAT TOUCHES THE CURIOS FABRIC API.
 * <p>
 * Curios Fabric is a port of Curios under names of its own: the same slots and
 * nearly the same API as on NeoForge, but another mod id, package and data
 * folders. Optional, so FabricAccessoryHelper only creates this when the mod
 * is loaded, and nothing else may refer to its API.
 * <p>
 * Unlike Curios on NeoForge, it needs no help to show a slot that a datapack
 * reload gives: it rebuilds each inventory before it syncs it.
 */
public final class CuriosFabricAccessoryHelper implements IAccessoryHelper {

    @Override
    public ItemStack stackIn(Player player, String slot, int index) {
        return CuriosApi.getCuriosInventory(player)
                .flatMap(inv -> inv.findCurio(slot, index))
                .map(SlotResult::stack)
                .orElse(ItemStack.EMPTY);
    }

    /** Anchors, not stacks: the menu asks for that position again every tick. */
    @Override
    public List<BackpackAnchor> equippedBackpacks(Player player) {
        List<BackpackAnchor> found = new ArrayList<>();
        CuriosApi.getCuriosInventory(player).ifPresent(inv -> {
            for (SlotResult result : inv.findCurios(
                    stack -> stack.getItem() instanceof CustomBackpackItem)) {
                found.add(new BackpackAnchor.AccessorySlot(
                        result.slotContext().identifier(), result.slotContext().index()));
            }
        });
        return found;
    }

    @Override
    public List<ItemStack> wornStacks(Player player, Predicate<ItemStack> filter) {
        List<ItemStack> found = new ArrayList<>();
        CuriosApi.getCuriosInventory(player).ifPresent(inv -> {
            for (SlotResult result : inv.findCurios(filter)) found.add(result.stack());
        });
        return found;
    }
}
