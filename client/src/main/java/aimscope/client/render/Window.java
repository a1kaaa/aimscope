package aimscope.client.render;

import static org.lwjgl.glfw.Callbacks.glfwFreeCallbacks;
import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.system.MemoryUtil.NULL;

import java.util.concurrent.locks.LockSupport;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GLUtil;
import org.lwjgl.system.Callback;

public class Window {
    private static final int MAX_FPS = 240;
    private static final long FRAME_NANOS = 1_000_000_000L / MAX_FPS;
    private static final long SPIN_NANOS = 2_000_000; // la fin de l'attente, trop courte pour dormir

    private long handle;
    private Callback debugProc;
    private long nextFrame = System.nanoTime(); // quand la prochaine image peut commencer

    // Capture de la souris
    private boolean captured;
    private boolean firstEvent;
    private double lastX, lastY;
    private double accumDx, accumDy; // mouvement en counts depuis la dernière image
    private int shots; // clics de tir depuis la dernière image
    private BooleanSupplier clickIgnored = () -> false; // vrai quand le clic est pour le menu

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

        handle = glfwCreateWindow(1600, 900, "AimScope", NULL, NULL);
        if (handle == NULL) {
            throw new IllegalStateException("Impossible d'initialiser la fenêtre");
        }

        glfwMakeContextCurrent(handle);
        GL.createCapabilities();
        debugProc = GLUtil.setupDebugMessageCallback();
        glfwSwapInterval(0); // pas de vsync : elle suivrait l'écran, c'est MAX_FPS qui limite

        installInputCallbacks(); // avant ImGui, qui s'enchaîne à ces callbacks
    }

    private void installInputCallbacks() {
        // Counts bruts de la souris, sans l'accélération de Windows (comme CS2)
        if (glfwRawMouseMotionSupported()) {
            glfwSetInputMode(handle, GLFW_RAW_MOUSE_MOTION, GLFW_TRUE);
        }

        // Clic gauche : le premier capture la souris, les suivants tirent
        glfwSetMouseButtonCallback(handle, (win, button, action, mods) -> {
            if (button == GLFW_MOUSE_BUTTON_LEFT && action == GLFW_PRESS) {
                if (captured) {
                    shots++;
                } else if (!clickIgnored.getAsBoolean()) {
                    capture();
                }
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
        shots = 0;
    }

    // Le mouvement en counts depuis le dernier appel, puis remise à zéro
    public double[] consumeMouseDelta() {
        double[] delta = {accumDx, accumDy};
        accumDx = 0;
        accumDy = 0;
        return delta;
    }

    // Le nombre de tirs depuis le dernier appel, puis remise à zéro
    public int consumeShots() {
        int n = shots;
        shots = 0;
        return n;
    }

    // Un clic ne capture pas la souris tant que cette condition est vraie
    public void ignoreClicksWhen(BooleanSupplier condition) {
        clickIgnored = condition;
    }

    public boolean isCaptured() {
        return captured;
    }

    public boolean isKeyDown(int key) {
        return glfwGetKey(handle, key) == GLFW_PRESS;
    }

    // L'identifiant GLFW de la fenêtre, dont ImGui a besoin
    public long handle() {
        return handle;
    }

    public boolean shouldClose() {
        return glfwWindowShouldClose(handle);
    }

    public void swapAndPoll() {
        glfwSwapBuffers(handle);
        waitForNextFrame(); // avant de lire la souris, pour que l'image parte d'une visée récente
        glfwPollEvents();
    }

    // Dort tant qu'il reste du temps, puis tourne en boucle pour s'arrêter au bon moment
    private void waitForNextFrame() {
        long left = nextFrame - System.nanoTime();
        while (left > 0) {
            if (left > SPIN_NANOS) {
                LockSupport.parkNanos(left - SPIN_NANOS);
            } else {
                Thread.onSpinWait();
            }
            left = nextFrame - System.nanoTime();
        }
        nextFrame = Math.max(nextFrame + FRAME_NANOS, System.nanoTime()); // en retard : on repart de maintenant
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