package aimscope.client;

import static org.lwjgl.glfw.GLFW.GLFW_KEY_R;

import aimscope.client.core.Camera;
import aimscope.client.core.FrameStats;
import aimscope.client.render.Renderer;
import aimscope.client.render.Window;
import aimscope.client.scenario.Scenario;
import aimscope.client.scenario.ScenarioType;
import aimscope.client.scenario.WallScenario;
import aimscope.client.ui.Hud;
import aimscope.client.ui.SettingsWindow;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_1;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_2;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_3;
import aimscope.client.core.Vec3;
import aimscope.client.scenario.FlickScenario;
import aimscope.client.scenario.TrackingScenario;

public class Main {

    public static void main(String[] args) {
        Settings settings = Settings.load(Settings.FILE);
        Window window = new Window();
        window.init();
        try {
            int[] size = window.framebufferSize();
            try (Renderer renderer = new Renderer(size[0], size[1], settings.fov());
                 Hud hud = new Hud(window.handle())) {
                window.onResize(renderer::resize);
                window.ignoreClicksWhen(hud::wantsMouse);
                SettingsWindow menu = new SettingsWindow(settings);

                Camera camera = new Camera();
                Scenario scenario = newScenario(settings.scenario(), camera.direction());
                FrameStats stats = new FrameStats();
                long last = System.nanoTime();


                while (!window.shouldClose()) {
                    long now = System.nanoTime();
                    double dt = (now - last) / 1e9; // durée de l'image, en secondes
                    last = now;
                    stats.frame(dt);

                    // 1 - La souris fait tourner la caméra
                    double[] delta = window.consumeMouseDelta();
                    camera.applyMouse(delta[0], delta[1], settings.degreesPerCount());

                    // Le chrono du scénario (Échap libère la souris, donc met en pause)
                    if (window.isCaptured()) {
                        scenario.update(dt, camera.direction());
                    }

                    // 2 - Les tirs (sans cible à l'écran, un clic ne compte pas)
                    for (int shots = window.consumeShots(); shots > 0; shots--) {
                        scenario.shoot(camera.direction());
                    }

                    // Pendant une saisie, on attend : le 1 de "1600" n'est pas la touche 1
                    if (!menu.isEditing()) {
                        // 1 = mur, 2 = flick, 3 = tracking, R = rejouer
                        if (window.isKeyDown(GLFW_KEY_1)) menu.choose(ScenarioType.WALL);
                        if (window.isKeyDown(GLFW_KEY_2)) menu.choose(ScenarioType.FLICK);
                        if (window.isKeyDown(GLFW_KEY_3)) menu.choose(ScenarioType.TRACKING);

                        // Un réglage a changé : on l'enregistre et on recommence une partie avec
                        boolean changed = !menu.value().equals(settings);
                        if (changed) {
                            settings = menu.value();
                            settings.save(Settings.FILE);
                            renderer.setFov(settings.fov());
                        }
                        if (changed || window.isKeyDown(GLFW_KEY_R)) {
                            scenario = newScenario(settings.scenario(), camera.direction());
                        }
                    }

                    // 3 - La scène 3D, puis l'interface par-dessus
                    renderer.render(camera.direction(), scenario.targets());
                    hud.render(window.isCaptured(), scenario, camera.getYaw(), camera.getPitch(),
                            settings.cmPer360(), stats, menu);

                    window.swapAndPoll();
                }

                // Fenêtre fermée au milieu d'une saisie : on garde quand même la valeur
                if (!menu.value().equals(settings)) {
                    menu.value().save(Settings.FILE);
                }
            }
        } finally {
            window.destroy();
        }
    }

    private static Scenario newScenario(ScenarioType type, Vec3 aim) {
        int seed = (int) System.nanoTime();
        return switch (type) {
            case WALL -> new WallScenario(seed);
            case FLICK -> new FlickScenario(seed, aim);
            case TRACKING -> new TrackingScenario(seed);
        };
    }
}
