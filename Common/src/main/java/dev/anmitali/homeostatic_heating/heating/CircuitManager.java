package dev.anmitali.homeostatic_heating.heating;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import dev.anmitali.homeostatic_heating.block.BoilerBlock;
import dev.anmitali.homeostatic_heating.block.BoilerBlockEntity;
import dev.anmitali.homeostatic_heating.block.ExpansionTankBlock;
import dev.anmitali.homeostatic_heating.block.ExpansionTankBlockEntity;
import dev.anmitali.homeostatic_heating.block.RadiatorBlock;
import dev.anmitali.homeostatic_heating.block.RadiatorBlockEntity;
import dev.anmitali.homeostatic_heating.block.ThermostatBlockEntity;
import dev.anmitali.homeostatic_heating.menu.BoilerMenu;
import dev.anmitali.homeostatic_heating.pipe.Cells;
import dev.anmitali.homeostatic_heating.pipe.Mount;
import dev.anmitali.homeostatic_heating.pipe.PipeKey;
import dev.anmitali.homeostatic_heating.pipe.PipeLinks;
import dev.anmitali.homeostatic_heating.pipe.PipeLinks.Link;
import dev.anmitali.homeostatic_heating.pipe.PipeNode;
import dev.anmitali.homeostatic_heating.pipe.PipeStore;
import dev.anmitali.homeostatic_heating.pipe.PipeStores;

public final class CircuitManager {

    private record Vertex(@Nullable PipeKey node, @Nullable BlockPos machine) {
    }

    private record Circuit(List<BlockPos> boilers, List<BlockPos> tanks, List<BlockPos> radiators) {
    }

    private CircuitManager() {
    }

    public static void tick(ServerLevel level) {
        if (level.getGameTime() % HeatingConfig.CYCLE_TICKS != 7) {
            return;
        }

        List<BlockPos> boilers = HeatingRegistry.get(level, HeatingRegistry.Kind.BOILER);

        if (boilers.isEmpty()) {
            return;
        }

        PipeStore store = PipeStores.get(level);
        List<BlockPos> thermostats = HeatingRegistry.get(level, HeatingRegistry.Kind.THERMOSTAT);
        Set<BlockPos> visited = new HashSet<>();

        for (BlockPos start : boilers) {
            if (visited.contains(start) || !level.isLoaded(start)) {
                continue;
            }

            Circuit circuit = discover(level, store, start);

            visited.add(start);
            visited.addAll(circuit.boilers());
            evaluate(level, circuit, thermostats);
        }
    }

    private static Circuit discover(ServerLevel level, PipeStore store, BlockPos start) {
        Set<BlockPos> machines = new HashSet<>();
        Set<PipeKey> nodes = new HashSet<>();
        ArrayDeque<Vertex> queue = new ArrayDeque<>();
        List<BlockPos> boilers = new ArrayList<>();
        List<BlockPos> tanks = new ArrayList<>();
        List<BlockPos> radiators = new ArrayList<>();

        machines.add(start);
        queue.add(new Vertex(null, start));

        while (!queue.isEmpty() && machines.size() + nodes.size() < HeatingConfig.MAX_CIRCUIT_VERTICES) {
            Vertex vertex = queue.poll();

            if (vertex.machine() != null) {
                BlockPos machine = vertex.machine();
                BlockState state = Cells.state(level, machine);

                if (state.getBlock() instanceof BoilerBlock) {
                    boilers.add(machine);
                }
                else if (state.getBlock() instanceof ExpansionTankBlock) {
                    tanks.add(machine);
                }
                else if (state.getBlock() instanceof RadiatorBlock) {
                    radiators.add(machine);
                }

                for (Direction d : Direction.values()) {
                    BlockPos cellPos = machine.relative(d);
                    PipeNode[] cell = store.cell(cellPos);

                    if (cell == null) {
                        continue;
                    }

                    for (int i = 0; i < cell.length; i++) {
                        if (cell[i] == null) {
                            continue;
                        }

                        PipeKey key = new PipeKey(cellPos, Mount.VALUES[i]);

                        if (!nodes.contains(key) && linksTo(level, store, key, machine)) {
                            nodes.add(key);
                            queue.add(new Vertex(key, null));
                        }
                    }
                }
            }
            else {
                for (Link link : PipeLinks.of(level, store, vertex.node())) {
                    if (link.node() != null && nodes.add(link.node())) {
                        queue.add(new Vertex(link.node(), null));
                    }

                    if (link.machine() != null && machines.add(link.machine())) {
                        queue.add(new Vertex(null, link.machine()));
                    }
                }
            }
        }

        return new Circuit(boilers, tanks, radiators);
    }

