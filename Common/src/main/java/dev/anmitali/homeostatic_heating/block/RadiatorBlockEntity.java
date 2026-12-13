package dev.anmitali.homeostatic_heating.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import dev.anmitali.homeostatic_heating.heating.HeatingConfig;
import dev.anmitali.homeostatic_heating.heating.HeatingRegistry;

public class RadiatorBlockEntity extends BlockEntity {

    private long leaseUntil;
    private boolean registered;

    public RadiatorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.RADIATOR.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, RadiatorBlockEntity radiator) {
        if (!radiator.registered && level instanceof ServerLevel serverLevel) {
            HeatingRegistry.add(serverLevel, HeatingRegistry.Kind.RADIATOR, pos);
            radiator.leaseUntil = level.getGameTime() + HeatingConfig.CYCLE_TICKS * 3L;
            radiator.registered = true;
        }

        if (state.getValue(RadiatorBlock.LIT) && level.getGameTime() > radiator.leaseUntil) {
            level.setBlock(pos, state.setValue(RadiatorBlock.LIT, false), 3);
        }
    }

    public void setLit(boolean lit) {
        BlockState state = getBlockState();

        if (lit) {
            leaseUntil = level.getGameTime() + HeatingConfig.CYCLE_TICKS * 2L;
        }

        if (state.getValue(RadiatorBlock.LIT) != lit) {
            level.setBlock(worldPosition, state.setValue(RadiatorBlock.LIT, lit), 3);
        }
    }

    @Override
    public void setRemoved() {
        if (level instanceof ServerLevel serverLevel) {
            HeatingRegistry.remove(serverLevel, HeatingRegistry.Kind.RADIATOR, worldPosition);
        }

        super.setRemoved();
    }

}
