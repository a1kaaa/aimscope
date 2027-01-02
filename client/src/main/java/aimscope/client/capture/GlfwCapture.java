package aimscope.client.capture;

import static org.lwjgl.glfw.GLFW.*;

import org.lwjgl.glfw.GLFWMouseButtonCallback;

// Le repli sans aimcap.dll.
public final class GlfwCapture implements MouseSource {
    private static final int CAPACITY = 4096;

    private final double[] times = new double[CAPACITY];
    private final int[] dx = new int[CAPACITY];
    private final int[] dy = new int[CAPACITY];
    private final boolean[] shots = new boolean[CAPACITY];
    private int count;
    private long dropped;

    private final GLFWMouseButtonCallback next;
    private double lastX, lastY;
    private boolean wasLocked;

    public GlfwCapture(long window) {
        if (glfwRawMouseMotionSupported()) {
            glfwSetInputMode(window, GLFW_RAW_MOUSE_MOTION, GLFW_TRUE);
        }
        glfwSetCursorPosCallback(window, this::onMove);
        next = glfwSetMouseButtonCallback(window, this::onButton);
    }

    private void onMove(long window, double x, double y) {
        boolean locked = glfwGetInputMode(window, GLFW_CURSOR) == GLFW_CURSOR_DISABLED;
        if (locked && wasLocked) {
            add((int) (x - lastX), (int) (y - lastY), false);
        }
        wasLocked = locked;
        lastX = x;
        lastY = y;
    }

    private void onButton(long window, int button, int action, int mods) {
        if (button == GLFW_MOUSE_BUTTON_LEFT && action == GLFW_PRESS) {
            add(0, 0, true);
        }
        if (next != null) {
            next.invoke(window, button, action, mods);
        }
    }

    private void add(int moveX, int moveY, boolean shot) {
        if (count == CAPACITY) {
            dropped++;
            return;
        }
        times[count] = now();
        dx[count] = moveX;
        dy[count] = moveY;
        shots[count] = shot;
        count++;
    }

    @Override
    public int read() {
        int n = count;
        count = 0;
        return n;
    }

    @Override
    public double time(int i) {
        return times[i];
    }

    @Override
    public int dx(int i) {
        return dx[i];
    }

    @Override
    public int dy(int i) {
        return dy[i];
    }

    @Override
    public boolean isShot(int i) {
        return shots[i];
    }

    @Override
    public double now() {
        return System.nanoTime() / 1e6;
    }

    @Override
    public long dropped() {
        return dropped;
    }

    @Override
    public String name() {
        return "glfw";
    }

    @Override
    public void close() {}
}