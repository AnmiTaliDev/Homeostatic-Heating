package dev.anmitali.homeostatic_heating.block;

import java.util.function.Supplier;

import dev.anmitali.homeostatic_heating.platform.Services;

public final class ModBlocks {

    public static final Supplier<BoilerBlock> BOILER = Services.PLATFORM.registerBlock("boiler", BoilerBlock::new);
    public static final Supplier<ExpansionTankBlock> EXPANSION_TANK = Services.PLATFORM.registerBlock("expansion_tank", ExpansionTankBlock::new);
    public static final Supplier<RadiatorBlock> RADIATOR = Services.PLATFORM.registerBlock("radiator", RadiatorBlock::new);
    public static final Supplier<ThermostatBlock> THERMOSTAT = Services.PLATFORM.registerBlock("thermostat", ThermostatBlock::new);

    private ModBlocks() {
    }

    public static void init() {
    }

}
