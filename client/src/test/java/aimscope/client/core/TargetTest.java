package aimscope.client.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class TargetTest {

    // Rayon 0,5m à 20m : W = 2,864°, donc le bord est à 1,432° du centre
    private static final Target CIBLE = new Target(new Vec3(0, 0, -20), 0.5);

    @Test
    void tailleApparente() {
        assertEquals(2.864, CIBLE.angularSize(), 0.001);
    }

    @Test
    void viserLeCentreTouche() {
        assertTrue(CIBLE.isHit(Angles.directionFromAngles(0, 0)));
    }

    @Test
    void justeDansLeBordTouche() {
        assertTrue(CIBLE.isHit(Angles.directionFromAngles(1.42, 0)));
        assertTrue(CIBLE.isHit(Angles.directionFromAngles(0, -1.42)));
    }

    @Test
    void justeHorsDuBordRate() {
        assertFalse(CIBLE.isHit(Angles.directionFromAngles(1.44, 0)));
        assertFalse(CIBLE.isHit(Angles.directionFromAngles(0, -1.44)));
    }

    @Test
    void tournerLeDosRate() {
        assertFalse(CIBLE.isHit(Angles.directionFromAngles(180, 0)));
    }
}