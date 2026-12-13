package dev.anmitali.homeostatic_heating.menu;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import dev.anmitali.homeostatic_heating.block.BoilerBlockEntity;
import dev.anmitali.homeostatic_heating.platform.Services;

public class BoilerMenu extends AbstractContainerMenu {

    public static final int STATUS_IDLE = 0;
    public static final int STATUS_NO_TANK = 1;
    public static final int STATUS_NO_WATER = 2;
    public static final int STATUS_NO_FUEL = 3;
    public static final int STATUS_HEATING = 4;
    public static final int STATUS_NO_RADIATORS = 5;

    private final Container container;
    private final ContainerData data;

    public BoilerMenu(int id, Inventory inventory) {
        this(id, inventory, new SimpleContainer(1), new SimpleContainerData(BoilerBlockEntity.DATA_COUNT));
    }

    public BoilerMenu(int id, Inventory inventory, Container container, ContainerData data) {
        super(ModMenus.BOILER.get(), id);
        checkContainerSize(container, 1);
        checkContainerDataCount(data, BoilerBlockEntity.DATA_COUNT);
        this.container = container;
        this.data = data;

        addSlot(new Slot(container, 0, 26, 48) {

            @Override
            public boolean mayPlace(ItemStack stack) {
                return Services.PLATFORM.getBurnTime(stack) > 0;
            }

        });

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }

        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, 8 + col * 18, 142));
        }

        addDataSlots(data);
    }

    public int burnTime() {
        return data.get(0);
    }

    public int burnTotal() {
        return data.get(1);
    }

    public int water() {
        return data.get(2);
    }

    public int capacity() {
        return data.get(3);
    }

    public int radiatorsLit() {
        return data.get(4);
    }

    public int radiatorsTotal() {
        return data.get(5);
    }

    public int status() {
        return data.get(6);
    }

    public int scaledBurn(int size) {
        int total = burnTotal();

        return total == 0 ? 0 : burnTime() * size / total;
    }

    public int scaledWater(int size) {
        int capacity = capacity();

        return capacity == 0 ? 0 : water() * size / capacity;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = slots.get(index);

        if (slot.hasItem()) {
            ItemStack stack = slot.getItem();

            result = stack.copy();

            if (index == 0) {
                if (!moveItemStackTo(stack, 1, 37, true)) {
                    return ItemStack.EMPTY;
                }
            }
            else if (Services.PLATFORM.getBurnTime(stack) > 0) {
                if (!moveItemStackTo(stack, 0, 1, false)) {
                    return ItemStack.EMPTY;
                }
            }
            else if (index < 28) {
                if (!moveItemStackTo(stack, 28, 37, false)) {
                    return ItemStack.EMPTY;
                }
            }
            else if (!moveItemStackTo(stack, 1, 28, false)) {
                return ItemStack.EMPTY;
            }

            if (stack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            }
            else {
                slot.setChanged();
            }
        }

        return result;
    }

    @Override
    public boolean stillValid(Player player) {
        return container.stillValid(player);
    }

}
