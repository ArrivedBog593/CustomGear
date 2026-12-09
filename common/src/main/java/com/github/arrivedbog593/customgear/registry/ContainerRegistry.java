package com.github.arrivedbog593.customgear.registry;

import com.github.arrivedbog593.customgear.data.ContainerContentData;
import com.github.arrivedbog593.customgear.data.ContainerData;
import com.github.arrivedbog593.customgear.items.CustomItemProperties;
import com.github.arrivedbog593.customgear.items.containers.*;
import com.github.arrivedbog593.customgear.platform.registration.RegistrationProvider;
import com.github.arrivedbog593.customgear.platform.registration.RegistryEntry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Registers containers: storage that exists either as a placeable block
 * (barrel, chest, shulker) or as a carried item (backpack).
 * <p>
 * WHY THIS IS NOT PART OF BlockRegistry: a backpack is not a block. Keeping
 * containers there would force that class to know which subtypes register a
 * Block and which register only an Item. Here the split lives in one place and
 * BlockRegistry goes back to knowing nothing about storage.
 * <p>
 * Three registration providers in one class is deliberate and not a workaround:
 * a container's Block, its BlockItem and the shared BlockEntityType are
 * registered together and reference each other. Splitting them across classes
 * would only mean two classes that have to import each other.
 * <p>
 * Several providers over the same registry and namespace are fine —
 * they are queues feeding the same registration event, not owners of it.
 */
public class ContainerRegistry {

    private static final Logger LOGGER = LoggerFactory.getLogger("CustomGear");

    public static final RegistrationProvider<Block> BLOCKS =
            RegistrationProvider.get(Registries.BLOCK);

    public static final RegistrationProvider<Item> ITEMS =
            RegistrationProvider.get(Registries.ITEM);

    public static final RegistrationProvider<BlockEntityType<?>> BLOCK_ENTITIES =
            RegistrationProvider.get(Registries.BLOCK_ENTITY_TYPE);

    /**
     * Container blocks collected while registering, so the block entity type
     * can declare exactly which blocks it is valid for. The type registers after
     * every block (see register), so by the time its supplier runs every holder
     * here resolves.
     */
    private static final List<RegistryEntry<CustomContainerBlock>> BLOCK_HOLDERS =
            new ArrayList<>();

    /**
     * ONE type for every custom container regardless of subtype or size.
     * <p>
     * The type's id ends up in the NBT of every placed block, so splitting it
     * per subtype would freeze three ids into people's worlds while the subtypes
     * are still being written — and a backpack, which is not a block at all,
     * would need its own branch regardless. The variation lives in the supplier
     * instead, where reorganising costs nothing.
     * <p>
     * Assigned by {@link #register} once every block is in: on Fabric the
     * supplier runs right away, and it must see the complete block list.
     */
    public static RegistryEntry<BlockEntityType<CustomContainerBlockEntity>> CONTAINER_BE;

    /**
     * Built as vanilla builds its own (BlockEntityType.register): its
     * constructor, opened by the access transformer and widener, since the
     * builder of before 1.21.2 is gone.
     */
    private static BlockEntityType<CustomContainerBlockEntity> buildBlockEntityType() {
        return new BlockEntityType<>(ContainerRegistry::blockEntityFor,
                BLOCK_HOLDERS.stream().map(RegistryEntry::get).collect(Collectors.toUnmodifiableSet()));
    }

    /** The block decides which block entity class backs it. */
    private static CustomContainerBlockEntity blockEntityFor(BlockPos pos, BlockState state) {
        if (state.getBlock() instanceof CustomChestBlock) {
            return new CustomChestBlockEntity(pos, state);
        }
        if (state.getBlock() instanceof CustomShulkerBlock) {
            return new CustomShulkerBlockEntity(pos, state);
        }
        return new CustomBarrelBlockEntity(pos, state);
    }

    /**
     * containerId → its definition, for runtime lookups.
     * <p>
     * Separate from BlockRegistry.BLOCK_MAP on purpose. That map holds
     * BlockData, so every read had to test whether the entry happened to be a
     * container; here absence means exactly one thing — the definition is gone —
     * which is what orphan rescue keys off.
     */
    public static final Map<Identifier, ContainerContentData> CONTAINER_MAP = new HashMap<>();

