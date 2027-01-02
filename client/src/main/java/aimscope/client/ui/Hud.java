package aimscope.client.ui;

import aimscope.client.scenario.Scenario;
import aimscope.client.core.FrameStats;
import imgui.ImColor;
import imgui.ImDrawList;
import imgui.ImGui;
import imgui.ImGuiIO;
import imgui.flag.ImGuiConfigFlags;
import imgui.flag.ImGuiWindowFlags;
import imgui.gl3.ImGuiImplGl3;
import imgui.glfw.ImGuiImplGlfw;
import java.util.Locale;

// Tout ce qui est dessiné en 2D par-dessus
public class Hud implements AutoCloseable {

    private static final float CROSSHAIR_GAP = 0f; // vide entre le centre et chaque branche, en pixels
    private static final float CROSSHAIR_LENGTH = 4f; // longueur d'une branche
    private static final float CROSSHAIR_THICKNESS = 2f; // nombre pair, pour rester centré
    private static final int CROSSHAIR_COLOR = ImColor.rgb(0, 255, 200);

    private static final int PANEL_FLAGS = ImGuiWindowFlags.NoDecoration
            | ImGuiWindowFlags.AlwaysAutoResize
            | ImGuiWindowFlags.NoInputs
            | ImGuiWindowFlags.NoSavedSettings;

    private final ImGuiImplGlfw glfw = new ImGuiImplGlfw(); // lit la souris et le clavier
    private final ImGuiImplGl3 gl3 = new ImGuiImplGl3(); // dessine avec OpenGL

    public Hud(long windowHandle) {
        ImGui.createContext();
        ImGui.getIO().setIniFilename(null);
        glfw.init(windowHandle, true);
        gl3.init("#version 330");
    }

    public void render(boolean playing, Scenario scenario, double yaw, double pitch, double cm360, FrameStats stats, String mouseInfo, SettingsWindow menu) {
        ImGuiIO io = ImGui.getIO();
        if (playing) {
            io.addConfigFlags(ImGuiConfigFlags.NoMouse); // en jeu, la souris est à la caméra
        } else {
            io.removeConfigFlags(ImGuiConfigFlags.NoMouse);
        }

        gl3.newFrame();
        glfw.newFrame();
        ImGui.newFrame();

        drawScore(scenario, yaw, pitch, cm360);
        drawPerformance(io, stats, mouseInfo);
        if (!playing) {
            menu.draw();
        }

        if (scenario.isFinished()) {
            drawResults(io, scenario);
        } else if (playing) {
            drawCrosshair(io);
        } else {
            drawStartMessage(io);
        }

        ImGui.render();
        gl3.renderDrawData(ImGui.getDrawData());
    }

    public boolean wantsMouse() {
        return ImGui.getIO().getWantCaptureMouse();
    }

    private void drawScore(Scenario scenario, double yaw, double pitch, double cm360) {
        ImGui.setNextWindowPos(10, 10);
        ImGui.begin("HUD", PANEL_FLAGS);
        ImGui.text(String.format(Locale.ROOT, "Temps   : %.1f s", scenario.timeLeft()));
        for (String line : scenario.score()) {
            ImGui.textUnformatted(line); // text() avalerait le %
        }
        ImGui.separator();
        ImGui.text(String.format(Locale.ROOT, "yaw %.2f°  pitch %.2f°", yaw, pitch));
        ImGui.text(String.format(Locale.ROOT, "%.2f cm/360", cm360));
        ImGui.end();
    }

    private void drawPerformance(ImGuiIO io, FrameStats stats, String mouseInfo) {
        ImGui.setNextWindowPos(io.getDisplaySizeX() - 10, 10, 0, 1f, 0f);
        ImGui.begin("Performances", PANEL_FLAGS);
        ImGui.text(String.format(Locale.ROOT, "%.0f FPS", stats.fps()));
        ImGui.text(String.format(Locale.ROOT, "pire image : %.1f ms", stats.worstMs()));
        ImGui.text(mouseInfo);
        ImGui.end();
    }

    private void drawCrosshair(ImGuiIO io) {
        float cx = (float) Math.floor(io.getDisplaySizeX() / 2);
        float cy = (float) Math.floor(io.getDisplaySizeY() / 2);
        float half = CROSSHAIR_THICKNESS / 2;
        float in = CROSSHAIR_GAP; // début d'une branche
        float out = CROSSHAIR_GAP + CROSSHAIR_LENGTH; // fin d'une branche

        ImDrawList draw = ImGui.getForegroundDrawList();
        draw.addRectFilled(cx - out, cy - half, cx - in, cy + half, CROSSHAIR_COLOR); // gauche
        draw.addRectFilled(cx + in, cy - half, cx + out, cy + half, CROSSHAIR_COLOR); // droite
        draw.addRectFilled(cx - half, cy - out, cx + half, cy - in, CROSSHAIR_COLOR); // haut
        draw.addRectFilled(cx - half, cy + in, cx + half, cy + out, CROSSHAIR_COLOR); // bas
    }

    private void drawResults(ImGuiIO io, Scenario scenario) {
        ImGui.setNextWindowPos(io.getDisplaySizeX() / 2, io.getDisplaySizeY() / 2, 0, 0.5f, 0.5f);
        ImGui.begin("Résultats", PANEL_FLAGS);
        ImGui.text("Partie terminée");
        ImGui.separator();
        for (String line : scenario.results()) {
            ImGui.textUnformatted(line);
        }
        ImGui.separator();
        ImGui.text("R pour rejouer");
        ImGui.end();
    }

    private void drawStartMessage(ImGuiIO io) {
        // Sous la cible - les deux 0.5f placent le centre du panneau, et non son coin, à cet endroit
        ImGui.setNextWindowPos(io.getDisplaySizeX() / 2, io.getDisplaySizeY() * 0.6f, 0, 0.5f, 0.5f);
        ImGui.begin("Accueil", PANEL_FLAGS);
        ImGui.text("Clique pour jouer");
        ImGui.end();
    }

    @Override
    public void close() {
        gl3.shutdown();
        glfw.shutdown();
        ImGui.destroyContext();
    }
}