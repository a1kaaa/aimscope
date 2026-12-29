package aimscope.client.scenario;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import aimscope.client.core.Angles;
import aimscope.client.core.Plan;
import aimscope.client.core.Plan.PlannedTarget;
import aimscope.client.core.Target;
import aimscope.client.core.Vec3;
import java.util.List;
import org.junit.jupiter.api.Test;

class FlickScenarioTest {
    private static final Vec3 DEVANT = Angles.directionFromAngles(0, 0);

    @Test
    void lesCiblesSuiventLePlan() {
        List<PlannedTarget> plan =
                Plan.buildFlickPlan(new double[] {10, 20, 30}, new double[] {1.5}, 12, 42);
        FlickScenario s = new FlickScenario(42, DEVANT);
        Vec3 aim = DEVANT;
        for (PlannedTarget prevue : plan) {
            assertEquals(1, s.targets().size());
            Target cible = s.targets().get(0);
            Vec3 direction = cible.center().normalized();
            assertEquals(prevue.dDeg(), Angles.angularDistance(aim, direction), 1e-6);
            assertEquals(prevue.wDeg(), cible.angularSize(), 1e-6);
            aim = direction; // un tir en plein centre
            s.shoot(aim);
        }
        assertEquals(36, s.hits());
    }

    @Test
    void toujoursSurLeMurDeDevant() {
        FlickScenario s = new FlickScenario(7, DEVANT);
        Vec3 aim = DEVANT;
        for (int i = 0; i < 1000; i++) { // bien plus que 36 : les plans s'enchaînent
            Vec3 c = s.targets().get(0).center();
            assertEquals(-20, c.z(), 1e-9);
            assertTrue(Math.abs(c.x()) <= 14 && Math.abs(c.y()) <= 7);
            assertTrue(Angles.angularDistance(aim, c.normalized()) >= 10 - 1e-6); // jamais sur place
            aim = c.normalized();
            s.shoot(aim);
        }
        assertEquals(1000, s.hits());
    }

    @Test
    void dosAuMurLaCibleEstAuMilieu() {
        FlickScenario s = new FlickScenario(42, Angles.directionFromAngles(180, 0));
        assertEquals(new Vec3(0, 0, -20), s.targets().get(0).center());
    }

    @Test
    void unTirRateNeChangePasLaCible() {
        FlickScenario s = new FlickScenario(42, DEVANT);
        Target avant = s.targets().get(0);
        s.shoot(new Vec3(0, 0, 1)); // derrière
        assertEquals(avant, s.targets().get(0));
        assertEquals(0, s.hits());
        assertEquals(1, s.misses());
    }

    @Test
    void laPartieSArreteASoixanteSecondes() {
        FlickScenario s = new FlickScenario(42, DEVANT);
        s.update(65, DEVANT);
        assertTrue(s.isFinished());
        s.shoot(s.targets().get(0).center().normalized()); // après la fin, plus rien ne compte
        assertEquals(0, s.hits());
    }
}