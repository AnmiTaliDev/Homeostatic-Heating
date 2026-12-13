package dev.anmitali.homeostatic_heating.pipe;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class Cells {

    private Cells() {
    }

    public static BlockState state(Level level, BlockPos pos) {
        return level.hasChunkAt(pos) ? level.getBlockState(pos) : Blocks.AIR.defaultBlockState();
    }

    public static boolean isPassable(Level level, BlockPos pos) {
        BlockState state = state(level, pos);

        if (state.isAir()) {
            return true;
        }

        return !(state.getBlock() instanceof PipeMachine)
            && !state.hasBlockEntity()
            && state.getFluidState().isEmpty()
            && state.getCollisionShape(level, pos).isEmpty();
    }

    public static boolean canHostWall(Level level, BlockPos hostPos, Direction faceTowardPipe) {
        return state(level, hostPos).isFaceSturdy(level, hostPos, faceTowardPipe);
    }

    public static boolean canHostCore(Level level, BlockPos pos) {
        BlockState state = state(level, pos);

        return state.isCollisionShapeFullBlock(level, pos) && !state.hasBlockEntity();
    }

    public static boolean machineAccepts(Level level, BlockPos pos, Direction face, @Nullable Direction mountSide) {
        BlockState state = state(level, pos);

        return state.getBlock() instanceof PipeMachine machine && machine.acceptsPipe(state, face, mountSide);
    }

    public static boolean isValid(Level level, PipeKey key) {
        if (key.mount().isCore()) {
            return canHostCore(level, key.pos());
        }

        Direction mount = key.mount().direction();

        return isPassable(level, key.pos()) && canHostWall(level, key.pos().relative(mount), mount.getOpposite());
    }

    public static boolean isLoaded(Level level, PipeKey key) {
        if (!level.hasChunkAt(key.pos())) {
            return false;
        }

        return key.mount().isCore() || level.hasChunkAt(key.pos().relative(key.mount().direction()));
    }

}
