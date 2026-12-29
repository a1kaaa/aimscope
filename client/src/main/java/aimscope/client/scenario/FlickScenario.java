package aimscope.client.scenario;

import aimscope.client.core.Angles;
import aimscope.client.core.Plan;
import aimscope.client.core.Plan.PlannedTarget;
import aimscope.client.core.Target;
import aimscope.client.core.Vec3;
import java.util.List;

// Une cible à la fois, placée à D degrés de la visée en suivant le plan d'expérience
public class FlickScenario implements Scenario {
    private static final double DURATION = 60;
    private static final double DISTANCE = 20;
    private static final double HALF_WIDTH = 14;
    private static final double HALF_HEIGHT = 6;

    private static final double[] FLICK_DISTANCES = {10, 20, 30}; // D, en degrés
    private static final double[] TARGET_SIZES = {1.5}; // W, en degrés : une seule taille, petite
    private static final int REPETITIONS = 12; // 3 distances × 12 = 36 cibles

    private int seed;
    private List<PlannedTarget> plan;
    private int index; // la prochaine cible du plan
    private Target current; // la seule cible à l'écran
    private int hits;
    private int misses;
    private double elapsed;

    public FlickScenario(int seed, Vec3 aim) {
        this.seed = seed;
        plan = newPlan();
        placeNext(aim);
    }

    @Override
    public void update(double dt, Vec3 aim) {
        elapsed = Math.min(DURATION, elapsed + dt);
    }

    @Override
    public void shoot(Vec3 aim) {
        if (isFinished()) {
            return;
        }
        if (current.isHit(aim)) {
            hits++;
            placeNext(aim); // D se mesure depuis la visée au moment du tir
        } else {
            misses++;
        }
    }

    private List<PlannedTarget> newPlan() {
        return Plan.buildFlickPlan(FLICK_DISTANCES, TARGET_SIZES, REPETITIONS, seed);
    }

    private void placeNext(Vec3 aim) {
        if (index == plan.size()) { // plan épuisé : on en refait un avec la graine suivante
            seed++;
            plan = newPlan();
            index = 0;
        }
        PlannedTarget next = plan.get(index);
        index++;

        Vec3 center = chooseCenter(aim, next);
        double radius = Angles.radiusForAngularSize(next.wDeg(), center.length());
        current = new Target(center, radius);
    }

    // Part de la direction prévue, puis tourne de 10° en 10° jusqu'à tomber sur le mur
    private static Vec3 chooseCenter(Vec3 aim, PlannedTarget next) {
        for (int turn = 0; turn < 360; turn += 10) {
            Vec3 direction = Angles.directionAt(aim, next.dDeg(), next.directionDeg() + turn);
            if (direction.z() < 0) { // vers l'avant
                Vec3 center = direction.times(-DISTANCE / direction.z()); // prolongée jusqu'au mur
                if (Math.abs(center.x()) <= HALF_WIDTH && Math.abs(center.y()) <= HALF_HEIGHT) {
                    return center;
                }
            }
        }
        return new Vec3(0, 0, -DISTANCE); // le joueur ne regarde pas le mur : cible au milieu
    }

    @Override
    public List<Target> targets() {
        return List.of(current);
    }

    @Override
    public int hits() {
        return hits;
    }

    @Override
    public int misses() {
        return misses;
    }

    @Override
    public double elapsed() {
        return elapsed;
    }

    @Override
    public double timeLeft() {
        return DURATION - elapsed;
    }
}