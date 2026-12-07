package com.github.arrivedbog593.customgear.neoforge.client;

import com.github.arrivedbog593.customgear.Constants;
import com.github.arrivedbog593.customgear.client.ClientSetup;
import com.github.arrivedbog593.customgear.client.ContainerTooltip;
import com.github.arrivedbog593.customgear.client.ContainerTooltipRenderer;
import com.github.arrivedbog593.customgear.client.CustomContainerScreen;
import com.github.arrivedbog593.customgear.client.CustomGearConfigScreen;
import com.github.arrivedbog593.customgear.client.CustomGearKeys;
import com.github.arrivedbog593.customgear.client.ItemRenderers;
import com.github.arrivedbog593.customgear.client.FluidBucketColors;
import com.github.arrivedbog593.customgear.client.HelmetOverlays;
import com.github.arrivedbog593.customgear.client.ShieldTextures;
import com.github.arrivedbog593.customgear.client.render.ChestRenderer;
import com.github.arrivedbog593.customgear.client.render.CustomModelLayers;
import com.github.arrivedbog593.customgear.data.FluidData;
import com.github.arrivedbog593.customgear.neoforge.platform.NeoForgeFluidHelper;
import com.github.arrivedbog593.customgear.registry.ContainerRegistry;
import com.github.arrivedbog593.customgear.registry.FluidRegistry;
import com.github.arrivedbog593.customgear.registry.MenuRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.NotNull;

/**
 * Client glue for NeoForge: what common/ needs registered on the client, the
 * NeoForge way. Only loaded on the physical client.
 */
public final class NeoForgeClient {

    private NeoForgeClient() {}

    public static void init(IEventBus modBus) {
        // The Config button in the Mods list. Client side only, which is why it
        // is here and not in the mod constructor: the screen is a client class.
        ModList.get().getModContainerById(Constants.MOD_ID).ifPresent(container ->
                container.registerExtensionPoint(IConfigScreenFactory.class,
                        (mod, parent) -> new CustomGearConfigScreen(parent)));

        modBus.addListener(FMLClientSetupEvent.class, event ->
                event.enqueueWork(ClientSetup::registerItemProperties));

        // Without this the menu opens server-side and the client silently does
        // nothing: it receives the open packet, finds no screen bound to the
        // menu type, and drops it. No error, no window.
        modBus.addListener(RegisterMenuScreensEvent.class, event ->
                event.register(MenuRegistry.CONTAINER_MENU.get(), CustomContainerScreen::new));

        // Bakes the fixed chest mesh once, not once per container definition.
        modBus.addListener(EntityRenderersEvent.RegisterLayerDefinitions.class, event -> {
            event.registerLayerDefinition(CustomModelLayers.CHEST_SINGLE, ChestRenderer::createSingleBodyLayer);
            event.registerLayerDefinition(CustomModelLayers.CHEST_LEFT, ChestRenderer::createDoubleBodyLeftLayer);
            event.registerLayerDefinition(CustomModelLayers.CHEST_RIGHT, ChestRenderer::createDoubleBodyRightLayer);
        });

        // ONE renderer for the shared block entity type. It decides what to
        // draw by looking at the block, which is why a barrel passing through
        // here draws nothing at all.
        modBus.addListener(EntityRenderersEvent.RegisterRenderers.class, event ->
                event.registerBlockEntityRenderer(ContainerRegistry.CONTAINER_BE.get(), ChestRenderer::new));

        modBus.addListener(RegisterClientTooltipComponentFactoriesEvent.class, event ->
                event.register(ContainerTooltip.class, ContainerTooltipRenderer::new));

        // A shield's texture may appear or go with each resource reload (F3+T).
        modBus.addListener(RegisterClientReloadListenersEvent.class, event ->
                event.registerReloadListener((ResourceManagerReloadListener) manager -> {
                    ShieldTextures.clearCache();
                    FluidBucketColors.clearCache();
                    HelmetOverlays.clearCache();
                }));

        // A helmet's screen overlay, right after vanilla's camera overlays
        // (the carved pumpkin's). Mod layers do not inherit the F1 condition
        // of vanilla's group, so HelmetOverlays checks hideGui itself.
        modBus.addListener(RegisterGuiLayersEvent.class, event ->
                event.registerAbove(VanillaGuiLayers.CAMERA_OVERLAYS,
                        ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "helmet_overlay"),
                        (graphics, deltaTracker) -> HelmetOverlays.render(graphics)));

        // The liquid in a fluid's default bucket (neoforge:fluid_container) is
        // its sprite; the tint, which the sprite alone lacks, comes from here.
        modBus.addListener(RegisterColorHandlersEvent.Item.class, event -> {
            for (FluidRegistry.RegisteredFluid fluid : FluidRegistry.REGISTERED) {
                String id = fluid.data().id;
                event.register((stack, tintIndex) -> FluidBucketColors.dynamicModel(id, tintIndex),
                        BuiltInRegistries.ITEM.get(Constants.id(id + "_bucket")));
            }
        });

        modBus.addListener(RegisterKeyMappingsEvent.class, NeoForgeClient::registerKeys);
        modBus.addListener(RegisterClientExtensionsEvent.class, NeoForgeClient::registerExtensions);

        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event ->
                ClientSetup.onClientTick(Minecraft.getInstance()));
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingIn.class, event ->
                ClientSetup.onClientJoin(event.getPlayer()));
    }

    private static void registerKeys(RegisterKeyMappingsEvent event) {
        for (KeyMapping key : CustomGearKeys.GUI_ONLY) {
            key.setKeyConflictContext(KeyConflictContext.GUI);
        }
        for (KeyMapping key : CustomGearKeys.ALL) {
            event.register(key);
        }
    }

    private static void registerExtensions(RegisterClientExtensionsEvent event) {
        // Chests, shulkers and shields draw through a BEWLR. Resolved on first
        // render, not here: the renderers need a running client to be built.
        for (Item item : ItemRenderers.itemsWithRenderers()) {
            event.registerItem(new IClientItemExtensions() {
                @Override
                public @NotNull BlockEntityWithoutLevelRenderer getCustomRenderer() {
                    return ItemRenderers.forItem(item);
                }
            }, item);
        }

        for (FluidRegistry.RegisteredFluid fluid : FluidRegistry.REGISTERED) {
            FluidData data = fluid.data();
            event.registerFluidType(new IClientFluidTypeExtensions() {
                @Override
                public @NotNull ResourceLocation getStillTexture() {
                    return FluidRegistry.resolveStillTexture(data);
                }

                @Override
                public @NotNull ResourceLocation getFlowingTexture() {
                    return FluidRegistry.resolveFlowingTexture(data);
                }

                @Override
                public int getTintColor() {
                    return FluidRegistry.tintColor(data);
                }
            }, NeoForgeFluidHelper.typeOf(fluid.properties()));
        }
    }
}
