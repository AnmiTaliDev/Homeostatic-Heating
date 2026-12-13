package dev.anmitali.homeostatic_heating.pipe;

import it.unimi.dsi.fastutil.longs.LongArrayList;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import dev.anmitali.homeostatic_heating.HeatingMod;

public final class PipeSavedData extends SavedData {

    private static final String NAME = HeatingMod.MOD_ID + "_pipes";

    private final PipeStore store = new PipeStore();

    public static PipeSavedData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(PipeSavedData::load, PipeSavedData::new, NAME);
    }

    private static PipeSavedData load(CompoundTag tag) {
        PipeSavedData data = new PipeSavedData();
        ListTag list = tag.getList("nodes", Tag.TAG_COMPOUND);

        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            int mount = entry.getByte("mount");

            if (mount >= 0 && mount < Mount.VALUES.length) {
                data.store.put(BlockPos.of(entry.getLong("pos")), Mount.VALUES[mount], entry.getBoolean("fastened"));
            }
        }

        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();

        for (long chunkKey : new LongArrayList(store.chunkKeys())) {
            for (PipeKey key : store.keysInChunk(chunkKey)) {
                CompoundTag entry = new CompoundTag();

                entry.putLong("pos", key.pos().asLong());
                entry.putByte("mount", (byte) key.mount().ordinal());
                entry.putBoolean("fastened", store.get(key.pos(), key.mount()).isFastened());
                list.add(entry);
            }
        }

        tag.put("nodes", list);

        return tag;
    }

    public PipeStore store() {
        return store;
    }

}
