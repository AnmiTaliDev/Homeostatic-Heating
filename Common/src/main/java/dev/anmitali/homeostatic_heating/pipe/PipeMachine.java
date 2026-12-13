package dev.anmitali.homeostatic_heating.pipe;

import javax.annotation.Nullable;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

public interface PipeMachine {

    boolean acceptsPipe(BlockState state, Direction face, @Nullable Direction mountSide);

}
