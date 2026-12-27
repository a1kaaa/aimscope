package aimscope.client.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CameraTest {

    private static final double DPC = Sensitivity.degreesPerCount(1.11, Game.CS2);

    @Test
    void sourisADroiteTourneADroite() {
        Camera camera = new Camera();
        camera.applyMouse(100, 0, DPC);
        assertTrue(camera.getYaw() < 0); // yaw négatif = vers la droite
    }

    @Test
    void unTourCompletDeCounts() {
        Camera camera = new Camera();
        camera.applyMouse(360 / DPC, 0, DPC); // le nombre exact de counts d'un tour
        assertEquals(-360, camera.getYaw(), 1e-9);
    }

    @Test
    void sourisVersLeHautRegardeEnHaut() {
        Camera camera = new Camera();
        camera.applyMouse(0, -100, DPC); // dy négatif = souris vers le haut
        assertTrue(camera.getPitch() > 0);
    }

    @Test
    void lePitchEstLimiteA89() {
        Camera camera = new Camera();
        camera.applyMouse(0, -1_000_000, DPC);
        assertEquals(89, camera.getPitch(), 1e-9);
    }
}