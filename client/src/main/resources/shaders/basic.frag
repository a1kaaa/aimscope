#version 330 core
in vec3 vNormal;  // recu du vertex shader

uniform vec3 uColor;
uniform vec3 uLightDir;

out vec4 fragColor;  // couleur finale du pixel

void main() {
    // Eclairage de Lambert : 30 % de lumiere ambiante + 70 % selon l'orientation de la face
    float d = max(dot(normalize(vNormal), normalize(uLightDir)), 0.0);
    fragColor = vec4(uColor * (0.3 + 0.7 * d), 1.0);
}
