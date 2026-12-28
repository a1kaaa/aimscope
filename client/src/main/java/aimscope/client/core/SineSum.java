package aimscope.client.core;

// Mouvement fluide, mais difficile à deviner
public final class SineSum {
    private final double[] amplitudes;
    private final double[] frequencies;
    private final double[] phases;

    public SineSum(double[] amplitudesDeg, double[] frequenciesHz, Rng rng) {
        amplitudes = amplitudesDeg;
        frequencies = frequenciesHz;
        phases = new double[amplitudesDeg.length];
        for (int i = 0; i < phases.length; i++) {
            phases[i] = rng.range(0, 2 * Math.PI);
        }
    }

    public double at(double seconds) {
        double total = 0;
        for (int i = 0; i < amplitudes.length; i++) {
            total += amplitudes[i] * Math.sin(2 * Math.PI * frequencies[i] * seconds + phases[i]);
        }
        return total;
    }
}