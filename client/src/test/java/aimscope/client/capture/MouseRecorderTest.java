package aimscope.client.capture;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class MouseRecorderTest {

    @Test
    void leTempsPartDuDebutDeLaPartie() {
        MouseRecorder recorder = new MouseRecorder();
        recorder.start(5000);
        recorder.add(5001, 3, -2, 10, 20);
        recorder.add(5002.5, 4, 0, 11, 21);

        assertArrayEquals(new double[]{1, 2.5}, recorder.column(0));
        assertArrayEquals(new double[]{3, 4}, recorder.column(1));
        assertArrayEquals(new double[]{-2, 0}, recorder.column(2));
        assertArrayEquals(new double[]{10, 11}, recorder.column(3));
        assertArrayEquals(new double[]{20, 21}, recorder.column(4));
    }

    @Test
    void lesTableauxGrandissentSansRienPerdre() {
        MouseRecorder recorder = new MouseRecorder();
        recorder.start(0);
        for (int i = 0; i < 250_000; i++) { // deux agrandissements
            recorder.add(i, 2 * i, 3 * i, 4 * i, 5 * i);
        }

        assertEquals(250_000, recorder.size());
        for (int c = 0; c < 5; c++) {
            double[] column = recorder.column(c);
            for (int i = 0; i < column.length; i++) {
                assertEquals((c + 1) * i, column[i]);
            }
        }
    }

    @Test
    void uneNouvellePartieRepartDeZero() {
        MouseRecorder recorder = new MouseRecorder();
        recorder.start(0);
        recorder.add(1, 1, 1, 1, 1);
        recorder.start(100);

        assertEquals(0, recorder.size());
        recorder.add(99.9, 1, 1, 1, 1);
        recorder.add(100.5, 1, 1, 1, 1);
        assertArrayEquals(new double[]{0.5}, recorder.column(0));
    }
}