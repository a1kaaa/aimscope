package aimscope.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import aimscope.client.core.Game;
import aimscope.client.scenario.ScenarioType;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SettingsTest {
    @TempDir
    Path dossier; // un dossier temporaire : les tests ne touchent pas à tes vrais réglages
    Path fichier;

    @BeforeEach
    void choisirLeFichier() {
        fichier = dossier.resolve("AimScope").resolve("settings.json");
    }

    private void ecrire(String json) throws IOException {
        Files.createDirectories(fichier.getParent());
        Files.writeString(fichier, json);
    }

    @Test
    void lesReglagesSurviventAUnRedemarrage() {
        Settings mesReglages = new Settings(1600, 0.35, Game.VALORANT, 103, ScenarioType.WALL);
        mesReglages.save(fichier);
        assertEquals(mesReglages, Settings.load(fichier));
    }

    @Test
    void lePremierLancementCreeLeFichier() {
        assertEquals(Settings.DEFAULT, Settings.load(fichier));
        assertTrue(Files.exists(fichier));
        assertEquals(Settings.DEFAULT, Settings.load(fichier));
    }

    @Test
    void unFichierAbimeDonneLesValeursParDefautSansEtreEcrase() throws IOException {
        ecrire("{ \"dpi\": 800, ");
        assertEquals(Settings.DEFAULT, Settings.load(fichier));
        assertEquals("{ \"dpi\": 800, ", Files.readString(fichier));
    }

    @Test
    void unReglageManquantOuImpossibleDonneLesValeursParDefaut() throws IOException {
        ecrire("{ \"dpi\": 1600 }");
        assertEquals(Settings.DEFAULT, Settings.load(fichier));
        ecrire("{ \"dpi\": 0, \"sens\": 1, \"game\": \"CS2\", \"fov\": 90, \"scenario\": \"FLICK\" }");
        assertEquals(Settings.DEFAULT, Settings.load(fichier));
        ecrire("{ \"dpi\": 800, \"sens\": 1, \"game\": \"PONG\", \"fov\": 90, \"scenario\": \"FLICK\" }");
        assertEquals(Settings.DEFAULT, Settings.load(fichier));
        assertThrows(IllegalArgumentException.class,
                () -> new Settings(800, -1, Game.CS2, 90, ScenarioType.FLICK));
    }
}