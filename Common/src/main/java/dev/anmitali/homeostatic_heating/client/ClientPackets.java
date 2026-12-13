package dev.anmitali.homeostatic_heating.client;

import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

import dev.anmitali.homeostatic_heating.network.PipePackets;
import dev.anmitali.homeostatic_heating.network.PipePackets.ChunkData;
import dev.anmitali.homeostatic_heating.network.PipePackets.Entry;
import dev.anmitali.homeostatic_heating.network.PipePackets.NodeData;
import dev.anmitali.homeostatic_heating.pipe.PipeStore;
import dev.anmitali.homeostatic_heating.pipe.PipeStores;

public final class ClientPackets {

    private ClientPackets() {
    }

    public static void handle(ResourceLocation channel, FriendlyByteBuf buf) {
        Minecraft minecraft = Minecraft.getInstance();

        if (channel.equals(PipePackets.CHUNK)) {
            ChunkData data = PipePackets.readChunk(buf);

            minecraft.execute(() -> applyChunk(minecraft, data));
        }
        else if (channel.equals(PipePackets.NODE)) {
            NodeData data = PipePackets.readNode(buf);

            minecraft.execute(() -> applyNode(minecraft, data));
        }
    }

    private static void applyChunk(Minecraft minecraft, ChunkData data) {
        if (minecraft.level == null) {
            return;
        }

        PipeStore store = PipeStores.get(minecraft.level);

        store.clearChunk(data.chunk());

        for (Entry entry : data.entries()) {
            store.put(entry.pos(), entry.mount(), entry.fastened());
        }
    }

    private static void applyNode(Minecraft minecraft, NodeData data) {
        if (minecraft.level == null) {
            return;
        }

        PipeStore store = PipeStores.get(minecraft.level);

        if (data.present()) {
            store.put(data.pos(), data.mount(), data.fastened());
        }
        else {
            store.remove(data.pos(), data.mount());
        }
    }

}
