package aimscope.client.scenario;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import aimscope.client.core.Vec3;
import org.junit.jupiter.api.Test;

class TrackingScenarioTest {
    private static final Vec3 DERRIERE = new Vec3(0, 0, 1);
    private static final double IMAGE = 1.0 / 280;

    private static Vec3 viseLaCible(TrackingScenario s) {
        return s.targets().get(0).center().normalized();
    }

    @Test
    void suivreLaCibleDonneCentPourCent() {
        TrackingScenario s = new TrackingScenario(42);
        while (!s.isFinished()) {
            s.update(IMAGE, viseLaCible(s));
        }
        assertEquals(100, s.percentOnTarget(), 1e-6);
        assertEquals(60, s.elapsed(), 1e-9);
    }

    @Test
    void viserDerriereDonneZero() {
        TrackingScenario s = new TrackingScenario(42);
        assertEquals(0, s.percentOnTarget()); // avant la première image, pas de 0 / 0
        s.update(1, DERRIERE);
        assertEquals(0, s.percentOnTarget());
    }

    @Test
    void leScoreCompteLeTempsPasLesImages() {
        TrackingScenario s = new TrackingScenario(42);
        s.update(0.010, DERRIERE);
        s.update(0.020, viseLaCible(s)); // une image sur trois, mais la moitié du temps
        s.update(0.010, DERRIERE);
        assertEquals(50, s.percentOnTarget(), 1e-9);
    }

    @Test
    void memeGraineMemeTrajetQuelsQueSoientLesFps() {
        TrackingScenario rapide = new TrackingScenario(42);
        TrackingScenario lent = new TrackingScenario(42);
        for (int i = 0; i < 100; i++) {
            rapide.update(0.01, DERRIERE);
        }
        lent.update(1, DERRIERE);
        assertTrue(rapide.targets().get(0).center().plus(lent.targets().get(0).center().times(-1)).length() < 1e-6);
        assertNotEquals(new TrackingScenario(42).targets(), new TrackingScenario(43).targets());
    }

    @Test
    void apresSoixanteSecondesPlusRienNeCompte() {
        TrackingScenario s = new TrackingScenario(42);
        s.update(60, DERRIERE);
        assertTrue(s.isFinished());
        s.update(5, viseLaCible(s));
        assertEquals(60, s.elapsed());
        assertEquals(0, s.percentOnTarget());
    }
}