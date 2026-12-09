package com.github.arrivedbog593.customgear.client;

import com.github.arrivedbog593.customgear.items.containers.BackpackAnchor;
import com.github.arrivedbog593.customgear.menu.CustomContainerMenu;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * customgear:backpack_open, the property a backpack's item definition
 * switches on to draw its item_open texture (see
 * GearModelGenerator.generateBackpackModels). Took over from the item
 * predicate of the same job, which 1.21.4 removed.
 * <p>
 * True while this exact stack's screen is open. Exact means the same
 * ItemStack object the backpack's anchor points at: with two backpacks worn,
 * only the open one changes. Client only, so other players never see it open.
 */
public record BackpackOpen() implements ConditionalItemModelProperty {

    public static final MapCodec<BackpackOpen> MAP_CODEC = MapCodec.unit(new BackpackOpen());

    @Override
    public boolean get(@NotNull ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity,
                       int seed, @NotNull ItemDisplayContext context) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !(player.containerMenu instanceof CustomContainerMenu menu)) {
            return false;
        }
        BackpackAnchor backpack = menu.getBackpack();
        return backpack != null && backpack.resolve(player) == stack;
    }

    @Override
    public @NotNull MapCodec<BackpackOpen> type() {
        return MAP_CODEC;
    }
}
