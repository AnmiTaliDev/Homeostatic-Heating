package dev.anmitali.homeostatic_heating.heating;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import dev.anmitali.homeostatic_heating.heating.HeatingRegistry.Kind;

public final class RoomClimate {

    private static final double RADIATOR_RANGE = 12.0;
    private static final double UNDERGROUND_TEMPERATURE = 11.0;
    private static final double NETHER_TEMPERATURE = 35.0;

    private RoomClimate() {
    }

    public static float measure(ServerLevel level, BlockPos pos) {
        double outside;

        if (level.dimensionType().ultraWarm()) {
            outside = NETHER_TEMPERATURE;
        }
        else {
            double biome = level.getBiome(pos).value().getBaseTemperature();

            outside = biome * 21.2 - 4.4 + 3.0 * Math.cos(level.getTimeOfDay(1.0F) * Math.PI * 2.0);
        }

        double air = level.canSeeSky(pos) ? outside : (outside + UNDERGROUND_TEMPERATURE) * 0.5;
        double heat = 0.0;

        for (BlockPos radiator : HeatingRegistry.get(level, Kind.RADIATOR)) {
            double distance = Math.sqrt(radiator.distSqr(pos));

            if (distance > RADIATOR_RANGE || !level.isLoaded(radiator)) {
                continue;
            }

            BlockState state = level.getBlockState(radiator);

            if (state.hasProperty(BlockStateProperties.LIT) && state.getValue(BlockStateProperties.LIT)) {
                heat += HeatingConfig.RADIATOR_HEAT / (1.0 + distance * HeatingConfig.RADIATOR_FALLOFF);
            }
        }

        return (float) (air + HeatingConfig.MAX_ROOM_HEAT * (1.0 - Math.exp(-heat / HeatingConfig.MAX_ROOM_HEAT)));
    }

}
