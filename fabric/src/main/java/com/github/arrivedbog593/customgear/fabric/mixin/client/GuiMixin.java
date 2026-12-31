package com.github.arrivedbog593.customgear.fabric.mixin.client;

import com.github.arrivedbog593.customgear.client.HelmetOverlays;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A helmet's screen overlay, drawn where vanilla draws the carved pumpkin's:
 * at the end of the camera overlays, so it stays under the hotbar and hides
 * with F1. Fabric API has no GUI layers on 1.21.1 (HudRenderCallback draws on
 * top of everything); NeoForge registers a layer above camera_overlays.
 */
@Mixin(Gui.class)
public abstract class GuiMixin {

    @Inject(method = "extractCameraOverlays", at = @At("TAIL"))
    private void customgear$helmetOverlay(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        HelmetOverlays.render(graphics);
    }
}
