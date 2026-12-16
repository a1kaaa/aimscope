package aimscope.client.core;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class TestAngles {
    private static final double EPS = 1e-9;

    @Test
    void yawZeroRegardeVersMoinsZ() {
        Vec3 d = Angles.directionFromAngles(0, 0);
        assertEquals(0, d.x(), EPS);
        assertEquals(0, d.y(), EPS);
        assertEquals(-1, d.z(), EPS);
    }

    @Test
    void yawPositifTourneAGauche() {
        Vec3 d = Angles.directionFromAngles(90, 0);
        assertEquals(-1, d.x(), EPS);
    }

    @Test
    void pitchPositifRegardeEnHaut() {
        Vec3 d = Angles.directionFromAngles(0, 90);
        assertEquals(0, d.x(), EPS);
        assertEquals(1, d.y(), EPS);
        assertEquals(0, d.z(), EPS);
    }

    @Test
    void uneDirectionAvecElleMemeFaitZeroDegre() {
        Vec3 d = Angles.directionFromAngles(37, -12);
        assertEquals(0, Angles.angularDistance(d, d), 1e-6);
    }

    @Test
    void deuxAxesFontQuatreVingtDixDegres() {
        Vec3 devant = Angles.directionFromAngles(0, 0);
        Vec3 gauche = Angles.directionFromAngles(90, 0);
        assertEquals(90, Angles.angularDistance(devant, gauche), EPS);
    }

    @Test
    void rayonUnADistanceUnFaitQuatreVingtDixDegres() {
        assertEquals(90, Angles.angularSize(1, 1), EPS); // 2 × atan(1) = 2 × 45°
    }

    @Test
    void allerRetourTailleRayon() {
        double w = Angles.angularSize(0.5, 10);
        assertEquals(0.5, Angles.radiusForAngularSize(w, 10), EPS);
    }
}