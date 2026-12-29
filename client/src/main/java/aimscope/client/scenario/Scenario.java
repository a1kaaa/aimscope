package aimscope.client.scenario;

import aimscope.client.core.Target;
import aimscope.client.core.Vec3;
import java.util.List;
import java.util.Locale;

// Ce que Main, Renderer et Hud ont besoin de savoir d'un scénario
public interface Scenario {
    List<Target> targets(); // les cibles à dessiner

    void update(double dt, Vec3 aim); // fait avancer le temps, en secondes, avec la visée de cette image

    void shoot(Vec3 aim); // un tir dans la direction visée

    double elapsed(); // temps joué, en secondes

    double timeLeft(); // temps restant, en secondes

    default boolean isFinished() {
        return timeLeft() <= 0;
    }

    // Les tirs : restent à 0 dans un scénario sans tir
    default int hits() {
        return 0;
    }

    default int misses() {
        return 0;
    }

    default List<String> score() {
        return List.of("Touchés : " + hits(), "Ratés   : " + misses());
    }

    default List<String> results() {
        int shots = hits() + misses();
        double accuracy = shots == 0 ? 0 : 100.0 * hits() / shots; // évite 0 / 0
        double perMinute = hits() * 60 / elapsed();
        return List.of(
                "Touchés   : " + hits(),
                "Ratés     : " + misses(),
                String.format(Locale.ROOT, "Précision : %.1f %%", accuracy),
                String.format(Locale.ROOT, "Cadence   : %.1f cibles/min", perMinute));
    }
}
