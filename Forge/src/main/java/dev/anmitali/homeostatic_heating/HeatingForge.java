package dev.anmitali.homeostatic_heating;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

import dev.anmitali.homeostatic_heating.block.ModBlockEntities;
import dev.anmitali.homeostatic_heating.block.ModBlocks;
import dev.anmitali.homeostatic_heating.item.ModItems;
import dev.anmitali.homeostatic_heating.menu.ModMenus;
import dev.anmitali.homeostatic_heating.network.ForgeNetwork;
import dev.anmitali.homeostatic_heating.platform.ForgePlatform;

@Mod(HeatingMod.MOD_ID)
public class HeatingForge {

    public HeatingForge() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();

        ModBlocks.init();
        ModBlockEntities.init();
        ModItems.init();
        ModMenus.init();
        ForgePlatform.registerAll(bus);
        ForgeNetwork.init();
    }

}
