package com.github.arrivedbog593.customgear.items.containers;

import com.github.arrivedbog593.customgear.registry.ContainerRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.ChestLidController;
import net.minecraft.world.level.block.entity.LidBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;

/**
 * Adds the animated lid.
 * <p>
 * CLIENT SIDE ONLY, and that is what separates it from the shulker: nothing on
 * the server depends on how far this lid has swung. The server broadcasts an
 * opener count through a block event, and each client interpolates its own.
 */
public class CustomChestBlockEntity extends CustomContainerBlockEntity implements LidBlockEntity {

    private final ChestLidController lidController = new ChestLidController();

    public CustomChestBlockEntity(BlockPos pos, BlockState state) {
        super(ContainerRegistry.CONTAINER_BE.get(), pos, state);
    }

    @Override
    public float getOpenNess(float partialTick) {
        return lidController.getOpenness(partialTick);
    }

    /**
     * Block event 1 carries the opener count, exactly as vanilla's chest does.
     * The openers counter broadcasts it, and every client feeds it to its own
     * lid controller.
     */
    @Override
    public boolean triggerEvent(int id, int value) {
        if (id == 1) {
            lidController.shouldBeOpen(value > 0);
            return true;
        }
        return super.triggerEvent(id, value);
    }

    /**
     * A comparator against the shell half reads this inventory (see
     * CustomContainerBlock.getAnalogOutputSignal), but a change only tells the
     * neighbours of the half that holds it, so that comparator kept its old
     * signal until something else updated it. Tell the shell's neighbours too,
     * as vanilla's double chest marks both of its halves changed.
     */
    @Override
    public void setChanged() {
        super.setChanged();
        BlockState state = getBlockState();
        if (level == null || !(state.getBlock() instanceof CustomChestBlock)
                || state.getValue(CustomChestBlock.TYPE) == ChestType.SINGLE) return;
        level.updateNeighbourForOutputSignal(
                worldPosition.relative(CustomChestBlock.getConnectedDirection(state)), state.getBlock());
    }

    /** Advances the lid animation. Registered only on the client. */
    public static void lidAnimateTick(CustomChestBlockEntity be) {
        be.lidController.tickLid();
    }
}