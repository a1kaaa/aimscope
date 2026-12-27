package aimscope.client.core;

// Générateur pseudo-aléatoire mulberry32 : la même graine redonne toujours la même suite
public final class Rng {
    private int state;

    public Rng(int seed) {
        state = seed;
    }

    // Un nombre entre 0 (inclus) et 1 (exclu)
    public double nextDouble() {
        state += 0x6D2B79F5;
        int t = (state ^ (state >>> 15)) * (state | 1);
        t = (t + (t ^ (t >>> 7)) * (t | 61)) ^ t;
        return ((t ^ (t >>> 14)) & 0xFFFFFFFFL) / 4294967296.0;
    }

    // Un nombre entre min et max
    public double range(double min, double max) {
        return min + (max - min) * nextDouble();
    }
}
