package com.github.arrivedbog593.customgear.fabric.compat;

import com.github.arrivedbog593.customgear.data.AccessorySlots;
import eu.pb4.trinkets.api.TrinketInventory;
import eu.pb4.trinkets.api.TrinketSlotAccess;
import eu.pb4.trinkets.api.TrinketsApi;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/**
 * THE GENERIC SLOT ON TRINKETS (trinket/trinket) TAKES WHAT ANY OTHER SLOT TAKES
 * ({@link AccessorySlots#ANY_SLOT}). Its tag already lists every other slot's
 * tag; this also asks each other slot's own validator, so an item a slot
 * accepts in code (Inmis' backpacks: "inmis:any_backpack" on chest/back) or by
 * its trinkets:equipment component fits too, as Curios' curio does.
 * <p>
 * Only touched when Trinkets is loaded (FabricAccessoryHelper).
 */
public final class TrinketsAnySlot {

    /** Set while the other slots are asked: one that asks the rest too would never end. */
    private static final ThreadLocal<Boolean> ASKING = ThreadLocal.withInitial(() -> false);

    private TrinketsAnySlot() {}

    public static void register() {
        TrinketsApi.registerTrinketPredicate(Identifier.parse(AccessorySlots.ANY_SLOT), TrinketsAnySlot::isValid);
    }

    private static boolean isValid(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) {
        if (stack.isEmpty() || entity == null || ASKING.get()) return false;
        String self = slot.slotType().getId();
        ASKING.set(true);
        try {
            for (TrinketInventory inventory : TrinketsApi.getAttachment(entity).getInventories().values()) {
                if (inventory.slotType().getId().equals(self)) continue;
                if (inventory.slotType().validatorCheck(stack, new TrinketSlotAccess(inventory, 0), entity)) {
                    return true;
                }
            }
            return false;
        } finally {
            ASKING.set(false);
        }
    }
}
