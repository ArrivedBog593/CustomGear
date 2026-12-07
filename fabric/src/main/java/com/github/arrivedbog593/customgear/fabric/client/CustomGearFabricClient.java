package com.github.arrivedbog593.customgear.fabric.client;

import com.github.arrivedbog593.customgear.client.ClientSetup;
import com.github.arrivedbog593.customgear.client.ContainerTooltip;
import com.github.arrivedbog593.customgear.client.ContainerTooltipRenderer;
import com.github.arrivedbog593.customgear.client.CustomContainerScreen;
import com.github.arrivedbog593.customgear.client.CustomGearKeys;
import com.github.arrivedbog593.customgear.Constants;
import com.github.arrivedbog593.customgear.client.ItemRenderers;
import com.github.arrivedbog593.customgear.client.FluidBucketColors;
import com.github.arrivedbog593.customgear.client.HelmetOverlays;
import com.github.arrivedbog593.customgear.client.ShieldTextures;
import com.github.arrivedbog593.customgear.client.render.ChestRenderer;
import com.github.arrivedbog593.customgear.client.render.CustomModelLayers;
import com.github.arrivedbog593.customgear.data.FluidData;
import com.github.arrivedbog593.customgear.network.CustomGearNetworking;
import com.github.arrivedbog593.customgear.network.HashCheckPayload;
import com.github.arrivedbog593.customgear.registry.ContainerRegistry;
import com.github.arrivedbog593.customgear.registry.FluidRegistry;
import com.github.arrivedbog593.customgear.registry.MenuRegistry;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry;
import net.fabricmc.fabric.api.client.render.fluid.v1.SimpleFluidRenderHandler;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.TooltipComponentCallback;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.Item;

/**
 * The "client" entry point in fabric.mod.json: what common/ needs registered
 * on the client, the Fabric way. Runs after the main entry point, so every
 * item, block and fluid is already registered.
 */
public class CustomGearFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ClientSetup.registerItemProperties();

        // Without this the menu opens server-side and the client silently does
        // nothing: no screen bound to the menu type, no window.
        MenuScreens.register(MenuRegistry.CONTAINER_MENU.get(), CustomContainerScreen::new);

        // Bakes the fixed chest mesh once, not once per container definition.
        EntityModelLayerRegistry.registerModelLayer(CustomModelLayers.CHEST_SINGLE, ChestRenderer::createSingleBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(CustomModelLayers.CHEST_LEFT, ChestRenderer::createDoubleBodyLeftLayer);
        EntityModelLayerRegistry.registerModelLayer(CustomModelLayers.CHEST_RIGHT, ChestRenderer::createDoubleBodyRightLayer);
        BlockEntityRenderers.register(ContainerRegistry.CONTAINER_BE.get(), ChestRenderer::new);

        TooltipComponentCallback.EVENT.register(data ->
                data instanceof ContainerTooltip tooltip ? new ContainerTooltipRenderer(tooltip) : null);

        for (KeyMapping key : CustomGearKeys.ALL) {
            KeyBindingHelper.registerKeyBinding(key);
        }

        registerItemRenderers();
        registerFluidRenderers();

        // A shield's texture may appear or go with each resource reload (F3+T).
        ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(
                new SimpleSynchronousResourceReloadListener() {
                    @Override
                    public ResourceLocation getFabricId() {
                        return ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "texture_caches");
                    }

                    @Override
                    public void onResourceManagerReload(ResourceManager manager) {
                        ShieldTextures.clearCache();
                        FluidBucketColors.clearCache();
                        HelmetOverlays.clearCache();
                    }
                });

        // No fluid_container loader here: a fluid's default bucket is an empty
        // bucket plus a white mask, which FluidBucketModel swaps for the
        // fluid's own sprite once baked. This colors either.
        ModelLoadingPlugin.register(plugin -> plugin.modifyModelAfterBake().register(FluidBucketModel::wrap));
        for (FluidRegistry.RegisteredFluid fluid : FluidRegistry.REGISTERED) {
            String id = fluid.data().id;
            ColorProviderRegistry.ITEM.register((stack, tintIndex) -> FluidBucketColors.fabric(id, tintIndex),
                    BuiltInRegistries.ITEM.get(Constants.id(id + "_bucket")));
        }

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

    /**
     * Chests, shulkers and shields draw through a BEWLR. Resolved on first
     * render, not here: the renderers need a running client to be built.
     */
    private static void registerItemRenderers() {
        for (Item item : ItemRenderers.itemsWithRenderers()) {
            BuiltinItemRendererRegistry.INSTANCE.register(item,
                    (stack, mode, pose, buffers, light, overlay) ->
                            ItemRenderers.forItem(item).renderByItem(stack, mode, pose, buffers, light, overlay));
        }
    }

    private static void registerFluidRenderers() {
        for (FluidRegistry.RegisteredFluid fluid : FluidRegistry.REGISTERED) {
            FluidData data = fluid.data();
            FluidRenderHandlerRegistry.INSTANCE.register(fluid.source().get(), fluid.flowing().get(),
                    new SimpleFluidRenderHandler(
                            FluidRegistry.resolveStillTexture(data),
                            FluidRegistry.resolveFlowingTexture(data),
                            FluidRegistry.tintColor(data)));
            BlockRenderLayerMap.INSTANCE.putFluids(RenderType.translucent(),
                    fluid.source().get(), fluid.flowing().get());
        }
    }
}
