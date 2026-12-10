package aimscope.client.render;

import static org.lwjgl.opengl.GL11.*;

import org.joml.Matrix4f;

public class Renderer implements AutoCloseable {

    private static final float ROOM_HALF_SIZE = 20f; // pièce de 40 m de côté
    private static final float TARGET_DISTANCE = 10f; // sphère à 10 m devant la caméra
    private static final float TARGET_RADIUS = 0.5f;
    private static final float FOV_Y_DEG = 73.74f; // 106,26° horizontaux de CS2 en 16:9
    private static final float NEAR = 0.1f;
    private static final float FAR = 1000f;

    private final Shader shader;
    private final Mesh room;
    private final Mesh sphere;

    private final Matrix4f projection = new Matrix4f();
    private final Matrix4f view = new Matrix4f();
    private final Matrix4f model = new Matrix4f();

    private float aspect;

    public Renderer(int framebufferWidth, int framebufferHeight) {
        throw new UnsupportedOperationException("à écrire");
    }

    public void resize(int width, int height) {
        throw new UnsupportedOperationException("à écrire");
    }

    public void render() {
        throw new UnsupportedOperationException("à écrire");
    }

    @Override
    public void close() {
        throw new UnsupportedOperationException("à écrire");
    }
}