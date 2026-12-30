package aimscope.client.render;

import static org.lwjgl.opengl.GL11.*;

import aimscope.client.core.Target;
import aimscope.client.core.Vec3;
import aimscope.client.core.Angles;
import java.util.List;
import org.joml.Matrix4f;

public class Renderer implements AutoCloseable {

    private static final float ROOM_HALF_SIZE = 30f; // pièce de 60 m de côté, plus grande que la distance des cibles
    private static final float GRID_SIZE = 5f; // côté d'un carreau de la grille, en mètres
    private static final float NEAR = 0.1f;
    private static final float FAR = 1000f;

    private final Shader shader;
    private final Mesh room;
    private final Mesh sphere;

    private final Matrix4f projection = new Matrix4f();
    private final Matrix4f view = new Matrix4f();
    private final Matrix4f model = new Matrix4f();

    private double fovY;
    private float aspect;

    public Renderer(int framebufferWidth, int framebufferHeight, double horizontalFov) {
        fovY = Angles.verticalFov(horizontalFov, 16.0 / 9);
        shader = new Shader("/shaders/basic.vert", "/shaders/basic.frag");
        room = Mesh.room(ROOM_HALF_SIZE);
        sphere = Mesh.sphere(32, 16);

        glEnable(GL_DEPTH_TEST);
        glClearColor(0.1f, 0.1f, 0.15f, 1f);
        resize(framebufferWidth, framebufferHeight);
    }

    public void resize(int width, int height) {
        if (width == 0 || height == 0) {
            return;
        }

        glViewport(0, 0, width, height);
        aspect = (float) width / height;
        updateProjection();
    }

    public void setFov(double horizontalFov) {
        fovY = Angles.verticalFov(horizontalFov, 16.0 / 9);
        updateProjection();
    }

    private void updateProjection() {
        projection.setPerspective((float) Math.toRadians(fovY), aspect, NEAR, FAR);
    }

    // Dessine la scène vue depuis l'origine, dans la direction donnée (target = null : pas de cible)
    public void render(Vec3 direction, List<Target> targets) {
        glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);

        // Caméra FPS : l'œil en (0, 0, 0) regarde vers "direction", le haut est +Y
        view.setLookAt(0, 0, 0,
                (float) direction.x(), (float) direction.y(), (float) direction.z(),
                0, 1, 0);

        shader.use();
        shader.setMat4("uProj", projection);
        shader.setMat4("uView", view);
        shader.setVec3("uLightDir", 0.3f, 1f, 0.5f);

        // Pièce
        model.identity();
        shader.setMat4("uModel", model);
        shader.setVec3("uColor", 0.13f, 0.14f, 0.17f); // murs sombres
        shader.setVec3("uGridColor", 0.30f, 0.32f, 0.38f); // lignes un peu moins sombres
        shader.setFloat("uGridSize", GRID_SIZE);
        room.draw();
        shader.setFloat("uGridSize", 0f); // pas de grille sur les cibles

        // Cible
        for (Target target : targets) {
            Vec3 c = target.center();
            model.translation((float) c.x(), (float) c.y(), (float) c.z()).scale((float) target.radius());
            shader.setMat4("uModel", model);
            shader.setVec3("uColor", 0.9f, 0.9f, 0.1f);
            sphere.draw();
        }
    }

    @Override
    public void close() {
        sphere.close();
        room.close();
        shader.close();
    }
}