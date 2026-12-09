package com.github.arrivedbog593.customgear.fabric.mixin;

import com.github.arrivedbog593.customgear.items.fluids.CustomFluid;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluid;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Pouring a lava-like mod fluid sounds like lava. Vanilla picks the sound by
 * the lava tag; NeoForge asks the FluidType, which already answers this.
 */
@Mixin(BucketItem.class)
public abstract class BucketItemMixin {

    @Shadow
    @Final
    private Fluid content;

    @Inject(method = "playEmptySound", at = @At("HEAD"), cancellable = true)
    private void customgear$lavaLikeSound(@Nullable LivingEntity entity, LevelAccessor level, BlockPos pos,
                                          CallbackInfo ci) {
        if (content instanceof CustomFluid fluid && fluid.isLavaLike()) {
            level.playSound(entity, pos, SoundEvents.BUCKET_EMPTY_LAVA, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.gameEvent(entity, GameEvent.FLUID_PLACE, pos);
            ci.cancel();
        }
    }
}
