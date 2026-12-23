package com.github.arrivedbog593.customgear.items;

import com.github.arrivedbog593.customgear.data.GearData;
import com.github.arrivedbog593.customgear.registry.GearRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The anvil material of a gear definition ({@code repair_material}): an item id
 * or a "#tag". Read from the live definition (each item's isValidRepairItem), so a
 * /customgear reload changes it, and an item of another mod can be named even
 * though it is registered after this mod's gear.
 */
public final class RepairMaterial {

    private static final Logger LOGGER = LoggerFactory.getLogger("CustomGear");

    /** Ids already reported as missing: the anvil asks on every change. */
    private static final Set<ResourceLocation> REPORTED = ConcurrentHashMap.newKeySet();

    private RepairMaterial() {}

    /** Whether the gear's definition says this material repairs it. */
    public static boolean repairs(ItemStack gear, ItemStack material) {
        GearData data = GearRegistry.lookupGear(BuiltInRegistries.ITEM.getKey(gear.getItem()));
        if (data == null || data.repairMaterial == null) return false;

        boolean tag = data.repairMaterial.startsWith("#");
        ResourceLocation id = ResourceLocation.tryParse(tag ? data.repairMaterial.substring(1) : data.repairMaterial);
        if (id == null) return false; // GearParser already warned.
        if (tag) return material.is(TagKey.create(Registries.ITEM, id));

        if (!BuiltInRegistries.ITEM.containsKey(id)) {
            if (REPORTED.add(id)) {
                LOGGER.warn("[CustomGear] Gear '{}': the repair_material item '{}' does not exist.", data.id, id);
            }
            return false;
        }
        return BuiltInRegistries.ITEM.getKey(material.getItem()).equals(id);
    }
}
