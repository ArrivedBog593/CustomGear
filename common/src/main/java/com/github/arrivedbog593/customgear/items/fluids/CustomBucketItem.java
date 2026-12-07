package com.github.arrivedbog593.customgear.items.fluids;

import com.github.arrivedbog593.customgear.data.FluidData;
import com.github.arrivedbog593.customgear.util.LiveNames;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import org.jetbrains.annotations.NotNull;

/**
 * A fluid's bucket: a plain BucketItem whose name comes from the JSON
 * (bucket_names, else the default form), like every item's, so
 * /customgear reload renames it at once.
 */
public class CustomBucketItem extends BucketItem {

    private final FluidData data;

    public CustomBucketItem(Fluid fluid, FluidData data, Properties properties) {
        super(fluid, properties);
        this.data = data;
    }

    @Override
    public @NotNull Component getName(@NotNull ItemStack stack) {
        return LiveNames.bucket(data);
    }
}
