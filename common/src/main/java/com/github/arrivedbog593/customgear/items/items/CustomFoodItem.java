package com.github.arrivedbog593.customgear.items.items;

import com.github.arrivedbog593.customgear.data.ItemData;
import com.github.arrivedbog593.customgear.items.CustomItemProperties;
import com.github.arrivedbog593.customgear.registry.ItemRegistry;
import com.github.arrivedbog593.customgear.util.TooltipHelper;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumables;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

/**
 * Consumable item built from an ItemData JSON with the type "food".
 * <p>
 * Supports:
 *   - nutrition and saturation
 *   - always_edible (can eat when full)
 *   - fast_food (eaten faster, like dried kelp)
 *   - on_eat_effects: list of effects applied on consumption with probability
 * <p>
 * Example JSON:
 * {
 *   "id": "magic_apple",
 *   "type": "food",
 *   "nutrition": 4,
 *   "saturation": 1.2,
 *   "always_edible": true,
 *   "on_eat_effects": [
 *     { "effect": "minecraft:regeneration", "amplifier": 1, "duration": 10, "probability": 1.0 },
 *     { "effect": "minecraft:absorption",   "amplifier": 0, "duration": 120, "probability": 1.0 }
 *   ]
 * }
 */
public class CustomFoodItem extends Item {

    private static final Logger LOGGER = LoggerFactory.getLogger("CustomGear");

    private final ItemData itemData;

    public CustomFoodItem(ItemData data) {
        super(buildProps(data));
        this.itemData = data;
    }

    private static Item.Properties buildProps(ItemData data) {
        // Since 1.21.2 eating is the consumable component: its time is the
        // one vanilla paces the sounds and particles by. getUseDuration
        // still reads the live definition, so a reload changes it at once.
        Item.Properties p = CustomItemProperties.of(data.id)
                .food(buildFoodProperties(data),
                        Consumables.defaultFood().consumeSeconds(useTicks(data) / 20f).build())
                .stacksTo(data.effectiveMaxStackSize());
        return data.fireResistant ? p.fireResistant() : p;
    }

    @Override
    public @NotNull Component getName(@NotNull ItemStack stack) {
        return Component.literal(CustomItem.resolveName(CustomItem.liveData(this, itemData)));
    }

    // ── Food properties builder ───────────────────────────────────────────────
    private static FoodProperties buildFoodProperties(ItemData data) {
        FoodProperties.Builder builder = new FoodProperties.Builder()
                .nutrition(data.nutrition)
                .saturationModifier(data.saturation);

        if (data.alwaysEdible) builder.alwaysEdible();
        // fast_food is the eating time now (useTicks), not a food property.

        // Effects are NOT baked here: they are applied from live data in
        // finishUsingItem so /customgear reload can change them without a restart
        return builder.build();
    }

    /**
     * Resolves a FoodEffectData to a MobEffectInstance.
     * Returns null and logs a warning if the effect ID is not found in the registry.
     */
    private static MobEffectInstance resolveEffect(ItemData.FoodEffectData effectData) {
        if (effectData.effect == null || effectData.effect.isBlank()) {
            LOGGER.warn("[CustomGear] Food effect has empty effect ID — skipping");
            return null;
        }
        try {
            Identifier rl = Identifier.parse(effectData.effect);
            Optional<Holder.Reference<MobEffect>> holder =
                    BuiltInRegistries.MOB_EFFECT.get(rl);
            if (holder.isEmpty()) {
                LOGGER.warn("[CustomGear] Food effect not found in registry: '{}' — skipping",
                        effectData.effect);
                return null;
            }
            int durationTicks = Math.round(effectData.duration * 20);
            return new MobEffectInstance(holder.get(), durationTicks, effectData.amplifier);
        } catch (Exception e) {
            LOGGER.warn("[CustomGear] Invalid food effect ID '{}': {} — skipping",
                    effectData.effect, e.getMessage());
            return null;
        }
    }

    @Override
    public int getUseDuration(@NotNull ItemStack stack, @NotNull LivingEntity entity) {
        return useTicks(liveData());
    }

    /** eat_duration in seconds, or vanilla's times: 16 ticks for fast food (dried kelp), 32 otherwise. */
    private static int useTicks(ItemData data) {
        if (data.eatDuration >= 0) return (int)(data.eatDuration * 20);
        return data.fastFood ? 16 : 32;
    }

    @Override
    @SuppressWarnings("deprecation") // still how an Item adds its own lines
    public void appendHoverText(@NotNull ItemStack stack, @NotNull Item.TooltipContext context,
                                @NotNull net.minecraft.world.item.component.TooltipDisplay display,
                                @NotNull java.util.function.Consumer<Component> adder,
                                @NotNull net.minecraft.world.item.TooltipFlag flag) {
        List<Component> tooltipComponents = new java.util.ArrayList<>();
        super.appendHoverText(stack, context, display, adder, flag);
        ItemData live = ItemRegistry.ITEM_MAP.get(BuiltInRegistries.ITEM.getKey(this));
        ItemData data = live != null ? live : itemData;
        TooltipHelper.addFoodEffectsTooltip(tooltipComponents, data);
        TooltipHelper.addCarriedEffectsTooltip(tooltipComponents, data);
        TooltipHelper.appendMobDrops(data, tooltipComponents);
        if (!TooltipHelper.detailsShown() && TooltipHelper.hasDetails(data)) {
            TooltipHelper.addDetailsHint(tooltipComponents);
        }
        tooltipComponents.forEach(adder);
    }

    @Override
    public @NotNull ItemStack finishUsingItem(@NotNull ItemStack stack,
                                              @NotNull net.minecraft.world.level.Level level,
                                              @NotNull net.minecraft.world.entity.LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (!level.isClientSide()) {
            applyEatEffects(entity, liveData());
        }
        return result;
    }

    /** Live ItemData lookup so reload-time changes take effect immediately. */
    private ItemData liveData() {
        ItemData live = ItemRegistry.ITEM_MAP.get(BuiltInRegistries.ITEM.getKey(this));
        return live != null ? live : itemData;
    }

    private static void applyEatEffects(net.minecraft.world.entity.LivingEntity entity, ItemData data) {
        if (data.onEatEffects == null) return;
        for (ItemData.FoodEffectData ed : data.onEatEffects) {
            if (ed.probability < 1.0f && entity.getRandom().nextFloat() >= ed.probability) continue;
            MobEffectInstance instance = resolveEffect(ed);
            if (instance != null) entity.addEffect(instance);
        }
    }
}