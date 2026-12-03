package com.github.arrivedbog593.customgear.network;

import com.github.arrivedbog593.customgear.items.containers.BackpackAnchor;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/**
 * What the server tells the client when a container opens.
 * <p>
 * VERSIONED, and that is the point of this class existing at all. The fields
 * used to be written and read inline in two different files, field by field,
 * with no check of any kind: adding one on the server without touching the
 * client did not fail, it silently shifted every value after it — a container
 * with two thousand columns, a sort criterion that is not a criterion. Reading
 * the version first turns that into a clean refusal.
 * <p>
 * To add a field: append it at the END, bump VERSION, and read it only when the
 * incoming version is high enough. Never reorder, never remove.
 */
public record ContainerOpenData(int size, int columns, byte sortCriterion,
                                boolean sortDescending, boolean rejectsContainers,
                                int lockedSlot, BackpackAnchor backpack) {

    /**
     * 1: size, columns, criterion, descending. 2: + rejectsContainers.
     * 3: + lockedSlot. 4: + backpack.
     */
    private static final int VERSION = 4;

    /** For a block container, which has no backpack to point at. */
    public ContainerOpenData(int size, int columns, byte sortCriterion,
                             boolean sortDescending, boolean rejectsContainers, int lockedSlot) {
        this(size, columns, sortCriterion, sortDescending, rejectsContainers, lockedSlot, null);
    }

    // Wire tags for the backpack field. Never renumber.
    private static final byte NO_BACKPACK = 0;
    private static final byte IN_SLOT = 1;
    private static final byte IN_OFFHAND = 2;
    private static final byte IN_ACCESSORY = 3;

    public static final StreamCodec<RegistryFriendlyByteBuf, ContainerOpenData> STREAM_CODEC =
            StreamCodec.of((buf, data) -> data.write(buf), ContainerOpenData::read);

    public void write(RegistryFriendlyByteBuf buf) {
        buf.writeVarInt(VERSION);
        buf.writeVarInt(size);
        buf.writeVarInt(columns);
        buf.writeByte(sortCriterion);
        buf.writeBoolean(sortDescending);
        buf.writeBoolean(rejectsContainers);
        buf.writeVarInt(lockedSlot + 1);   // shifted: VarInt does not like -1
        writeBackpack(buf, backpack);
    }

    /**
     * Where the open backpack is, so the client can draw that one stack open.
     * The client cannot work it out alone: lockedSlot only covers the
     * inventory, and two backpacks can be worn at once.
     */
    private static void writeBackpack(RegistryFriendlyByteBuf buf, BackpackAnchor backpack) {
        switch (backpack) {
            case null -> buf.writeByte(NO_BACKPACK);
            case BackpackAnchor.InventorySlot(int index) -> {
                buf.writeByte(IN_SLOT);
                buf.writeVarInt(index);
            }
            case BackpackAnchor.Offhand() -> buf.writeByte(IN_OFFHAND);
            case BackpackAnchor.AccessorySlot(String identifier, int index) -> {
                buf.writeByte(IN_ACCESSORY);
                buf.writeUtf(identifier);
                buf.writeVarInt(index);
            }
        }
    }

    private static BackpackAnchor readBackpack(RegistryFriendlyByteBuf buf) {
        return switch (buf.readByte()) {
            case IN_SLOT -> new BackpackAnchor.InventorySlot(buf.readVarInt());
            case IN_OFFHAND -> new BackpackAnchor.Offhand();
            case IN_ACCESSORY -> new BackpackAnchor.AccessorySlot(buf.readUtf(), buf.readVarInt());
            default -> null;
        };
    }

    /**
     * Reads whatever the other side sent, filling anything it is too old to know
     * about with a safe default. An unknown FUTURE version is refused outright:
     * carrying on would read fields that are not there.
     */
    public static ContainerOpenData read(RegistryFriendlyByteBuf buf) {
        int version = buf.readVarInt();
        if (version > VERSION) {
            throw new IllegalStateException(
                    "[CustomGear] Container open packet is version " + version
                            + ", this side only understands " + VERSION
                            + ". The server and the client are running different mod versions.");
        }

        int size = buf.readVarInt();
        int columns = buf.readVarInt();
        byte criterion = buf.readByte();
        boolean descending = buf.readBoolean();

        // Default false: a container that never said it rejects anything is
        // treated as accepting everything, which is what version 1 did.
        boolean rejects = version >= 2 && buf.readBoolean();
        // Shifted by one on the wire so the "no locked slot" case is 0 rather
        // than a negative, which VarInt encodes in five bytes.
        int locked = version >= 3 ? buf.readVarInt() - 1 : -1;
        // Null: the client just never draws a backpack open.
        BackpackAnchor backpack = version >= 4 ? readBackpack(buf) : null;

        return new ContainerOpenData(size, columns, criterion, descending, rejects, locked, backpack);
    }
}