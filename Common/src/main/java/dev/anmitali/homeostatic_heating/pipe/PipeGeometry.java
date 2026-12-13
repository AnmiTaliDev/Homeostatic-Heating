package dev.anmitali.homeostatic_heating.pipe;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import dev.anmitali.homeostatic_heating.pipe.PipeLinks.Link;
import dev.anmitali.homeostatic_heating.pipe.PipeLinks.Type;

public final class PipeGeometry {

    public enum Kind {
        ARM,
        RING,
        BALL,
        STEM,
        PLATE,
        CAP
    }

    public record Part(Kind kind, Axis axis, AABB box) {
    }

    public static final double PX = 1.0 / 16.0;
    public static final double RADIUS = 2.0 * PX;
    public static final double WALL_DISTANCE = 4.0 * PX;
    public static final double CENTER_OFFSET = 0.5 - WALL_DISTANCE;
    public static final double BALL_HALF = 2.7 * PX;
    public static final double RING_HALF = 3.0 * PX;
    public static final double RING_LENGTH = 1.5 * PX;
    public static final double STUB_LENGTH = 2.0 * PX;

    private PipeGeometry() {
    }

    public static Vec3 center(Mount mount) {
        Vec3 c = new Vec3(0.5, 0.5, 0.5);

        return mount.isCore() ? c : c.relative(mount.direction(), CENTER_OFFSET);
    }

    public static List<Part> parts(Level level, PipeStore store, PipeKey key) {
        List<Link> links = PipeLinks.of(level, store, key);
        List<Part> parts = new ArrayList<>(links.size() * 2 + 3);
        Mount mount = key.mount();
        Vec3 c = center(mount);

        if (mount.isCore()) {
            for (Link link : links) {
                if (link.type() == Type.OPEN) {
                    addOpenStub(parts, c, link.dir());
                }
            }

            return parts;
        }

        Direction toWall = mount.direction();
        PipeNode node = store.get(key.pos(), mount);
        boolean fastened = node != null && node.isFastened();
        int lateral = 0;
        Axis lateralAxis = null;
        boolean collinear = true;

        for (Link link : links) {
            Direction d = link.dir();

            switch (link.type()) {
                case STRAIGHT -> parts.add(arm(c, c.relative(d, 0.5)));
                case MACHINE -> {
                    Vec3 end = c.relative(d, 0.5 + machineGap(level, link.machine(), d));

                    parts.add(arm(c, end));
                    parts.add(ring(end.relative(d, -RING_LENGTH * 0.5), d.getAxis(), RING_LENGTH, RING_HALF));
                }
                case CONCAVE -> {
                    Vec3 joint = c.relative(d, CENTER_OFFSET);

                    parts.add(arm(c, joint));

                    if (key.compareTo(link.node()) < 0) {
                        parts.add(ball(joint));
                    }
                }
                case CONVEX -> {
                    Vec3 joint = c.relative(d, 1.0 - CENTER_OFFSET);

                    parts.add(arm(c, joint));

                    if (key.compareTo(link.node()) < 0) {
                        parts.add(ball(joint));
                    }
                }
                case INWARD -> {
                    Vec3 plane = c.relative(toWall, WALL_DISTANCE);

                    parts.add(arm(c, plane));
                    parts.add(ring(plane.relative(toWall, -PX * 0.5), toWall.getAxis(), PX, 3.5 * PX));
                }
                default -> {
                }
            }

            if (link.type() != Type.INWARD) {
                lateral++;

                if (lateralAxis == null) {
                    lateralAxis = d.getAxis();
                }
                else if (lateralAxis != d.getAxis()) {
                    collinear = false;
                }
            }
        }

        boolean through = lateral == 2 && collinear;

        if (!through) {
            parts.add(ball(c));
        }
        else if (fastened) {
            parts.add(ring(c, lateralAxis, 2.0 * PX, 2.7 * PX));
        }

        if (fastened) {
            Vec3 plane = c.relative(toWall, WALL_DISTANCE);
            Vec3 stemStart = c.relative(toWall, RADIUS);

            parts.add(new Part(Kind.STEM, toWall.getAxis(), box(stemStart, plane, 1.5 * PX)));
            parts.add(new Part(Kind.PLATE, toWall.getAxis(), box(plane.relative(toWall, -PX), plane, 3.0 * PX)));
        }

        return parts;
    }

    private static double machineGap(Level level, BlockPos machine, Direction d) {
        AABB bounds = Cells.state(level, machine).getShape(level, machine).bounds();
        Axis axis = d.getAxis();
        double min = axis == Axis.X ? bounds.minX : axis == Axis.Y ? bounds.minY : bounds.minZ;
        double max = axis == Axis.X ? bounds.maxX : axis == Axis.Y ? bounds.maxY : bounds.maxZ;

        return d.getAxisDirection() == Direction.AxisDirection.POSITIVE ? min : 1.0 - max;
    }

    private static void addOpenStub(List<Part> parts, Vec3 c, Direction d) {
        Vec3 face = c.relative(d, 0.5);
        Vec3 tip = face.relative(d, STUB_LENGTH);

        parts.add(arm(face, tip));
        parts.add(ring(face.relative(d, PX * 0.5), d.getAxis(), PX, RING_HALF));
        parts.add(new Part(Kind.CAP, d.getAxis(), box(tip.relative(d, -PX * 0.25), tip.relative(d, PX * 0.02), RADIUS * 0.8)));
    }

    private static Part arm(Vec3 from, Vec3 to) {
        Axis axis = axisOf(from, to);

        return new Part(Kind.ARM, axis, box(from, to, RADIUS));
    }

    private static Part ring(Vec3 center, Axis axis, double length, double half) {
        double hx = axis == Axis.X ? length * 0.5 : half;
        double hy = axis == Axis.Y ? length * 0.5 : half;
        double hz = axis == Axis.Z ? length * 0.5 : half;

        return new Part(Kind.RING, axis, new AABB(center.x - hx, center.y - hy, center.z - hz, center.x + hx, center.y + hy, center.z + hz));
    }

    private static Part ball(Vec3 center) {
        return new Part(Kind.BALL, Axis.Y, new AABB(center.x - BALL_HALF, center.y - BALL_HALF, center.z - BALL_HALF,
            center.x + BALL_HALF, center.y + BALL_HALF, center.z + BALL_HALF));
    }

    private static AABB box(Vec3 a, Vec3 b, double radius) {
        Axis axis = axisOf(a, b);
        double rx = axis == Axis.X ? 0.0 : radius;
        double ry = axis == Axis.Y ? 0.0 : radius;
        double rz = axis == Axis.Z ? 0.0 : radius;

        return new AABB(Math.min(a.x, b.x) - rx, Math.min(a.y, b.y) - ry, Math.min(a.z, b.z) - rz,
            Math.max(a.x, b.x) + rx, Math.max(a.y, b.y) + ry, Math.max(a.z, b.z) + rz);
    }

    private static Axis axisOf(Vec3 a, Vec3 b) {
        double dx = Math.abs(a.x - b.x);
        double dy = Math.abs(a.y - b.y);
        double dz = Math.abs(a.z - b.z);

        if (dx >= dy && dx >= dz) {
            return Axis.X;
        }

        return dy >= dz ? Axis.Y : Axis.Z;
    }

}
