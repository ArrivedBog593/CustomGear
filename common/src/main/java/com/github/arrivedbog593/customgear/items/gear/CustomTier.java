package com.github.arrivedbog593.customgear.items.gear;

import com.github.arrivedbog593.customgear.data.GearData;
import com.github.arrivedbog593.customgear.items.CustomItemProperties;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.level.block.Block;

/**
 * A tool or weapon's material, from its JSON. Vanilla's Tier became the
 * ToolMaterial record, which the item properties builders (sword, pickaxe,
 * axe...) take; this builds one from the same values the Tier gave.
 */
public final class CustomTier {

    private CustomTier() {}

    public static ToolMaterial material(GearData data) {
        return new ToolMaterial(
                incorrectBlocksForDrops(data.harvestLevel),
                data.durability > 0 ? data.durability : 64,
                data.miningSpeed > 0 ? data.miningSpeed : 1.0f,
                Math.max(data.attackDamageBonus, 0),
                // 0 adds no enchantable component (CustomItemProperties).
                data.enchantability,
                CustomItemProperties.NO_REPAIR);
    }

    /**
     * The attack damage to hand to the properties builder. It adds the
     * material's bonus on top, and the player's base damage of 1 adds itself,
     * so both come off here. What remains on the tooltip is
     * attack_damage × damage_multiplier + attack_damage_bonus: the multiplier
     * scales the base damage, and the bonus is added flat on top.
     */
    public static float attributeDamage(GearData data) {
        float multiplier = data.damageMultiplier > 0 ? data.damageMultiplier : 1.0f;
        return data.attackDamage * multiplier - 1;
    }

    /** The attack speed to hand to the properties builder: the player's base of 4 adds itself. */
    public static float attributeSpeed(GearData data) {
        return data.attackSpeed - 4;
    }

    private static TagKey<Block> incorrectBlocksForDrops(int harvestLevel) {
        return switch (harvestLevel) {
            case 0  -> BlockTags.INCORRECT_FOR_WOODEN_TOOL;
            case 1  -> BlockTags.INCORRECT_FOR_STONE_TOOL;
            case 2  -> BlockTags.INCORRECT_FOR_IRON_TOOL;
            case 3  -> BlockTags.INCORRECT_FOR_DIAMOND_TOOL;
            default -> BlockTags.INCORRECT_FOR_NETHERITE_TOOL;
        };
    }
}
