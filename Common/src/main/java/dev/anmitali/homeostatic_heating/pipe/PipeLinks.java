package dev.anmitali.homeostatic_heating.pipe;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

public final class PipeLinks {

    public enum Type {
        STRAIGHT,
        CONCAVE,
        CONVEX,
        MACHINE,
        INWARD,
        OUTWARD,
        OPEN
    }

    public record Link(Type type, Direction dir, @Nullable PipeKey node, @Nullable BlockPos machine) {
    }

    private PipeLinks() {
    }

    public static List<Link> of(Level level, PipeStore store, PipeKey key) {
        return key.mount().isCore() ? core(level, store, key.pos()) : wall(level, store, key.pos(), key.mount());
    }

    private static List<Link> wall(Level level, PipeStore store, BlockPos pos, Mount mount) {
        List<Link> links = new ArrayList<>(5);
        Direction toWall = mount.direction();

        for (Direction d : Direction.values()) {
            if (d.getAxis() == toWall.getAxis()) {
                continue;
            }

            BlockPos next = pos.relative(d);
            BlockPos around = next.relative(toWall);

            if (store.has(next, mount)) {
                links.add(new Link(Type.STRAIGHT, d, new PipeKey(next, mount), null));
            }
            else if (store.has(pos, Mount.of(d))) {
                links.add(new Link(Type.CONCAVE, d, new PipeKey(pos, Mount.of(d)), null));
            }
            else if (store.has(around, Mount.of(d.getOpposite()))) {
                links.add(new Link(Type.CONVEX, d, new PipeKey(around, Mount.of(d.getOpposite())), null));
            }
            else if (Cells.machineAccepts(level, next, d.getOpposite(), toWall)) {
                links.add(new Link(Type.MACHINE, d, null, next));
            }
        }

        BlockPos host = pos.relative(toWall);

        if (store.has(host, Mount.CORE)) {
            links.add(new Link(Type.INWARD, toWall, new PipeKey(host, Mount.CORE), null));
        }
        else if (Cells.machineAccepts(level, host, toWall.getOpposite(), toWall)) {
            links.add(new Link(Type.INWARD, toWall, null, host));
        }

        return links;
    }

    private static List<Link> core(Level level, PipeStore store, BlockPos pos) {
        List<Link> links = new ArrayList<>(6);

        for (Direction d : Direction.values()) {
            BlockPos next = pos.relative(d);
            Mount facing = Mount.of(d.getOpposite());

            if (store.has(next, Mount.CORE)) {
                links.add(new Link(Type.STRAIGHT, d, new PipeKey(next, Mount.CORE), null));
            }
            else if (store.has(next, facing)) {
                links.add(new Link(Type.OUTWARD, d, new PipeKey(next, facing), null));
            }
            else if (Cells.machineAccepts(level, next, d.getOpposite(), null)) {
                links.add(new Link(Type.MACHINE, d, null, next));
            }
            else if (Cells.isPassable(level, next)) {
                links.add(new Link(Type.OPEN, d, null, null));
            }
        }

        return links;
    }

}
