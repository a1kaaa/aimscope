package aimscope.client.render;

import static org.lwjgl.opengl.GL20.*;

import java.io.IOException;
import java.io.UncheckedIOException;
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

    private static String loadResource(String path)  {
        try (InputStream in = Shader.class.getResourceAsStream(path)) {
            if (in == null) {
                throw new IllegalArgumentException("Shader introuvable : " + path);
            }

            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Lecture impossible : "+ path, e);
        }
    }

    private static int compile(int type, String source) {
        int id = glCreateShader(type);
        glShaderSource(id, source);
        glCompileShader(id);

        if (glGetShaderi(id, GL_COMPILE_STATUS) == GL_FALSE) {
            String log =  glGetShaderInfoLog(id);
            glDeleteShader(id);
            String kind = (type == GL_VERTEX_SHADER) ? "vertex" : "fragment";

            throw new IllegalStateException("Erreur de compilation : " + kind + " : \n" + log);
        }

        return id;
    }

    private static int link(int vertexId, int fragmentId) {
        int program = glCreateProgram();
        glAttachShader(program, vertexId);
        glAttachShader(program, fragmentId);
        glLinkProgram(program);

        if (glGetProgrami(program, GL_LINK_STATUS) == GL_FALSE) {
            String log = glGetProgramInfoLog(program);
            glDeleteProgram(program);
            glDeleteShader(vertexId);
            glDeleteShader(fragmentId);
            throw new IllegalStateException("Erreur de link : \n >> " + log);
        }

        glDeleteShader(vertexId);
        glDeleteShader(fragmentId);
        return program;
    }

    public void use() {
        glUseProgram(programId);
    }

    private int location(String name) {
        return uniformLocations.computeIfAbsent(name, k -> glGetUniformLocation(programId, k));
    }

    public void setMat4(String name, Matrix4f matrix) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            FloatBuffer fb = stack.mallocFloat(16);
            matrix.get(fb);
            glUniformMatrix4fv(location(name), false, fb);
        }
    }

    public void setVec3(String name, float x, float y, float z) {
        glUniform3f(location(name), x, y, z);
    }

    public void setFloat(String name, float value) {
        glUniform1f(location(name), value);
    }

    @Override
    public void close() {
        glDeleteProgram(programId);
    }
}