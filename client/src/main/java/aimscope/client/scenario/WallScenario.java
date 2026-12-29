package aimscope.client.scenario;

import aimscope.client.core.Rng;
import aimscope.client.core.Target;
import aimscope.client.core.Vec3;
import java.util.ArrayList;
import java.util.List;

// Un mur, deux cibles sur une ligne horizontale. Une cible touchée réapparaît ailleurs sur la ligne
public class WallScenario implements Scenario {
    private static final double DURATION = 60; // secondes
    private static final int TARGET_COUNT = 2;
    private static final double DISTANCE = 20; // distance du mur de cibles, en mètres
    private static final double HALF_WIDTH = 12; // de -12 m à +12 m, soit environ 31° de chaque côté
    private static final double HALF_HEIGHT = 0; // 0 = strictement horizontal
    private static final double RADIUS = 0.5; // environ 2,9° vu de face
    private static final double MIN_GAP = 4; // écart minimal avec l'autre cible et l'ancienne position

    private final Rng rng;
    private final List<Target> targets = new ArrayList<>();
    private int hits;
    private int misses;
    private double elapsed;

    public WallScenario(int seed) {
        rng = new Rng(seed);
        while (targets.size() < TARGET_COUNT) {
            targets.add(spawn());
        }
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
        for (int i = 0; i < targets.size(); i++) {
            if (targets.get(i).isHit(aim)) {
                hits++;
                // L'ancienne cible est encore dans la liste : la nouvelle évitera aussi sa place
                targets.set(i, spawn());
                return;
            }
        }
        misses++;
    }

    // Tire des positions au hasard jusqu'à en trouver une assez loin des cibles présentes
    private Target spawn() {
        while (true) {
            double x = rng.range(-HALF_WIDTH, HALF_WIDTH);
            double y = rng.range(-HALF_HEIGHT, HALF_HEIGHT);
            if (isFree(x)) {
                return new Target(new Vec3(x, y, -DISTANCE), RADIUS);
            }
        }
    }

    private boolean isFree(double x) {
        for (Target t : targets) {
            if (Math.abs(t.center().x() - x) < MIN_GAP) {
                return false;
            }
        }
        return true;
    }

    @Override
    public List<Target> targets() {
        return targets;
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
