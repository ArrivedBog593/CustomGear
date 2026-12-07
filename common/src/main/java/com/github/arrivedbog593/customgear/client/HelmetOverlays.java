package com.github.arrivedbog593.customgear.client;

import com.github.arrivedbog593.customgear.data.GearData;
import com.github.arrivedbog593.customgear.items.gear.CustomArmorItem;
import com.github.arrivedbog593.customgear.resources.ModelConstants;
import com.github.arrivedbog593.customgear.resources.TextureRef;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * A helmet's 'helmet_overlay': a texture drawn over the whole screen while it
 * is worn, the way vanilla draws the carved pumpkin's blur (Gui.
 * renderCameraOverlays): first person only, not while looking through a
 * spyglass, stretched to the screen, under the hotbar and hidden with F1.
 * Each loader calls {@link #render} right after vanilla's camera overlays:
 * NeoForge as a GUI layer above them, Fabric from the end of that method.
 * <p>
 * Same resolution as ShieldTextures: a file of the pack was copied by
 * GearModelGenerator to ModelConstants.helmetOverlayLoc; a reference
 * ("hybrid-aquatic:misc/diving_helmet_overlay") is expanded to its PNG. A
 * value with no texture behind it draws nothing and warns once, instead of
 * covering the screen in the missing-texture checkerboard. Cached per item and
 * value, so a /customgear reload that changes the value misses the cache with
 * no call from the command (which also runs on a dedicated server); cleared on
 * every resource reload (F3+T), which may add or remove the file.
 */
public final class HelmetOverlays {

    private static final Logger LOGGER = LoggerFactory.getLogger("CustomGear");

    private record Key(Item item, String value) {}

    private static final Map<Key, Optional<ResourceLocation>> CACHE = new ConcurrentHashMap<>();

    private HelmetOverlays() {}

    public static void clearCache() {
        CACHE.clear();
    }

    public static void render(GuiGraphics graphics) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        // hideGui (F1) checked here: NeoForge flattens vanilla's layer groups,
        // wrapping each vanilla layer in its group's condition, but a mod's
        // layer goes in without one (GuiLayerManager.add). On Fabric the
        // mixin runs inside the hidden group already; checking twice is free.
        if (player == null || minecraft.options.hideGui
                || !minecraft.options.getCameraType().isFirstPerson() || player.isScoping()) return;

        ItemStack head = player.getItemBySlot(EquipmentSlot.HEAD);
        if (!(head.getItem() instanceof CustomArmorItem helmet) || !"helmet".equals(helmet.getPiece())) return;
        // Live data, so /customgear reload changes it.
        GearData data = helmet.getGearDataDirect();
        if (data == null || data.texture == null || data.texture.refs == null) return;
        String value = data.texture.refs.get(ModelConstants.HELMET_OVERLAY);
        if (value == null) return;
        ResourceLocation texture = CACHE.computeIfAbsent(new Key(helmet, value),
                key -> Optional.ofNullable(resolve(helmet, data.id, value))).orElse(null);
        if (texture == null) return;

        // Vanilla's renderTextureOverlay, which is private.
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        graphics.blit(texture, 0, 0, -90, 0.0F, 0.0F, graphics.guiWidth(), graphics.guiHeight(),
                graphics.guiWidth(), graphics.guiHeight());
        RenderSystem.disableBlend();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
    }

    private static ResourceLocation resolve(CustomArmorItem helmet, String gearId, String value) {
        TextureRef.Kind kind = TextureRef.kindOf(value);
        ResourceLocation location = switch (kind) {
            case REFERENCE -> ResourceLocation.tryParse(TextureRef.expandTexturePath(value));
            case FILE -> ModelConstants.helmetOverlayLoc(BuiltInRegistries.ITEM.getKey(helmet).getPath());
            // The generator already said why.
            case INVALID -> null;
        };
        if (location == null) {
            if (kind == TextureRef.Kind.REFERENCE) {
                LOGGER.error("[CustomGear] Gear '{}': '{}' in '{}' is not a valid resource location.",
                        gearId, value, ModelConstants.HELMET_OVERLAY);
            }
            return null;
        }
        if (Minecraft.getInstance().getResourceManager().getResource(location).isEmpty()) {
            // A missing file was reported when the pack was built.
            if (kind == TextureRef.Kind.REFERENCE) {
                LOGGER.warn("[CustomGear] Gear '{}': no texture at '{}' for '{}' — no overlay is drawn.",
                        gearId, location, ModelConstants.HELMET_OVERLAY);
            }
            return null;
        }
        return location;
    }
}
