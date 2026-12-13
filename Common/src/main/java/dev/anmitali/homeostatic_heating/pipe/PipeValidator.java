package dev.anmitali.homeostatic_heating.pipe;

import java.util.ArrayList;
import java.util.List;

import it.unimi.dsi.fastutil.longs.LongArrayList;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;

public final class PipeValidator {

    private PipeValidator() {
    }

    public static void tick(ServerLevel level) {
        if (level.getGameTime() % 20 != 3) {
            return;
        }

        PipeStore store = PipeStores.get(level);

        if (store.isEmpty()) {
            return;
        }

        List<PipeKey> invalid = new ArrayList<>();

        for (long chunkKey : new LongArrayList(store.chunkKeys())) {
            ChunkPos chunk = new ChunkPos(chunkKey);

            if (!level.hasChunk(chunk.x, chunk.z)) {
                continue;
            }

            for (PipeKey key : store.keysInChunk(chunkKey)) {
                if (Cells.isLoaded(level, key) && !Cells.isValid(level, key)) {
                    invalid.add(key);
                }
            }
        }

        for (PipeKey key : invalid) {
            PipeActions.dropNode(level, key);
        }
    }

}
