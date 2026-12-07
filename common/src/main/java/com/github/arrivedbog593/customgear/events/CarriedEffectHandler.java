package com.github.arrivedbog593.customgear.events;

import com.github.arrivedbog593.customgear.data.GearData;
import com.github.arrivedbog593.customgear.data.ItemData;
import com.github.arrivedbog593.customgear.platform.Services;
import com.github.arrivedbog593.customgear.registry.ItemRegistry;
import com.github.arrivedbog593.customgear.util.EffectUtils;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Applies an item's inventory_effects while it is carried and its
 * worn_effects while it is worn in a Curios or Trinkets slot, with the
 * refreshed short-duration scheme of {@link EffectUtils}.
 * <p>
 * WORN COUNTS AS CARRIED. An amulet in an accessory slot gives its
 * inventory_effects too: the point of the slot is to stop it taking up room in
 * the inventory without losing anything.
 * <p>
 * THE HIGHEST LEVEL WINS. Every source is gathered first and merged per
 * effect, keeping the highest amplifier: two Regeneration I amulets give
 * Regeneration I, and one Regeneration II amulet gives II. Applying each item
 * on its own would end the same through vanilla's addEffect, but parks the
 * lower one as a hidden effect and churns it every second.
 * <p>
 * Each second: gather, apply the merged set, and remove (potion-safely) only
 * what was applied last second and is not any more, or is now at another
 * level. If tracking is lost (logout, crash), effects expire on their own in
 * at most 12 seconds.
 */
public final class CarriedEffectHandler {

    /** effect id → amplifier applied last cycle, per player. */
    private static final Map<UUID, Map<String, Integer>> lastApplied = new ConcurrentHashMap<>();

    private CarriedEffectHandler() {}

    /** Called by each loader when a player leaves the server. */
    public static void onPlayerLoggedOut(Player player) {
        lastApplied.remove(player.getUUID());
    }

    /** Called by each loader at the end of every player tick, on both sides. */
    // level() is the entity's own Level, borrowed, never this code's to close.
    @SuppressWarnings("resource")
    public static void onPlayerTick(Player player) {
        if (player.level().isClientSide()) return;
        if (player.tickCount % 20 != 0) return;

        Map<String, Integer> now = new HashMap<>();

        // Main inventory, armor and offhand. A stack counts once whatever its
        // size: ten amulets in one slot are still one amulet's effects.
        Inventory inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemData data = dataOf(inventory.getItem(i));
            if (data != null) merge(now, data.inventoryEffects);
        }
        for (ItemStack stack : Services.ACCESSORIES.wornStacks(player,
                s -> dataOf(s) != null)) {
            ItemData data = dataOf(stack);
            if (data == null) continue;
            merge(now, data.inventoryEffects);
            merge(now, data.wornEffects);
        }

        UUID id = player.getUUID();
        Map<String, Integer> previous = lastApplied.getOrDefault(id, Map.of());

        // Remove first: an effect whose level dropped must lose the higher
        // one before the lower can take its place.
        List<GearData.EffectData> gone = new ArrayList<>();
        previous.forEach((effect, amplifier) -> {
            if (!amplifier.equals(now.get(effect))) gone.add(effectData(effect, amplifier));
        });
        if (!gone.isEmpty()) EffectUtils.removeEffects(player, gone);

        if (!now.isEmpty()) {
            List<GearData.EffectData> active = new ArrayList<>();
            now.forEach((effect, amplifier) -> active.add(effectData(effect, amplifier)));
            EffectUtils.applyEffects(player, active);
        }

        if (now.isEmpty()) lastApplied.remove(id);
        else lastApplied.put(id, now);
    }

    /** The definition of one of this mod's items or foods, or null. */
    private static ItemData dataOf(ItemStack stack) {
        if (stack.isEmpty()) return null;
        return ItemRegistry.ITEM_MAP.get(BuiltInRegistries.ITEM.getKey(stack.getItem()));
    }

    private static void merge(Map<String, Integer> into, List<GearData.EffectData> effects) {
        if (effects == null) return;
        for (GearData.EffectData effect : effects) {
            if (effect == null || effect.effect == null) continue;
            into.merge(effect.effect, effect.amplifier, Math::max);
        }
    }

    private static GearData.EffectData effectData(String effect, int amplifier) {
        GearData.EffectData data = new GearData.EffectData();
        data.effect = effect;
        data.amplifier = amplifier;
        return data;
    }
}
