package aimscope.client.render;

import static org.lwjgl.glfw.Callbacks.glfwFreeCallbacks;
import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.system.MemoryUtil.NULL;

import java.util.function.BiConsumer;
import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GLUtil;
import org.lwjgl.system.Callback;

public class Window {
    private long handle;
    private Callback debugProc;

    // Capture de la souris
    private boolean captured;
    private boolean firstEvent;
    private double lastX, lastY;
    private double accumDx, accumDy; // mouvement en counts depuis la dernière image

    public void init() {
        GLFWErrorCallback.createPrint(System.err).set(); // Trace d'erreur
        if (!glfwInit()) {
            throw new IllegalStateException("Impossible d'initialiser la fenêtre");
        }

        glfwDefaultWindowHints();
        glfwWindowHint(GLFW_CONTEXT_VERSION_MAJOR, 3);
        glfwWindowHint(GLFW_CONTEXT_VERSION_MINOR, 3);
        glfwWindowHint(GLFW_OPENGL_PROFILE, GLFW_OPENGL_CORE_PROFILE);
        glfwWindowHint(GLFW_OPENGL_DEBUG_CONTEXT, GLFW_TRUE);

        handle = glfwCreateWindow(1600, 900, "AimScope | Jouer", NULL, NULL);
        if (handle == NULL) {
            throw new IllegalStateException("Impossible d'initialiser la fenêtre");
        }

        glfwMakeContextCurrent(handle);
        GL.createCapabilities();
        debugProc = GLUtil.setupDebugMessageCallback();
        glfwSwapInterval(1);

        installInputCallbacks(); // avant ImGui (1.5), qui s'enchaînera à ces callbacks
    }

    private void installInputCallbacks() {
        // Counts bruts de la souris, sans l'accélération de Windows (comme CS2)
        if (glfwRawMouseMotionSupported()) {
            glfwSetInputMode(handle, GLFW_RAW_MOUSE_MOTION, GLFW_TRUE);
        }

        // Un clic gauche capture la souris
        glfwSetMouseButtonCallback(handle, (win, button, action, mods) -> {
            if (button == GLFW_MOUSE_BUTTON_LEFT && action == GLFW_PRESS && !captured) {
                capture();
            }
        });

        // Échap libère la souris
        glfwSetKeyCallback(handle, (win, key, scancode, action, mods) -> {
            if (key == GLFW_KEY_ESCAPE && action == GLFW_PRESS) {
                release();
            }
        });

        // Chaque mouvement est ajouté au total de l'image en cours
        glfwSetCursorPosCallback(handle, (win, x, y) -> {
            if (!captured) {
                return;
            }

            if (firstEvent) { // le saut de la capture n'est pas un vrai mouvement
                lastX = x;
                lastY = y;
                firstEvent = false;
                return;
            }
            accumDx += x - lastX;
            accumDy += y - lastY;
            lastX = x;
            lastY = y;
        });
    }

    private void capture() {
        glfwSetInputMode(handle, GLFW_CURSOR, GLFW_CURSOR_DISABLED);
        captured = true;
        firstEvent = true;
    }

    private void release() {
        glfwSetInputMode(handle, GLFW_CURSOR, GLFW_CURSOR_NORMAL);
        captured = false;
        accumDx = 0;
        accumDy = 0;
    }

    // Le mouvement en counts depuis le dernier appel, puis remise à zéro
    public double[] consumeMouseDelta() {
        double[] delta = {accumDx, accumDy};
        accumDx = 0;
        accumDy = 0;
        return delta;
    }

    public boolean isCaptured() {
        return captured;
    }

    public void setTitle(String title) {
        glfwSetWindowTitle(handle, title);
    }

    public boolean shouldClose() {
        return glfwWindowShouldClose(handle);
    }

    public void swapAndPoll() {
        glfwSwapBuffers(handle);
        glfwPollEvents();
    }

    public void destroy() {
        if (debugProc != null) {
            debugProc.free();
        }
        glfwFreeCallbacks(handle);
        glfwDestroyWindow(handle);
        glfwTerminate();
        glfwSetErrorCallback(null).free();
    }

    public int[] framebufferSize() {
        int[] w = new int[1];
        int[] h = new int[1];
        glfwGetFramebufferSize(handle, w, h);
        return new int[]{w[0], h[0]};
    }

    public void onResize(BiConsumer<Integer, Integer> listener) {
        glfwSetFramebufferSizeCallback(handle, (win, width, height) -> listener.accept(width, height));
    }
}