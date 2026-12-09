package com.github.arrivedbog593.customgear.items.tools;

import com.github.arrivedbog593.customgear.data.GearData;
import com.github.arrivedbog593.customgear.items.CustomItemProperties;
import com.github.arrivedbog593.customgear.items.DynamicDurability;
import com.github.arrivedbog593.customgear.items.gear.CustomTier;
import com.github.arrivedbog593.customgear.items.weapons.CustomSwordItem;
import com.github.arrivedbog593.customgear.util.GearLookup;
import com.github.arrivedbog593.customgear.util.TooltipHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShovelItem;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class CustomShovelItem extends ShovelItem implements DynamicDurability {

    private final GearData initialGearData;

    public CustomShovelItem(GearData data) {
        // The ShovelItem builds the tool's components itself, from the material.
        super(CustomTier.material(data), CustomTier.attributeDamage(data), CustomTier.attributeSpeed(data),
                baseProps(data));
        this.initialGearData = data;
    }

    private static Properties baseProps(GearData data) {
        Properties p = CustomItemProperties.of(data.id);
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
        return Component.literal(
                CustomSwordItem.buildName(getGearData(), GearLookup.getCurrentLang(), "shovel"));
    }

    @Override
    @SuppressWarnings("deprecation") // still how an Item adds its own lines
    public void appendHoverText(@NotNull ItemStack stack, @NotNull Item.TooltipContext context,
                                @NotNull net.minecraft.world.item.component.TooltipDisplay display,
                                @NotNull java.util.function.Consumer<Component> adder,
                                @NotNull net.minecraft.world.item.TooltipFlag tooltipFlag) {
        List<Component> tooltipComponents = new java.util.ArrayList<>();
        super.appendHoverText(stack, context, display, adder, tooltipFlag);
        TooltipHelper.addToolStatsTooltip(tooltipComponents, getGearData());
        TooltipHelper.addHeldEffectsTooltip(tooltipComponents, getGearData());
        if (!TooltipHelper.detailsShown() && TooltipHelper.hasDetails(getGearData())) {
            TooltipHelper.addDetailsHint(tooltipComponents);
        }
        tooltipComponents.forEach(adder);
    }
}
