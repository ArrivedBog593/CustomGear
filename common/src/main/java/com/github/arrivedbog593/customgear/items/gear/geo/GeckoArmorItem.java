package com.github.arrivedbog593.customgear.items.gear.geo;

import com.github.arrivedbog593.customgear.data.GearData;
import com.github.arrivedbog593.customgear.items.gear.CustomArmorItem;
import com.github.arrivedbog593.customgear.platform.Services;
import com.github.arrivedbog593.customgear.resources.ModelConstants;
import com.github.arrivedbog593.customgear.resources.TextureRef;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animatable.manager.AnimatableManager;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;
import software.bernie.geckolib.renderer.base.GeoRenderState;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.function.Consumer;

/**
 * Armor piece that renders as a GeckoLib 3D model when worn.
 * <p>
 * Extends CustomArmorItem, so every stat, effect, set bonus and damage
 * resistance keeps working exactly the same — this class only changes HOW the
 * armor is drawn on the body.
 * <p>
 * This class is instantiated ONLY when GearRegistry confirms that
 * texture.armor_3d is declared AND GeckoLib is loaded. Everywhere else the
 * plain CustomArmorItem is registered instead, which is why the mod still
 * works without GeckoLib installed (the armor falls back to armor_layers).
 * <p>
 * Asset resolution follows the mod's usual texture "mode" grammar:
 * <ul>
 *   <li><b>custom</b> — armor_3d paths point to the user's own files; the
 *       GearModelGenerator has already copied them into the dynamic pack at
 *       customgear:geckolib/models/armor/&lt;id&gt;.geo.json (and siblings, where
 *       GeckoLib 5 looks), so the model reads them from there.</li>
 *   <li><b>reference</b> — armor_3d values are resource locations of assets
 *       shipped by another mod (or vanilla); they are used as-is, nothing is
 *       copied. NOTE: this makes that mod REQUIRED for the armor to render.</li>
 * </ul>
 */
public class GeckoArmorItem extends CustomArmorItem implements GeoItem {

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public GeckoArmorItem(GearData data, String piece) {
        super(data, piece);

        if (!Services.PLATFORM.isModLoaded("geckolib")) {
            throw new IllegalStateException(
                    "GeckoArmorItem('" + data.id + "', piece='" + piece + "') was instantiated "
                            + "but GeckoLib is not loaded. This class must only be created when "
                            + "GeckoLib is loaded — see the guard in "
                            + "GearRegistry.registerArmor().");
        }
    }

    @Override
    public @NotNull AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    @Override
    public void registerControllers(AnimatableManager.@NotNull ControllerRegistrar controllers) {
        // No controllers: animations declared in the .animation.json play through
        // GeckoLib's default handling. Custom controllers would need per-armor
        // animation names, which the JSON schema does not expose (yet).
    }

    @Override
    public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
        consumer.accept(new GeoRenderProvider() {
            private GeoArmorRenderer<?, ?> renderer;

            @Override
            public GeoArmorRenderer<?, ?> getGeoArmorRenderer(@NotNull ItemStack itemStack, @NotNull EquipmentSlot equipmentSlot) {
                if (this.renderer == null) {
                    this.renderer = new GeoArmorRenderer<>(
                            new GearArmorGeoModel(getGearDataDirect()));
                }
                return this.renderer;
            }
        });
    }

    /**
     * Resolves the three GeckoLib resources for this armor.
     * <p>
     * Each value decides for itself: a resource location points into another
     * mod's jar, which the generator deliberately left uncopied, so pointing at
     * the pack instead would find nothing. A file was copied under this gear's
     * id, so its path is derived rather than read.
     * <p>
     * GeckoLib 5 loads models from geckolib/models/ and animations from
     * geckolib/animations/, and names each by its path inside that folder
     * without the extension ("customgear:armor/<id>"). A reference written
     * for GeckoLib 4 ("othermod:geo/armor/x.geo.json") or 5
     * ("othermod:geckolib/models/armor/x.geo.json") comes down to the same
     * "othermod:armor/x". The texture keeps its full path, as before.
     */
    private static class GearArmorGeoModel extends GeoModel<GeckoArmorItem> {

        private final Identifier modelResource;
        private final Identifier textureResource;
        private final Identifier animationResource;

        GearArmorGeoModel(GearData data) {
            GearData.Armor3DData armor3d = data.texture != null ? data.texture.armor3d : null;

            this.modelResource = shortForm(resolve(armor3d == null ? null : armor3d.model,
                    "armor/" + data.id), "geckolib/", "models/", "geo/", ".json", ".geo");
            this.textureResource = resolve(armor3d == null ? null : armor3d.texture,
                    "textures/armor/" + data.id + ".png");
            this.animationResource = shortForm(resolve(armor3d == null ? null : armor3d.animation,
                    "armor/" + data.id), "geckolib/", "animations/", ".json", ".animations", ".animation");
        }

        /**
         * GeckoLib 5's name for a model or animation: the leading folders and
         * the trailing extensions given, removed in order where present.
         */
        private static Identifier shortForm(Identifier id, String... parts) {
            String path = id.getPath();
            for (String part : parts) {
                if (part.endsWith("/") && path.startsWith(part)) path = path.substring(part.length());
                else if (!part.endsWith("/") && path.endsWith(part)) path = path.substring(0, path.length() - part.length());
            }
            return id.withPath(path);
        }

        private static Identifier packLoc(String path) {
            return Identifier.fromNamespaceAndPath(ModelConstants.NAMESPACE, path);
        }

        /**
         * A reference is used as written; anything else was copied into the
         * pack under the derived path.
         */
        private static Identifier resolve(String value, String packPath) {
            if (value != null && TextureRef.kindOf(value) == TextureRef.Kind.REFERENCE) {
                Identifier rl = Identifier.tryParse(value);
                if (rl != null) return rl;
            }
            return packLoc(packPath);
        }

        @Override
        public @NotNull Identifier getModelResource(@NotNull GeoRenderState renderState) {
            return this.modelResource;
        }

        @Override
        public @NotNull Identifier getTextureResource(@NotNull GeoRenderState renderState) {
            return this.textureResource;
        }

        @Override
        public @NotNull Identifier getAnimationResource(@NotNull GeckoArmorItem animatable) {
            return this.animationResource;
        }
    }
}