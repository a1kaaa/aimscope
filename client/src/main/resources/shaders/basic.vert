#version 330 core
layout(location = 0) in vec3 aPos;     // attribut 0 position
layout(location = 1) in vec3 aNormal;  // attribut 1 normale

uniform mat4 uProj;
uniform mat4 uView;
uniform mat4 uModel;

out vec3 vNormal;  // transmis au fragment shader
out vec3 vWorldPos;  // position dans la piece, en metres

void main() {
    vNormal = mat3(uModel) * aNormal;
    vWorldPos = vec3(uModel * vec4(aPos, 1.0));
    gl_Position = uProj * uView * uModel * vec4(aPos, 1.0);
}
