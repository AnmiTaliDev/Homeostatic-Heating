package dev.anmitali.homeostatic_heating.network;

import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

import dev.anmitali.homeostatic_heating.HeatingMod;

public final class ForgeNetwork {

    private static final String VERSION = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(HeatingMod.id("main"), () -> VERSION, VERSION::equals, VERSION::equals);

    private ForgeNetwork() {
    }

    public static void init() {
        CHANNEL.registerMessage(0, RawMessage.class, RawMessage::encode, RawMessage::decode, RawMessage::handle);
    }

}
