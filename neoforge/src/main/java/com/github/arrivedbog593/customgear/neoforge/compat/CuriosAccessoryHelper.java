package com.github.arrivedbog593.customgear.neoforge.compat;

import com.github.arrivedbog593.customgear.items.containers.BackpackAnchor;
import com.github.arrivedbog593.customgear.items.containers.CustomBackpackItem;
import com.github.arrivedbog593.customgear.platform.services.IAccessoryHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * THE ONLY CLASS THAT TOUCHES THE CURIOS API.
 * <p>
 * Curios is an optional dependency, so every reference to it has to sit behind
 * a loaded check — and behind a class whose Curios code never runs when it is
 * absent. Everything else goes through IAccessoryHelper and stays free of the
 * import; a stray CuriosApi reference anywhere else would throw
 * NoClassDefFoundError the moment someone played without the mod.
 */
public final class CuriosAccessoryHelper implements IAccessoryHelper {

    private Boolean missing;

    private boolean isMissing() {
        if (missing == null) missing = !ModList.get().isLoaded("curios");
        return missing;
    }

    @Override
    public ItemStack stackIn(Player player, String slot, int index) {
        if (isMissing()) return ItemStack.EMPTY;
        return CuriosApi.getCuriosInventory(player)
                .flatMap(inv -> inv.findCurio(slot, index))
                .map(SlotResult::stack)
                .orElse(ItemStack.EMPTY);
    }

    /**
     * Returns anchors rather than stacks because the caller needs to remember
     * WHERE it found one: the menu re-resolves that position every tick to
     * notice the backpack being taken off.
     */
    @Override
    public List<BackpackAnchor> equippedBackpacks(Player player) {
        if (isMissing()) return List.of();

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

    /**
     * Lets one datapack reload show a slot the reload just gave the player.
     * Call it in OnDatapackSyncEvent, BEFORE Curios' own handler.
     * <p>
     * WHY. On that event Curios, for each player, takes their inventory,
     * marks it to be rebuilt from the new slot list (readTag only sets a
     * flag) and, on the same object, sends the client the slots it still has.
     * The rebuild happens the next time anything asks for the inventory, so
     * the client is shown the old slots and only sees the new one after a
     * second reload, which sends the rebuilt inventory. Curios 9.5.1.
     * <p>
     * HOW. Marking each inventory here, first, makes the inventory Curios asks
     * for in its handler a fresh one that rebuilds as it is created, keeping
     * the items (the same path Curios takes itself), so what it sends is
     * already the new set. When the slots did not change, it is only the same
     * rebuild Curios would have done a moment later.
     */
    public static void beforeCuriosDatapackSync(List<? extends Player> players) {
        if (!ModList.get().isLoaded("curios")) return;
        for (Player player : players) {
            CuriosApi.getCuriosInventory(player).ifPresent(inv -> inv.readTag(inv.writeTag()));
        }
    }

    @Override
    public List<ItemStack> wornStacks(Player player, Predicate<ItemStack> filter) {
        if (isMissing()) return List.of();

        List<ItemStack> found = new ArrayList<>();
        CuriosApi.getCuriosInventory(player).ifPresent(inv -> {
            for (SlotResult result : inv.findCurios(filter)) {
                found.add(result.stack());
            }
        });
        return found;
    }
}
