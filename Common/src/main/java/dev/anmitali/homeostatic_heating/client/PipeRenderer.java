package dev.anmitali.homeostatic_heating.client;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import dev.anmitali.homeostatic_heating.pipe.PipeActions;
import dev.anmitali.homeostatic_heating.pipe.PipeGeometry;
import dev.anmitali.homeostatic_heating.pipe.PipeGeometry.Kind;
import dev.anmitali.homeostatic_heating.pipe.PipeGeometry.Part;
import dev.anmitali.homeostatic_heating.pipe.PipeKey;
import dev.anmitali.homeostatic_heating.pipe.PipeNode;
import dev.anmitali.homeostatic_heating.pipe.PipeStore;
import dev.anmitali.homeostatic_heating.pipe.PipeStores;

public final class PipeRenderer {

    private static final int CHUNK_RADIUS = 4;
    private static final double RANGE_SQ = 32.0 * 32.0;
    private static final int CACHE_LIFETIME = 20;
    private static final double JOINT_HALF = PipeGeometry.PX * 1.5;

    private static final float[] FASTENED = {1.0F, 0.58F, 0.24F};
    private static final float[] LOOSE = {0.45F, 0.92F, 0.5F};

    private static final Map<PipeKey, List<Part>> CACHE = new HashMap<>();
    private static int cachedVersion = -1;
    private static long cachedAt;
    private static ClientLevel cachedLevel;

    private PipeRenderer() {
    }

    public static void render(PoseStack poseStack, Camera camera) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        LocalPlayer player = minecraft.player;

        if (level == null || player == null || !PipeActions.isRevealed(player)) {
            return;
        }

        PipeStore store = PipeStores.get(level);

        if (store.isEmpty()) {
            return;
        }

        long now = level.getGameTime();

        if (cachedLevel != level || cachedVersion != store.version() || now - cachedAt >= CACHE_LIFETIME) {
            CACHE.clear();
            cachedLevel = level;
            cachedVersion = store.version();
            cachedAt = now;
        }

        Vec3 cam = camera.getPosition();
        MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();
        VertexConsumer consumer = buffers.getBuffer(RenderType.lines());
        int centerX = BlockPos.containing(cam).getX() >> 4;
        int centerZ = BlockPos.containing(cam).getZ() >> 4;

        poseStack.pushPose();
        poseStack.translate(-cam.x, -cam.y, -cam.z);

        for (int dx = -CHUNK_RADIUS; dx <= CHUNK_RADIUS; dx++) {
            for (int dz = -CHUNK_RADIUS; dz <= CHUNK_RADIUS; dz++) {
                long chunkKey = ChunkPos.asLong(centerX + dx, centerZ + dz);

                if (!store.hasChunk(chunkKey)) {
                    continue;
                }

                for (PipeKey key : store.keysInChunk(chunkKey)) {
                    renderNode(poseStack, consumer, level, store, key, cam);
                }
            }
        }

        poseStack.popPose();
        buffers.endBatch(RenderType.lines());
    }

    private static void renderNode(PoseStack poseStack, VertexConsumer consumer, ClientLevel level, PipeStore store, PipeKey key, Vec3 cam) {
        BlockPos pos = key.pos();
        double dx = pos.getX() + 0.5 - cam.x;
        double dy = pos.getY() + 0.5 - cam.y;
        double dz = pos.getZ() + 0.5 - cam.z;

        if (dx * dx + dy * dy + dz * dz > RANGE_SQ) {
            return;
        }

        List<Part> parts = CACHE.get(key);

        if (parts == null) {
            parts = PipeGeometry.parts(level, store, key);
            CACHE.put(key, parts);
        }

        PipeNode node = store.get(pos, key.mount());
        float[] color = node != null && node.isFastened() ? FASTENED : LOOSE;

        poseStack.pushPose();
        poseStack.translate(pos.getX(), pos.getY(), pos.getZ());

        PoseStack.Pose pose = poseStack.last();

        for (Part part : parts) {
            if (part.kind() == Kind.ARM) {
                arm(consumer, pose, part.axis(), part.box(), color);
            }
            else if (part.kind() == Kind.BALL) {
                joint(consumer, pose, part.box(), color);
            }
        }

        poseStack.popPose();
    }

    private static void arm(VertexConsumer consumer, PoseStack.Pose pose, Axis axis, AABB box, float[] color) {
        double cx = (box.minX + box.maxX) * 0.5;
        double cy = (box.minY + box.maxY) * 0.5;
        double cz = (box.minZ + box.maxZ) * 0.5;

        switch (axis) {
            case X -> line(consumer, pose, box.minX, cy, cz, box.maxX, cy, cz, color);
            case Y -> line(consumer, pose, cx, box.minY, cz, cx, box.maxY, cz, color);
            default -> line(consumer, pose, cx, cy, box.minZ, cx, cy, box.maxZ, color);
        }
    }

    private static void joint(VertexConsumer consumer, PoseStack.Pose pose, AABB box, float[] color) {
        double cx = (box.minX + box.maxX) * 0.5;
        double cy = (box.minY + box.maxY) * 0.5;
        double cz = (box.minZ + box.maxZ) * 0.5;

        line(consumer, pose, cx - JOINT_HALF, cy, cz, cx + JOINT_HALF, cy, cz, color);
        line(consumer, pose, cx, cy - JOINT_HALF, cz, cx, cy + JOINT_HALF, cz, color);
        line(consumer, pose, cx, cy, cz - JOINT_HALF, cx, cy, cz + JOINT_HALF, color);
    }

    private static void line(VertexConsumer consumer, PoseStack.Pose pose, double x1, double y1, double z1, double x2, double y2, double z2, float[] color) {
        float nx = (float) (x2 - x1);
        float ny = (float) (y2 - y1);
        float nz = (float) (z2 - z1);
        float length = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);

        nx /= length;
        ny /= length;
        nz /= length;

        consumer.vertex(pose.pose(), (float) x1, (float) y1, (float) z1).color(color[0], color[1], color[2], 1.0F).normal(pose.normal(), nx, ny, nz).endVertex();
        consumer.vertex(pose.pose(), (float) x2, (float) y2, (float) z2).color(color[0], color[1], color[2], 1.0F).normal(pose.normal(), nx, ny, nz).endVertex();
    }

}
