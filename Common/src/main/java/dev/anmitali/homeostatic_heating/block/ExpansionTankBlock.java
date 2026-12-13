package dev.anmitali.homeostatic_heating.block;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;

import dev.anmitali.homeostatic_heating.heating.HeatingConfig;
import dev.anmitali.homeostatic_heating.pipe.PipeMachine;

public class ExpansionTankBlock extends BaseEntityBlock implements PipeMachine {

    public static final IntegerProperty LEVEL = IntegerProperty.create("level", 0, 4);

    public ExpansionTankBlock() {
        super(BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL)
            .strength(3.0F, 6.0F)
            .sound(SoundType.COPPER)
            .requiresCorrectToolForDrops()
            .noOcclusion());
        registerDefaultState(stateDefinition.any().setValue(LEVEL, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LEVEL);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ExpansionTankBlockEntity(pos, state);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof ExpansionTankBlockEntity tank)) {
            return InteractionResult.PASS;
        }

        ItemStack held = player.getItemInHand(hand);
        boolean server = !level.isClientSide;

        if (held.is(Items.WATER_BUCKET)) {
            if (tank.water() + HeatingConfig.BUCKET_AMOUNT > HeatingConfig.TANK_CAPACITY) {
                return InteractionResult.CONSUME;
            }

            if (server) {
                tank.add(HeatingConfig.BUCKET_AMOUNT);
                player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, new ItemStack(Items.BUCKET)));
                level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
            }

            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (held.is(Items.BUCKET)) {
            if (tank.water() < HeatingConfig.BUCKET_AMOUNT) {
                return InteractionResult.CONSUME;
            }

            if (server) {
                tank.take(HeatingConfig.BUCKET_AMOUNT);
                player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, new ItemStack(Items.WATER_BUCKET)));
                level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
            }

            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (held.is(Items.POTION) && PotionUtils.getPotion(held) == Potions.WATER) {
            if (tank.water() + HeatingConfig.BOTTLE_AMOUNT > HeatingConfig.TANK_CAPACITY) {
                return InteractionResult.CONSUME;
            }

            if (server) {
                tank.add(HeatingConfig.BOTTLE_AMOUNT);
                player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, new ItemStack(Items.GLASS_BOTTLE)));
                level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
            }

            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (held.is(Items.GLASS_BOTTLE)) {
            if (tank.water() < HeatingConfig.BOTTLE_AMOUNT) {
                return InteractionResult.CONSUME;
            }

            if (server) {
                tank.take(HeatingConfig.BOTTLE_AMOUNT);
                player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.WATER)));
                level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
            }

            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (held.isEmpty()) {
            if (server) {
                player.displayClientMessage(Component.translatable("message.homeostatic_heating.tank_level", tank.water(), HeatingConfig.TANK_CAPACITY), true);
            }

            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        return InteractionResult.PASS;
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof ExpansionTankBlockEntity tank ? tank.water() * 15 / HeatingConfig.TANK_CAPACITY : 0;
    }

    @Override
    public boolean acceptsPipe(BlockState state, Direction face, @Nullable Direction mountSide) {
        return true;
    }

}
