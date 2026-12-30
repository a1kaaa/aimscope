package aimscope.client.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class FrameStatsTest {
    private static void images(FrameStats stats, int combien, double dt) {
        for (int i = 0; i < combien; i++) {
            stats.frame(dt);
        }
    }

    @Test
    void desImagesReguliersDonnentLaFrequenceDeLEcran() {
        FrameStats stats = new FrameStats();
        images(stats, 300, 1.0 / 280);
        assertEquals(280, stats.fps(), 1e-6);
        assertEquals(3.57, stats.worstMs(), 0.01);
    }

    @Test
    void uneImageLenteSeVoitDansLaPireImage() {
        FrameStats stats = new FrameStats();
        stats.frame(0.5); // un gros blocage
        images(stats, 4, 0.125);
        assertEquals(5, stats.fps(), 1e-9); // 5 images en 1 seconde
        assertEquals(500, stats.worstMs(), 1e-9);
    }

    @Test
    void laPireImageEstOublieeALaSecondeSuivante() {
        FrameStats stats = new FrameStats();
        stats.frame(1);
        images(stats, 110, 0.01);
        assertEquals(10, stats.worstMs(), 1e-6);
    }
}