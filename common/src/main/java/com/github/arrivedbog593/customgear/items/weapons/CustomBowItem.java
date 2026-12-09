package com.github.arrivedbog593.customgear.items.weapons;

import com.github.arrivedbog593.customgear.data.GearData;
import com.github.arrivedbog593.customgear.events.ArrowDamageHandler;
import com.github.arrivedbog593.customgear.items.CustomItemProperties;
import com.github.arrivedbog593.customgear.items.DynamicDurability;
import com.github.arrivedbog593.customgear.util.ArrowUtils;
import com.github.arrivedbog593.customgear.util.GearLookup;
import com.github.arrivedbog593.customgear.util.TooltipHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class CustomBowItem extends BowItem implements DynamicDurability {

    private final GearData initialGearData;

    public CustomBowItem(GearData data) {
        super(buildProps(data));
        this.initialGearData = data;
    }

    private static Properties buildProps(GearData data) {
        // Enchantable as vanilla's bow, which sets 1 the same way.
        Properties p = CustomItemProperties.of(data.id)
                .durability(data.durability)
                .enchantable(1);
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
    public int getUseDuration(@NotNull ItemStack stack, @NotNull LivingEntity entity) {
        GearData data = getGearData();
        float chargeSpeed = data.chargeSpeed > 0 ? data.chargeSpeed : 1.0f;
        return (int) (72000 / chargeSpeed);
    }

    @Override
    public @NotNull Component getName(@NotNull ItemStack stack) {
        GearData data = getGearData();
        return Component.literal(CustomSwordItem.buildName(data, GearLookup.getCurrentLang(), "bow"));
    }

    @Override
    @SuppressWarnings("deprecation") // still how an Item adds its own lines
    public void appendHoverText(@NotNull ItemStack stack, @NotNull Item.TooltipContext context,
                                @NotNull net.minecraft.world.item.component.TooltipDisplay display,
                                @NotNull java.util.function.Consumer<Component> adder,
                                @NotNull net.minecraft.world.item.TooltipFlag flag) {
        List<Component> tooltipComponents = new java.util.ArrayList<>();
        super.appendHoverText(stack, context, display, adder, flag);
        TooltipHelper.addBowTooltip(tooltipComponents, getGearData());
        TooltipHelper.addHeldEffectsTooltip(tooltipComponents, getGearData());
        if (!TooltipHelper.detailsShown() && TooltipHelper.hasDetails(getGearData())) {
            TooltipHelper.addDetailsHint(tooltipComponents);
        }
        tooltipComponents.forEach(adder);
    }

    /**
     * Applies this weapon's arrow damage at the moment it creates the
     * projectile.
     * <p>
     * THE WEAPON IS KNOWN HERE, which is the whole point. The old approach
     * guessed it from what the shooter was holding when the arrow appeared, so
     * firing a vanilla bow with a custom one in the other hand handed the custom
     * damage to the wrong arrow. 1.21.1 gives the spawned arrow no
     * back-reference to its weapon, and this is the last place that still has
     * both.
     */
    @Override
    protected @NotNull Projectile createProjectile(@NotNull Level level, @NotNull LivingEntity shooter,
                                                   @NotNull ItemStack weapon, @NotNull ItemStack ammo,
                                                   boolean isCrit) {
        Projectile projectile = super.createProjectile(level, shooter, weapon, ammo, isCrit);
        if (projectile instanceof AbstractArrow arrow) {
            ArrowUtils.applyArrowDamage(arrow, getGearData());
            // Marked so the legacy handler never scales the same arrow twice.
            arrow.addTag(ArrowDamageHandler.DAMAGE_APPLIED);
        }
        return projectile;
    }
}
