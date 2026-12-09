package com.github.arrivedbog593.customgear.items.tools;

import com.github.arrivedbog593.customgear.data.GearData;
import com.github.arrivedbog593.customgear.items.CustomItemProperties;
import com.github.arrivedbog593.customgear.items.DynamicDurability;
import com.github.arrivedbog593.customgear.items.gear.CustomTier;
import com.github.arrivedbog593.customgear.items.weapons.CustomSwordItem;
import com.github.arrivedbog593.customgear.util.GearLookup;
import com.github.arrivedbog593.customgear.util.TooltipHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class CustomHoeItem extends HoeItem implements DynamicDurability {

    private final GearData initialGearData;

    public CustomHoeItem(GearData data) {
        // The HoeItem builds the tool's components itself, from the material.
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
                CustomSwordItem.buildName(getGearData(), GearLookup.getCurrentLang(), "hoe"));
    }

    @Override
    @SuppressWarnings("deprecation") // still how an Item adds its own lines
    public void appendHoverText(@NotNull ItemStack stack, @NotNull Item.TooltipContext context,
                                @NotNull net.minecraft.world.item.component.TooltipDisplay display,
                                @NotNull java.util.function.Consumer<Component> adder,
                                @NotNull net.minecraft.world.item.TooltipFlag tooltipFlag) {
        List<Component> tooltipComponents = new java.util.ArrayList<>();
        super.appendHoverText(stack, context, display, adder, tooltipFlag);
        GearData data = getGearData();
        TooltipHelper.addToolStatsTooltip(tooltipComponents, getGearData());
        TooltipHelper.addHeldEffectsTooltip(tooltipComponents, data);
        TooltipHelper.addTillRadiusTooltip(tooltipComponents, data);
        if (!TooltipHelper.detailsShown() && TooltipHelper.hasDetails(getGearData())) {
            TooltipHelper.addDetailsHint(tooltipComponents);
        }
        tooltipComponents.forEach(adder);
    }

    @Override
    public @NotNull InteractionResult useOn(@NotNull UseOnContext context) {
        GearData data = getGearData();
        int radius = data.tillRadius;

        if (radius > 0 && !context.getLevel().isClientSide()) {
            BlockPos centerPos = context.getClickedPos();
            ItemStack stack = context.getItemInHand();

            // Till the clicked block FIRST, so if durability runs out
            // mid-area the block the player actually aimed at is always
            // the one that got tilled.
            boolean anySuccess = tillAt(context, centerPos);


            for (int x = -radius; x <= radius; x++) {
                for (int z = -radius; z <= radius; z++) {
                    if (x == 0 && z == 0) continue; // center already done

                    // Each tilled block costs 1 durability; a large radius can
                    // exceed what's left. When the hoe breaks, the in-hand
                    // stack becomes empty — stop instead of ghost-tilling.
                    if (stack.isEmpty()) {
                        return anySuccess ? InteractionResult.SUCCESS
                                : InteractionResult.PASS;
                    }

                    if (tillAt(context, centerPos.offset(x, 0, z))) {
                        anySuccess = true;
                    }
                }
            }

            return anySuccess ? InteractionResult.SUCCESS : InteractionResult.PASS;
        }

        return super.useOn(context);
    }

    /** Delegates one till attempt to vanilla HoeItem at the given position. */
    private boolean tillAt(UseOnContext context, BlockPos pos) {
        BlockHitResult hit = new BlockHitResult(
                Vec3.atCenterOf(pos),
                Direction.UP,
                pos,
                false);
        // Anonymous subclass: this constructor is protected in vanilla.
        InteractionResult result = super.useOn(new UseOnContext(
                context.getLevel(),
                context.getPlayer(),
                context.getHand(),
                context.getItemInHand(),
                hit) {});
        return result.consumesAction();
    }
}
