package com.github.arrivedbog593.customgear.neoforge.compat;

import com.github.arrivedbog593.customgear.items.containers.BackpackAnchor;
import com.github.arrivedbog593.customgear.items.containers.CustomBackpackItem;
import com.github.arrivedbog593.customgear.platform.services.IAccessoryHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

    private static final Logger LOGGER = LoggerFactory.getLogger("CustomGear");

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
     * Gives Curios its slots back after a datapack reload. Call it in
     * OnDatapackSyncEvent, BEFORE Curios' own handler.
     * <p>
     * WHY. Curios 14.0.0 reads its slot files on every reload, but only turns
     * them into slots (populateData) when the server starts. So any reload,
     * a plain /reload included, leaves it with no slots at all, and its
     * handler then takes every slot away from every player until the world is
     * opened again.
     * <p>
     * HOW. Makes the call Curios is missing. It is not in its API, hence the
     * reflection. ONLY FOR 14.0.0: populateData empties what it read, so once
     * Curios makes the call itself, a second one would leave no slots again.
     */
    public static void beforeCuriosDatapackSync() {
        boolean affected = ModList.get().getModContainerById("curios")
                .map(mod -> mod.getModInfo().getVersion().toString())
                .filter(version -> version.equals("14.0.0") || version.startsWith("14.0.0+"))
                .isPresent();
        if (!affected) return;
        try {
            Class<?> resources = Class.forName("top.theillusivec4.curios.common.data.CuriosSlotResources");
            Object server = resources.getField("SERVER").get(null);
            resources.getMethod("populateData").invoke(server);
        } catch (ReflectiveOperationException e) {
            LOGGER.error("[CustomGear] Could not reload the Curios slots. "
                    + "They come back when the world is opened again.", e);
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
