package com.github.arrivedbog593.customgear.fabric.compat;

import com.github.arrivedbog593.customgear.platform.services.CompositeAccessoryHelper;
import com.github.arrivedbog593.customgear.platform.services.IAccessoryHelper;
import net.fabricmc.loader.api.FabricLoader;

import java.util.ArrayList;
import java.util.List;

/**
 * The accessory helper Fabric loads (META-INF/services): Trinkets, Curios
 * Fabric, Accessories, or several of them.
 * <p>
 * With Accessories' compatibility layer installed (Better MC, for one),
 * Trinkets' API is a view of Accessories, so only Accessories is asked.
 * Without it, the two are separate inventories and both are. Curios Fabric is
 * one more, unless its own Compat mod is there: then it takes the place of the
 * other two, whose APIs become views of it, and only it is asked.
 */
public final class FabricAccessoryHelper extends CompositeAccessoryHelper {

    public FabricAccessoryHelper() {
        super(helpers());
    }

    private static List<IAccessoryHelper> helpers() {
        FabricLoader loader = FabricLoader.getInstance();
        if (loader.isModLoaded("curiosfabric") && loader.isModLoaded("curiosfabric-compat")) {
            return List.of(new CuriosFabricAccessoryHelper());
        }
        boolean accessories = loader.isModLoaded("accessories");
        boolean compatLayer = loader.isModLoaded("accessories_compat_layer") || loader.isModLoaded("tclayer");

        List<IAccessoryHelper> helpers = new ArrayList<>();
        if (accessories) {
            helpers.add(new AccessoriesAccessoryHelper());
            AccessoriesAnySlot.register(); // the generic slot's validator
        }
        if (loader.isModLoaded("curiosfabric")) helpers.add(new CuriosFabricAccessoryHelper());
        // Answers as if absent when Trinkets is not installed (see the class).
        if (!accessories || !compatLayer) helpers.add(new TrinketsAccessoryHelper());
        // What the generic slot this mod creates on Trinkets validates with.
        // Not with the compatibility layer: no trinket/trinket is created then
        // (AccessorySlotLoader), and the layer copies every Trinkets predicate
        // into Accessories under the same id, clashing with AccessoriesAnySlot.
        if (loader.isModLoaded("trinkets") && !compatLayer) TrinketsAnySlot.register();
        return helpers;
    }
}
