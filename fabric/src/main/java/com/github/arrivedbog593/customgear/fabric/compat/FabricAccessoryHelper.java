package com.github.arrivedbog593.customgear.fabric.compat;

import com.github.arrivedbog593.customgear.platform.services.CompositeAccessoryHelper;
import com.github.arrivedbog593.customgear.platform.services.IAccessoryHelper;
import net.fabricmc.loader.api.FabricLoader;

import java.util.ArrayList;
import java.util.List;

/**
 * The accessory helper Fabric loads (META-INF/services): Trinkets, Curios
 * Fabric, or both, which are separate inventories. With Curios Fabric's own
 * Compat mod, Trinkets' API becomes a view of it, so only it is asked.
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
        List<IAccessoryHelper> helpers = new ArrayList<>();
        if (loader.isModLoaded("curiosfabric")) helpers.add(new CuriosFabricAccessoryHelper());
        if (loader.isModLoaded("trinkets")) {
            helpers.add(new TrinketsAccessoryHelper());
            // What the generic slot this mod creates on Trinkets validates with.
            TrinketsAnySlot.register();
        }
        return helpers;
    }
}
