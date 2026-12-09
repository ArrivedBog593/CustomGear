package com.github.arrivedbog593.customgear.client;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * customgear:fluid_bucket, the color of the liquid in a fluid's default
 * bucket on Fabric (see BlockModelGenerator.writeDefaultBucket): the item
 * tint source that took over from the item color handler, which 1.21.4
 * removed. NeoForge's fluid_container model tints its bucket itself.
 *
 * @param fluid  the fluid, customgear:&lt;id&gt;
 * @param sprite true for the fluid's sprite (its tint only), false for the
 *               mask the sprite could not replace (the whole color); see
 *               FluidBucketColors.fabric
 */
public record FluidBucketTint(Identifier fluid, boolean sprite) implements ItemTintSource {

    public static final MapCodec<FluidBucketTint> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Identifier.CODEC.fieldOf("fluid").forGetter(FluidBucketTint::fluid),
            Codec.BOOL.optionalFieldOf("sprite", false).forGetter(FluidBucketTint::sprite)
    ).apply(instance, FluidBucketTint::new));

    @Override
    public int calculate(@NotNull ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity) {
        return FluidBucketColors.fabric(fluid.getPath(), sprite
                ? FluidBucketColors.SPRITE_TINT_INDEX
                : FluidBucketColors.MASK_TINT_INDEX);
    }

    @Override
    public @NotNull MapCodec<FluidBucketTint> type() {
        return MAP_CODEC;
    }
}
