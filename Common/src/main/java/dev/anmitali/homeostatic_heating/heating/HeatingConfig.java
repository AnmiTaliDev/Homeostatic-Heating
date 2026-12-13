package dev.anmitali.homeostatic_heating.heating;

public final class HeatingConfig {

    public static final int CYCLE_TICKS = 20;
    public static final int FUEL_EFFICIENCY = 3;
    public static final int RADIATORS_PER_BOILER = 6;
    public static final int TANK_CAPACITY = 4000;
    public static final int BUCKET_AMOUNT = 1000;
    public static final int BOTTLE_AMOUNT = 250;
    public static final int BASE_WATER_DRAIN = 1;
    public static final int RADIATORS_PER_EXTRA_DRAIN = 3;
    public static final int THERMOSTAT_ZONE = 8;
    public static final int THERMOSTAT_MIN = 5;
    public static final int THERMOSTAT_MAX = 30;
    public static final int THERMOSTAT_DEFAULT = 20;
    public static final float THERMOSTAT_INERTIA = 0.03F;
    public static final float THERMOSTAT_BAND = 6.0F;
    public static final double RADIATOR_HEAT = 12.0;
    public static final double RADIATOR_FALLOFF = 0.3;
    public static final double MAX_ROOM_HEAT = 25.0;
    public static final int MAX_CIRCUIT_VERTICES = 4096;

    private HeatingConfig() {
    }

}
