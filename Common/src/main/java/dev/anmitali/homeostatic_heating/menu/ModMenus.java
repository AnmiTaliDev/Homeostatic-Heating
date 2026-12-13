package dev.anmitali.homeostatic_heating.menu;

import java.util.function.Supplier;

import net.minecraft.world.inventory.MenuType;

import dev.anmitali.homeostatic_heating.platform.Services;

public final class ModMenus {

    public static final Supplier<MenuType<BoilerMenu>> BOILER = Services.PLATFORM.registerMenu("boiler", BoilerMenu::new);
    public static final Supplier<MenuType<ThermostatMenu>> THERMOSTAT = Services.PLATFORM.registerMenu("thermostat", ThermostatMenu::new);

    private ModMenus() {
    }

    public static void init() {
    }

}
