package com.github.arrivedbog593.customgear.util;

import com.github.arrivedbog593.customgear.data.BlockData;
import com.github.arrivedbog593.customgear.data.FluidData;
import com.github.arrivedbog593.customgear.registry.BlockRegistry;
import com.github.arrivedbog593.customgear.registry.ContainerRegistry;
import com.github.arrivedbog593.customgear.registry.FluidRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;

import java.util.Map;

/**
 * Names of blocks, containers, fluids and buckets straight from their JSON,
 * the way items, food, armor, tools and weapons already take theirs: the
 * player's language, else en_us, else the id. They read the data the last
 * /customgear reload left, so a new name shows at once, with no F3+T.
 * <p>
 * The lang files are still generated, for anything that looks a key up
 * itself; nothing of this mod reads them for these names any more.
 */
public final class LiveNames {

    private LiveNames() {}

    /** The name in the player's language, else English, else the id. */
    public static String pick(Map<String, String> names, String id) {
        if (names == null || names.isEmpty()) return id;
        return names.getOrDefault(GearLookup.getCurrentLang(), names.getOrDefault("en_us", id));
    }

    /**
     * A block of this mod: a plain block, a placeable container or a fluid's
     * block. Anything else keeps its translated name.
     */
    public static MutableComponent block(Block block) {
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
        BlockData data = BlockRegistry.BLOCK_MAP.get(id);
        if (data == null) data = ContainerRegistry.CONTAINER_MAP.get(id);
        if (data != null) return Component.literal(pick(data.names, data.id));
        FluidData fluid = FluidRegistry.FLUID_MAP.get(id);
        if (fluid != null) return Component.literal(pick(fluid.names, fluid.id));
        return Component.translatable(block.getDescriptionId());
    }

    /** A fluid of this mod, by its id ("customgear:<id>"). */
    public static MutableComponent fluid(FluidData registered) {
        FluidData data = FluidRegistry.liveData(registered);
        return Component.literal(pick(data.names, data.id));
    }

    /** A fluid's bucket: bucket_names with {fluid_name}, else the default form. */
    public static MutableComponent bucket(FluidData registered) {
        FluidData data = FluidRegistry.liveData(registered);
        return Component.literal(bucketName(data, GearLookup.getCurrentLang()));
    }

    /**
     * The bucket's name in one language. Shared with the lang files, so the
     * two never disagree.
     */
    public static String bucketName(FluidData data, String lang) {
        String fluidName = data.names == null ? data.id
                : data.names.getOrDefault(lang, data.names.getOrDefault("en_us", data.id));
        if (data.bucketNames != null) {
            String template = data.bucketNames.getOrDefault(lang, data.bucketNames.get("en_us"));
            if (template != null) return template.replace("{fluid_name}", fluidName);
        }
        if (lang.equals("es_mx")) return "Cubeta de " + fluidName;
        if (lang.equals("es_es")) return "Cubo de " + fluidName;
        return fluidName + " Bucket";
    }
}
