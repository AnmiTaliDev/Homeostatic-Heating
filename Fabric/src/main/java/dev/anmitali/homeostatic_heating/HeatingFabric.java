package dev.anmitali.homeostatic_heating;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.world.InteractionResult;

import dev.anmitali.homeostatic_heating.block.ModBlockEntities;
import dev.anmitali.homeostatic_heating.block.ModBlocks;
import dev.anmitali.homeostatic_heating.item.ModItems;
import dev.anmitali.homeostatic_heating.menu.ModMenus;
import dev.anmitali.homeostatic_heating.network.PipePackets;

public class HeatingFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        ModBlocks.init();
        ModBlockEntities.init();
        ModItems.init();
        ModMenus.init();

        ServerTickEvents.END_WORLD_TICK.register(HeatingEvents::onLevelTick);

        UseBlockCallback.EVENT.register((player, level, hand, hit) ->
            HeatingEvents.onUseBlock(player, hand) ? InteractionResult.SUCCESS : InteractionResult.PASS);

        AttackBlockCallback.EVENT.register((player, level, hand, pos, direction) ->
            !level.isClientSide && HeatingEvents.onAttackBlock(player) ? InteractionResult.FAIL : InteractionResult.PASS);

        ServerPlayNetworking.registerGlobalReceiver(PipePackets.ATTACK, (server, player, handler, buf, sender) ->
            server.execute(() -> HeatingEvents.onAttackPacket(player)));
    }

}
