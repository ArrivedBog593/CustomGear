package com.github.arrivedbog593.customgear.items.weapons;

import com.github.arrivedbog593.customgear.items.DynamicDurability;
import com.github.arrivedbog593.customgear.items.RepairMaterial;
import com.github.arrivedbog593.customgear.data.GearData;
import com.github.arrivedbog593.customgear.items.gear.CustomTier;
import com.github.arrivedbog593.customgear.util.GearLookup;
import com.github.arrivedbog593.customgear.util.TooltipHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;

public class CustomSwordItem extends SwordItem implements DynamicDurability {

    private final GearData initialGearData;

    public CustomSwordItem(GearData data) {
        this(data, new CustomTier(data));
    }

    private CustomSwordItem(GearData data, CustomTier tier) {
        super(tier, buildProps(data, tier));
        this.initialGearData = data;
    }

    private static Properties buildProps(GearData data, CustomTier tier) {
        // DiggerItem's builder makes the same two modifiers as SwordItem's, but
        // takes the damage as a float: SwordItem's takes an int and would drop
        // the decimals of an attack_damage like 6.5.
        Properties p = new Properties()
                .durability(data.durability)
                .attributes(DiggerItem.createAttributes(
                        tier,
                        tier.attributeDamage(),
                        data.attackSpeed - 4
                ));
        return data.fireResistant ? p.fireResistant() : p;
    }

    private GearData getGearData() {
        return GearLookup.getGearData(this, initialGearData);
    }

    @Override
    public boolean isValidRepairItem(@NotNull ItemStack stack, @NotNull ItemStack material) {
        return RepairMaterial.repairs(stack, material);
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
    public void appendHoverText(@NotNull ItemStack stack,
                                @NotNull Item.TooltipContext context,
                                @NotNull List<Component> tooltipComponents,
                                @NotNull net.minecraft.world.item.TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
        TooltipHelper.addHeldEffectsTooltip(tooltipComponents, getGearData());
        if (!TooltipHelper.detailsShown() && TooltipHelper.hasDetails(getGearData())) {
            TooltipHelper.addDetailsHint(tooltipComponents);
        }
    }
}
