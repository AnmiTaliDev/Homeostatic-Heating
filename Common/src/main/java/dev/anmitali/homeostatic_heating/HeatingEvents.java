package dev.anmitali.homeostatic_heating;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;

import dev.anmitali.homeostatic_heating.heating.CircuitManager;
import dev.anmitali.homeostatic_heating.pipe.PipeActions;
import dev.anmitali.homeostatic_heating.pipe.PipeSync;
import dev.anmitali.homeostatic_heating.pipe.PipeValidator;

public final class HeatingEvents {

    private HeatingEvents() {
    }

    public static void onLevelTick(ServerLevel level) {
        PipeSync.tick(level);
        PipeValidator.tick(level);
        CircuitManager.tick(level);
    }

    public static boolean onUseBlock(Player player, InteractionHand hand) {
        return PipeActions.useOnPipe(player, hand);
    }

    public static boolean onAttackBlock(Player player) {
        return PipeActions.attack(player);
    }

    public static void onAttackPacket(ServerPlayer player) {
        PipeActions.attack(player);
    }

}
