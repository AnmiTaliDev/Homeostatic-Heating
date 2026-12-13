package dev.anmitali.homeostatic_heating.network;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

import dev.anmitali.homeostatic_heating.HeatingMod;
import dev.anmitali.homeostatic_heating.pipe.Mount;
import dev.anmitali.homeostatic_heating.pipe.PipeKey;
import dev.anmitali.homeostatic_heating.pipe.PipeStore;

public final class PipePackets {

    public static final ResourceLocation CHUNK = HeatingMod.id("pipe_chunk");
    public static final ResourceLocation NODE = HeatingMod.id("pipe_node");
    public static final ResourceLocation ATTACK = HeatingMod.id("pipe_attack");

    public record Entry(BlockPos pos, Mount mount, boolean fastened) {
    }

    public record ChunkData(long chunk, List<Entry> entries) {
    }

    public record NodeData(BlockPos pos, Mount mount, boolean present, boolean fastened) {
    }

    private PipePackets() {
    }

    public static void writeChunk(FriendlyByteBuf buf, long chunk, List<PipeKey> keys, PipeStore store) {
        buf.writeLong(chunk);
        buf.writeVarInt(keys.size());

        for (PipeKey key : keys) {
            buf.writeLong(key.pos().asLong());
            buf.writeByte(key.mount().ordinal());
            buf.writeBoolean(store.get(key.pos(), key.mount()).isFastened());
        }
    }

    public static ChunkData readChunk(FriendlyByteBuf buf) {
        long chunk = buf.readLong();
        int count = buf.readVarInt();
        Entry[] entries = new Entry[count];

        for (int i = 0; i < count; i++) {
            BlockPos pos = BlockPos.of(buf.readLong());
            Mount mount = Mount.VALUES[buf.readByte()];

            entries[i] = new Entry(pos, mount, buf.readBoolean());
        }

        return new ChunkData(chunk, List.of(entries));
    }

    public static void writeNode(FriendlyByteBuf buf, PipeKey key, boolean present, boolean fastened) {
        buf.writeLong(key.pos().asLong());
        buf.writeByte(key.mount().ordinal());
        buf.writeBoolean(present);
        buf.writeBoolean(fastened);
    }

    public static NodeData readNode(FriendlyByteBuf buf) {
        BlockPos pos = BlockPos.of(buf.readLong());
        Mount mount = Mount.VALUES[buf.readByte()];
        boolean present = buf.readBoolean();

        return new NodeData(pos, mount, present, buf.readBoolean());
    }

}
