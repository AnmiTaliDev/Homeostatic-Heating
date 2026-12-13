package dev.anmitali.homeostatic_heating.block;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import dev.anmitali.homeostatic_heating.heating.HeatingConfig;

public class ExpansionTankBlockEntity extends BlockEntity {

    private int water;

    public ExpansionTankBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.EXPANSION_TANK.get(), pos, state);
    }

    public int water() {
        return water;
    }

    public int capacity() {
        return HeatingConfig.TANK_CAPACITY;
    }

    public int add(int amount) {
        int accepted = Math.min(amount, HeatingConfig.TANK_CAPACITY - water);

        water += accepted;
        changed();

        return accepted;
    }

    public int take(int amount) {
        int taken = Math.min(amount, water);

        water -= taken;
        changed();

        return taken;
    }

    private void changed() {
        setChanged();

        if (level == null || level.isClientSide) {
            return;
        }

        BlockState state = getBlockState();
        int gauge = Mth.ceil(water * 4.0 / HeatingConfig.TANK_CAPACITY);

        if (state.getValue(ExpansionTankBlock.LEVEL) != gauge) {
            level.setBlock(worldPosition, state.setValue(ExpansionTankBlock.LEVEL, gauge), 3);
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        water = Mth.clamp(tag.getInt("Water"), 0, HeatingConfig.TANK_CAPACITY);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("Water", water);
    }

}
