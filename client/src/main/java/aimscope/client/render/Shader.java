package aimscope.client.render;

import static org.lwjgl.opengl.GL20.*;

import java.io.IOException;
import java.io.InputStream;
import java.nio.FloatBuffer;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import org.joml.Matrix4f;
import org.lwjgl.system.MemoryStack;

public class Shader implements AutoCloseable {

    private final int programId;
    private final Map<String, Integer> uniformLocations = new HashMap<>();

    public Shader(String vertexPath, String fragmentPath) {
        String vertexSource = loadResource(vertexPath);
        String fragmentSource = loadResource(fragmentPath);

        int vertexId = compile(GL_VERTEX_SHADER, vertexSource);
        int fragmentId = compile(GL_FRAGMENT_SHADER, fragmentSource);
        programId = link(vertexId, fragmentId);
    }

    private static String loadResource(String path) {
        throw new UnsupportedOperationException("à écrire");
    }

    private static int compile(int type, String source) {
        throw new UnsupportedOperationException("à écrire");
    }

    private static int link(int vertexId, int fragmentId) {
        throw new UnsupportedOperationException("à écrire");
    }

    public void use() {
        throw new UnsupportedOperationException("à écrire");
    }

    private int location(String name) {
        throw new UnsupportedOperationException("à écrire");
    }

    public void setMat4(String name, Matrix4f matrix) {
        throw new UnsupportedOperationException("à écrire");
    }

    public void setVec3(String name, float x, float y, float z) {
        throw new UnsupportedOperationException("à écrire");
    }

    @Override
    public void close() {
        throw new UnsupportedOperationException("à écrire");
    }
}