package dev.anmitali.homeostatic_heating.pipe;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

public final class PipeStores {

    private static PipeStore clientStore = new PipeStore();
    private static Level clientLevel;

    private PipeStores() {
    }

    public static PipeStore get(Level level) {
        if (level instanceof ServerLevel serverLevel) {
            return PipeSavedData.get(serverLevel).store();
        }

        if (level != clientLevel) {
            clientLevel = level;
            clientStore = new PipeStore();
        }

        return clientStore;
    }

    public static void markDirty(ServerLevel level) {
        PipeSavedData.get(level).setDirty();
    }

}
