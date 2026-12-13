package dev.anmitali.homeostatic_heating.event;

import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RenderHighlightEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

import dev.anmitali.homeostatic_heating.HeatingMod;
import dev.anmitali.homeostatic_heating.client.BoilerScreen;
import dev.anmitali.homeostatic_heating.client.ThermostatScreen;
import dev.anmitali.homeostatic_heating.menu.ModMenus;
import dev.anmitali.homeostatic_heating.client.PipeClient;
import dev.anmitali.homeostatic_heating.block.ModBlockEntities;
import dev.anmitali.homeostatic_heating.client.PipeRenderer;
import dev.anmitali.homeostatic_heating.client.PortRenderer;

public final class ForgeClientEvents {

    private ForgeClientEvents() {
    }

    @Mod.EventBusSubscriber(modid = HeatingMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static final class GameEvents {

        private GameEvents() {
        }

        @SubscribeEvent
        public static void onRenderLevel(RenderLevelStageEvent event) {
            if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES) {
                PipeRenderer.render(event.getPoseStack(), event.getCamera());
            }
        }

        @SubscribeEvent
        public static void onRenderHighlight(RenderHighlightEvent.Block event) {
            if (PipeClient.renderOutline(event.getPoseStack(), event.getCamera())) {
                event.setCanceled(true);
            }
        }

        @SubscribeEvent
        public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
            if (event.getLevel().isClientSide() && PipeClient.onAttack(event.getEntity())) {
                event.setCanceled(true);
            }
        }

    }

    @Mod.EventBusSubscriber(modid = HeatingMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class ModEvents {

        private ModEvents() {
        }

        @SubscribeEvent
        public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerBlockEntityRenderer(ModBlockEntities.BOILER.get(), PortRenderer::new);
            event.registerBlockEntityRenderer(ModBlockEntities.EXPANSION_TANK.get(), PortRenderer::new);
            event.registerBlockEntityRenderer(ModBlockEntities.RADIATOR.get(), PortRenderer::new);
        }

        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            event.enqueueWork(() -> {
                MenuScreens.register(ModMenus.BOILER.get(), BoilerScreen::new);
                MenuScreens.register(ModMenus.THERMOSTAT.get(), ThermostatScreen::new);
            });
        }

    }

}
