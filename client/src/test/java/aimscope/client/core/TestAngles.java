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

    @Test
    void directionAtVersLaDroite() {
        Vec3 t = Angles.directionAt(new Vec3(0, 0, -1), 25, 0);
        assertEquals(0.4226, t.x(), 1e-4);
        assertEquals(0, t.y(), 1e-4);
        assertEquals(-0.9063, t.z(), 1e-4);
    }

    @Test
    void directionAtVersLeHaut() {
        Vec3 t = Angles.directionAt(new Vec3(0, 0, -1), 25, 90);
        assertEquals(0, t.x(), 1e-4);
        assertEquals(0.4226, t.y(), 1e-4);
        assertEquals(-0.9063, t.z(), 1e-4);
    }

    @Test
    void directionAtGardeToujoursLaBonneDistance() {
        Vec3 aim = Angles.directionFromAngles(30, 50); // tête levée
        for (int theta = 0; theta < 360; theta += 15) {
            Vec3 t = Angles.directionAt(aim, 25, theta);
            assertEquals(1, t.length(), 1e-9);
            assertEquals(25, Angles.angularDistance(aim, t), 1e-6);
        }
    }

    @Test
    void champDeVisionVertical() {
        assertEquals(73.74, Angles.verticalFov(106.26, 16.0 / 9), 0.01); // CS2
        assertEquals(70.53, Angles.verticalFov(103, 16.0 / 9), 0.01); // Valorant
        assertEquals(90, Angles.verticalFov(90, 1), EPS); // écran carré : pareil dans les deux sens
    }
}