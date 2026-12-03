package com.github.arrivedbog593.customgear.events;

import com.github.arrivedbog593.customgear.data.ItemData;
import com.github.arrivedbog593.customgear.mixin.LivingEntityInvoker;
import com.github.arrivedbog593.customgear.registry.ItemRegistry;
import com.github.arrivedbog593.customgear.util.EntityMatcher;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Adds configurable item drops to mob deaths — the "source" side of an item
 * economy (coins dropping from monsters, etc.), driven by the "mob_drops"
 * field on ItemData.
 * <p>
 * Implemented as a death hook (NeoForge: LivingDropsEvent; Fabric: a mixin
 * on the drop step), not a global loot modifier, on purpose:
 * <ul>
 *   <li>Reads ITEM_MAP at event time → changes to chance/min/max/entities
 *       apply with /customgear reload, no datapack reload needed.</li>
 *   <li>No codecs, no serializer registries — matches the mod's existing
 *       handler pattern (SetBonusHandler, HeldEffectHandler...).</li>
 *   <li>Server-side only: the server spawns drops; clients need no
 *       extra data beyond the shared JSONs they already have.</li>
 * </ul>
 * <b>Player kill:</b> requires_player_kill defaults to false, matching vanilla — most vanilla drops do not care who landed the blow.
 * Servers running an economy should set it to true explicitly, otherwise a fall
 * damage farm prints currency. The parser warns when it is left undeclared.
 * <p>
 * <b>Looting:</b> mirrors vanilla's two mechanisms via
 * looting_mode. "count" adds 0..level to the rolled amount; "chance" raises the
 * drop probability and leaves the amount alone; "none" opts out. Vanilla never
 * applies both to the same drop, and neither does this.
 */
public class MobDropHandler {

    /**
     * The one entry of an item's mob_drops this mob gets, or null if none
     * matches. Specificity, not accumulation, as with damage resistances: the
     * entry that names the mob most closely (exact id, then a tag, then a mod
     * wildcard, then "all") wins, even when its values are lower, and the
     * others do not roll. On a tie the first in the list wins; the parser
     * warns about the ties it can see. The winner's own conditions still
     * apply: if it needs a player kill and there was none, nothing drops.
     */
    static ItemData.MobDropsData winningDrop(List<ItemData.MobDropsData> entries, LivingEntity entity) {
        if (entries == null) return null;
        ItemData.MobDropsData winner = null;
        int best = EntityMatcher.NO_MATCH;
        for (ItemData.MobDropsData def : entries) {
            if (def == null) continue;
            int specificity = EntityMatcher.bestSpecificity(def.entities, entity);
            if (specificity < best) {
                best = specificity;
                winner = def;
            }
        }
        return winner;
    }

    /**
     * Called by each loader when a mob dies and drops its loot.
     *
     * @param playerInvolved whether a player hurt it recently, as vanilla
     *                       tracks for player-only drops
     * @param drops       receives every extra drop
     */
    // level() is the entity's own Level, borrowed, never this code's to close.
    @SuppressWarnings("resource")
    public static void onLivingDrops(LivingEntity entity, DamageSource source,
                                     boolean playerInvolved, Consumer<ItemEntity> drops) {
        if (entity.level().isClientSide()) return;
        if (entity instanceof Player) return; // players never drop economy items
        if (entity instanceof ArmorStand) return; // crafteable → drop exploit

        // Vanilla's own gate on loot, which the death hooks run past: no drops
        // from a baby animal (monsters drop at any age, baby zombies included)
        // and none at all with the doMobLoot game rule off.
        if (!((LivingEntityInvoker) entity).customgear$shouldDropLoot()) return;
        if (!entity.level().getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) return;

        // Two separate questions:
        //  1. Was a player involved at all? Vanilla asks for RECENT player
        //     damage, not the killing blow, so a mob you softened up and a
        //     creeper finished still counts as yours.
        //  2. Whose weapon do we read Looting from? That one IS the killing
        //     blow — no killer, no looting.
        Player killer = source.getEntity() instanceof Player p ? p : null;

        RandomSource random = entity.getRandom();

        // Resolved once per death. This is a dynamic registry lookup, and
        // ITEM_MAP can hold hundreds of entries — it must not live in the loop.
        int lootingLevel = (killer != null) ? lootingLevel(killer) : 0;

        for (Map.Entry<ResourceLocation, ItemData> entry : ItemRegistry.ITEM_MAP.entrySet()) {
            ItemData.MobDropsData def = winningDrop(entry.getValue().mobDrops, entity);
            if (def == null) continue;

            if (def.isPlayerKillRequired() && !playerInvolved) continue;

            // ── Gate: looting can widen it in "chance" mode ──────────────────
            double chance = def.chance;
            if (lootingLevel > 0 && def.isLootingChance()) {
                chance += lootingLevel * def.lootingChanceBonus;
            }
            if (random.nextDouble() >= chance) continue;

            // ── Amount: looting can add to it in "count" mode ────────────────
            int min = Math.max(0, def.min);
            int max = Math.max(min, def.max);
            int count = min + (max > min ? random.nextInt(max - min + 1) : 0);

            // Applied BEFORE the empty check on purpose: vanilla lets a base
            // roll of 0 still produce items when the killer has Looting (chance
            // already acted as the gate). Also, NOT clamped to max — vanilla
            // lets looting push past the declared range.
            if (lootingLevel > 0 && def.isLootingCount()) {
                count += random.nextInt(lootingLevel + 1);
            }

            if (count <= 0) continue; // 0 is a valid roll: this time nothing drops

            Item item = BuiltInRegistries.ITEM.get(entry.getKey());
            drops.accept(new ItemEntity(
                    entity.level(),
                    entity.getX(), entity.getY(), entity.getZ(),
                    new ItemStack(item, count)));
        }
    }

    /**
     * Looting level on the killer's main hand.
     * <p>
     * 1.21's enchantment rework removed the static Enchantment constants, so the
     * Holder has to be pulled from the dynamic registry every time — there is no
     * cacheable constant, and caching across a datapack reload would go stale.
     */
    // level() is the entity's own Level, borrowed, never this code's to close.
    @SuppressWarnings("resource")
    private static int lootingLevel(Player killer) {
        try {
            Holder<Enchantment> looting = killer.level().registryAccess()
                    .registryOrThrow(Registries.ENCHANTMENT)
                    .getHolderOrThrow(Enchantments.LOOTING);
            return EnchantmentHelper.getItemEnchantmentLevel(looting, killer.getMainHandItem());
        } catch (IllegalStateException e) {
            // A datapack can remove minecraft:looting from the registry.
            // Not an error worth logging every kill — just no bonus.
            return 0;
        }
    }

}