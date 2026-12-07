package com.github.arrivedbog593.customgear.fabric.compat;

import com.github.arrivedbog593.customgear.data.AccessorySlots;
import dev.emi.trinkets.api.SlotReference;
import dev.emi.trinkets.api.SlotType;
import dev.emi.trinkets.api.TrinketComponent;
import dev.emi.trinkets.api.TrinketInventory;
import dev.emi.trinkets.api.TrinketsApi;
import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.util.Map;
import java.util.Optional;

/**
 * THE GENERIC SLOT ON TRINKETS (trinket/trinket) TAKES WHAT ANY OTHER SLOT TAKES
 * ({@link AccessorySlots#ANY_SLOT}). Its tag already lists every other slot's
 * tag; this also asks each other slot's validator predicates, so an item a
 * slot accepts in code (Inmis' backpacks: "inmis:any_backpack" on chest/back)
 * fits too, as Curios' curio does.
 * <p>
 * Only touched when Trinkets is loaded (TrinketsAccessoryHelper).
 */
public final class TrinketsAnySlot {

    private static final ResourceLocation ID = ResourceLocation.parse(AccessorySlots.ANY_SLOT);

    private TrinketsAnySlot() {}

    /** Once: the helper that calls this can be built more than once. */
    private static boolean registered;

    public static synchronized void register() {
        if (registered) return;
        registered = true;
        TrinketsApi.registerTrinketPredicate(ID, TrinketsAnySlot::isValid);
    }

    private static TriState isValid(ItemStack stack, SlotReference slot, LivingEntity entity) {
        if (stack.isEmpty() || entity == null) return TriState.DEFAULT;
        Optional<TrinketComponent> component = TrinketsApi.getTrinketComponent(entity);
        if (component.isEmpty()) return TriState.DEFAULT;
        String self = slot.inventory().getSlotType().getId();
        for (Map<String, TrinketInventory> group : component.get().getInventory().values()) {
            for (TrinketInventory inventory : group.values()) {
                SlotType type = inventory.getSlotType();
                // Not itself, nor another slot that asks the rest (no loops).
                if (type.getId().equals(self) || type.getValidatorPredicates().contains(ID)) continue;
                if (TrinketsApi.evaluatePredicateSet(type.getValidatorPredicates(), stack,
                        new SlotReference(inventory, 0), entity)) {
                    return TriState.TRUE;
                }
            }
        }
        return TriState.DEFAULT;
    }
}
