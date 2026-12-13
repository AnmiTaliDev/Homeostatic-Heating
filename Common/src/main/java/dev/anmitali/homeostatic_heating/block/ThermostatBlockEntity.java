package dev.anmitali.homeostatic_heating.block;

import java.util.Comparator;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import dev.anmitali.homeostatic_heating.heating.HeatingConfig;
import dev.anmitali.homeostatic_heating.heating.HeatingRegistry;
import dev.anmitali.homeostatic_heating.heating.RoomClimate;
import dev.anmitali.homeostatic_heating.menu.ThermostatMenu;

public class ThermostatBlockEntity extends BlockEntity implements MenuProvider {

    public static final int DATA_COUNT = 4;

    private int setpoint = HeatingConfig.THERMOSTAT_DEFAULT;
    private float temperature = Float.NaN;
    private float demand = 1.0F;
    private List<BlockPos> zone = List.of();
    private boolean registered;

    private final ContainerData data = new ContainerData() {

        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> Float.isNaN(temperature) ? Integer.MIN_VALUE : Math.round(temperature * 10.0F);
                case 1 -> setpoint;
                case 2 -> Math.round(demand * 100.0F);
                case 3 -> zone.size();
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return DATA_COUNT;
        }

    };

    public ThermostatBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.THERMOSTAT.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ThermostatBlockEntity thermostat) {
        if (!thermostat.registered && level instanceof ServerLevel serverLevel) {
            HeatingRegistry.add(serverLevel, HeatingRegistry.Kind.THERMOSTAT, pos);
            thermostat.registered = true;
        }

        if (level.getGameTime() % HeatingConfig.CYCLE_TICKS != 0 || !(level instanceof ServerLevel serverLevel)) {
            return;
        }

        float measured = RoomClimate.measure(serverLevel, pos);

        thermostat.temperature = Float.isNaN(thermostat.temperature)
            ? measured
            : thermostat.temperature + (measured - thermostat.temperature) * HeatingConfig.THERMOSTAT_INERTIA;
        thermostat.zone = HeatingRegistry.get(serverLevel, HeatingRegistry.Kind.RADIATOR).stream()
            .filter(radiator -> radiator.distSqr(pos) <= HeatingConfig.THERMOSTAT_ZONE * HeatingConfig.THERMOSTAT_ZONE)
            .sorted(Comparator.comparingDouble(radiator -> radiator.distSqr(pos)))
            .toList();
        thermostat.demand = Mth.clamp((thermostat.setpoint - thermostat.temperature) / HeatingConfig.THERMOSTAT_BAND + 0.5F, 0.0F, 1.0F);
    }

    public boolean opens(BlockPos radiator) {
        int index = zone.indexOf(radiator);

        return index < 0 || index < Math.ceil(demand * zone.size());
    }

    public void adjust(int delta) {
        setpoint = Mth.clamp(setpoint + delta, HeatingConfig.THERMOSTAT_MIN, HeatingConfig.THERMOSTAT_MAX);
        setChanged();
    }

    @Override
    public void setRemoved() {
        if (level instanceof ServerLevel serverLevel) {
            HeatingRegistry.remove(serverLevel, HeatingRegistry.Kind.THERMOSTAT, worldPosition);
        }

        super.setRemoved();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.homeostatic_heating.thermostat");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new ThermostatMenu(id, inventory, data, ContainerLevelAccess.create(level, worldPosition), this);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        setpoint = Mth.clamp(tag.getInt("Setpoint"), HeatingConfig.THERMOSTAT_MIN, HeatingConfig.THERMOSTAT_MAX);
        demand = tag.contains("Demand") ? tag.getFloat("Demand") : 1.0F;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("Setpoint", setpoint);
        tag.putFloat("Demand", demand);
    }

}
