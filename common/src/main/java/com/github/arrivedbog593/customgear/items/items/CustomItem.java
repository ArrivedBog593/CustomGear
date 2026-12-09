package com.github.arrivedbog593.customgear.items.items;

import com.github.arrivedbog593.customgear.data.ItemData;
import com.github.arrivedbog593.customgear.items.CustomItemProperties;
import com.github.arrivedbog593.customgear.registry.ItemRegistry;
import com.github.arrivedbog593.customgear.util.GearLookup;
import com.github.arrivedbog593.customgear.util.TooltipHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Generic item built from an ItemData JSON.
 * Items do not emit light in vanilla.
 * <p>
 * JSON properties:
 *  - texture / model → assets
 *  - names → translatable name
 */
public class CustomItem extends Item {

    private final ItemData itemData;

    public CustomItem(ItemData data) {
        super(buildProps(data));
        this.itemData = data;
    }

    private static Item.Properties buildProps(ItemData data) {
        Item.Properties p = CustomItemProperties.of(data.id).stacksTo(data.effectiveMaxStackSize());
        return data.fireResistant ? p.fireResistant() : p;
    }

    @Override
    public @NotNull Component getName(@NotNull ItemStack stack) {
        return Component.literal(resolveName(liveData(this, itemData)));
    }

    /**
     * The item's data as of the last /customgear reload, or what it was
     * registered with when the reload has not seen it. The name and tooltip
     * read this: the copy kept in the item is the one from startup, so reading
     * it showed the old name forever after a reload.
     */
    public static ItemData liveData(Item item, ItemData registered) {
        ItemData live = ItemRegistry.ITEM_MAP.get(BuiltInRegistries.ITEM.getKey(item));
        return live != null ? live : registered;
    }

    public static String resolveName(ItemData data) {
        if (data.names == null || data.names.isEmpty()) return data.id;
        String lang = GearLookup.getCurrentLang();
        return data.names.getOrDefault(lang,
                data.names.getOrDefault("en_us", data.id));
    }

    @Override
    @SuppressWarnings("deprecation") // still how an Item adds its own lines
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext context,
                                @NotNull net.minecraft.world.item.component.TooltipDisplay display,
                                @NotNull java.util.function.Consumer<Component> adder,
                                @NotNull TooltipFlag flag) {
        List<Component> tooltip = new java.util.ArrayList<>();
        super.appendHoverText(stack, context, display, adder, flag);
        ItemData data = liveData(this, itemData);
        TooltipHelper.addCarriedEffectsTooltip(tooltip, data);
        TooltipHelper.appendMobDrops(data, tooltip);
        if (!TooltipHelper.detailsShown() && TooltipHelper.hasDetails(data)) {
            TooltipHelper.addDetailsHint(tooltip);
        }
        tooltip.forEach(adder);
    }
}