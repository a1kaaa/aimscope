package aimscope.client.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import aimscope.client.Settings;
import aimscope.client.core.Game;
import aimscope.client.scenario.ScenarioType;
import org.junit.jupiter.api.Test;

class SettingsWindowTest {

    @Test
    void leMenuRedonneLesReglagesDeDepart() {
        for (Game game : Game.values()) {
            for (ScenarioType scenario : ScenarioType.values()) {
                Settings settings = new Settings(1600, 0.35, game, 103, scenario);
                assertEquals(settings, new SettingsWindow(settings).value());
            }
        }
    }

    @Test
    void chaqueChoixAUnNomDansLeMenu() {
        assertEquals(Game.values().length, SettingsWindow.GAMES.length);
        assertEquals(ScenarioType.values().length, SettingsWindow.SCENARIOS.length);
    }

    @Test
    void lesRaccourcisChangentLeScenario() {
        SettingsWindow menu = new SettingsWindow(Settings.DEFAULT);
        menu.choose(ScenarioType.FLICK);
        assertEquals(ScenarioType.FLICK, menu.value().scenario());
    }
}
