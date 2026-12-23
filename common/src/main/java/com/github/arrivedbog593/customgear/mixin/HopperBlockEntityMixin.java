package com.github.arrivedbog593.customgear.mixin;

import com.github.arrivedbog593.customgear.items.containers.CustomContainerBlock;
import com.github.arrivedbog593.customgear.items.containers.CustomContainerBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Hoppers, droppers and crafters against the shell half of a double chest
 * reach the inventory of the pair. Vanilla does this for its own chest only,
 * by class; any other block gives its own block entity, and the shell's is
 * one that no screen shows. Fabric asks here before its transfer API;
 * NeoForge asks its item capability first (see CustomGearNeoForge).
 */
@Mixin(HopperBlockEntity.class)
public abstract class HopperBlockEntityMixin {

    @Inject(method = "getBlockContainer", at = @At("HEAD"), cancellable = true)
    private static void customgear$pairInventory(Level level, BlockPos pos, BlockState state,
                                                 CallbackInfoReturnable<Container> cir) {
        if (!(state.getBlock() instanceof CustomContainerBlock block)) return;
        BlockPos target = block.inventoryPos(state, pos);
        if (!target.equals(pos) && level.getBlockEntity(target) instanceof CustomContainerBlockEntity be) {
            cir.setReturnValue(be);
        }
    }
}
