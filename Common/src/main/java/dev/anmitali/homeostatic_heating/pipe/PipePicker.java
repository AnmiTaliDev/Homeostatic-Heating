package dev.anmitali.homeostatic_heating.pipe;

import java.util.Optional;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import dev.anmitali.homeostatic_heating.pipe.PipeGeometry.Part;

public final class PipePicker {

    public record Hit(PipeKey key, AABB box, double distance) {
    }

    private PipePicker() {
    }

    public static Hit pick(Level level, Vec3 from, Vec3 direction, double reach) {
        PipeStore store = PipeStores.get(level);

        if (store.isEmpty()) {
            return null;
        }

        Vec3 to = from.add(direction.scale(reach));
        LongOpenHashSet cells = new LongOpenHashSet();

        for (double t = 0.0; t <= reach + 0.5; t += 0.5) {
            BlockPos center = BlockPos.containing(from.add(direction.scale(t)));

            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        cells.add(center.offset(dx, dy, dz).asLong());
                    }
                }
            }
        }

        Hit best = null;

        for (long cellKey : cells) {
            BlockPos pos = BlockPos.of(cellKey);
            PipeNode[] cell = store.cell(pos);

            if (cell == null) {
                continue;
            }

            for (int i = 0; i < cell.length; i++) {
                if (cell[i] == null) {
                    continue;
                }

                PipeKey key = new PipeKey(pos, Mount.VALUES[i]);

                for (Part part : PipeGeometry.parts(level, store, key)) {
                    AABB world = part.box().move(pos);
                    Optional<Vec3> hit = world.clip(from, to);

                    if (hit.isPresent()) {
                        double distance = hit.get().distanceTo(from);

                        if (best == null || distance < best.distance()) {
                            best = new Hit(key, world, distance);
                        }
                    }
                }
            }
        }

        return best;
    }

    public static AABB bounds(Level level, PipeKey key) {
        PipeStore store = PipeStores.get(level);
        AABB bounds = null;

        for (Part part : PipeGeometry.parts(level, store, key)) {
            AABB world = part.box().move(key.pos());

            bounds = bounds == null ? world : bounds.minmax(world);
        }

        return bounds;
    }

}
