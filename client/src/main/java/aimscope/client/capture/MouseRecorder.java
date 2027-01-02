package aimscope.client.capture;

import java.util.Arrays;

public final class MouseRecorder {
    private static final int INITIAL_CAPACITY = 100_000;

    private final double[][] columns = new double[5][INITIAL_CAPACITY]; // t, dx, dy, yaw, pitch
    private int size;
    private double start;

    public void start(double now) {
        start = now;
        size = 0;
    }

    public void add(double time, double dx, double dy, double yaw, double pitch) {
        if (time < start) {
            return;
        }
        if (size == columns[0].length) {
            grow();
        }
        columns[0][size] = time - start;
        columns[1][size] = dx;
        columns[2][size] = dy;
        columns[3][size] = yaw;
        columns[4][size] = pitch;
        size++;
    }

    private void grow() {
        for (int c = 0; c < columns.length; c++) {
            columns[c] = Arrays.copyOf(columns[c], size * 2);
        }
    }

    public int size() {
        return size;
    }

    // Une copie de la colonne sans les cases vides : 0 = t, 1 = dx, 2 = dy, 3 = yaw, 4 = pitch
    public double[] column(int c) {
        return Arrays.copyOf(columns[c], size);
    }
}