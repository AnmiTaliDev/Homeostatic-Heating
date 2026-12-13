package dev.anmitali.homeostatic_heating.pipe;

import net.minecraft.core.Direction;

public enum Mount {
    DOWN(Direction.DOWN),
    UP(Direction.UP),
    NORTH(Direction.NORTH),
    SOUTH(Direction.SOUTH),
    WEST(Direction.WEST),
    EAST(Direction.EAST),
    CORE(null);

    public static final Mount[] VALUES = values();

    private final Direction direction;

    Mount(Direction direction) {
        this.direction = direction;
    }

    public Direction direction() {
        return direction;
    }

    public boolean isCore() {
        return direction == null;
    }

    public static Mount of(Direction direction) {
        return VALUES[direction.ordinal()];
    }

}
