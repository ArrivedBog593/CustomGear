package com.github.arrivedbog593.customgear.items.weapons;

import com.github.arrivedbog593.customgear.data.GearData;
import com.github.arrivedbog593.customgear.items.CustomItemProperties;
import com.github.arrivedbog593.customgear.items.DynamicDurability;
import com.github.arrivedbog593.customgear.items.gear.CustomTier;
import com.github.arrivedbog593.customgear.util.GearLookup;
import com.github.arrivedbog593.customgear.util.TooltipHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;

/** A sword: since 1.21.2 a plain Item with the sword's components, as vanilla's own. */
public class CustomSwordItem extends Item implements DynamicDurability {

    private final GearData initialGearData;

    public CustomSwordItem(GearData data) {
        super(buildProps(data));
        this.initialGearData = data;
    }

    private static Properties buildProps(GearData data) {
        Properties p = CustomItemProperties.of(data.id)
                .sword(CustomTier.material(data), CustomTier.attributeDamage(data), CustomTier.attributeSpeed(data));
        return data.fireResistant ? p.fireResistant() : p;
    }

    private GearData getGearData() {
        return GearLookup.getGearData(this, initialGearData);
    }

    @Override
    public int dynamicMaxDamage(@NotNull ItemStack stack) {
        GearData data = getGearData();
        return Math.max(data.durability, 0);
    }

    @Override
    public @NotNull Component getName(@NotNull ItemStack stack) {
        return Component.literal(buildName(getGearData(), GearLookup.getCurrentLang(), "sword"));
    }

    /**
     * @deprecated Use {@link GearLookup#getCurrentLang()} directly.
     * Kept for compatibility with other item classes that still call this method.
     */
    @Deprecated
    public static String getCurrentLang() {
        return GearLookup.getCurrentLang();
    }

    public static String buildName(GearData data, String lang, String toolType) {
        // 1. weapon_set names
        if (data.weaponNames != null) {
            Map<String, String> namesForLang = data.weaponNames.getOrDefault(lang,
                    data.weaponNames.get("en_us"));
            if (namesForLang != null && namesForLang.containsKey(toolType)) {
                return namesForLang.get(toolType);
            }
        }
        // 2. tool_set names
        if (data.toolNames != null) {
            Map<String, String> namesForLang = data.toolNames.getOrDefault(lang,
                    data.toolNames.get("en_us"));
            if (namesForLang != null && namesForLang.containsKey(toolType)) {
                return namesForLang.get(toolType);
            }
        }
        // 3. individual item names
        if (data.names != null) {
            return data.names.getOrDefault(lang, data.names.getOrDefault("en_us", data.id));
        }
        return data.id != null ? data.id : "unknown";
    }

    @Override
    @SuppressWarnings("deprecation") // still how an Item adds its own lines
    public void appendHoverText(@NotNull ItemStack stack, @NotNull Item.TooltipContext context,
                                @NotNull net.minecraft.world.item.component.TooltipDisplay display,
                                @NotNull java.util.function.Consumer<Component> adder,
                                @NotNull net.minecraft.world.item.TooltipFlag tooltipFlag) {
        List<Component> tooltipComponents = new java.util.ArrayList<>();
        super.appendHoverText(stack, context, display, adder, tooltipFlag);
        TooltipHelper.addHeldEffectsTooltip(tooltipComponents, getGearData());
        if (!TooltipHelper.detailsShown() && TooltipHelper.hasDetails(getGearData())) {
            TooltipHelper.addDetailsHint(tooltipComponents);
        }
        tooltipComponents.forEach(adder);
    }
}
