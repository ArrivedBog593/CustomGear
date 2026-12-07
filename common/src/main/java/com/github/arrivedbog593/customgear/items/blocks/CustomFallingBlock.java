package com.github.arrivedbog593.customgear.items.blocks;

import com.github.arrivedbog593.customgear.data.BlockData;
import com.github.arrivedbog593.customgear.util.LiveNames;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.block.FallingBlock;
import org.jetbrains.annotations.NotNull;


/**
 * A block that falls when it has no support below, like sand or gravel.
 * <p>
 * Uses the vanilla FallingBlock physics — the block converts to a
 * FallingBlockEntity when unsupported, falls with gravity,
 * and becomes a block again when it lands.
 * <p>
 * JSON example:
 * {
 *   "id": "my_falling_block",
 *   "type": "block",
 *   "gravity": true,
 *   "texture": {
 *     "mode": "reference",
 *     "refs": { "all": "minecraft:block/sand" }
 *   }
 * }
 */
public class CustomFallingBlock extends FallingBlock {

    public CustomFallingBlock(BlockData data) {
        super(CustomBlock.buildProperties(data));
    }

    /** From the JSON, like items: a /customgear reload renames it at once. */
    @Override
    public @NotNull MutableComponent getName() {
        return LiveNames.block(this);
    }


    @Override
    protected @NotNull MapCodec<? extends FallingBlock> codec() {
        throw new UnsupportedOperationException(
                "CustomFallingBlock does not support codec serialization");
    }
}