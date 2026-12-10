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
        throw new UnsupportedOperationException("à écrire");
    }

    public void draw() {
        throw new UnsupportedOperationException("à écrire");
    }

    @Override
    public void close() {
        throw new UnsupportedOperationException("à écrire");
    }

    // ------------------------------------------------------------------
    // Fabriques de maillages
    // ------------------------------------------------------------------

    // La pièce : un cube centré sur l'origine, vu de l'intérieur
    public static Mesh room(float halfSize) {
        // 24 sommets (4 par face), pas 8 : chaque face a sa propre normale
        // 36 indices (6 faces x 2 triangles x 3).
        // Les normales pointent VERS L'INTÉRIEUR :
        //     sol      y = -halfSize -> normale ( 0,  1,  0)
        //     plafond  y = +halfSize -> normale ( 0, -1,  0)
        //     mur      x = -halfSize -> normale ( 1,  0,  0)
        //     mur      x = +halfSize -> normale (-1,  0,  0)
        //     mur      z = -halfSize -> normale ( 0,  0,  1)  (le mur en face)
        //     mur      z = +halfSize -> normale ( 0,  0, -1)  (le mur derrière)
        // Pour chaque face : ses 4 coins, puis 2 triangles (0, 1, 2) et (0, 2, 3),
        throw new UnsupportedOperationException("à écrire");
    }

    public static Mesh sphere(int slices, int rings) {
        // (rings + 1) x (slices + 1) sommets.
        // Anneau i (0..rings)   : theta = PI * i / rings
        // Tranche j (0..slices) : phi   = 2 * PI * j / slices
        // Normale = (sin(theta) * cos(phi), cos(theta), sin(theta) * sin(phi)).
        // Rayon 1 : la position est égale à la normale.
        // Indice du sommet (i, j) = i * (slices + 1) + j.
        // Pour chaque case (i, j) avec i < rings et j < slices, 2 triangles :
        //     a = (i, j), b = (i + 1, j), c = (i + 1, j + 1), d = (i, j + 1)
        //     triangles (a, b, c) et (a, c, d)
        // Soit rings x slices x 6 indices.
        throw new UnsupportedOperationException("à écrire");
    }
}