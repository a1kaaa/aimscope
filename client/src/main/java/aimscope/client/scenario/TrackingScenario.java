package aimscope.client.scenario;

import aimscope.client.core.Angles;
import aimscope.client.core.Rng;
import aimscope.client.core.SineSum;
import aimscope.client.core.Target;
import aimscope.client.core.Vec3;
import java.util.List;
import java.util.Locale;

public class TrackingScenario implements Scenario {
    private static final double DURATION = 60;
    private static final double DISTANCE = 10;
    private static final double TARGET_SIZE = 3;

    // Aucune fréquence n'est multiple d'une autre : le mouvement ne se répète pas
    private static final double[] YAW_AMPLITUDES = {14, 8, 5}; // degrés
    private static final double[] YAW_FREQUENCIES = {0.23, 0.37, 0.61}; // Hz
    private static final double[] PITCH_AMPLITUDES = {5, 3.5, 2};
    private static final double[] PITCH_FREQUENCIES = {0.29, 0.43, 0.53};

    private final SineSum yaw;
    private final SineSum pitch;
    private Target target;
    private double elapsed;
    private double timeOnTarget;

    public TrackingScenario(int seed) {
        Rng rng = new Rng(seed);
        yaw = new SineSum(YAW_AMPLITUDES, YAW_FREQUENCIES, rng);
        pitch = new SineSum(PITCH_AMPLITUDES, PITCH_FREQUENCIES, rng);
        moveTarget();
    }

    @Override
    public void update(double dt, Vec3 aim) {
        double step = Math.min(dt, timeLeft());
        elapsed += step;
        moveTarget();
        if (target.isHit(aim)) {
            timeOnTarget += step;
        }
    }

    // La position vient du temps total, donc la même graine redonne le même trajet
    private void moveTarget() {
        Vec3 direction = Angles.directionFromAngles(yaw.at(elapsed), pitch.at(elapsed));
        target = new Target(direction.times(DISTANCE), Angles.radiusForAngularSize(TARGET_SIZE, DISTANCE));
    }

    @Override
    public void shoot(Vec3 aim) {}

    public double percentOnTarget() {
        return elapsed == 0 ? 0 : 100 * timeOnTarget / elapsed;
    }

    @Override
    public List<Target> targets() {
        return List.of(target);
    }

    @Override
    public double elapsed() {
        return elapsed;
    }

    @Override
    public double timeLeft() {
        return DURATION - elapsed;
    }

    @Override
    public List<String> score() {
        return List.of(String.format(Locale.ROOT, "Dessus  : %.1f %%", percentOnTarget()));
    }

    @Override
    public List<String> results() {
        return List.of(
                String.format(Locale.ROOT, "Sur la cible : %.1f %%", percentOnTarget()),
                String.format(Locale.ROOT, "Temps dessus : %.1f s sur %.0f", timeOnTarget, elapsed));
    }
}
