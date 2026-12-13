package dev.anmitali.homeostatic_heating.heating;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

public final class HeatingRegistry {

    public enum Kind {
        BOILER,
        THERMOSTAT,
        RADIATOR
    }

    private static final Map<ServerLevel, Map<Kind, Set<BlockPos>>> ENTRIES = new WeakHashMap<>();

    private HeatingRegistry() {
    }

    public static void add(ServerLevel level, Kind kind, BlockPos pos) {
        Map<Kind, Set<BlockPos>> byKind = ENTRIES.get(level);

        if (byKind == null) {
            byKind = new EnumMap<>(Kind.class);
            ENTRIES.put(level, byKind);
        }

        Set<BlockPos> set = byKind.get(kind);

        if (set == null) {
            set = new HashSet<>();
            byKind.put(kind, set);
        }

        set.add(pos.immutable());
    }

    public static void remove(ServerLevel level, Kind kind, BlockPos pos) {
        Map<Kind, Set<BlockPos>> byKind = ENTRIES.get(level);

        if (byKind != null && byKind.get(kind) != null) {
            byKind.get(kind).remove(pos);
        }
    }

    public static List<BlockPos> get(ServerLevel level, Kind kind) {
        Map<Kind, Set<BlockPos>> byKind = ENTRIES.get(level);

        if (byKind == null || byKind.get(kind) == null) {
            return new ArrayList<>();
        }

        return new ArrayList<>(byKind.get(kind));
    }

}
