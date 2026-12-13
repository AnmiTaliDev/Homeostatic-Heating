package dev.anmitali.homeostatic_heating.platform;

import java.util.function.Consumer;
import java.util.function.Supplier;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

public interface Platform {

    <T extends Block> Supplier<T> registerBlock(String name, Supplier<T> block);

    <T extends Item> Supplier<T> registerItem(String name, Supplier<T> item);

    <T extends BlockEntity> Supplier<BlockEntityType<T>> registerBlockEntity(String name, BlockEntityFactory<T> factory, Supplier<Block[]> blocks);

    <T extends AbstractContainerMenu> Supplier<MenuType<T>> registerMenu(String name, MenuFactory<T> factory);

    void registerCreativeTab(String name, Component title, Supplier<ItemStack> icon, CreativeModeTab.DisplayItemsGenerator generator);

    int getBurnTime(ItemStack stack);

    void sendToClient(ServerPlayer player, ResourceLocation channel, Consumer<FriendlyByteBuf> writer);

    void sendToServer(ResourceLocation channel, Consumer<FriendlyByteBuf> writer);

}
