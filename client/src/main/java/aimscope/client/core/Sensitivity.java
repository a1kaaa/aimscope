package aimscope.client.core;

import java.util.Map;

// degrés par count = sens × yaw ; cm/360 = 360 × 2,54 / (sens × yaw × DPI)
// via SensConverter : Val = CS2 / 3.1818...

public final class Sensitivity {
    private static final Map<Game, Double> YAW = Map.of(Game.CS2, 0.022, Game.VALORANT, 0.022 * 3.181818);

    private static final double CM_PER_INCH = 2.54;

    private Sensitivity() {}

    public static double degreesPerCount(double sens, Game game) {
        return sens * YAW.get(game);
    }

    public static double cmPer360(double sens, int dpi, Game game) {
        return 360 * CM_PER_INCH / (sens * dpi * YAW.get(game));
    }

    public static double sensForCmPer360(double cm, int dpi, Game game) {
        return 360 * CM_PER_INCH / (cm * dpi * YAW.get(game));
    }
}