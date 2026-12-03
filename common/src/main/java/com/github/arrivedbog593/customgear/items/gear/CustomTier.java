package com.github.arrivedbog593.customgear.items.gear;

import com.github.arrivedbog593.customgear.data.GearData;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;

public class CustomTier implements Tier {

    private final GearData data;

    public CustomTier(GearData data) {
        this.data = data;
    }

    @Override
    public int getUses() {
        return data.durability > 0 ? data.durability : 64;
    }

    @Override
    public float getSpeed() {
        return data.miningSpeed > 0 ? data.miningSpeed : 1.0f;
    }

    @Override
    public float getAttackDamageBonus() {
        return data.attackDamageBonus > 0 ? data.attackDamageBonus : 0;
    }

    /**
     * The attack damage to hand to createAttributes. That method adds this
     * tier's bonus on top, and the player's base damage of 1 adds itself, so
     * both come off here. What remains on the tooltip is
     * attack_damage × damage_multiplier + attack_damage_bonus: the multiplier
     * scales the base damage, and the bonus is added flat on top.
     */
    public float attributeDamage() {
        float multiplier = data.damageMultiplier > 0 ? data.damageMultiplier : 1.0f;
        return data.attackDamage * multiplier - 1;
    }

    @Override
    @NotNull
    public TagKey<Block> getIncorrectBlocksForDrops() {
        return switch (data.harvestLevel) {
            case 0  -> BlockTags.INCORRECT_FOR_WOODEN_TOOL;
            case 1  -> BlockTags.INCORRECT_FOR_STONE_TOOL;
            case 2  -> BlockTags.INCORRECT_FOR_IRON_TOOL;
            case 3  -> BlockTags.INCORRECT_FOR_DIAMOND_TOOL;
            default -> BlockTags.INCORRECT_FOR_NETHERITE_TOOL;
        };
    }

    @Override
    public int getEnchantmentValue() {
        return data.enchantability;
    }

    @Override
    @NotNull
    public Ingredient getRepairIngredient() {
        return Ingredient.EMPTY;
    }
}