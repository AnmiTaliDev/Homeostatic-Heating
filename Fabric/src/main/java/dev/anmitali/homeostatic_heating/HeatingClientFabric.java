package dev.anmitali.homeostatic_heating;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.world.InteractionResult;

import dev.anmitali.homeostatic_heating.client.ClientPackets;
import dev.anmitali.homeostatic_heating.client.BoilerScreen;
import dev.anmitali.homeostatic_heating.client.ThermostatScreen;
import dev.anmitali.homeostatic_heating.menu.ModMenus;
import dev.anmitali.homeostatic_heating.client.PipeClient;
import dev.anmitali.homeostatic_heating.client.PipeRenderer;
import dev.anmitali.homeostatic_heating.client.PortRenderer;
import dev.anmitali.homeostatic_heating.block.ModBlockEntities;
import dev.anmitali.homeostatic_heating.network.PipePackets;

public class HeatingClientFabric implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        MenuScreens.register(ModMenus.BOILER.get(), BoilerScreen::new);
        MenuScreens.register(ModMenus.THERMOSTAT.get(), ThermostatScreen::new);

        BlockEntityRenderers.register(ModBlockEntities.BOILER.get(), PortRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.EXPANSION_TANK.get(), PortRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.RADIATOR.get(), PortRenderer::new);

        ClientPlayNetworking.registerGlobalReceiver(PipePackets.CHUNK, (client, handler, buf, sender) ->
            ClientPackets.handle(PipePackets.CHUNK, buf));
        ClientPlayNetworking.registerGlobalReceiver(PipePackets.NODE, (client, handler, buf, sender) ->
            ClientPackets.handle(PipePackets.NODE, buf));

        AttackBlockCallback.EVENT.register((player, level, hand, pos, direction) ->
            level.isClientSide && PipeClient.onAttack(player) ? InteractionResult.FAIL : InteractionResult.PASS);

        WorldRenderEvents.AFTER_ENTITIES.register(context -> PipeRenderer.render(context.matrixStack(), context.camera()));

        WorldRenderEvents.BEFORE_BLOCK_OUTLINE.register((context, hit) -> !PipeClient.renderOutline(context.matrixStack(), context.camera()));
    }

}
