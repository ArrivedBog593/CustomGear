package com.github.arrivedbog593.customgear.neoforge.compat;

import com.github.arrivedbog593.customgear.platform.services.CompositeAccessoryHelper;
import com.github.arrivedbog593.customgear.platform.services.IAccessoryHelper;
import net.neoforged.fml.ModList;

import java.util.ArrayList;
import java.util.List;

/**
 * The accessory helper NeoForge loads (META-INF/services): Curios, Accessories,
 * or both.
 * <p>
 * With Accessories' compatibility layer installed, Curios' API is a view of
 * Accessories, so only Accessories is asked. Without it, the two are separate
 * inventories and both are.
 */
public final class NeoForgeAccessoryHelper extends CompositeAccessoryHelper {

    public NeoForgeAccessoryHelper() {
        super(helpers());
    }

    private static List<IAccessoryHelper> helpers() {
        ModList mods = ModList.get();
        boolean accessories = mods.isLoaded("accessories");
        boolean compatLayer = mods.isLoaded("accessories_compat_layer") || mods.isLoaded("cclayer");

        List<IAccessoryHelper> helpers = new ArrayList<>();
        if (accessories) {
            helpers.add(new AccessoriesAccessoryHelper());
            AccessoriesAnySlot.register(); // the generic slot's validator
        }
        // Answers as if absent when Curios is not installed (see the class).
        if (!accessories || !compatLayer) helpers.add(new CuriosAccessoryHelper());
        return helpers;
    }
}
