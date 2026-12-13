package dev.anmitali.homeostatic_heating.pipe;

import net.minecraft.core.BlockPos;

public record PipeKey(BlockPos pos, Mount mount) implements Comparable<PipeKey> {

    public PipeKey {
        pos = pos.immutable();
    }

    @Override
    public int compareTo(PipeKey other) {
        int byPos = Long.compare(pos.asLong(), other.pos.asLong());

        return byPos != 0 ? byPos : Integer.compare(mount.ordinal(), other.mount.ordinal());
    }

}
