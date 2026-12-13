package dev.anmitali.homeostatic_heating.block;

import java.util.function.Supplier;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

import dev.anmitali.homeostatic_heating.platform.Services;

public final class ModBlockEntities {

    public static final Supplier<BlockEntityType<BoilerBlockEntity>> BOILER = Services.PLATFORM.registerBlockEntity("boiler", BoilerBlockEntity::new, () -> new Block[] {ModBlocks.BOILER.get()});
    public static final Supplier<BlockEntityType<ExpansionTankBlockEntity>> EXPANSION_TANK = Services.PLATFORM.registerBlockEntity("expansion_tank", ExpansionTankBlockEntity::new, () -> new Block[] {ModBlocks.EXPANSION_TANK.get()});
    public static final Supplier<BlockEntityType<RadiatorBlockEntity>> RADIATOR = Services.PLATFORM.registerBlockEntity("radiator", RadiatorBlockEntity::new, () -> new Block[] {ModBlocks.RADIATOR.get()});
    public static final Supplier<BlockEntityType<ThermostatBlockEntity>> THERMOSTAT = Services.PLATFORM.registerBlockEntity("thermostat", ThermostatBlockEntity::new, () -> new Block[] {ModBlocks.THERMOSTAT.get()});

    private ModBlockEntities() {
    }

    public static void init() {
    }

}
