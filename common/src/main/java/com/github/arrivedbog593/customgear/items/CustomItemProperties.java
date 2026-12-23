package com.github.arrivedbog593.customgear.items;

import com.github.arrivedbog593.customgear.Constants;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.NotNull;

/**
 * The properties every item of this mod starts from: with its id already set,
 * which an item needs before it is built ("Item id not set"), so it must match
 * the id the item is registered under.
 * <p>
 * TWO DIFFERENCES FROM VANILLA, so its own builders (sword, pickaxe, axe...,
 * humanoidArmor) can be used as they are:
 * <ul>
 *   <li>An enchantability of 0 adds no enchantable component, instead of
 *       throwing: a JSON may set enchantability 0, which means "not at the
 *       enchanting table", as it did before components.</li>
 *   <li>{@link #NO_REPAIR} adds no repairable component. The vanilla builders
 *       always ask for a repair tag; this mod's gear takes its material from
 *       the live definition instead (see {@link RepairMaterial}).</li>
 * </ul>
 */
public class CustomItemProperties extends Item.Properties {

    /** Hand this to a vanilla builder that asks for a repair tag: no repairable component. */
    public static final TagKey<Item> NO_REPAIR = TagKey.create(Registries.ITEM, Constants.id("no_repair"));

    private CustomItemProperties() {}

    /** Properties for the item registered as customgear:&lt;id&gt;. */
    public static Item.Properties of(String id) {
        return new CustomItemProperties().setId(ResourceKey.create(Registries.ITEM, Constants.id(id)));
    }

    @Override
    public Item.@NotNull Properties enchantable(int enchantmentValue) {
        return enchantmentValue > 0 ? super.enchantable(enchantmentValue) : this;
    }

    @Override
    public Item.@NotNull Properties repairable(@NotNull TagKey<Item> repairItems) {
        return NO_REPAIR.equals(repairItems) ? this : super.repairable(repairItems);
    }
}
