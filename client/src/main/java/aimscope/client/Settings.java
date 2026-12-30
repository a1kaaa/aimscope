package aimscope.client;

import aimscope.client.core.Game;
import aimscope.client.core.Sensitivity;
import aimscope.client.scenario.ScenarioType;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;

// Les réglages du joueur, gardés dans un fichier JSON. fov = champ de vision horizontal en 16:9, en degrés
public record Settings(int dpi, double sens, Game game, double fov, ScenarioType scenario) {

    public static final Path FILE = Path.of(System.getenv("APPDATA"), "AimScope", "settings.json");
    public static final Settings DEFAULT = new Settings(800, 1.11, Game.CS2, 106.26, ScenarioType.TRACKING);

    private static final JsonMapper JSON = JsonMapper.builder()
            .enable(SerializationFeature.INDENT_OUTPUT) // une ligne par réglage
            .build();

    // Refuse les valeurs impossibles, par exemple dans un fichier modifié à la main
    public Settings {
        if (dpi <= 0 || !(sens > 0) || !(fov > 0 && fov < 180) || game == null || scenario == null) {
            throw new IllegalArgumentException("réglage manquant ou impossible");
        }
    }

    public double degreesPerCount() {
        return Sensitivity.degreesPerCount(sens, game);
    }

    public double cmPer360() {
        return Sensitivity.cmPer360(sens, dpi, game);
    }

    public static Settings load(Path file) {
        if (Files.notExists(file)) { // premier lancement
            DEFAULT.save(file);
            return DEFAULT;
        }
        try {
            return JSON.readValue(file, Settings.class);
        } catch (JacksonException e) { // on ne touche pas au fichier, pour pouvoir le corriger
            System.err.println("Réglages illisibles, valeurs par défaut utilisées : " + e.getOriginalMessage());
            return DEFAULT;
        }
    }

    public void save(Path file) {
        try {
            Files.createDirectories(file.getParent());
            JSON.writeValue(file, this);
        } catch (IOException | JacksonException e) { // pas de quoi arrêter le jeu
            System.err.println("Réglages non enregistrés : " + e.getMessage());
        }
    }
}
