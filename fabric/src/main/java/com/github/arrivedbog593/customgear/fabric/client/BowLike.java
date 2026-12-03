package com.github.arrivedbog593.customgear.fabric.client;

import com.github.arrivedbog593.customgear.items.weapons.CustomBowItem;
import com.github.arrivedbog593.customgear.items.weapons.CustomCrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Vanilla draws a bow or crossbow in the hand by asking for Items.BOW and
 * Items.CROSSBOW themselves: the crossbow's first-person charge, its raised
 * pose once loaded, and which hands show while one is drawn. NeoForge's
 * patches ask for any bow or crossbow there; on Fabric the client mixins
 * route those checks here, so the mod's bows and crossbows count as well.
 */
public final class BowLike {

    private BowLike() {}

    /** Whether the stack is the vanilla item asked for, or the mod's own kind of it. */
    public static boolean is(ItemStack stack, Item item, boolean vanillaAnswer) {
        if (vanillaAnswer) return true;
        if (item == Items.CROSSBOW) return stack.getItem() instanceof CustomCrossbowItem;
        if (item == Items.BOW) return stack.getItem() instanceof CustomBowItem;
        return false;
    }
}
