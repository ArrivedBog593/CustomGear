package com.github.arrivedbog593.customgear.util;

import com.github.arrivedbog593.customgear.data.GearData;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.slf4j.LoggerFactory;
import org.slf4j.Logger;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Applies and removes gear-driven effects (held effects, set bonuses,
 * piece effects) using SHORT REFRESHED DURATIONS instead of infinite ones.
 * <p>
 * Why not infinite (-1) duration + removeEffect:
 * <ul>
 *   <li>removeEffect deletes the whole effect — if the player drank a real
 *       Strength potion while holding a strength-granting sword, swapping
 *       items wiped their potion too.</li>
 *   <li>If tracking was lost (logout while holding the item, death, crash),
 *       the infinite effect stayed in the player's NBT forever — a ghost
 *       effect with no owner.</li>
 * </ul>
 * How the refreshed-duration scheme works (beacon-style):
 * <ul>
 *   <li>Effects are applied with {@link #EFFECT_DURATION_TICKS} (240 = 12s)
 *       and topped up every second by the tick handlers ({@link #topUp}).
 *       Remaining duration therefore stays between 220 and 240 plus one of
 *       the effect's intervals — always above the 200-tick threshold where
 *       the HUD starts blinking icons and night vision flickers.</li>
 *   <li>Vanilla addEffect only UPGRADES: it never replaces an active effect
 *       with a higher amplifier, or same amplifier and longer duration. A
 *       real potion (minutes long) therefore always wins over our refresh,
 *       and our refresh takes over seamlessly when the potion expires.
 *       Potion protection is automatic — no special-casing needed.</li>
 *   <li>If tracking is ever lost, the effect self-expires in at most 12
 *       seconds. Ghost effects are structurally impossible.</li>
 *   <li>After unequipping, an effect may linger up to 12s if not explicitly
 *       removed — same behavior as vanilla beacons. Handlers that track
 *       equipment changes call {@link #removeEffects} for snappier removal.</li>
 * </ul>
 */
public class EffectUtils {

    private static final Logger LOGGER = LoggerFactory.getLogger("CustomGear");

    /**
     * Duration applied on each refresh. Must stay above 200 (HUD blink
     * threshold) plus the 20-tick refresh interval; 240 gives headroom.
     * Also the upper bound {@link #removeEffects} uses to distinguish
     * our effects from real potions.
     */
    public static final int EFFECT_DURATION_TICKS = 240;

    /**
     * Applies a set of effects to a player with a short, renewable duration.
     * Call every ~20 ticks while the condition (item held, set worn) still
     * holds; vanilla extends the duration on every call.
     */
    public static void applyEffects(Player player, List<GearData.EffectData> effects) {
        if (effects == null) return;

        for (GearData.EffectData effectData : effects) {
            Holder<MobEffect> effectHolder = resolve(effectData.effect);
            if (effectHolder == null) continue;

            // Called every second, so the duration never falls below 220
            // ticks: no blinking icon, no flickering night vision.
            topUp(player, effectHolder, effectData.amplifier, EFFECT_DURATION_TICKS,
                    EFFECT_DURATION_TICKS, true, false);
        }
    }

    // ── Refreshing without breaking an effect's rhythm ──────────────────────

    /**
     * Brings an effect back up to {@code targetTicks} once it has fallen to
     * {@code refillAt} or below.
     * <p>
     * Poison, wither and regeneration act when the remaining duration is a
     * multiple of their interval (poison 25 ticks, wither 40, regeneration
     * 50, halved per amplifier level). Resetting the duration to the same
     * value every time can skip every multiple: refreshed each second to 240,
     * Regeneration I only ever sees 221-240 and never heals. So the duration
     * is raised by whole intervals instead, which keeps the count landing on
     * the same multiples it would without a refresh.
     * <p>
     * addEffect only upgrades (higher amplifier, or same amplifier and longer
     * duration), so a real potion the entity has active is never shortened.
     */
    public static void topUp(LivingEntity entity, Holder<MobEffect> effect, int amplifier,
                             int targetTicks, int refillAt, boolean ambient, boolean particles) {
        MobEffectInstance existing = entity.getEffect(effect);
        if (existing != null && existing.getAmplifier() == amplifier) {
            if (existing.isInfiniteDuration()) return;
            int remaining = existing.getDuration();
            if (remaining > refillAt) return;
            int period = tickPeriod(effect, amplifier);
            int raise = period * Math.ceilDiv(targetTicks - remaining, period);
            if (raise <= 0) return;
            entity.addEffect(new MobEffectInstance(effect, remaining + raise, amplifier,
                    ambient, particles));
            return;
        }
        entity.addEffect(new MobEffectInstance(effect, targetTicks, amplifier, ambient, particles));
    }

    private record PeriodKey(Holder<MobEffect> effect, int amplifier) {}

    private static final Map<PeriodKey, Integer> PERIODS = new ConcurrentHashMap<>();

    /** Longest interval looked for; past it the effect is treated as having none. */
    private static final int MAX_PERIOD = 1200;

    /**
     * How many ticks an effect's "act on this tick?" answer takes to repeat:
     * 25 for Poison I, 50 for Regeneration I, 1 for an effect that acts every
     * tick or never. Found by asking the effect itself, so another mod's
     * effect with its own interval is kept in step too.
     */
    public static int tickPeriod(Holder<MobEffect> effect, int amplifier) {
        return PERIODS.computeIfAbsent(new PeriodKey(effect, amplifier), key -> {
            MobEffect type = key.effect().value();
            for (int period = 1; period <= MAX_PERIOD; period++) {
                boolean repeats = true;
                for (int duration = 1; duration <= MAX_PERIOD && repeats; duration++) {
                    repeats = type.shouldApplyEffectTickThisTick(duration, key.amplifier())
                            == type.shouldApplyEffectTickThisTick(duration + period, key.amplifier());
                }
                if (repeats) return period;
            }
            return 1;
        });
    }

    /**
     * Removes a set of effects from a player — but ONLY if the active effect
     * looks like ours: the same amplifier and a duration within our renewable
     * range. An effect with a longer duration or a different amplifier is a
     * legitimate potion of the player's and is left alone.
     * <p>
     * Known and accepted edge case: a real potion in its last 12 seconds with
     * the same amplifier can't be told apart from our effect and gets
     * removed — at most, the last 12s of a potion.
     */
    public static void removeEffects(Player player, List<GearData.EffectData> effects) {
        if (effects == null) return;

        for (GearData.EffectData effectData : effects) {
            Holder<MobEffect> effectHolder = resolve(effectData.effect);
            if (effectHolder == null) continue;

            MobEffectInstance existing = player.getEffect(effectHolder);
            if (existing == null) continue;

            // topUp can leave up to one interval above EFFECT_DURATION_TICKS.
            boolean looksLikeOurs =
                    existing.getAmplifier() == effectData.amplifier
                            && existing.getDuration() <= EFFECT_DURATION_TICKS
                                    + tickPeriod(effectHolder, effectData.amplifier)
                            && existing.getDuration() != -1;

            if (looksLikeOurs) {
                player.removeEffect(effectHolder);
            }
            // Otherwise: a real potion (longer/stronger) — leave it alone.
            // If OUR effect was suppressed under it, it simply won't be
            // refreshed anymore and vanishes with the potion's own expiry.
        }
    }

    /**
     * Ids already reported as unusable. Effects are applied every second, so
     * without this one missing effect would fill the log.
     */
    private static final java.util.Set<String> REPORTED = ConcurrentHashMap.newKeySet();

    private static Holder<MobEffect> resolve(String effectId) {
        ResourceLocation rl = effectId == null ? null : ResourceLocation.tryParse(effectId);
        if (rl == null) {
            if (REPORTED.add(String.valueOf(effectId))) {
                LOGGER.error("[CustomGear] Malformed effect ID skipped: {}", effectId);
            }
            return null;
        }
        Holder<MobEffect> holder = BuiltInRegistries.MOB_EFFECT
                .getHolder(rl)
                .orElse(null);
        // Another mod's effect is only checked here, once registries are full:
        // the parser cannot (see GearParser.validateEffect).
        if (holder == null && REPORTED.add(effectId)) {
            LOGGER.error("[CustomGear] Effect not found: {} — is the mod that adds it installed? "
                    + "It is skipped.", effectId);
        }
        return holder;
    }
}