package dev.anmitali.homeostatic_heating;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import net.minecraft.resources.ResourceLocation;

public final class HeatingMod {

    public static final String MOD_ID = "homeostatic_heating";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    private HeatingMod() {
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }

}
