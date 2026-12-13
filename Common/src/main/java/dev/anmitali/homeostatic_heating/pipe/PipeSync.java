package dev.anmitali.homeostatic_heating.pipe;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;

import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

import dev.anmitali.homeostatic_heating.network.PipePackets;
import dev.anmitali.homeostatic_heating.platform.Services;

public final class PipeSync {

    private static final int RADIUS = 6;
    private static final Map<UUID, Tracked> TRACKED = new HashMap<>();

    private static final class Tracked {

        private ResourceKey<Level> dimension;
        private final LongOpenHashSet chunks = new LongOpenHashSet();

    }

    private PipeSync() {
    }

    public static void tick(ServerLevel level) {
        if (level.getGameTime() % 10 != 0) {
            return;
        }

        PipeStore store = PipeStores.get(level);

        for (ServerPlayer player : level.players()) {
            Tracked tracked = TRACKED.get(player.getUUID());

            if (tracked == null) {
                tracked = new Tracked();
                TRACKED.put(player.getUUID(), tracked);
            }

            if (tracked.dimension != level.dimension()) {
                tracked.dimension = level.dimension();
                tracked.chunks.clear();
            }

            ChunkPos center = player.chunkPosition();
            LongOpenHashSet inRange = new LongOpenHashSet();

            for (int dx = -RADIUS; dx <= RADIUS; dx++) {
                for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                    ChunkPos chunk = new ChunkPos(center.x + dx, center.z + dz);
                    long chunkKey = chunk.toLong();

                    inRange.add(chunkKey);

                    if (!tracked.chunks.contains(chunkKey) && level.hasChunk(chunk.x, chunk.z)) {
                        tracked.chunks.add(chunkKey);

                        if (store.hasChunk(chunkKey)) {
                            sendChunk(player, store, chunkKey);
                        }
                    }
                }
            }

            LongIterator iterator = tracked.chunks.iterator();

            while (iterator.hasNext()) {
                if (!inRange.contains(iterator.nextLong())) {
                    iterator.remove();
                }
            }
        }

        if (level.getGameTime() % 1200 == 0) {
            TRACKED.keySet().removeIf(id -> level.getServer().getPlayerList().getPlayer(id) == null);
        }
    }

    public static void nodeChanged(ServerLevel level, PipeKey key, boolean present, boolean fastened) {
        long chunkKey = ChunkPos.asLong(key.pos());

        for (ServerPlayer player : level.players()) {
            Tracked tracked = TRACKED.get(player.getUUID());

            if (tracked != null && tracked.dimension == level.dimension() && tracked.chunks.contains(chunkKey)) {
                Services.PLATFORM.sendToClient(player, PipePackets.NODE, buf -> PipePackets.writeNode(buf, key, present, fastened));
            }
        }
    }

    private static void sendChunk(ServerPlayer player, PipeStore store, long chunkKey) {
        Services.PLATFORM.sendToClient(player, PipePackets.CHUNK, buf -> PipePackets.writeChunk(buf, chunkKey, store.keysInChunk(chunkKey), store));
    }

}
