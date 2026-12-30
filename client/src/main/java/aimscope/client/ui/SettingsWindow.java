package aimscope.client.ui;

import aimscope.client.Settings;
import aimscope.client.core.Game;
import aimscope.client.scenario.ScenarioType;
import imgui.ImGui;
import imgui.flag.ImGuiInputTextFlags;
import imgui.flag.ImGuiWindowFlags;
import imgui.type.ImDouble;
import imgui.type.ImInt;
import java.util.Locale;

// Le menu de réglages, affiché quand la souris est libre
public class SettingsWindow {

    static final String[] GAMES = {"CS2", "Valorant"};
    static final String[] SCENARIOS = {"1 - Mur", "2 - Flick", "3 - Tracking"};

    private static final int FLAGS = ImGuiWindowFlags.AlwaysAutoResize
            | ImGuiWindowFlags.NoCollapse
            | ImGuiWindowFlags.NoMove
            | ImGuiWindowFlags.NoSavedSettings;
    private static final int NUMBERS = ImGuiInputTextFlags.CharsDecimal;
    private final ImInt dpi;
    private final ImDouble sens;
    private final ImInt game;
    private final ImDouble fov;
    private final ImInt scenario;

    public SettingsWindow(Settings settings) {
        dpi = new ImInt(settings.dpi());
        sens = new ImDouble(settings.sens());
        game = new ImInt(settings.game().ordinal());
        fov = new ImDouble(settings.fov());
        scenario = new ImInt(settings.scenario().ordinal());
    }

    public void draw() {
        ImGui.setNextWindowPos(10, 110);
        ImGui.begin("Réglages", FLAGS);
        ImGui.pushItemWidth(150);
        ImGui.inputInt("DPI", dpi, 50, 100, NUMBERS);
        ImGui.inputDouble("Sensibilité", sens, 0.01, 0.1, "%.3f", NUMBERS);
        ImGui.combo("Jeu", game, GAMES);
        ImGui.inputDouble("FOV horizontal", fov, 1, 5, "%.2f", NUMBERS);
        ImGui.combo("Scénario", scenario, SCENARIOS);
        ImGui.popItemWidth();

        dpi.set(Math.clamp(dpi.get(), 50, 32_000));
        sens.set(Math.clamp(sens.get(), 0.01, 50));
        fov.set(Math.clamp(fov.get(), 60, 140));

        ImGui.separator();
        ImGui.text(String.format(Locale.ROOT, "%.2f cm/360", value().cmPer360()));
        ImGui.end();
    }

    public Settings value() {
        return new Settings(dpi.get(), sens.get(), Game.values()[game.get()], fov.get(),
                ScenarioType.values()[scenario.get()]);
    }

    public void choose(ScenarioType type) {
        scenario.set(type.ordinal());
    }

    public boolean isEditing() {
        return ImGui.isAnyItemActive();
    }
}