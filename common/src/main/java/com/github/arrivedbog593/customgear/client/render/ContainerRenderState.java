package com.github.arrivedbog593.customgear.client.render;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.properties.ChestType;
import org.jetbrains.annotations.Nullable;

/**
 * What ContainerRenderer draws a placed chest or shulker with, read from the
 * block entity once per frame (extractRenderState) before anything is drawn:
 * since 1.21.9 a block entity renderer submits from this, not from the block
 * entity itself.
 */
public class ContainerRenderState extends BlockEntityRenderState {

    public enum Shape { NONE, CHEST, SHULKER }

    /** NONE for a barrel, whose model is baked: nothing to draw here. */
    public Shape shape = Shape.NONE;
    /** The PNG it draws with (ContainerTextures), straight, not from an atlas. */
    public @Nullable Identifier texture;
    /** Chest: which half, or a single chest. */
    public ChestType chestType = ChestType.SINGLE;
    /** Chest: the way it faces, as a rotation about Y in degrees. */
    public float yRot;
    /** Shulker: the way its lid opens. */
    public Direction facing = Direction.UP;
    /** How far open, 0 to 1: the chest's lid (eased already) or the shulker's. */
    public float openness;
}