    public static void register(List<ContainerContentData> containerList) {
        for (ContainerContentData data : containerList) {
            if (data.container == null) continue;

            if (!data.container.isBlock()) {
                registerCarriedContainer(data);
                continue;
            }
            registerBlockContainer(data);
        }
        CONTAINER_BE = BLOCK_ENTITIES.register("container", ContainerRegistry::buildBlockEntityType);
    }

    private static void registerBlockContainer(ContainerContentData data) {
        RegistryEntry<CustomContainerBlock> blockHolder =
                BLOCKS.register(data.id, () -> blockFor(data));
        BLOCK_HOLDERS.add(blockHolder);
        ITEMS.register(data.id, () -> itemFor(data, blockHolder.get()));
        CONTAINER_MAP.put(Identifier.fromNamespaceAndPath("customgear", data.id), data);
        LOGGER.info("[CustomGear] Container registered: {} ({}, {} slots)",
                data.id, data.container.kind(), data.container.slots);
    }

    /**
     * A backpack registers an Item and no Block: there is nothing to place, so
     * the block registry never hears about it and BLOCK_HOLDERS stays free of
     * something the block entity type would choke on.
     */
    private static void registerCarriedContainer(ContainerContentData data) {
        ITEMS.register(data.id, () -> new CustomBackpackItem(data, containerItemProps(data, false)));
        CONTAINER_MAP.put(Identifier.fromNamespaceAndPath("customgear", data.id), data);
        LOGGER.info("[CustomGear] Container registered: {} (backpack, {} slots)",
                data.id, data.container.slots);
    }

    /**
     * The same item class for every shape: since 1.21.4 what draws a chest's
     * or shulker's item is its item definition (a special renderer, see
     * BlockModelGenerator.writeContainerItem), not a class to hang an item
     * renderer on.
     */
    private static BlockItem itemFor(ContainerContentData data, Block block) {
        return new CustomContainerBlockItem(block, containerItemProps(data, true));
    }

    /**
     * The subtype picks the block class. Anything not listed here was already
     * rejected by the parser, so reaching the default means the two lists have
     * drifted apart — worth failing loudly rather than guessing a shape.
     */
    private static CustomContainerBlock blockFor(ContainerContentData data) {
        if (ContainerData.KIND_BARREL.equals(data.container.kind())) {
            return new CustomBarrelBlock(data);
        }
        if (ContainerData.KIND_CHEST.equals(data.container.kind())) {
            return new CustomChestBlock(data);
        }
        if (ContainerData.KIND_SHULKER.equals(data.container.kind())) {
            return new CustomShulkerBlock(data);
        }
        throw new IllegalStateException(
                "No block class for container type '" + data.container.kind()
                        + "' on '" + data.id + "' — the parser accepted a subtype "
                        + "ContainerRegistry cannot build.");
    }

    /**
     * A keeps_contents container must NOT stack. Stacking merges two items into
     * one set of components, which is one inventory: place both, and each reads
     * the same contents (duplication), or one inventory is simply lost. An item
     * cannot stack conditionally on its components, so vanilla's shulker box is
     * stacksTo(1) whether it holds anything or not, and so is this.
     */
    private static Item.Properties containerItemProps(ContainerContentData data, boolean blockItem) {
        // A placed container's item keeps its block's translation key, as a
        // BlockItem did before 1.21.2; a backpack is an item of its own.
        Item.Properties p = CustomItemProperties.of(data.id);
        if (blockItem) p = p.useBlockDescriptionPrefix();
        if (data.fireResistant) p = p.fireResistant();
        return data.container.keepsContents() ? p.stacksTo(1) : p;
    }

    /**
     * Refreshes the definitions during /customgear reload. Slot count is baked
     * at registration and is NOT affected — everything else (names, drop
     * behaviour, columns, obstruction) reads this map live.
     */
    public static void updateContainerData(List<ContainerContentData> containerList) {
        CONTAINER_MAP.clear();
        for (ContainerContentData data : containerList) {
            CONTAINER_MAP.put(Identifier.fromNamespaceAndPath("customgear", data.id), data);
        }
        LOGGER.info("[CustomGear] Updated {} containers in registry", containerList.size());
    }
}