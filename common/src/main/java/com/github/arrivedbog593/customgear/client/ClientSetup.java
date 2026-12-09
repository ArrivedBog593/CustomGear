package com.github.arrivedbog593.customgear.client;

import com.github.arrivedbog593.customgear.client.render.ContainerItemRenderer;
import com.github.arrivedbog593.customgear.client.render.ShieldItemRenderer;
import com.github.arrivedbog593.customgear.network.CustomGearNetworking;
import com.github.arrivedbog593.customgear.network.OpenBackpackPayload;
import com.github.arrivedbog593.customgear.platform.Services;
import com.github.arrivedbog593.customgear.resources.ModelConstants;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.Map;

/**
 * Client behavior shared by every loader: what this mod adds to item
 * definitions, the open-backpack key and the WARN-mode chat warning. What each
 * loader registers in its own way (screens, renderers, model layers,
 * tooltips) lives in its client entry point.
 * <p>
 * Bows, crossbows and shields need nothing here any more: since 1.21.4 their
 * item definitions pick their frames with vanilla's own properties
 * (use_duration, crossbow/pull, charge_type, using_item), which work for any
 * item, where the item predicates before had to be registered per item.
 */
public class ClientSetup {

    /**
     * The conditional properties this mod's item definitions use, for each
     * loader to register before resources load (NeoForge by its event, Fabric
     * into vanilla's id mapper).
     */
    public static final Map<Identifier, MapCodec<? extends ConditionalItemModelProperty>> CONDITIONAL_PROPERTIES =
            Map.of(Identifier.parse(ModelConstants.BACKPACK_OPEN_PROPERTY), BackpackOpen.MAP_CODEC);

    /** The tint sources this mod's item definitions use, registered the same way. */
    public static final Map<Identifier, MapCodec<? extends ItemTintSource>> TINT_SOURCES =
            Map.of(Identifier.parse(ModelConstants.FLUID_BUCKET_TINT), FluidBucketTint.MAP_CODEC);

    /**
     * The special renderers this mod's item definitions use (shields, and
     * chest- and shulker-shaped containers), registered the same way. They
     * took over from the item renderers (BEWLR) of before 1.21.4.
     */
    public static final Map<Identifier, MapCodec<? extends SpecialModelRenderer.Unbaked>> SPECIAL_RENDERERS = Map.of(
            Identifier.parse(ModelConstants.SHIELD_RENDERER), ShieldItemRenderer.Unbaked.MAP_CODEC,
            Identifier.parse(ModelConstants.CONTAINER_RENDERER), ContainerItemRenderer.Unbaked.MAP_CODEC);

    /** Called by each loader once the local player has joined a world. */
    public static void onClientJoin(LocalPlayer player) {
        Component warning = CustomGearNetworking.takeMismatchWarning();
        if (warning != null) player.displayClientMessage(warning, false);
    }

    // ── Keys ──────────────────────────────────────────────────────────────────

    /**
     * Called by each loader at the end of every client tick. Acts outside any
     * screen only: inside one the container screen handles its own bindings,
     * and opening a backpack over an open chest would be confusing.
     */
    public static void onClientTick(Minecraft mc) {
        if (mc.screen != null || mc.player == null) return;
        while (CustomGearKeys.OPEN_BACKPACK.consumeClick()) {
            Services.NETWORK.sendToServer(new OpenBackpackPayload());
        }
    }
}
