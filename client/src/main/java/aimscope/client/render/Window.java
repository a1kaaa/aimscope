package aimscope.client.render;

import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.glfw.Callbacks.glfwFreeCallbacks;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.system.MemoryUtil.NULL;
import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GLUtil;
import org.lwjgl.system.Callback;

public class Window {
    private long handle;
    private Callback debugProc;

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

        handle = glfwCreateWindow(1280, 720, "AimScope", NULL, NULL);
        if (handle == NULL) {
            throw new IllegalStateException("Impossible d'initialiser la fenêtre");
        }

        glfwMakeContextCurrent(handle);
        GL.createCapabilities();
        debugProc = GLUtil.setupDebugMessageCallback();
        glfwSwapInterval(1);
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
}