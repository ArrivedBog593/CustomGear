package com.github.arrivedbog593.customgear.neoforge.compat;

import com.github.arrivedbog593.customgear.data.AccessorySlots;
import io.wispforest.accessories.api.AccessoriesAPI;
import io.wispforest.accessories.api.slot.EntityBasedPredicate;
import io.wispforest.accessories.api.slot.SlotType;
import io.wispforest.accessories.api.slot.UniqueSlotHandling;
import io.wispforest.accessories.data.EntitySlotLoader;
import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;

/**
 * THE GENERIC SLOT ON ACCESSORIES TAKES WHAT ANY OTHER SLOT TAKES
 * ({@link AccessorySlots#ANY_SLOT}). Its tag already lists every other slot's
 * tag; this also asks each other slot's validators, so an item a slot accepts
 * in code (a Trinkets predicate the compatibility layer carried over, as
 * Inmis' backpacks) fits too, as Curios' curio does.
 * <p>
 * Only the slots the entity has: a mod can define slots no player gets
 * (Accessorify's arrow, elytra, shulker... until enabled), and an item for
 * those must not fit the generic slot.
 * <p>
 * Only touched when Accessories is loaded (see the loader's composite helper).
 */
public final class AccessoriesAnySlot implements EntityBasedPredicate {

    private static final ResourceLocation ID = ResourceLocation.parse(AccessorySlots.ANY_SLOT);

    /** Once: the helper that calls this can be built more than once. */
    private static boolean registered;

    private AccessoriesAnySlot() {}

    public static synchronized void register() {
        if (registered) return;
        registered = true;
        AccessoriesAPI.registerPredicate(ID, new AccessoriesAnySlot());
    }

    @Override
    public TriState isValid(Level level, @Nullable LivingEntity entity, SlotType slot, int index, ItemStack stack) {
        if (level == null || stack.isEmpty()) return TriState.DEFAULT;
        // No entity (a tooltip, say): the slots a player has, which is who
        // gets the generic slot.
        Collection<SlotType> slots = entity != null
                ? EntitySlotLoader.getEntitySlots(entity).values()
                : EntitySlotLoader.getEntitySlots(level, EntityType.PLAYER).values();
        for (SlotType other : slots) {
            // Not itself, nor another slot that asks the rest (no loops), nor a
            // unique slot: those belong to one mod for one use, like the
            // cosmetic armor slots Accessories gives (accessories:head, :feet...),
            // which take any armor piece.
            if (other.name().equals(slot.name()) || other.validators().contains(ID)
                    || UniqueSlotHandling.isUniqueSlot(other.name())) continue;
            boolean fits = entity != null
                    ? AccessoriesAPI.getPredicateResults(other.validators(), level, entity, other, 0, stack)
                    : AccessoriesAPI.getPredicateResults(other.validators(), level, other, 0, stack);
            if (fits) return TriState.TRUE;
        }
        return TriState.DEFAULT;
    }
}
