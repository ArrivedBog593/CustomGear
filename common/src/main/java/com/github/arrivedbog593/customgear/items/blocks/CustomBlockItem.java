package com.github.arrivedbog593.customgear.items.blocks;

import com.github.arrivedbog593.customgear.util.LiveNames;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;

/**
 * The item of a plain block: a BlockItem whose name is the block's, read from
 * the JSON like every item's, so /customgear reload renames it at once.
 */
public class CustomBlockItem extends BlockItem {

    public CustomBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public @NotNull Component getName(@NotNull ItemStack stack) {
        return LiveNames.block(getBlock());
    }
}
