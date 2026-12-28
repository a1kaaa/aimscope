package aimscope.client.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Chaque couple (distance, taille) revient autant de fois
public final class Plan {
    private Plan() {}

    // directionDeg : le côté où elle apparaît (0 = droite, 90 = haut)
    public record PlannedTarget(int id, double dDeg, double wDeg, double directionDeg) {}

    public static List<PlannedTarget> buildFlickPlan(
            double[] distances, double[] sizes, int repetitions, int seed) {
        Rng rng = new Rng(seed);

        // Tous les couples
        List<double[]> couples = new ArrayList<>();
        for (int r = 0; r < repetitions; r++) {
            for (double d : distances) {
                for (double w : sizes) {
                    couples.add(new double[] {d, w});
                }
            }
        }

        // Mélange de Fisher-Yates
        for (int i = couples.size() - 1; i > 0; i--) {
            int j = (int) (rng.nextDouble() * (i + 1)); // de 0 à i compris
            Collections.swap(couples, i, j);
        }

        // Le numéro suit l'ordre de jeu, la direction est tirée au hasard
        List<PlannedTarget> plan = new ArrayList<>();
        for (double[] couple : couples) {
            plan.add(new PlannedTarget(plan.size(), couple[0], couple[1], rng.range(0, 360)));
        }
        return plan;
    }
}