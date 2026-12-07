package com.github.arrivedbog593.customgear.util;

import com.github.arrivedbog593.customgear.config.CustomGearConfig;
import com.github.arrivedbog593.customgear.data.GearData;
import com.github.arrivedbog593.customgear.data.ItemData;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class TooltipHelper {

    /** Maximum entries shown per resistance section before "…and N more". */
    private static final int MAX_RESIST_ENTRIES = 4;

    // Tooltip for held effects (weapons and tools)
    public static void addHeldEffectsTooltip(List<Component> tooltipComponents,
                                             GearData data) {
        if (!detailsShown()) return;
        if (data.heldEffects == null || data.heldEffects.isEmpty()) return;

        tooltipComponents.add(Component.literal(""));
        tooltipComponents.add(Component.translatable("tooltip.customgear.held_effects")
                .withStyle(ChatFormatting.GOLD));

        for (GearData.EffectData effectData : data.heldEffects) {
            String effectName = getEffectName(effectData.effect);
            String amplifier = levelText(effectData.amplifier + 1);
            tooltipComponents.add(Component.literal("• " + effectName + " " + amplifier)
                    .withStyle(ChatFormatting.GRAY));
        }
    }

    /** An item's inventory_effects and worn_effects, each under its own heading. */
    public static void addCarriedEffectsTooltip(List<Component> tooltipComponents, ItemData data) {
        if (!detailsShown() || data == null) return;
        addEffectSection(tooltipComponents, "tooltip.customgear.inventory_effects", data.inventoryEffects);
        addEffectSection(tooltipComponents, "tooltip.customgear.worn_effects", data.wornEffects);
    }

    private static void addEffectSection(List<Component> tooltipComponents, String headingKey,
                                         List<GearData.EffectData> effects) {
        if (effects == null || effects.isEmpty()) return;
        tooltipComponents.add(Component.literal(""));
        tooltipComponents.add(Component.translatable(headingKey).withStyle(ChatFormatting.GOLD));
        for (GearData.EffectData effectData : effects) {
            if (effectData == null) continue;
            tooltipComponents.add(Component.literal("• " + getEffectName(effectData.effect) + " "
                    + levelText(effectData.amplifier + 1)).withStyle(ChatFormatting.GRAY));
        }
    }

    // Tooltip for individual piece effects (armor)
    public static void addPieceEffectsTooltip(List<Component> tooltipComponents,
                                              GearData data, String piece) {
        if (!detailsShown()) return;
        if (data.pieceEffects == null) return;
        List<GearData.EffectData> effects = data.pieceEffects.get(piece);
        if (effects == null || effects.isEmpty()) return;

        tooltipComponents.add(Component.literal(""));
        tooltipComponents.add(Component.translatable("tooltip.customgear.piece_effects")
                .withStyle(ChatFormatting.GOLD));

        for (GearData.EffectData effectData : effects) {
            String effectName = getEffectName(effectData.effect);
            String amplifier = levelText(effectData.amplifier + 1);
            tooltipComponents.add(Component.literal("• " + effectName + " " + amplifier)
                    .withStyle(ChatFormatting.GRAY));
        }
    }

    // Tooltip for set bonus (armor)
    public static void addSetBonusTooltip(List<Component> tooltipComponents,
                                          GearData data) {
        if (!detailsShown()) return;
        if (data.setBonus == null || data.setBonus.effects == null) return;

        tooltipComponents.add(Component.literal(""));
        tooltipComponents.add(Component.translatable(
                        "tooltip.customgear.set_bonus",
                        data.setBonus.requiredPieces)
                .withStyle(ChatFormatting.GOLD));

        for (GearData.EffectData effectData : data.setBonus.effects) {
            String effectName = getEffectName(effectData.effect);
            String amplifier = levelText(effectData.amplifier + 1);
            tooltipComponents.add(Component.literal("• " + effectName + " " + amplifier)
                    .withStyle(ChatFormatting.GRAY));
        }
    }

    // Obtains the effect name from the Minecraft registry
    private static String getEffectName(String effectId) {
        try {
            ResourceLocation rl = ResourceLocation.parse(effectId);
            Holder<MobEffect> holder = BuiltInRegistries.MOB_EFFECT
                    .getHolder(rl).orElse(null);
            if (holder != null) {
                return Component.translatable(
                        holder.value().getDescriptionId()).getString();
            }
        } catch (Exception ignored) {}
        return effectId;
    }

    /** "5s", "2.5s", "1m 30s": decimals only when the value has them. */
    public static String formatSeconds(float seconds) {
        int minutes = (int) (seconds / 60);
        float rest = seconds - minutes * 60;
        String restText = rest == Math.floor(rest)
                ? String.valueOf((int) rest)
                : String.format(java.util.Locale.ROOT, "%.2f", rest).replaceAll("0+$", "");
        return minutes > 0 ? minutes + "m " + restText + "s" : restText + "s";
    }

    /** An effect level, written in the style set in the client config. */
    public static String levelText(int level) {
        return CustomGearConfig.LEVEL_NUMERALS.get().format(level);
    }

    // Tooltip for till radius (hoes)
    public static void addTillRadiusTooltip(List<Component> tooltipComponents,
                                            GearData data) {
        if (data.tillRadius <= 0) return;

        int diameter = 2 * data.tillRadius + 1;

        tooltipComponents.add(Component.literal(""));
        tooltipComponents.add(Component.translatable("tooltip.customgear.till_radius")
                .withStyle(ChatFormatting.GOLD));

        tooltipComponents.add(Component.literal("• " + data.tillRadius + " (")
                .append(Component.translatable("tooltip.customgear.till_area", diameter, diameter))
                .append(Component.literal(")"))
                .withStyle(ChatFormatting.GRAY));
    }

    // Tooltip for food on-eat effects
    public static void addFoodEffectsTooltip(List<Component> tooltipComponents,
                                             com.github.arrivedbog593.customgear.data.ItemData data) {
        // Eat duration line
        if (data.eatDuration == 0) {
            tooltipComponents.add(Component.translatable("tooltip.customgear.instant")
                    .withStyle(ChatFormatting.GRAY));
        } else if (data.eatDuration > 0) {
            float seconds = data.eatDuration;
            tooltipComponents.add(Component.translatable("tooltip.customgear.eat_duration",
                            String.format("%.1f", seconds))
                    .withStyle(ChatFormatting.GRAY));
        }

        // On eat effects
        if (data.onEatEffects == null || data.onEatEffects.isEmpty()) return;

        tooltipComponents.add(Component.literal(""));
        tooltipComponents.add(Component.translatable("tooltip.customgear.on_eat")
                .withStyle(ChatFormatting.GOLD));

        for (com.github.arrivedbog593.customgear.data.ItemData.FoodEffectData ed : data.onEatEffects) {
            String effectName = getEffectName(ed.effect);
            String level      = ed.amplifier > 0 ? " " + levelText(ed.amplifier + 1) : "";
            String duration   = formatSeconds(ed.duration);
            // A chance below 100% is shown, or an effect that only sometimes
            // applies reads exactly like one that always does.
            String chance = ed.probability < 1.0f
                    ? ", " + Math.round(Math.max(0f, ed.probability) * 100) + "%"
                    : "";
            tooltipComponents.add(Component.literal("• " + effectName + level + " (" + duration + chance + ")")
                    .withStyle(ChatFormatting.BLUE));
        }
    }

    // Tooltip for bow/crossbow stats
    public static void addBowTooltip(List<Component> tooltipComponents, GearData data) {
        tooltipComponents.add(Component.literal(""));

        if (data.arrowDamage > 0) {
            tooltipComponents.add(Component.translatable("tooltip.customgear.arrow_damage",
                            String.format("%.1f", data.arrowDamage))
                    .withStyle(ChatFormatting.DARK_GREEN));
        }
        if (data.arrowDamageBonus > 0) {
            tooltipComponents.add(Component.translatable("tooltip.customgear.arrow_damage_bonus",
                            String.format("+%.1f", data.arrowDamageBonus))
                    .withStyle(ChatFormatting.DARK_GREEN));
        }
        if (data.arrowDamageMultiplier > 0 && data.arrowDamageMultiplier != 1.0f) {
            tooltipComponents.add(Component.translatable("tooltip.customgear.arrow_damage_multiplier",
                            String.format("x%.2f", data.arrowDamageMultiplier))
                    .withStyle(ChatFormatting.DARK_GREEN));
        }
        // charge_speed is NOT shown: it does not affect the real charge time.
        // BowItem.getPowerForTime and CrossbowItem.getChargeDuration are static,
        // so the draw always completes in 20 / 25 ticks no matter what the field
        // says — it only stretches how long the click can be HELD, which is
        // already minutes either way. Showing a "Charge speed: 15.00" line
        // promised something the game never delivered. The field is kept
        // (removing it would break existing JSONs) and reserved for when the
        // real charge time is implemented.
    }

    // Tooltip for tool mining stats (harvest level and mining speed)
    public static void addToolStatsTooltip(List<Component> tooltipComponents, GearData data) {
        tooltipComponents.add(Component.literal(""));

        Component harvestValue = getHarvestValue(data);

        tooltipComponents.add(Component.translatable("tooltip.customgear.harvest_level")
                .append(Component.literal(": "))
                .append(harvestValue)
                .withStyle(ChatFormatting.GRAY));
        tooltipComponents.add(Component.translatable("tooltip.customgear.mining_speed",
                        String.format("%.1f", data.miningSpeed))
                .withStyle(ChatFormatting.GRAY));
    }

    private static @NotNull Component getHarvestValue(GearData data) {
        String harvestKey = switch (data.harvestLevel) {
            case 0  -> "tooltip.customgear.harvest_wood";
            case 1  -> "tooltip.customgear.harvest_stone";
            case 2  -> "tooltip.customgear.harvest_iron";
            case 3  -> "tooltip.customgear.harvest_diamond";
            case 4  -> "tooltip.customgear.harvest_netherite";
            default -> null;
        };

        return harvestKey != null
                ? Component.translatable(harvestKey)
                : Component.literal(String.valueOf(data.harvestLevel));
    }

    /**
     * The "Dropped by" section: each mob_drops entry in list order, its mobs
     * as "Cow 0-1 (25%)" (the amount a drop gives, then its chance, clamped as
     * MobDropHandler clamps them), and a note under the entry when Looting
     * raises either.
     */
    public static void appendMobDrops(ItemData data, List<Component> tooltip) {
        if (!detailsShown()) return;
        if (data == null || data.mobDrops == null) return;

        boolean header = false;
        for (ItemData.MobDropsData d : data.mobDrops) {
            List<String> visible = visibleEntities(d);
            if (visible.isEmpty()) continue; // drop disabled

            if (!header) {
                tooltip.add(Component.translatable("tooltip.customgear.dropped_by")
                        .withStyle(ChatFormatting.GOLD));
                header = true;
            }

            int min = Math.max(0, d.min);
            int max = Math.max(min, d.max);
            String amount = min == max ? String.valueOf(min) : min + "-" + max;
            String detail = " " + amount + " (" + formatChance(d.chance) + ")";

            int shown = Math.min(3, visible.size());
            for (int i = 0; i < shown; i++) {
                tooltip.add(Component.literal("• ").append(entityName(visible.get(i)))
                        .append(Component.literal(detail))
                        .withStyle(ChatFormatting.GRAY));
            }
            if (visible.size() > shown) {
                tooltip.add(Component.translatable("tooltip.customgear.dropped_by.more",
                        visible.size() - shown).withStyle(ChatFormatting.DARK_GRAY));
            }
            // Each entry has its own Looting mode, so its note sits under it.
            if (d.isLootingCount()) {
                tooltip.add(Component.literal("  ").append(
                        Component.translatable("tooltip.customgear.dropped_by.looting_count"))
                        .withStyle(ChatFormatting.DARK_GRAY));
            } else if (d.isLootingChance()) {
                tooltip.add(Component.literal("  ").append(
                        Component.translatable("tooltip.customgear.dropped_by.looting_chance"))
                        .withStyle(ChatFormatting.DARK_GRAY));
            }
        }
    }

    private static List<String> visibleEntities(ItemData.MobDropsData d) {
        List<String> visible = new ArrayList<>();
        if (d == null || d.entities == null) return visible;
        for (String e : d.entities) {
            if (e != null && !e.isBlank()) visible.add(e);
        }
        return visible;
    }

    /**
     * How one "entities" key reads: a mob's own name, "All <mod> mobs", "Any
     * mob", or a tag's name. Vanilla ships no names for entity tags, so the
     * mod's lang files carry them as tag.entity_type.<namespace>.<path> (the
     * key NeoForge uses for its c: tags); a tag nobody named reads as its path
     * made readable, as damage types do: #mymod:big_bosses is "Big bosses".
     */
    private static Component entityName(String key) {
        if (key.equals("all")) {
            return Component.translatable("tooltip.customgear.dropped_by.any_mob");
        }
        if (key.startsWith("#")) {
            ResourceLocation tag = ResourceLocation.tryParse(key.substring(1));
            return tag == null
                    ? Component.literal(key)
                    : Component.translatableWithFallback(
                            "tag.entity_type." + tag.getNamespace() + "." + tag.getPath().replace('/', '.'),
                            prettify(tag.getPath()));
        }
        if (key.endsWith(":*")) {
            return Component.translatable("tooltip.customgear.dropped_by.mod_mobs",
                    key.substring(0, key.length() - 2));
        }
        ResourceLocation rl = ResourceLocation.tryParse(key);
        return rl == null
                ? Component.literal(key)
                : BuiltInRegistries.ENTITY_TYPE.getOptional(rl)
                        .map(EntityType::getDescription)
                        .orElse(Component.literal(key));
    }

    /** "Resistances:" section for armor with damage_resistances. */
    public static void addDamageResistancesTooltip(List<Component> tooltip, GearData data, String piece) {
        if (!detailsShown()) return;
        Map<String, Double> res = ResistanceResolver.damageMap(data, piece);
        if (res == null || res.isEmpty()) return;

        List<Map.Entry<String, Double>> visible = new ArrayList<>();
        for (Map.Entry<String, Double> e : res.entrySet()) {
            if (e.getValue() == null || e.getValue() <= 0) continue;
            visible.add(e);
        }
        // Nothing displayable: return before adding the header, so no orphan
        // "Resistances:" line is left behind.
        if (visible.isEmpty()) return;

        tooltip.add(Component.literal(""));
        tooltip.add(Component.translatable("tooltip.customgear.resistances")
                .withStyle(ChatFormatting.GOLD));

        int shown = Math.min(MAX_RESIST_ENTRIES, visible.size());
        for (int i = 0; i < shown; i++) {
            Map.Entry<String, Double> e = visible.get(i);
            tooltip.add(Component.literal("• ")
                    .append(resistanceName(e.getKey()))
                    .append(Component.literal(" " + formatChance(e.getValue())))
                    .withStyle(ChatFormatting.GRAY));
        }
        if (visible.size() > shown) {
            tooltip.add(Component.translatable("tooltip.customgear.resistances.more",
                    visible.size() - shown).withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    private static Component resistanceName(String key) {
        boolean isTag = key.startsWith("#");
        String clean = isTag ? key.substring(1) : key;
        ResourceLocation rl = ResourceLocation.tryParse(clean);
        if (rl == null) return Component.literal(key);

        // Derived lang key: tooltip.customgear.resist.<namespace>.<path>
        String full = "tooltip.customgear.resist."
                + rl.getNamespace() + "." + rl.getPath().replace('/', '.');

        // Translated if the key exists; prettified path otherwise
        return Component.translatableWithFallback(full, prettify(rl.getPath()));
    }

    private static String prettify(String path) {
        String p = path.substring(path.lastIndexOf('/') + 1);
        if (p.startsWith("is_")) p = p.substring(3);
        p = p.replace('_', ' ');
        return p.isEmpty() ? p : Character.toUpperCase(p.charAt(0)) + p.substring(1);
    }

    /** "Resists attackers:" section — player: entries are hidden on purpose. */
    public static void addAttackerResistancesTooltip(List<Component> tooltip,
                                                     GearData data, String piece) {
        if (!detailsShown()) return;
        Map<String, Double> res = ResistanceResolver.attackerMap(data, piece);
        if (res == null || res.isEmpty()) return;

        // Player-specific entries stay out of the tooltip: they are usually a
        // surprise (event/troll armor) and showing them spoils it. They must not
        // reach the "…and N more" count either, or their existence leaks.
        List<Map.Entry<String, Double>> visible = new ArrayList<>();
        for (Map.Entry<String, Double> e : res.entrySet()) {
            if (e.getValue() == null || e.getValue() <= 0) continue;
            if (!data.showPlayerResistances && e.getKey().startsWith("player:")) continue;
            visible.add(e);
        }
        if (visible.isEmpty()) return;

        tooltip.add(Component.literal(""));
        tooltip.add(Component.translatable("tooltip.customgear.attacker_resistances")
                .withStyle(ChatFormatting.GOLD));

        int shown = Math.min(MAX_RESIST_ENTRIES, visible.size());
        for (int i = 0; i < shown; i++) {
            Map.Entry<String, Double> e = visible.get(i);
            tooltip.add(Component.literal("• ")
                    .append(attackerName(e.getKey()))
                    .append(Component.literal(" " + formatChance(e.getValue())))
                    .withStyle(ChatFormatting.GRAY));
        }
        if (visible.size() > shown) {
            tooltip.add(Component.translatable("tooltip.customgear.resistances.more",
                    visible.size() - shown).withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    /** As entityName, plus "player:Name", which only resistances accept. */
    private static Component attackerName(String key) {
        if (key.startsWith("player:")) {
            return Component.literal(key.substring(7));
        }
        return entityName(key);
    }

    /** "Conditional resistances:" section — one line per rule, capped like the rest. */
    public static void addConditionalResistancesTooltip(List<Component> tooltip,
                                                        GearData data, String piece) {
        if (!detailsShown()) return;
        List<GearData.ConditionalResistance> list = ResistanceResolver.conditionalList(data, piece);
        if (list == null || list.isEmpty()) return;

        List<GearData.ConditionalResistance> visible = new ArrayList<>();
        for (GearData.ConditionalResistance c : list) {
            if (c == null || c.amount <= 0) continue;
            if (!data.showPlayerResistances
                    && c.attacker != null && c.attacker.startsWith("player:")) continue;
            boolean hasDamage   = c.damage   != null && !c.damage.isBlank();
            boolean hasAttacker = c.attacker != null && !c.attacker.isBlank();
            if (!hasDamage && !hasAttacker) continue; // malformed rule: nothing to name
            visible.add(c);
        }
        if (visible.isEmpty()) return;

        tooltip.add(Component.literal(""));
        tooltip.add(Component.translatable("tooltip.customgear.conditional_resistances")
                .withStyle(ChatFormatting.GOLD));

        int shown = Math.min(MAX_RESIST_ENTRIES, visible.size());
        for (int i = 0; i < shown; i++) {
            GearData.ConditionalResistance c = visible.get(i);
            Component what = (c.damage != null && !c.damage.isBlank())
                    ? resistanceName(c.damage) : null;
            Component who = (c.attacker != null && !c.attacker.isBlank())
                    ? attackerName(c.attacker) : null;

            MutableComponent line = Component.literal("• ");
            if (what != null && who != null) {
                line.append(what).append(Component.literal(" ("))
                        .append(who).append(Component.literal(")"));
            } else if (what != null) {
                line.append(what);
            } else if (who != null) {
                line.append(who);
            }
            tooltip.add(line.append(Component.literal(" " + formatChance(c.amount)))
                    .withStyle(ChatFormatting.GRAY));
        }
        if (visible.size() > shown) {
            tooltip.add(Component.translatable("tooltip.customgear.resistances.more",
                    visible.size() - shown).withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    private static String formatChance(double chance) {
        double pct = chance * 100;
        return (pct == Math.floor(pct)) ? (int) pct + "%" : String.format("%.1f%%", pct);
    }

    /**
     * Whether the long sections should be drawn right now.
     * <p>
     * Stats stay visible because comparing two tools at a glance is the whole
     * point of a tooltip; effects, resistances and drops hide because they grow
     * with whatever the JSON declares and can fill the screen.
     * <p>
     * Screen is a client class. appendHoverText is only ever called client side
     * in practice, which is why every mod does this, but it is worth knowing.
     */
    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    public static boolean detailsShown() {
        return Screen.hasShiftDown();
    }

    /**
     * The line that tells the player there is more.
     * <p>
     * The key name is a parameter rather than part of the sentence so a
     * translator can put it wherever their language needs it — Sophisticated
     * does the same, and it is the reason to bother with the placeholder even
     * though the key is not configurable.
     */
    public static void addDetailsHint(List<Component> tooltip) {
        tooltip.add(Component.translatable("tooltip.customgear.hold_shift",
                        Component.translatable("tooltip.customgear.key.shift")
                                .withStyle(ChatFormatting.AQUA))
                .withStyle(ChatFormatting.GRAY));
    }

    /** Same shape, but naming what is hidden: a container shows its contents. */
    public static void addContentsHint(List<Component> tooltip) {
        tooltip.add(Component.translatable("tooltip.customgear.container.press_for_contents",
                        Component.translatable("tooltip.customgear.key.shift")
                                .withStyle(ChatFormatting.AQUA))
                .withStyle(ChatFormatting.GRAY));
    }

    /**
     * Whether this gear has any of the gated sections. Mirrors the early-return
     * guards of the add* methods above — a bow with no held effects should not
     * advertise a key that reveals nothing.
     */
    public static boolean hasDetails(GearData data, String piece) {
        if (data.heldEffects != null && !data.heldEffects.isEmpty()) return true;
        if (data.setBonus != null && data.setBonus.effects != null) return true;
        if (piece != null && data.pieceEffects != null) {
            List<GearData.EffectData> effects = data.pieceEffects.get(piece);
            if (effects != null && !effects.isEmpty()) return true;
        }
        return hasAnyResistances(data, piece);
    }

    public static boolean hasDetails(GearData data) {
        return hasDetails(data, null);
    }

    /**
     * Whether any resistance section would draw something.
     * <p>
     * Mirrors the three add* methods' filters, showPlayerResistances included:
     * announcing details that turn out to be hidden player-specific entries
     * would leak exactly what that flag exists to keep secret.
     */
    private static boolean hasAnyResistances(GearData data, String piece) {
        Map<String, Double> damage = ResistanceResolver.damageMap(data, piece);
        if (damage != null) {
            for (Map.Entry<String, Double> e : damage.entrySet()) {
                if (e.getValue() != null && e.getValue() > 0) return true;
            }
        }

        Map<String, Double> attacker = ResistanceResolver.attackerMap(data, piece);
        if (attacker != null) {
            for (Map.Entry<String, Double> e : attacker.entrySet()) {
                if (e.getValue() == null || e.getValue() <= 0) continue;
                if (!data.showPlayerResistances && e.getKey().startsWith("player:")) continue;
                return true;
            }
        }

        List<GearData.ConditionalResistance> conditional =
                ResistanceResolver.conditionalList(data, piece);
        if (conditional != null) {
            for (GearData.ConditionalResistance c : conditional) {
                if (c == null || c.amount <= 0) continue;
                if (!data.showPlayerResistances
                        && c.attacker != null && c.attacker.startsWith("player:")) continue;
                boolean hasDamage   = c.damage   != null && !c.damage.isBlank();
                boolean hasAttacker = c.attacker != null && !c.attacker.isBlank();
                if (!hasDamage && !hasAttacker) continue;
                return true;
            }
        }
        return false;
    }

    /**
     * Whether this item or food has any of the gated sections.
     * <p>
     * The eat-duration line does NOT count: it stays visible, so it is never
     * what the hint is announcing.
     */
    public static boolean hasDetails(ItemData data) {
        if (data == null) return false;

        if (data.onEatEffects != null && !data.onEatEffects.isEmpty()) return true;
        if (data.inventoryEffects != null && !data.inventoryEffects.isEmpty()) return true;
        if (data.wornEffects != null && !data.wornEffects.isEmpty()) return true;

        if (data.mobDrops != null) {
            for (ItemData.MobDropsData d : data.mobDrops) {
                if (!visibleEntities(d).isEmpty()) return true;
            }
        }
        return false;
    }
}