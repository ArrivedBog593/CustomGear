package com.github.arrivedbog593.customgear.mixin;

import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Reads AbstractArrow.baseDamage, which lost its public getter in 1.21.2:
 * the damage the arrow carries before a custom bow scales it (ArrowUtils).
 */
@Mixin(AbstractArrow.class)
public interface AbstractArrowAccessor {

    @Accessor("baseDamage")
    double customgear$getBaseDamage();
}
