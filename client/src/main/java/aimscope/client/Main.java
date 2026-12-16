package aimscope.client;

import aimscope.client.render.Window;
import aimscope.client.render.Renderer;

import static org.lwjgl.opengl.GL11.*;

public class Main {
    public static void main(String[] args) {
        Window window = new Window();
        window.init();
        try {
            int[] size = window.framebufferSize();
            try (Renderer renderer = new Renderer(size[0], size[1])) {
                window.onResize(renderer::resize);
                while (!window.shouldClose()) {
                    renderer.render();
                    window.swapAndPoll();
                }
            }
        } finally {
            window.destroy();
        }
    }
}