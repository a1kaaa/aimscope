package aimscope.client.scenario;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import aimscope.client.core.Target;
import aimscope.client.core.Vec3;
import java.util.List;
import org.junit.jupiter.api.Test;

class WallScenarioTest {

    @Test
    void memeGraineMemesCibles() {
        assertEquals(new WallScenario(42).targets(), new WallScenario(42).targets());
        assertNotEquals(new WallScenario(42).targets(), new WallScenario(43).targets());
    }

    @Test
    void toujoursDeuxCiblesEspaceesSurLaLigne() {
        WallScenario s = new WallScenario(1);
        for (int i = 0; i < 1000; i++) {
            Target touchee = s.targets().get(i % 2);
            s.shoot(touchee.center().normalized());

            List<Target> cibles = s.targets();
            assertEquals(2, cibles.size());
            Vec3 a = cibles.get(0).center();
            Vec3 b = cibles.get(1).center();
            assertEquals(0, a.y());
            assertEquals(0, b.y());
            assertTrue(Math.abs(a.x() - b.x()) >= 4);
            // la nouvelle cible n'est pas revenue au même endroit
            assertTrue(Math.abs(cibles.get(i % 2).center().x() - touchee.center().x()) >= 4);
        }
        assertEquals(1000, s.hits());
        assertEquals(0, s.misses());
    }

    @Test
    void tirerDerriereCompteUnRate() {
        WallScenario s = new WallScenario(1);
        s.shoot(new Vec3(0, 0, 1));
        assertEquals(0, s.hits());
        assertEquals(1, s.misses());
    }

    @Test
    void laPartieSArreteASoixanteSecondes() {
        WallScenario s = new WallScenario(1);
        s.update(59, new Vec3(0, 0, 1));
        assertEquals(1, s.timeLeft(), 1e-9);
        s.update(5, new Vec3(0, 0, 1));
        assertTrue(s.isFinished());
        s.shoot(new Vec3(0, 0, 1)); // après la fin, plus rien ne compte
        assertEquals(0, s.misses());
    }
}