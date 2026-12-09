package com.github.arrivedbog593.customgear.items.gear;

import com.github.arrivedbog593.customgear.data.GearData;
import com.github.arrivedbog593.customgear.items.CustomItemProperties;
import com.github.arrivedbog593.customgear.items.DynamicDurability;
import com.github.arrivedbog593.customgear.resources.ArmorLayers;
import com.github.arrivedbog593.customgear.util.GearLookup;
import com.github.arrivedbog593.customgear.util.TooltipHelper;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * One piece of an armor set. Since 1.21.2 armor is a plain Item with the
 * components vanilla's humanoidArmor builder gives it (armor attributes,
 * equippable, enchantable); how it looks when worn is its equipment asset
 * (see ArmorLayers).
 */
public class CustomArmorItem extends Item implements DynamicDurability {

    private final GearData initialGearData;
    private final String   piece;

    public CustomArmorItem(GearData data, String piece) {
        super(buildProps(data, piece));
        this.initialGearData = data;
        this.piece = piece;
    }

    private static Properties buildProps(GearData data, String piece) {
        GearData.PieceData pieceData = data.pieces.get(piece);
        ArmorType type = pieceToType(piece);
        ArmorMaterial material = new ArmorMaterial(
                // Unused: the piece's own durability replaces it below.
                1,
                Map.of(type, pieceData.defense),
                // 0 adds no enchantable component (CustomItemProperties).
                data.enchantability,
                SoundEvents.ARMOR_EQUIP_IRON,
                (float) pieceData.toughness,
                (float) pieceData.knockback_resistance,
                CustomItemProperties.NO_REPAIR,
                ArmorLayers.assetId(data));
        Properties p = CustomItemProperties.of(data.id + "_" + piece)
                .humanoidArmor(material, type)
                // The JSON gives each piece its own durability, not a
                // multiplier per piece type as vanilla's materials do.
                .durability(pieceData.durability);
        return data.fireResistant ? p.fireResistant() : p;
    }

    private GearData getGearData() {
        return GearLookup.getGearData(this, initialGearData);
    }

    /** Called by SetBonusHandler — keeps the existing public API. */
    public GearData getGearDataDirect() {
        return getGearData();
    }

    public String getPiece() {
        return piece;
    }

    @Override
    public int dynamicMaxDamage(@NotNull ItemStack stack) {
        GearData data = getGearData();
        if (data.pieces != null && data.pieces.containsKey(piece)) {
            int dur = data.pieces.get(piece).durability;
            return Math.max(dur, 0);
        }
        return 0;
    }

    private static ArmorType pieceToType(String piece) {
        return switch (piece) {
            case "helmet"     -> ArmorType.HELMET;
            case "chestplate" -> ArmorType.CHESTPLATE;
            case "leggings"   -> ArmorType.LEGGINGS;
            case "boots"      -> ArmorType.BOOTS;
            default -> throw new IllegalArgumentException("Invalid piece: " + piece);
        };
    }

    @Override
    public @NotNull Component getName(@NotNull ItemStack stack) {
        GearData data = getGearData();
        if (data.pieceNames == null) return super.getName(stack);

        String lang = GearLookup.getCurrentLang();
        Map<String, String> namesForLang = data.pieceNames.getOrDefault(lang, data.pieceNames.get("en_us"));
        if (namesForLang != null && namesForLang.containsKey(piece)) {
            return Component.literal(namesForLang.get(piece));
        }
        return super.getName(stack);
    }

    @Override
    @SuppressWarnings("deprecation") // still how an Item adds its own lines
    public void appendHoverText(@NotNull ItemStack stack, @NotNull Item.TooltipContext context,
                                @NotNull TooltipDisplay display, @NotNull Consumer<Component> adder,
                                @NotNull TooltipFlag flag) {
        List<Component> lines = new ArrayList<>();
        GearData data = getGearData();
        TooltipHelper.addPieceEffectsTooltip(lines, data, piece);
        TooltipHelper.addSetBonusTooltip(lines, data);
        TooltipHelper.addDamageResistancesTooltip(lines, data, piece);
        TooltipHelper.addAttackerResistancesTooltip(lines, data, piece);
        TooltipHelper.addConditionalResistancesTooltip(lines, data, piece);
        if (!TooltipHelper.detailsShown() && TooltipHelper.hasDetails(data, piece)) {
            TooltipHelper.addDetailsHint(lines);
        }
        // Vanilla writes the trim lines ("Upgrade:", pattern, material)
        // straight after these, with no gap of its own: one blank line keeps
        // them from reading as part of the last section. Only when there is
        // a section to end and a trim that will show.
        if (!lines.isEmpty() && stack.has(DataComponents.TRIM) && display.shows(DataComponents.TRIM)) {
            lines.add(Component.empty());
        }
        lines.forEach(adder);
    }
}
