package aimscope.client.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class SensitivityTest {

    @Test
    void mesReglagesCs2DonnentQuaranteSixVirguleQuatreVingtUn() {
        assertEquals(46.81, Sensitivity.cmPer360(1.11, 800, Game.CS2), 0.01);
    }

    @Test
    void allerRetourSensCm() {
        double sens = Sensitivity.sensForCmPer360(40, 800, Game.CS2);
        assertEquals(40, Sensitivity.cmPer360(sens, 800, Game.CS2), 1e-9);
    }

    @Test
    void valorantDonneLeMemeTourQueCs2() { // sens Valorant = sens CS2 / 3,1818
        double cs2 = Sensitivity.cmPer360(1.11, 800, Game.CS2);
        double valorant = Sensitivity.cmPer360(1.11 / 3.181818, 800, Game.VALORANT);
        assertEquals(cs2, valorant, 1e-9);
    }
}