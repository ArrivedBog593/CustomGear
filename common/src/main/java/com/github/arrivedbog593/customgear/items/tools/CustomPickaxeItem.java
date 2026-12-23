package com.github.arrivedbog593.customgear.items.tools;

import com.github.arrivedbog593.customgear.items.DynamicDurability;
import com.github.arrivedbog593.customgear.items.RepairMaterial;
import com.github.arrivedbog593.customgear.data.GearData;
import com.github.arrivedbog593.customgear.items.gear.CustomTier;
import com.github.arrivedbog593.customgear.items.weapons.CustomSwordItem;
import com.github.arrivedbog593.customgear.util.GearLookup;
import com.github.arrivedbog593.customgear.util.TooltipHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class CustomPickaxeItem extends PickaxeItem implements DynamicDurability {

    private final GearData initialGearData;

    public CustomPickaxeItem(GearData data) {
        this(data, new CustomTier(data));
    }

    private CustomPickaxeItem(GearData data, CustomTier tier) {
        super(tier, buildProps(data, tier));
        this.initialGearData = data;
    }

    private static Properties buildProps(GearData data, CustomTier tier) {
        Properties p = new Properties()
                .durability(data.durability)
                .attributes(PickaxeItem.createAttributes(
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
        return Component.literal(
                CustomSwordItem.buildName(getGearData(), GearLookup.getCurrentLang(), "pickaxe"));
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack,
                                @NotNull Item.TooltipContext context,
                                @NotNull List<Component> tooltipComponents,
                                @NotNull net.minecraft.world.item.TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
        TooltipHelper.addToolStatsTooltip(tooltipComponents, getGearData());
        TooltipHelper.addHeldEffectsTooltip(tooltipComponents, getGearData());
        if (!TooltipHelper.detailsShown() && TooltipHelper.hasDetails(getGearData())) {
            TooltipHelper.addDetailsHint(tooltipComponents);
        }
    }
}
