package com.github.arrivedbog593.customgear.fabric.client;

import com.github.arrivedbog593.customgear.Constants;
import com.github.arrivedbog593.customgear.client.ClientSetup;
import com.github.arrivedbog593.customgear.client.ContainerTooltip;
import com.github.arrivedbog593.customgear.client.ContainerTooltipRenderer;
import com.github.arrivedbog593.customgear.client.CustomContainerScreen;
import com.github.arrivedbog593.customgear.client.CustomGearKeys;
import com.github.arrivedbog593.customgear.client.FluidBucketColors;
import com.github.arrivedbog593.customgear.client.HelmetOverlays;
import com.github.arrivedbog593.customgear.client.ShieldTextures;
import com.github.arrivedbog593.customgear.client.render.ContainerRenderer;
import com.github.arrivedbog593.customgear.data.FluidData;
import com.github.arrivedbog593.customgear.network.CustomGearNetworking;
import com.github.arrivedbog593.customgear.network.HashCheckPayload;
import com.github.arrivedbog593.customgear.registry.ContainerRegistry;
import com.github.arrivedbog593.customgear.registry.FluidRegistry;
import com.github.arrivedbog593.customgear.registry.MenuRegistry;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry;
import net.fabricmc.fabric.api.client.render.fluid.v1.SimpleFluidRenderHandler;
import net.fabricmc.fabric.api.client.rendering.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.TooltipComponentCallback;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.color.item.ItemTintSources;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.item.ItemModels;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperties;
import net.minecraft.client.renderer.special.SpecialModelRenderers;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;

/**
 * The "client" entry point in fabric.mod.json: what common/ needs registered
 * on the client, the Fabric way. Runs after the main entry point, so every
 * item, block and fluid is already registered.
 */
public class CustomGearFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        // What this mod's item definitions use beyond vanilla's (ClientSetup),
        // before any resources load. Fabric API has no registry for these, so
        // straight into vanilla's id mappers (opened by the access widener).
        ClientSetup.CONDITIONAL_PROPERTIES.forEach(ConditionalItemModelProperties.ID_MAPPER::put);
        ClientSetup.TINT_SOURCES.forEach(ItemTintSources.ID_MAPPER::put);
        ClientSetup.SPECIAL_RENDERERS.forEach(SpecialModelRenderers.ID_MAPPER::put);

        // Without this the menu opens server-side and the client silently does
        // nothing: no screen bound to the menu type, no window.
        MenuScreens.register(MenuRegistry.CONTAINER_MENU.get(), CustomContainerScreen::new);

        // ONE renderer for the shared block entity type. It decides what to
        // draw by looking at the block, which is why a barrel passing through
        // here draws nothing at all.
        BlockEntityRenderers.register(ContainerRegistry.CONTAINER_BE.get(), ContainerRenderer::new);

        TooltipComponentCallback.EVENT.register(data ->
                data instanceof ContainerTooltip tooltip ? new ContainerTooltipRenderer(tooltip) : null);

        KeyMapping.Category.register(CustomGearKeys.CATEGORY.id());
        for (KeyMapping key : CustomGearKeys.ALL) {
            KeyBindingHelper.registerKeyBinding(key);
        }

        registerFluidRenderers();

        // A shield's texture may appear or go with each resource reload (F3+T).
        ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloader(Constants.id("texture_caches"),
                (ResourceManagerReloadListener) manager -> {
                    ShieldTextures.clearCache();
                    FluidBucketColors.clearCache();
                    HelmetOverlays.clearCache();
                });

        // No fluid_container model here: a fluid's default bucket is drawn by
        // the mod's own item model type, FluidBucketModel.
        ItemModels.ID_MAPPER.put(FluidBucketModel.TYPE, FluidBucketModel.MAP_CODEC);

        ClientTickEvents.END_CLIENT_TICK.register(ClientSetup::onClientTick);
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            if (client.player != null) ClientSetup.onClientJoin(client.player);
        });

        ClientConfigurationNetworking.registerGlobalReceiver(HashCheckPayload.TYPE, (payload, context) -> {
            Component reason = CustomGearNetworking.onHashCheck(payload);
            if (reason != null) {
                context.responseSender().disconnect(reason);
                return;
            }
            context.responseSender().sendPacket(CustomGearNetworking.createHashAck());
        });
    }

    private static void registerFluidRenderers() {
        for (FluidRegistry.RegisteredFluid fluid : FluidRegistry.REGISTERED) {
            FluidData data = fluid.data();
            FluidRenderHandlerRegistry.INSTANCE.register(fluid.source().get(), fluid.flowing().get(),
                    new SimpleFluidRenderHandler(
                            FluidRegistry.resolveStillTexture(data),
                            FluidRegistry.resolveFlowingTexture(data),
                            FluidRegistry.tintColor(data)));
            BlockRenderLayerMap.putFluids(ChunkSectionLayer.TRANSLUCENT,
                    fluid.source().get(), fluid.flowing().get());
        }
    }
}
