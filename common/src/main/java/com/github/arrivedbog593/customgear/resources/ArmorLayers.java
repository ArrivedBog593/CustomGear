package com.github.arrivedbog593.customgear.resources;

import com.github.arrivedbog593.customgear.Constants;
import com.github.arrivedbog593.customgear.data.GearData;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import org.jetbrains.annotations.Nullable;

/**
 * How a worn armor looks: its "armor_layers", as an equipment asset.
 * <p>
 * Since 1.21.2 a worn piece is drawn from the equipment asset its equippable
 * component names (assets/&lt;ns&gt;/equipment/&lt;name&gt;.json), whose "humanoid"
 * layer is what layer_1 was and "humanoid_leggings" what layer_2 was. Each
 * layer names a texture as &lt;ns&gt;:&lt;name&gt;, read from
 * textures/entity/equipment/&lt;layer type&gt;/&lt;name&gt;.png.
 * <p>
 * An armor with layers gets an asset of its own, customgear:&lt;gear id&gt;, which
 * the generator writes (GearModelGenerator); each layer in it is this mod's
 * copy of a file ("transparent" included) or another mod's texture by
 * reference. Without layers it is drawn as vanilla's iron, as before. The
 * item takes the asset id when it is built; the asset's content is
 * regenerated on every reload, so new layers show after F3+T.
 */
public final class ArmorLayers {

    public static final String LAYER_1 = "layer_1";
    public static final String LAYER_2 = "layer_2";
    public static final String TRANSPARENT = "transparent";

    private ArmorLayers() {}

    /** The equipment asset a piece of this armor set names. */
    public static ResourceKey<EquipmentAsset> assetId(GearData data) {
        return layer(data, LAYER_1) != null
                ? ResourceKey.create(EquipmentAssets.ROOT_ID, Constants.id(data.id))
                : EquipmentAssets.IRON;
    }

    /** Whether this armor set gets an equipment asset of its own (see {@link #assetId}). */
    public static boolean hasOwnAsset(GearData data) {
        return layer(data, LAYER_1) != null;
    }

    /**
     * The texture one layer names in the equipment asset, or null when that
     * layer cannot be used. Layer 2 falls back to layer 1's texture.
     */
    public static @Nullable Identifier texture(GearData data, String layerKey) {
        Identifier own = layer(data, layerKey);
        if (own == null && LAYER_2.equals(layerKey)) return layer(data, LAYER_1);
        return own;
    }

    private static @Nullable Identifier layer(GearData data, String layerKey) {
        if (data.texture == null || data.texture.armorLayers == null) return null;
        String value = data.texture.armorLayers.get(layerKey);
        if (value == null || value.isBlank()) return null;
        // A keyword, not a path: the generator writes a fully transparent PNG.
        if (TRANSPARENT.equals(value)) return Constants.id(data.id);
        return switch (TextureRef.kindOf(value)) {
            // A file is copied under this gear's id, one per layer type.
            case FILE -> Constants.id(data.id);
            case REFERENCE -> referencedTexture(value);
            case INVALID -> null;
        };
    }

    /**
     * Another mod's (or vanilla's) worn texture, in the short form an
     * equipment layer takes. Both the path seen in a 1.21.1 jar
     * ("minecraft:textures/models/armor/diamond_layer_1.png") and the one in
     * a 1.21.2+ jar ("minecraft:textures/entity/equipment/humanoid/diamond.png")
     * come down to "minecraft:diamond", so a pack written for either loads.
     */
    static Identifier referencedTexture(String value) {
        Identifier reference = Identifier.parse(value);
        String path = reference.getPath();
        for (String prefix : new String[]{"textures/", "models/armor/",
                "entity/equipment/humanoid_leggings/", "entity/equipment/humanoid/"}) {
            if (path.startsWith(prefix)) path = path.substring(prefix.length());
        }
        if (path.endsWith(".png")) path = path.substring(0, path.length() - ".png".length());
        for (String suffix : new String[]{"_layer_1", "_layer_2"}) {
            if (path.endsWith(suffix)) path = path.substring(0, path.length() - suffix.length());
        }
        return Identifier.fromNamespaceAndPath(reference.getNamespace(), path);
    }
}
