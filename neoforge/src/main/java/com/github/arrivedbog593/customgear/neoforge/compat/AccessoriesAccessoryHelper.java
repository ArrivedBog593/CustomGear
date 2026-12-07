package com.github.arrivedbog593.customgear.neoforge.compat;

import com.github.arrivedbog593.customgear.items.containers.BackpackAnchor;
import com.github.arrivedbog593.customgear.items.containers.CustomBackpackItem;
import com.github.arrivedbog593.customgear.platform.services.IAccessoryHelper;
import io.wispforest.accessories.api.AccessoriesCapability;
import io.wispforest.accessories.api.AccessoriesContainer;
import io.wispforest.accessories.api.slot.ExtraSlotTypeProperties;
import io.wispforest.accessories.api.slot.NestedSlotReferenceImpl;
import io.wispforest.accessories.api.slot.SlotEntryReference;
import io.wispforest.accessories.api.slot.SlotType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/**
 * THE ONLY NEOFORGE CLASS THAT TOUCHES THE ACCESSORIES API.
 * <p>
 * Built only when Accessories is loaded (NeoForgeAccessoryHelper), so its
 * imports never resolve on an install without it. Its slot ids carry
 * {@link IAccessoryHelper#ACCESSORIES_PREFIX}, which is how the composite helper
 * and this class's own stackIn tell them from Curios ones.
 * <p>
 * The Fabric copy is the same class; the API and the mappings match.
 */
public final class AccessoriesAccessoryHelper implements IAccessoryHelper {

    /** The modifier this mod adds to a slot to reach a requested size. */
    private static final ResourceLocation MINIMUM =
            ResourceLocation.fromNamespaceAndPath("customgear", "slot_minimum");

    @Override
    public ItemStack stackIn(Player player, String slot, int index) {
        if (!slot.startsWith(ACCESSORIES_PREFIX)) return ItemStack.EMPTY;
        AccessoriesCapability capability = AccessoriesCapability.get(player);
        if (capability == null) return ItemStack.EMPTY;
        AccessoriesContainer container =
                capability.getContainers().get(slot.substring(ACCESSORIES_PREFIX.length()));
        if (container == null || index < 0 || index >= container.getSize()) return ItemStack.EMPTY;
        return container.getAccessories().getItem(index);
    }

    /**
     * Anchors, not stacks: the menu re-resolves the position every tick to
     * notice the backpack being taken off. An accessory nested inside another
     * one has no slot of its own to re-resolve, so those are skipped.
     */
    @Override
    // NestedSlotReferenceImpl is marked internal, but Accessories has no public way
    // to tell a nested slot apart; tested with beta.53 and beta.54.
    @SuppressWarnings("UnstableApiUsage")
    public List<BackpackAnchor> equippedBackpacks(Player player) {
        AccessoriesCapability capability = AccessoriesCapability.get(player);
        if (capability == null) return List.of();

        List<BackpackAnchor> found = new ArrayList<>();
        for (SlotEntryReference entry : capability.getEquipped(
                stack -> stack.getItem() instanceof CustomBackpackItem)) {
            if (entry.reference() instanceof NestedSlotReferenceImpl) continue;
            found.add(new BackpackAnchor.AccessorySlot(
                    ACCESSORIES_PREFIX + entry.reference().slotName(), entry.reference().slot()));
        }
        return found;
    }

    @Override
    public List<ItemStack> wornStacks(Player player, Predicate<ItemStack> filter) {
        AccessoriesCapability capability = AccessoriesCapability.get(player);
        if (capability == null) return List.of();

        List<ItemStack> found = new ArrayList<>();
        for (SlotEntryReference entry : capability.getEquipped(filter)) found.add(entry.stack());
        return found;
    }

    /**
     * WHY AT RUNTIME. Accessories does not keep the largest size declared for a
     * slot: each data file sets it or adds to it, so no file can say "at least
     * N" without lowering or overshooting another mod's number. Here the
     * player's real size is known: the size every other source gives is
     * worked out, and only what is missing is added.
     * <p>
     * NEVER TAKE THE MODIFIER OFF TO MEASURE. Accessories resizes a slot the
     * moment its size is read, and a shrink hands what no longer fits to the
     * player's inventory: removing ours and calling getSize() emptied the
     * extra ring slots on every login and reload. So the size without ours is
     * computed from the modifiers ({@link #sizeWithout}), and ours is only
     * swapped when its amount has to change, in one step.
     * <p>
     * PERSISTENT, so it is saved with the player and is back before the saved
     * items are put in their slots on login. Accessories also saves transient
     * modifiers ("cached"), but drops them on load for any slot an equipped
     * accessory changes the size of, and then the items in the extra slots
     * would come out. Still recomputed on login, respawn and every reload.
     */
    @Override
    // ExtraSlotTypeProperties is marked internal, but it is the only place that
    // says whether a slot may be resized; tested with beta.53 and beta.54.
    @SuppressWarnings("UnstableApiUsage")
    public void applySlotMinimums(Player player, Map<String, Integer> minimums) {
        AccessoriesCapability capability = AccessoriesCapability.get(player);
        if (capability == null) return;

        for (AccessoriesContainer container : capability.getContainers().values()) {
            Integer wanted = minimums.get(container.getSlotName());
            AttributeModifier ours = container.getModifiers().get(MINIMUM);
            if (wanted == null && ours == null) continue;
            if (container.slotType() == null) continue;
            if (!ExtraSlotTypeProperties.getProperty(container.getSlotName(), false).allowResizing()) continue;

            int missing = wanted == null ? 0 : wanted - sizeWithout(container, MINIMUM);
            if (ours != null && ours.amount() == missing) continue;

            if (ours != null) container.removeModifier(MINIMUM);
            if (missing > 0) {
                container.addPersistentModifier(new AttributeModifier(
                        MINIMUM, missing, AttributeModifier.Operation.ADD_VALUE));
            }
        }
    }

    /**
     * The size the slot would have without one modifier, by the same sum
     * Accessories does (AccessoriesContainerImpl.update): base plus
     * ADD_VALUE, plus base times each ADD_MULTIPLIED_BASE, times each
     * ADD_MULTIPLIED_TOTAL. Reading getSize() without the modifier would
     * resize the slot (see applySlotMinimums). Only for a slot that has a
     * type: the caller checks.
     */
    private static int sizeWithout(AccessoriesContainer container, ResourceLocation skip) {
        SlotType type = container.slotType();
        if (type == null) return container.getSize();
        double base = type.amount();
        double added = base;
        double multipliedBase = 0;
        double multipliedTotal = 1;
        for (AttributeModifier modifier : container.getModifiers().values()) {
            if (modifier.id().equals(skip)) continue;
            switch (modifier.operation()) {
                case ADD_VALUE -> added += modifier.amount();
                case ADD_MULTIPLIED_BASE -> multipliedBase += base * modifier.amount();
                case ADD_MULTIPLIED_TOTAL -> multipliedTotal *= modifier.amount();
            }
        }
        return (int) Math.round((added + multipliedBase) * multipliedTotal);
    }
}
