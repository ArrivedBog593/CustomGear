package com.github.arrivedbog593.customgear.items.blocks;

import com.github.arrivedbog593.customgear.Constants;
import com.github.arrivedbog593.customgear.data.BlockData;
import com.github.arrivedbog593.customgear.util.BlockSoundResolver;
import com.github.arrivedbog593.customgear.util.LiveNames;
import com.github.arrivedbog593.customgear.util.MapColorResolver;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.jetbrains.annotations.NotNull;

import java.util.function.UnaryOperator;

/**
 * Generic block built from a BlockData JSON.
 * <p>
 * JSON properties:
 *  - light_level          → light emission (0-15)
 *  - destroy_time         → time to break with correct tool, in seconds (default: 3.0)
 *  - explosion_resistance → resistance to explosions (default: 3.0, obsidian: 1200)
 *  - sound                → block sound type (default: "stone")
 *  - required_tool        → tool that mines efficiently (see BlockTagLoader)
 *  - harvest_level        → tool tier required for drops (see BlockTagLoader)
 *  - texture              → model and texture configuration
 *  - names                → its name, read live (see getName)
 */
public class CustomBlock extends Block {

    public CustomBlock(BlockData data) {
        super(buildProperties(data));
    }

    /** For subtypes that had to adjust the properties before construction. */
    protected CustomBlock(Properties properties) {
        super(properties);
    }

    /** From the JSON, like items: a /customgear reload renames it at once. */
    @Override
    public @NotNull MutableComponent getName() {
        return LiveNames.block(this);
    }

    public static Properties buildProperties(BlockData data) {
        // The id must be set before the block is built ("Block id not set"),
        // and match the one it is registered under: every caller registers
        // its block as customgear:<data.id>.
        Properties props = BlockBehaviour.Properties.of()
                .setId(ResourceKey.create(Registries.BLOCK, Constants.id(data.id)))
                .mapColor(MapColorResolver.resolve(data.mapColor))
                .strength(data.destroyTime(), data.explosionResistance())
                .sound(BlockSoundResolver.resolve(data.sound));

        // Only gate drops when the block actually declares a tool/tier
        // requirement. Unconditional requiresCorrectToolForDrops() would make
        // blocks with NO mineable tag drop nothing with ANY tool.
        // "sword" is excluded: it only speeds up mining (sword_efficient tag),
        // it never gates drops — gating would leave the block lootless too.
        boolean gatesDrops = data.harvestLevel > 0;
        if (gatesDrops) {
            props = props.requiresCorrectToolForDrops();
        }

        if (data.lightLevel > 0) {
            int clamped = Math.clamp(data.lightLevel, 0, 15);
            props = props.lightLevel(state -> clamped);
        }

        return props;
    }

    /**
     * Overload for subtypes that need properties the JSON does not express.
     * <p>
     * The shulker forced this: its shape changes at runtime, and it stops
     * occluding while the lid is out, and none of that can be set after
     * construction — Properties are frozen the moment the Block is built.
     */
    public static Properties buildProperties(BlockData data,
                                             UnaryOperator<Properties> extra) {
        return extra.apply(buildProperties(data));
    }
}