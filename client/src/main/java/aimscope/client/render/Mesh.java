package aimscope.client.render;

import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL15.*;
import static org.lwjgl.opengl.GL20.*;
import static org.lwjgl.opengl.GL30.*;

public class Mesh implements AutoCloseable {

    private static final int FLOATS_PER_VERTEX = 6;
    private static final int STRIDE = FLOATS_PER_VERTEX * Float.BYTES; // 24 octets
    private static final long NORMAL_OFFSET = 3L * Float.BYTES; // 12 octets

    private final int vao;
    private final int vbo;
    private final int ebo;
    private final int indexCount;

    public Mesh(float[] vertices, int[] indices) {
        vao =  glGenVertexArrays();
        glBindVertexArray(vao);

        vbo = glGenBuffers();
        glBindBuffer(GL_ARRAY_BUFFER, vbo);
        glBufferData(GL_ARRAY_BUFFER, vertices, GL_STATIC_DRAW);

        glVertexAttribPointer(0, 3, GL_FLOAT, false, STRIDE, 0);
        glEnableVertexAttribArray(0);
        glVertexAttribPointer(1, 3, GL_FLOAT, false, STRIDE, NORMAL_OFFSET);
        glEnableVertexAttribArray(1);

        ebo = glGenBuffers();
        glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, ebo);
        glBufferData(GL_ELEMENT_ARRAY_BUFFER, indices, GL_STATIC_DRAW);

        indexCount = indices.length;
        glBindVertexArray(0);
    }

    public void draw() {
        glBindVertexArray(vao);
        glDrawElements(GL_TRIANGLES, indexCount, GL_UNSIGNED_INT, 0);
    }

    @Override
    public void close() {
        glDeleteBuffers(vbo);
        glDeleteBuffers(ebo);
        glDeleteVertexArrays(vao);
    }

    // ------------------------------------------------------------------
    // Fabriques de maillages
    // ------------------------------------------------------------------
    public static Mesh room(float halfSize) {
        // Pour chaque face : ses 4 coins, puis 2 triangles (0, 1, 2) et (0, 2, 3),
        float h = halfSize;

        // On prendra ici : Position --- Normale
        float[] vertices = {
                // Sol (y = -h)
                -h, -h, -h,    0,  1,  0,
                -h, -h,  h,    0,  1,  0,
                h, -h,  h,    0,  1,  0,
                h, -h, -h,    0,  1,  0,

                // Plafond (y = +h)
                -h,  h, -h,    0, -1,  0,
                h,  h, -h,    0, -1,  0,
                h,  h,  h,    0, -1,  0,
                -h,  h,  h,    0, -1,  0,

                // Mur de gauche (x = -h)
                -h, -h, -h,    1,  0,  0,
                -h,  h, -h,    1,  0,  0,
                -h,  h,  h,    1,  0,  0,
                -h, -h,  h,    1,  0,  0,

                // Mur de droite (x = +h)
                h, -h, -h,   -1,  0,  0,
                h, -h,  h,   -1,  0,  0,
                h,  h,  h,   -1,  0,  0,
                h,  h, -h,   -1,  0,  0,

                // Mur en face (z = -h)
                -h, -h, -h,    0,  0,  1,
                h, -h, -h,    0,  0,  1,
                h,  h, -h,    0,  0,  1,
                -h,  h, -h,    0,  0,  1,

                // Mur derrière (z = +h)
                -h, -h,  h,    0,  0, -1,
                -h,  h,  h,    0,  0, -1,
                h,  h,  h,    0,  0, -1,
                h, -h,  h,    0,  0, -1,
        };

        int[] indices = new int[6 * 6];

        for (int face = 0; face < 6; face++) {
            int v = face * 4;
            int i = face * 6;

            indices[i] = v + 0;
            indices[i + 1] = v + 1;
            indices[i + 2] = v + 2;
            indices[i + 3] = v + 0;
            indices[i + 4] = v + 2;
            indices[i + 5] = v + 3;
        }

        return new Mesh(vertices, indices);
    }

    public static Mesh sphere(int slices, int rings) {
        int vertexCount = (slices + 1) * (rings + 1);
        float[] vertices = new float[vertexCount * FLOATS_PER_VERTEX];
        int[] indices = new int[rings * slices * 6];

        int k = 0;
        for (int i = 0; i <= rings; i++) {
            double theta = Math.PI * i / rings;

            for (int j = 0; j <= slices; j++) {
                double phi = 2 * Math.PI * j / slices;

                float x = (float) (Math.sin(theta) * Math.cos(phi));
                float y = (float) (Math.cos(theta));
                float z =  (float) (Math.sin(theta) * Math.sin(phi));

                // Position
                vertices[k++] = x;
                vertices[k++] = y;
                vertices[k++] = z;

                // Normale (sphère centrée donc même chose que la position)
                vertices[k++] = x;
                vertices[k++] = y;
                vertices[k++] = z;
            }
        }

        int n = 0;
        for (int i = 0; i < rings; i++) {
            for (int j = 0; j < slices; j++) {
                int a = i * (slices + 1) + j;
                int b = a + (slices + 1);
                int c = b + 1;
                int d = a + 1;

                indices[n++] = a;
                indices[n++] = c;
                indices[n++] = b;

                indices[n++] = a;
                indices[n++] = d;
                indices[n++] = c;
            }
        }

        return new Mesh(vertices, indices);
    }
}