package dev.anmitali.homeostatic_heating.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import dev.anmitali.homeostatic_heating.network.PipePackets;
import dev.anmitali.homeostatic_heating.pipe.PipeActions;
import dev.anmitali.homeostatic_heating.pipe.PipePicker;
import dev.anmitali.homeostatic_heating.platform.Services;

public final class PipeClient {

    private static final long ATTACK_COOLDOWN = 4L;

    private static long lastAttack = -ATTACK_COOLDOWN;

    private PipeClient() {
    }

    public static boolean onAttack(Player player) {
        if (PipeActions.pickFor(player) == null) {
            return false;
        }

        long now = player.level().getGameTime();

        if (now - lastAttack >= ATTACK_COOLDOWN) {
            lastAttack = now;
            Services.PLATFORM.sendToServer(PipePackets.ATTACK, buf -> {
            });
        }

        return true;
    }

    public static boolean renderOutline(PoseStack poseStack, Camera camera) {
        Player player = Minecraft.getInstance().player;

        if (player == null) {
            return false;
        }

        PipePicker.Hit hit = PipeActions.pickFor(player);

        if (hit == null) {
            return false;
        }

        Vec3 cam = camera.getPosition();
        MultiBufferSource.BufferSource buffers = Minecraft.getInstance().renderBuffers().bufferSource();
        VertexConsumer consumer = buffers.getBuffer(RenderType.lines());

        LevelRenderer.renderLineBox(poseStack, consumer, hit.box().move(-cam.x, -cam.y, -cam.z), 0.0F, 0.0F, 0.0F, 0.4F);
        buffers.endBatch(RenderType.lines());

        return true;
    }

}