    private static boolean linksTo(ServerLevel level, PipeStore store, PipeKey key, BlockPos machine) {
        for (Link link : PipeLinks.of(level, store, key)) {
            if (machine.equals(link.machine())) {
                return true;
            }
        }

        return false;
    }

    private static void evaluate(ServerLevel level, Circuit circuit, List<BlockPos> thermostats) {
        List<BoilerBlockEntity> boilers = new ArrayList<>();
        List<ExpansionTankBlockEntity> tanks = new ArrayList<>();
        List<RadiatorBlockEntity> radiators = new ArrayList<>();

        for (BlockPos pos : circuit.boilers()) {
            if (level.getBlockEntity(pos) instanceof BoilerBlockEntity boiler) {
                boilers.add(boiler);
            }
        }

        for (BlockPos pos : circuit.tanks()) {
            if (level.getBlockEntity(pos) instanceof ExpansionTankBlockEntity tank) {
                tanks.add(tank);
            }
        }

        for (BlockPos pos : circuit.radiators()) {
            if (level.getBlockEntity(pos) instanceof RadiatorBlockEntity radiator) {
                radiators.add(radiator);
            }
        }

        int water = 0;
        int capacity = 0;

        for (ExpansionTankBlockEntity tank : tanks) {
            water += tank.water();
            capacity += tank.capacity();
        }

        if (boilers.isEmpty()) {
            return;
        }

        BlockPos anchor = boilers.get(0).getBlockPos();
        List<RadiatorBlockEntity> open = new ArrayList<>();

        for (RadiatorBlockEntity radiator : radiators) {
            if (isOpen(level, radiator.getBlockPos(), thermostats)) {
                open.add(radiator);
            }
        }

        open.sort(Comparator.comparingDouble(radiator -> radiator.getBlockPos().distSqr(anchor)));

        boolean hasWater = water > 0;
        boolean demand = hasWater && !open.isEmpty();
        int burning = 0;
        boolean anyFuel = false;

        for (BoilerBlockEntity boiler : boilers) {
            if (boiler.isBurning()) {
                burning++;
            }

            anyFuel |= boiler.hasFuel();
        }

        int heatCapacity = burning * HeatingConfig.RADIATORS_PER_BOILER;
        int lit = hasWater ? Math.min(open.size(), heatCapacity) : 0;
        int load = Math.max(1, lit / boilers.size() / 2);

        for (int i = 0; i < radiators.size(); i++) {
            RadiatorBlockEntity radiator = radiators.get(i);
            int index = open.indexOf(radiator);

            radiator.setLit(index >= 0 && index < lit && burning > 0);
        }

        int status = status(tanks.isEmpty(), hasWater, radiators.isEmpty(), open.isEmpty(), burning > 0, anyFuel);

        for (BoilerBlockEntity boiler : boilers) {
            boiler.applyCircuit(demand, load, water, capacity, burning > 0 ? lit : 0, radiators.size(), status);
        }

        if (burning > 0 && hasWater) {
            drain(tanks, HeatingConfig.BASE_WATER_DRAIN + lit / HeatingConfig.RADIATORS_PER_EXTRA_DRAIN);
        }
    }

    private static int status(boolean noTank, boolean hasWater, boolean noRadiators, boolean noneOpen, boolean burning, boolean anyFuel) {
        if (noTank) {
            return BoilerMenu.STATUS_NO_TANK;
        }

        if (!hasWater) {
            return BoilerMenu.STATUS_NO_WATER;
        }

        if (noRadiators) {
            return BoilerMenu.STATUS_NO_RADIATORS;
        }

        if (noneOpen) {
            return BoilerMenu.STATUS_IDLE;
        }

        if (burning) {
            return BoilerMenu.STATUS_HEATING;
        }

        return anyFuel ? BoilerMenu.STATUS_HEATING : BoilerMenu.STATUS_NO_FUEL;
    }

    private static boolean isOpen(ServerLevel level, BlockPos radiator, List<BlockPos> thermostats) {
        boolean zoned = false;

        for (BlockPos pos : thermostats) {
            if (pos.distSqr(radiator) > HeatingConfig.THERMOSTAT_ZONE * HeatingConfig.THERMOSTAT_ZONE) {
                continue;
            }

            BlockEntity entity = level.getBlockEntity(pos);

            if (entity instanceof ThermostatBlockEntity thermostat) {
                zoned = true;

                if (thermostat.opens(radiator)) {
                    return true;
                }
            }
        }

        return !zoned;
    }

    private static void drain(List<ExpansionTankBlockEntity> tanks, int amount) {
        int remaining = amount;

        for (ExpansionTankBlockEntity tank : tanks) {
            remaining -= tank.take(remaining);

            if (remaining <= 0) {
                return;
            }
        }
    }

}
