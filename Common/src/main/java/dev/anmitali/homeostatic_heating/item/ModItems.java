package dev.anmitali.homeostatic_heating.item;

import java.util.function.Supplier;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import dev.anmitali.homeostatic_heating.HeatingMod;
import dev.anmitali.homeostatic_heating.block.ModBlocks;
import dev.anmitali.homeostatic_heating.platform.Services;

public final class ModItems {

    public static final Supplier<Item> PIPE = Services.PLATFORM.registerItem("pipe", () -> new PipeItem(new Item.Properties(), false));
    public static final Supplier<Item> SLEEVE = Services.PLATFORM.registerItem("pipe_sleeve", () -> new PipeItem(new Item.Properties(), true));
    public static final Supplier<Item> SCREWDRIVER = Services.PLATFORM.registerItem("screwdriver", () -> new ScrewdriverItem(new Item.Properties().stacksTo(1)));
    public static final Supplier<Item> BOILER = Services.PLATFORM.registerItem("boiler", () -> new BlockItem(ModBlocks.BOILER.get(), new Item.Properties()));
    public static final Supplier<Item> EXPANSION_TANK = Services.PLATFORM.registerItem("expansion_tank", () -> new BlockItem(ModBlocks.EXPANSION_TANK.get(), new Item.Properties()));
    public static final Supplier<Item> RADIATOR = Services.PLATFORM.registerItem("radiator", () -> new BlockItem(ModBlocks.RADIATOR.get(), new Item.Properties()));
    public static final Supplier<Item> THERMOSTAT = Services.PLATFORM.registerItem("thermostat", () -> new BlockItem(ModBlocks.THERMOSTAT.get(), new Item.Properties()));

    private ModItems() {
    }

    public static void init() {
        Services.PLATFORM.registerCreativeTab(HeatingMod.MOD_ID, Component.translatable("itemGroup." + HeatingMod.MOD_ID), () -> new ItemStack(BOILER.get()), (parameters, output) -> {
            output.accept(BOILER.get());
            output.accept(EXPANSION_TANK.get());
            output.accept(RADIATOR.get());
            output.accept(THERMOSTAT.get());
            output.accept(PIPE.get());
            output.accept(SLEEVE.get());
            output.accept(SCREWDRIVER.get());
        });
    }

}
