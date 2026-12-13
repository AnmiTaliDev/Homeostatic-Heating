package dev.anmitali.homeostatic_heating.pipe;

import java.util.ArrayList;
import java.util.List;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;

public final class PipeStore {

    private final Long2ObjectMap<PipeNode[]> cells = new Long2ObjectOpenHashMap<>();
    private final Long2ObjectMap<LongSet> chunks = new Long2ObjectOpenHashMap<>();
    private int version;

    public int version() {
        return version;
    }

    public PipeNode[] cell(BlockPos pos) {
        return cells.get(pos.asLong());
    }

    public PipeNode get(BlockPos pos, Mount mount) {
        PipeNode[] cell = cells.get(pos.asLong());

        return cell == null ? null : cell[mount.ordinal()];
    }

    public boolean has(BlockPos pos, Mount mount) {
        return get(pos, mount) != null;
    }

    public void put(BlockPos pos, Mount mount, boolean fastened) {
        version++;
        long cellKey = pos.asLong();
        PipeNode[] cell = cells.get(cellKey);

        if (cell == null) {
            cell = new PipeNode[Mount.VALUES.length];
            cells.put(cellKey, cell);

            long chunkKey = ChunkPos.asLong(pos);
            LongSet set = chunks.get(chunkKey);

            if (set == null) {
                set = new LongOpenHashSet();
                chunks.put(chunkKey, set);
            }

            set.add(cellKey);
        }

        PipeNode node = cell[mount.ordinal()];

        if (node == null) {
            cell[mount.ordinal()] = new PipeNode(fastened);
        }
        else {
            node.setFastened(fastened);
        }
    }

    public boolean remove(BlockPos pos, Mount mount) {
        version++;
        long cellKey = pos.asLong();
        PipeNode[] cell = cells.get(cellKey);

        if (cell == null || cell[mount.ordinal()] == null) {
            return false;
        }

        cell[mount.ordinal()] = null;

        for (PipeNode node : cell) {
            if (node != null) {
                return true;
            }
        }

        cells.remove(cellKey);

        long chunkKey = ChunkPos.asLong(pos);
        LongSet set = chunks.get(chunkKey);

        if (set != null) {
            set.remove(cellKey);

            if (set.isEmpty()) {
                chunks.remove(chunkKey);
            }
        }

        return true;
    }

    public List<PipeKey> keysInChunk(long chunkKey) {
        List<PipeKey> keys = new ArrayList<>();
        LongSet set = chunks.get(chunkKey);

        if (set == null) {
            return keys;
        }

        for (long cellKey : set) {
            BlockPos pos = BlockPos.of(cellKey);
            PipeNode[] cell = cells.get(cellKey);

            for (int i = 0; i < cell.length; i++) {
                if (cell[i] != null) {
                    keys.add(new PipeKey(pos, Mount.VALUES[i]));
                }
            }
        }

        return keys;
    }

    public void clearChunk(long chunkKey) {
        version++;
        LongSet set = chunks.remove(chunkKey);

        if (set != null) {
            for (long cellKey : set) {
                cells.remove(cellKey);
            }
        }
    }

    public boolean hasChunk(long chunkKey) {
        return chunks.containsKey(chunkKey);
    }

    public LongSet chunkKeys() {
        return chunks.keySet();
    }

    public boolean isEmpty() {
        return cells.isEmpty();
    }

}
