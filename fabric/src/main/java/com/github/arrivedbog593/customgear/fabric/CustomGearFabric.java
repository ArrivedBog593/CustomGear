package com.github.arrivedbog593.customgear.fabric;

import com.github.arrivedbog593.customgear.CustomGear;
import com.github.arrivedbog593.customgear.commands.CustomGearCommandHandler;
import com.github.arrivedbog593.customgear.events.AccessorySizeHandler;
import com.github.arrivedbog593.customgear.events.ArrowDamageHandler;
import com.github.arrivedbog593.customgear.events.CarriedEffectHandler;
import com.github.arrivedbog593.customgear.events.HeldEffectHandler;
import com.github.arrivedbog593.customgear.events.SetBonusHandler;
import com.github.arrivedbog593.customgear.items.containers.CustomContainerBlock;
import com.github.arrivedbog593.customgear.items.containers.CustomContainerBlockEntity;
import com.github.arrivedbog593.customgear.platform.registration.RegistryEntry;
import com.github.arrivedbog593.customgear.registry.ContainerRegistry;
import com.github.arrivedbog593.customgear.registry.FluidRegistry;
import com.github.arrivedbog593.customgear.util.LiveNames;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributeHandler;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;
import net.fabricmc.fabric.api.transfer.v1.item.InventoryStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;

/**
 * The "main" entry point in fabric.mod.json. Loads the content through
 * common/, then wires Fabric API's events to the mod's handlers. Damage, mob
 * drops, recipe patches and the dynamic pack have no Fabric API event and go
 * through this module's mixins instead.
 */
public class CustomGearFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        CustomGear.init();
        FabricNetworking.init();

        // A fluid's name in Fabric's transfer API (JEI, tanks): from the JSON,
        // like items, instead of its block's lang key. Only the source: a
        // fluid variant is never the flowing one.
        for (FluidRegistry.RegisteredFluid fluid : FluidRegistry.REGISTERED) {
            FluidVariantAttributes.register(fluid.source().get(), new FluidVariantAttributeHandler() {
                @Override
                public Component getName(FluidVariant variant) {
                    return LiveNames.fluid(fluid.data());
                }
            });
        }

        // Item storage of a double chest: both halves give the pair's
        // inventory. Fabric's fallback wraps the block entity it finds, and the
        // shell half's holds nothing, so pipes and Jade saw it as empty.
        for (RegistryEntry<Block> entry : ContainerRegistry.BLOCKS.getEntries()) {
            ItemStorage.SIDED.registerForBlocks((level, pos, state, be, side) -> {
                BlockPos target = state.getBlock() instanceof CustomContainerBlock block
                        ? block.inventoryPos(state, pos)
                        : pos;
                return level.getBlockEntity(target) instanceof CustomContainerBlockEntity c
                        ? InventoryStorage.of(c, side)
                        : null;
            }, entry.get());
        }

        CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, selection) ->
                CustomGearCommandHandler.register(dispatcher, buildContext));

        // NeoForge has a per-player tick event; here every player is visited
        // once per server tick, which is the same thing.
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                // First: what it removes, the other two put back in the same tick.
                CarriedEffectHandler.onPlayerTick(player);
                SetBonusHandler.onPlayerTick(player);
                HeldEffectHandler.onPlayerTick(player);
                AccessorySizeHandler.onPlayerTick(player);
            }
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            CarriedEffectHandler.onPlayerLoggedOut(handler.getPlayer());
            SetBonusHandler.onPlayerLoggedOut(handler.getPlayer());
            HeldEffectHandler.onPlayerLoggedOut(handler.getPlayer());
        });
        ServerEntityEvents.ENTITY_LOAD.register(ArrowDamageHandler::onEntityJoinLevel);

        // Accessories slot sizes (AccessorySizeHandler): on joining and on the
        // new player object a respawn creates (both a second later), and after
        // every data pack reload (Accessories rebuilds its slots on a load).
        // The sync on joining is left to JOIN, which waits for the client.
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
                AccessorySizeHandler.applySoon(handler.getPlayer()));
        ServerLifecycleEvents.SYNC_DATA_PACK_CONTENTS.register((player, joined) -> {
            if (!joined) AccessorySizeHandler.apply(player);
        });
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) ->
                AccessorySizeHandler.applySoon(newPlayer));
    }
}
