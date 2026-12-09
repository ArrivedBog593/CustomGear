package com.github.arrivedbog593.customgear.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * Reaches LivingEntity.shouldDropLoot, which is protected. It is vanilla's own
 * "may this mob drop loot" answer: false for a baby animal, true for every
 * monster (baby zombies drop like adults), so asking it beats guessing from
 * isBaby(). Since 1.21.2 it also says no with the mob_drops game rule off.
 */
@Mixin(LivingEntity.class)
public interface LivingEntityInvoker {

    @Invoker("shouldDropLoot")
    boolean customgear$shouldDropLoot(ServerLevel level);
}
