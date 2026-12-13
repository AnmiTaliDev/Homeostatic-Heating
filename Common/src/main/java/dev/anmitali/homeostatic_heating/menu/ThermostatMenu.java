package dev.anmitali.homeostatic_heating.menu;

import javax.annotation.Nullable;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

import dev.anmitali.homeostatic_heating.block.ModBlocks;
import dev.anmitali.homeostatic_heating.block.ThermostatBlockEntity;

public class ThermostatMenu extends AbstractContainerMenu {

    public static final int[] STEPS = {-5, -1, 1, 5};

    private final ContainerData data;
    private final ContainerLevelAccess access;
    @Nullable
    private final ThermostatBlockEntity thermostat;

    public ThermostatMenu(int id, Inventory inventory) {
        this(id, inventory, new SimpleContainerData(ThermostatBlockEntity.DATA_COUNT), ContainerLevelAccess.NULL, null);
    }

    public ThermostatMenu(int id, Inventory inventory, ContainerData data, ContainerLevelAccess access, @Nullable ThermostatBlockEntity thermostat) {
        super(ModMenus.THERMOSTAT.get(), id);
        checkContainerDataCount(data, ThermostatBlockEntity.DATA_COUNT);
        this.data = data;
        this.access = access;
        this.thermostat = thermostat;
        addDataSlots(data);
    }

    public boolean hasReading() {
        return data.get(0) != Integer.MIN_VALUE;
    }

    public float temperature() {
        return data.get(0) / 10.0F;
    }

    public int setpoint() {
        return data.get(1);
    }

    public int radiators() {
        return data.get(3);
    }

    public int output() {
        return data.get(2);
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (thermostat == null || button < 0 || button >= STEPS.length) {
            return false;
        }

        thermostat.adjust(STEPS[button]);

        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, ModBlocks.THERMOSTAT.get());
    }

}
