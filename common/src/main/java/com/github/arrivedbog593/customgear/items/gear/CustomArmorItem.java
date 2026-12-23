package com.github.arrivedbog593.customgear.items.gear;

import com.github.arrivedbog593.customgear.items.DynamicDurability;
import com.github.arrivedbog593.customgear.items.RepairMaterial;
import com.github.arrivedbog593.customgear.data.GearData;
import com.github.arrivedbog593.customgear.resources.TextureRef;
import com.github.arrivedbog593.customgear.util.GearLookup;
import com.github.arrivedbog593.customgear.util.TooltipHelper;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.armortrim.ArmorTrim;
import net.minecraft.world.item.crafting.Ingredient;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CustomArmorItem extends ArmorItem implements DynamicDurability {

    private final GearData initialGearData;
    private final String   piece;

    public CustomArmorItem(GearData data, String piece) {
        super(
                buildMaterial(data, piece),
                pieceToType(piece),
                buildProps(data, piece)
        );
        this.initialGearData = data;
        this.piece = piece;
    }

    private static Properties buildProps(GearData data, String piece) {
        Properties p = new Properties().durability(data.pieces.get(piece).durability);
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
    public boolean isValidRepairItem(@NotNull ItemStack stack, @NotNull ItemStack material) {
        return RepairMaterial.repairs(stack, material);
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

    private static Holder<ArmorMaterial> buildMaterial(GearData data, String piece) {
        GearData.PieceData pieceData = data.pieces.get(piece);
        List<ArmorMaterial.Layer> layers = buildLayers(data);

        ArmorMaterial material = new ArmorMaterial(
                Map.of(
                        Type.HELMET,     piece.equals("helmet")     ? pieceData.defense : 0,
                        Type.CHESTPLATE, piece.equals("chestplate") ? pieceData.defense : 0,
                        Type.LEGGINGS,   piece.equals("leggings")   ? pieceData.defense : 0,
                        Type.BOOTS,      piece.equals("boots")      ? pieceData.defense : 0
                ),
                data.enchantability,
                SoundEvents.ARMOR_EQUIP_IRON,
                () -> Ingredient.EMPTY,
                layers,
                (float) pieceData.toughness,
                (float) pieceData.knockback_resistance
        );

        return Holder.direct(material);
    }

    private static List<ArmorMaterial.Layer> buildLayers(GearData data) {
        if (data.texture == null || data.texture.armorLayers == null) {
            return List.of(new ArmorMaterial.Layer(ResourceLocation.withDefaultNamespace("iron")));
        }

        String layer1 = data.texture.armorLayers.get("layer_1");
        if (layer1 == null || layer1.isBlank()) {
            return List.of(new ArmorMaterial.Layer(ResourceLocation.withDefaultNamespace("iron")));
        }

        // "transparent" points at the customgear location, where the generator
        // injected a fully transparent PNG.
        if ("transparent".equals(layer1)) {
            return List.of(new ArmorMaterial.Layer(
                    ResourceLocation.fromNamespaceAndPath("customgear", data.id)));
        }

        return switch (TextureRef.kindOf(layer1)) {
            case REFERENCE -> List.of(new ArmorMaterial.Layer(referencedTexture(layer1)));
            // A file was copied into the pack under this gear's id, and the
            // renderer appends the '_layer_N' itself.
            case FILE -> List.of(new ArmorMaterial.Layer(
                    ResourceLocation.fromNamespaceAndPath("customgear", data.id)));
            case INVALID -> List.of(new ArmorMaterial.Layer(
                    ResourceLocation.withDefaultNamespace("iron")));
        };
    }

    /**
     * Another mod's (or vanilla's) worn texture, in the form a layer takes:
     * the renderer adds 'textures/models/armor/' and '_layer_N.png' itself.
     * The bare name ("minecraft:diamond"), the path seen in a 1.21.1 jar
     * ("minecraft:models/armor/diamond_layer_1") and the one in a 1.21.2+ jar
     * ("minecraft:textures/entity/equipment/humanoid/diamond.png") all come
     * down to "minecraft:diamond", so a pack written for either loads.
     */
    private static ResourceLocation referencedTexture(String value) {
        ResourceLocation reference = ResourceLocation.parse(value);
        String path = reference.getPath();
        for (String prefix : new String[]{"textures/", "models/armor/",
                "entity/equipment/humanoid_leggings/", "entity/equipment/humanoid/"}) {
            if (path.startsWith(prefix)) path = path.substring(prefix.length());
        }
        if (path.endsWith(".png")) path = path.substring(0, path.length() - ".png".length());
        for (String suffix : new String[]{"_layer_1", "_layer_2"}) {
            if (path.endsWith(suffix)) path = path.substring(0, path.length() - suffix.length());
        }
        return ResourceLocation.fromNamespaceAndPath(reference.getNamespace(), path);
    }

    private static Type pieceToType(String piece) {
        return switch (piece) {
            case "helmet"     -> Type.HELMET;
            case "chestplate" -> Type.CHESTPLATE;
            case "leggings"   -> Type.LEGGINGS;
            case "boots"      -> Type.BOOTS;
            default -> throw new IllegalArgumentException("Invalid piece: " + piece);
        };
    }

    @Override
    public @NotNull net.minecraft.network.chat.Component getName(@NotNull ItemStack stack) {
        GearData data = getGearData();
        if (data.pieceNames == null) return super.getName(stack);

        String lang = GearLookup.getCurrentLang();
        Map<String, String> namesForLang = data.pieceNames.getOrDefault(lang, data.pieceNames.get("en_us"));
        if (namesForLang != null && namesForLang.containsKey(piece)) {
            return net.minecraft.network.chat.Component.literal(namesForLang.get(piece));
        }
        return super.getName(stack);
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack,
                                @NotNull Item.TooltipContext context,
                                @NotNull List<net.minecraft.network.chat.Component> tooltipComponents,
                                @NotNull net.minecraft.world.item.TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
        int before = tooltipComponents.size();
        GearData data = getGearData();
        TooltipHelper.addPieceEffectsTooltip(tooltipComponents, data, piece);
        TooltipHelper.addSetBonusTooltip(tooltipComponents, data);
        TooltipHelper.addDamageResistancesTooltip(tooltipComponents, data, piece);
        TooltipHelper.addAttackerResistancesTooltip(tooltipComponents, data, piece);
        TooltipHelper.addConditionalResistancesTooltip(tooltipComponents, data, piece);
        if (!TooltipHelper.detailsShown() && TooltipHelper.hasDetails(data, piece)) {
            TooltipHelper.addDetailsHint(tooltipComponents);
        }
        // Vanilla writes the trim lines ("Upgrade:", pattern, material)
        // straight after these, with no gap of its own: one blank line keeps
        // them from reading as part of the last section. Only when there is
        // a section to end and a trim that will show.
        if (tooltipComponents.size() > before && showsTrim(stack, context, tooltipFlag)) {
            tooltipComponents.add(net.minecraft.network.chat.Component.empty());
        }
    }

    /**
     * Whether the stack's trim adds tooltip lines: it may be hidden
     * (show_in_tooltip false), and ArmorTrim has no getter for that, so ask it.
     */
    private static boolean showsTrim(ItemStack stack, Item.TooltipContext context,
                                     net.minecraft.world.item.TooltipFlag flag) {
        ArmorTrim trim = stack.get(DataComponents.TRIM);
        if (trim == null) return false;
        List<net.minecraft.network.chat.Component> lines = new ArrayList<>();
        trim.addToTooltip(context, lines::add, flag);
        return !lines.isEmpty();
    }
}
