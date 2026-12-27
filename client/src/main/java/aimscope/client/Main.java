package aimscope.client;

import static org.lwjgl.glfw.GLFW.GLFW_KEY_R;

import aimscope.client.core.Camera;
import aimscope.client.core.Game;
import aimscope.client.core.Sensitivity;
import aimscope.client.core.Target;
import aimscope.client.core.Vec3;
import aimscope.client.render.Renderer;
import aimscope.client.render.Window;
import aimscope.client.ui.Hud;

public class Main {

    private static final double SENS = 1.11; // sensibilité CS2
    private static final int DPI = 800;
    private static final Target TARGET = new Target(new Vec3(0, 0, -20), 0.5); // à 20 m devant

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

                boolean targetAlive = true;
                int hits = 0;
                int misses = 0;

                while (!window.shouldClose()) {
                    // 1 - La souris fait tourner la caméra
                    double[] delta = window.consumeMouseDelta();
                    camera.applyMouse(delta[0], delta[1], degreesPerCount);

                    // 2 - Les tirs (sans cible à l'écran, un clic ne compte pas)
                    for (int shots = window.consumeShots(); shots > 0 && targetAlive; shots--) {
                        if (TARGET.isHit(camera.direction())) {
                            hits++;
                            targetAlive = false;
                        } else {
                            misses++;
                        }
                    }

                    // R fait réapparaître la cible (provisoire, en attendant le flick de la 1.6)
                    if (window.isKeyDown(GLFW_KEY_R)) {
                        targetAlive = true;
                    }

                    // 3 - La scène 3D, puis l'interface par-dessus
                    renderer.render(camera.direction(), targetAlive ? TARGET : null);
                    hud.render(window.isCaptured(), hits, misses, camera.getYaw(), camera.getPitch(), cm360);

                    window.swapAndPoll();
                }
            }
        } finally {
            window.destroy();
        }
    }
}