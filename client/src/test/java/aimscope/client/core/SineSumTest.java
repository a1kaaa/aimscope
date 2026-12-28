package aimscope.client.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SineSumTest {
    private static final double[] AMPLITUDES = {14, 8, 5};
    private static final double[] FREQUENCES = {0.23, 0.37, 0.61};

    private static SineSum somme(int seed) {
        return new SineSum(AMPLITUDES, FREQUENCES, new Rng(seed));
    }

    @Test
    void memeGraineMemeMouvement() {
        assertEquals(somme(42).at(12.3), somme(42).at(12.3));
        assertNotEquals(somme(42).at(12.3), somme(43).at(12.3));
    }

    @Test
    void unSinusRevientApresUnePeriode() {
        SineSum s = new SineSum(new double[] {10}, new double[] {0.5}, new Rng(1));
        assertEquals(s.at(3), s.at(5), 1e-9);
        assertEquals(-s.at(3), s.at(4), 1e-9);
    }

    @Test
    void neDepasseJamaisLaSommeDesAmplitudes() {
        SineSum s = somme(42);
        for (double t = 0; t < 60; t += 0.01) {
            assertTrue(Math.abs(s.at(t)) <= 14 + 8 + 5);
        }
    }

    @Test
    void leMouvementEstFluide() {
        SineSum s = somme(42);
        double dt = 1.0 / 280; // une image
        double vitesseMax = 2 * Math.PI * (14 * 0.23 + 8 * 0.37 + 5 * 0.61); // environ 58°/s
        for (double t = 0; t < 60; t += dt) {
            assertTrue(Math.abs(s.at(t + dt) - s.at(t)) <= vitesseMax * dt + 1e-9);
        }
    }
}