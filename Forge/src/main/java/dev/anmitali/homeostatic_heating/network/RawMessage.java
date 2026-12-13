package dev.anmitali.homeostatic_heating.network;

import java.util.function.Supplier;

import io.netty.buffer.Unpooled;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import dev.anmitali.homeostatic_heating.HeatingEvents;
import dev.anmitali.homeostatic_heating.client.ClientPackets;

public record RawMessage(ResourceLocation channel, byte[] data) {

    public static void encode(RawMessage message, FriendlyByteBuf buf) {
        buf.writeResourceLocation(message.channel);
        buf.writeByteArray(message.data);
    }

    public static RawMessage decode(FriendlyByteBuf buf) {
        return new RawMessage(buf.readResourceLocation(), buf.readByteArray());
    }

    public static void handle(RawMessage message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();

        if (context.getDirection().getReceptionSide().isServer()) {
            ServerPlayer player = context.getSender();

            if (player != null && message.channel.equals(PipePackets.ATTACK)) {
                context.enqueueWork(() -> HeatingEvents.onAttackPacket(player));
            }
        }
        else {
            FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.wrappedBuffer(message.data));

            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientPackets.handle(message.channel, buf));
        }

        context.setPacketHandled(true);
    }

}
