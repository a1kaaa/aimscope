package aimscope.client.scenario;

import aimscope.client.core.Target;
import aimscope.client.core.Vec3;
import java.util.List;

// Ce que Main, Renderer et Hud ont besoin de savoir d'un scénario
public interface Scenario {
    List<Target> targets(); // les cibles à dessiner

    void update(double dt); // fait avancer le temps, en secondes

    void shoot(Vec3 aim); // un tir dans la direction visée

    int hits();

    int misses();

    double elapsed(); // temps joué, en secondes

    double timeLeft(); // temps restant, en secondes

    default boolean isFinished() {
        return timeLeft() <= 0;
    }
}
