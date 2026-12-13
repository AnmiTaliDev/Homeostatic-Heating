package dev.anmitali.homeostatic_heating.item;

import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import dev.anmitali.homeostatic_heating.pipe.PipeActions;

public class PipeItem extends Item {

    private final boolean core;

    public PipeItem(Properties properties, boolean core) {
        super(properties);
        this.core = core;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        return PipeActions.place(context, core);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(core ? "tooltip.homeostatic_heating.sleeve" : "tooltip.homeostatic_heating.pipe").withStyle(ChatFormatting.GRAY));
    }

}
