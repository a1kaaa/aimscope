package aimscope.client;

import static org.lwjgl.glfw.GLFW.GLFW_KEY_R;

import aimscope.client.core.Camera;
import aimscope.client.core.Game;
import aimscope.client.core.Sensitivity;
import aimscope.client.render.Renderer;
import aimscope.client.render.Window;
import aimscope.client.scenario.Scenario;
import aimscope.client.scenario.WallScenario;
import aimscope.client.ui.Hud;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_1;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_2;
import aimscope.client.core.Vec3;
import aimscope.client.scenario.FlickScenario;

public class Main {

    private static final double SENS = 1.11; // sensibilité CS2
    private static final int DPI = 800;

    public static void main(String[] args) {
        Window window = new Window();
        window.init();
        try {
            int[] size = window.framebufferSize();
            try (Renderer renderer = new Renderer(size[0], size[1]);
                 Hud hud = new Hud(window.handle())) {
                window.onResize(renderer::resize);

                Camera camera = new Camera();
                double degreesPerCount = Sensitivity.degreesPerCount(SENS, Game.CS2);
                double cm360 = Sensitivity.cmPer360(SENS, DPI, Game.CS2);

                boolean flick = true; // false = 1wall2targets
                Scenario scenario = newScenario(flick, camera.direction());

                long last = System.nanoTime();

                while (!window.shouldClose()) {
                    long now = System.nanoTime();
                    double dt = (now - last) / 1e9; // durée de l'image, en secondes
                    last = now;

                    // 1 - La souris fait tourner la caméra
                    double[] delta = window.consumeMouseDelta();
                    camera.applyMouse(delta[0], delta[1], degreesPerCount);

                    // Le chrono du scénario (Échap libère la souris, donc met en pause)
                    if (window.isCaptured()) {
                        scenario.update(dt);
                    }

                    // 2 - Les tirs (sans cible à l'écran, un clic ne compte pas)
                    for (int shots = window.consumeShots(); shots > 0; shots--) {
                        scenario.shoot(camera.direction());
                    }

                    // 1 = mur, 2 = flick, R = rejouer
                    boolean wallKey = window.isKeyDown(GLFW_KEY_1);
                    boolean flickKey = window.isKeyDown(GLFW_KEY_2);
                    if (wallKey || flickKey) {
                        flick = flickKey;
                    }
                    if (wallKey || flickKey || window.isKeyDown(GLFW_KEY_R)) {
                        scenario = newScenario(flick, camera.direction());
                    }

                    // 3 - La scène 3D, puis l'interface par-dessus
                    renderer.render(camera.direction(), scenario.targets());
                    hud.render(window.isCaptured(), scenario, camera.getYaw(), camera.getPitch(), cm360);

                    window.swapAndPoll();
                }
            }
        } finally {
            window.destroy();
        }
    }

    private static Scenario newScenario(boolean flick, Vec3 aim) {
        int seed = (int) System.nanoTime();
        return flick ? new FlickScenario(seed, aim) : new WallScenario(seed);
    }
}
