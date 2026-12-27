package aimscope.client;

import aimscope.client.core.Camera;
import aimscope.client.core.Game;
import aimscope.client.core.Sensitivity;
import aimscope.client.render.Renderer;
import aimscope.client.render.Window;
import java.util.Locale;

public class Main {

    private static final double SENS = 1.11; // sensibilité CS2
    private static final int DPI = 800;

    public static void main(String[] args) {
        Window window = new Window();
        window.init();
        try {
            int[] size = window.framebufferSize();
            try (Renderer renderer = new Renderer(size[0], size[1])) {
                window.onResize(renderer::resize);

                Camera camera = new Camera();
                double degreesPerCount = Sensitivity.degreesPerCount(SENS, Game.CS2);
                double cm360 = Sensitivity.cmPer360(SENS, DPI, Game.CS2);

                while (!window.shouldClose()) {
                    // 1 - La souris fait tourner la caméra
                    double[] delta = window.consumeMouseDelta();
                    camera.applyMouse(delta[0], delta[1], degreesPerCount);

                    // 2 - On dessine ce que voit la caméra
                    renderer.render(camera.direction());

                    // 3- Affichage provisoire dans le titre, remplacé par le HUD ImGui en 1.5
                    window.setTitle(window.isCaptured() ? String.format(Locale.ROOT, "AimScope | yaw %.2f° | pitch %.2f° | %.2f cm/360", camera.getYaw(), camera.getPitch(), cm360) : "AimScope");

                    window.swapAndPoll();
                }
            }
        } finally {
            window.destroy();
        }
    }
}