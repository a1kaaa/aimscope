package aimscope.client.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import aimscope.client.core.Plan.PlannedTarget;
import java.util.List;
import org.junit.jupiter.api.Test;

class PlanTest {
    private static final double[] DISTANCES = {10, 25, 50};
    private static final double[] TAILLES = {1.5, 3, 6};

    private static List<PlannedTarget> plan(int seed) {
        return Plan.buildFlickPlan(DISTANCES, TAILLES, 4, seed);
    }

    // L'ordre des couples seulement, sans la direction
    private static List<String> ordre(int seed) {
        return plan(seed).stream().map(t -> t.dDeg() + "/" + t.wDeg()).toList();
    }

    @Test
    void trenteSixCiblesNumeroteesDansLOrdre() {
        List<PlannedTarget> plan = plan(42);
        assertEquals(36, plan.size());
        for (int i = 0; i < 36; i++) {
            assertEquals(i, plan.get(i).id());
            assertTrue(plan.get(i).directionDeg() >= 0 && plan.get(i).directionDeg() < 360);
        }
    }

    @Test
    void chaqueCoupleRevientQuatreFois() {
        for (double d : DISTANCES) {
            for (double w : TAILLES) {
                long n = plan(42).stream().filter(t -> t.dDeg() == d && t.wDeg() == w).count();
                assertEquals(4, n);
            }
        }
    }

    @Test
    void memeGraineMemePlan() {
        assertEquals(plan(42), plan(42));
    }

    @Test
    void autreGraineAutreOrdre() {
        assertNotEquals(ordre(42), ordre(43));
    }
}