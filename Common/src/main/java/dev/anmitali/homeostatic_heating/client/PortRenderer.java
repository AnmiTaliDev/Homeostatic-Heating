package dev.anmitali.homeostatic_heating.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import dev.anmitali.homeostatic_heating.HeatingMod;
import dev.anmitali.homeostatic_heating.pipe.Mount;
import dev.anmitali.homeostatic_heating.pipe.PipeGeometry;
import dev.anmitali.homeostatic_heating.pipe.PipeKey;
import dev.anmitali.homeostatic_heating.pipe.PipeLinks;
import dev.anmitali.homeostatic_heating.pipe.PipeLinks.Link;
import dev.anmitali.homeostatic_heating.pipe.PipeLinks.Type;
import dev.anmitali.homeostatic_heating.pipe.PipeNode;
import dev.anmitali.homeostatic_heating.pipe.PipeStore;
import dev.anmitali.homeostatic_heating.pipe.PipeStores;

public class PortRenderer<T extends BlockEntity> implements BlockEntityRenderer<T> {

    private static final ResourceLocation TEXTURE = HeatingMod.id("textures/block/pipe_port.png");
    private static final float HALF = (float) PipeGeometry.RING_HALF;
    private static final float LIFT = 0.002F;

    public PortRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(T entity, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        Level level = entity.getLevel();

        if (level == null) {
            return;
        }

        PipeStore store = PipeStores.get(level);

        if (store.isEmpty()) {
            return;
        }

        BlockPos pos = entity.getBlockPos();
        VertexConsumer consumer = null;

        for (Direction side : Direction.values()) {
            BlockPos nodePos = pos.relative(side);
            PipeNode[] cell = store.cell(nodePos);

            if (cell == null) {
                continue;
            }

            for (int i = 0; i < cell.length; i++) {
                if (cell[i] == null) {
                    continue;
                }

                PipeKey key = new PipeKey(nodePos, Mount.VALUES[i]);

                for (Link link : PipeLinks.of(level, store, key)) {
                    if (link.type() == Type.MACHINE && pos.equals(link.machine())) {
                        if (consumer == null) {
                            consumer = buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
                        }

                        quad(consumer, poseStack, key, link.dir(), PipeGeometry.machineGap(level, pos, link.dir()), LevelRenderer.getLightColor(level, nodePos));
                    }
                }
            }
        }
    }

    private static void quad(VertexConsumer consumer, PoseStack poseStack, PipeKey key, Direction d, double gap, int light) {
        Vec3 c = PipeGeometry.center(key.mount());
        Vec3 face = c.relative(d, -0.5 + gap);
        Direction n = d.getOpposite();
        Axis axis = d.getAxis();
        Vec3 u = axis == Axis.Y ? new Vec3(1, 0, 0) : axis == Axis.X ? new Vec3(0, 0, 1) : new Vec3(1, 0, 0);
        Vec3 v = axis == Axis.Y ? new Vec3(0, 0, 1) : new Vec3(0, 1, 0);
        Vec3 o = face.relative(n, LIFT);
        Matrix4f pose = poseStack.last().pose();
        Matrix3f normal = poseStack.last().normal();

        vertex(consumer, pose, normal, o.add(u.scale(-HALF)).add(v.scale(-HALF)), 0.0F, 1.0F, n, light);
        vertex(consumer, pose, normal, o.add(u.scale(HALF)).add(v.scale(-HALF)), 1.0F, 1.0F, n, light);
        vertex(consumer, pose, normal, o.add(u.scale(HALF)).add(v.scale(HALF)), 1.0F, 0.0F, n, light);
        vertex(consumer, pose, normal, o.add(u.scale(-HALF)).add(v.scale(HALF)), 0.0F, 0.0F, n, light);
    }

    private static void vertex(VertexConsumer consumer, Matrix4f pose, Matrix3f normal, Vec3 p, float u, float v, Direction n, int light) {
        consumer.vertex(pose, (float) p.x, (float) p.y, (float) p.z).color(255, 255, 255, 255).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(normal, n.getStepX(), n.getStepY(), n.getStepZ()).endVertex();
    }

}
