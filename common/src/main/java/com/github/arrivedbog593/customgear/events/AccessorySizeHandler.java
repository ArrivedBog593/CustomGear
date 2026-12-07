package com.github.arrivedbog593.customgear.events;

import com.github.arrivedbog593.customgear.datapack.AccessorySlotLoader;
import com.github.arrivedbog593.customgear.platform.Services;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Tops a player's Accessories slots up to the sizes this mod's items ask for
 * (see AccessorySlotLoader and IAccessoryHelper#applySlotMinimums).
 * <p>
 * Called whenever those sizes may be lost or out of date: on joining, on
 * respawning (a new player object), after every data pack load (Accessories
 * rebuilds its slots then) and after /customgear reload (which may change the
 * sizes without a data pack load). Server side only; Accessories syncs the
 * result to the client.
 * <p>
 * On joining and respawning it waits a second ({@link #applySoon}): changed
 * right away, Accessories sends the new sizes before the client has the
 * player's accessories, drops them and logs "Unable to Sync Container Data
 * ... Capability is null on the Client". The slots were right anyway (its own
 * full sync comes later), but the error was ours.
 */
public final class AccessorySizeHandler {

    private static final int JOIN_DELAY_TICKS = 20;

    /** Players waiting for their sizes, with the ticks left. Weak: a player who leaves drops out. */
    private static final Map<Player, Integer> PENDING = new WeakHashMap<>();

    private AccessorySizeHandler() {}

    public static void apply(Player player) {
        if (!(player instanceof ServerPlayer)) return; // server side only
        Services.ACCESSORIES.applySlotMinimums(player, AccessorySlotLoader.accessoriesMinimums());
    }

    /** For a player the client has not set up yet: on joining or respawning. */
    public static void applySoon(Player player) {
        if (!(player instanceof ServerPlayer)) return; // server side only
        synchronized (PENDING) {
            PENDING.put(player, JOIN_DELAY_TICKS);
        }
    }

    /** Every server tick, for each player. */
    public static void onPlayerTick(Player player) {
        if (!(player instanceof ServerPlayer)) return; // server side only
        synchronized (PENDING) {
            Integer left = PENDING.get(player);
            if (left == null) return;
            if (left > 1) {
                PENDING.put(player, left - 1);
                return;
            }
            PENDING.remove(player);
        }
        apply(player);
    }
}
