package dev.anmitali.homeostatic_heating.block;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import dev.anmitali.homeostatic_heating.heating.HeatingRegistry;
import dev.anmitali.homeostatic_heating.menu.BoilerMenu;
import dev.anmitali.homeostatic_heating.platform.Services;

public class BoilerBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer {

    public static final int DATA_COUNT = 7;
    private static final int[] SLOTS = {0};

    private NonNullList<ItemStack> items = NonNullList.withSize(1, ItemStack.EMPTY);
    private int burnTime;
    private int burnTotal;
    private boolean demand;
    private int load = 1;
    private int circuitWater;
    private int circuitCapacity;
    private int radiatorsLit;
    private int radiatorsTotal;
    private int status;
    private boolean registered;

    private final ContainerData data = new ContainerData() {

        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> burnTime;
                case 1 -> burnTotal;
                case 2 -> circuitWater;
                case 3 -> circuitCapacity;
                case 4 -> radiatorsLit;
                case 5 -> radiatorsTotal;
                case 6 -> status;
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

    public BoilerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BOILER.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, BoilerBlockEntity boiler) {
        if (!boiler.registered && level instanceof ServerLevel serverLevel) {
            HeatingRegistry.add(serverLevel, HeatingRegistry.Kind.BOILER, pos);
            boiler.registered = true;
        }

        boolean changed = false;

        if (boiler.demand && boiler.burnTime > 0) {
            boiler.burnTime = Math.max(0, boiler.burnTime - boiler.load);
            changed = true;
        }

        if (boiler.demand && boiler.burnTime <= 0) {
            ItemStack fuel = boiler.items.get(0);
            int duration = fuel.isEmpty() ? 0 : Services.PLATFORM.getBurnTime(fuel);

            if (duration > 0) {
                Item remainingItem = fuel.getItem().getCraftingRemainingItem();
                ItemStack remainder = remainingItem == null ? ItemStack.EMPTY : new ItemStack(remainingItem);

                fuel.shrink(1);

                if (fuel.isEmpty()) {
                    boiler.items.set(0, remainder);
                }

                boiler.burnTime = duration;
                boiler.burnTotal = duration;
                changed = true;
            }
        }

        boolean lit = boiler.demand && boiler.burnTime > 0;

        if (lit != state.getValue(BoilerBlock.LIT)) {
            level.setBlock(pos, state.setValue(BoilerBlock.LIT, lit), 3);
            changed = true;
        }

        if (changed) {
            boiler.setChanged();
        }
    }

    public boolean hasFuel() {
        return !items.get(0).isEmpty() && Services.PLATFORM.getBurnTime(items.get(0)) > 0;
    }

    public boolean isBurning() {
        return burnTime > 0;
    }

    public void applyCircuit(boolean demand, int load, int water, int capacity, int lit, int total, int status) {
        this.demand = demand;
        this.load = Math.max(1, load);
        this.circuitWater = water;
        this.circuitCapacity = capacity;
        this.radiatorsLit = lit;
        this.radiatorsTotal = total;
        this.status = status;
    }

    @Override
    public void setRemoved() {
        if (level instanceof ServerLevel serverLevel) {
            HeatingRegistry.remove(serverLevel, HeatingRegistry.Kind.BOILER, worldPosition);
        }

        super.setRemoved();
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.homeostatic_heating.boiler");
    }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory inventory) {
        return new BoilerMenu(id, inventory, this, data);
    }

    @Override
    public int getContainerSize() {
        return 1;
    }

    @Override
    public boolean isEmpty() {
        return items.get(0).isEmpty();
    }

    @Override
    public ItemStack getItem(int slot) {
        return items.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack removed = ContainerHelper.removeItem(items, slot, amount);

        if (!removed.isEmpty()) {
            setChanged();
        }

        return removed;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(items, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        items.set(slot, stack);

        if (stack.getCount() > getMaxStackSize()) {
            stack.setCount(getMaxStackSize());
        }

        setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        items.clear();
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return Services.PLATFORM.getBurnTime(stack) > 0;
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return SLOTS;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
        return canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return Services.PLATFORM.getBurnTime(stack) <= 0;
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        items = NonNullList.withSize(1, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, items);
        burnTime = tag.getInt("BurnTime");
        burnTotal = tag.getInt("BurnTotal");
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        ContainerHelper.saveAllItems(tag, items);
        tag.putInt("BurnTime", burnTime);
        tag.putInt("BurnTotal", burnTotal);
    }

}
