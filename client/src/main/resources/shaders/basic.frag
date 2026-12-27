#version 330 core
in vec3 vNormal;  // recu du vertex shader
in vec3 vWorldPos;  // position dans la piece, en metres

uniform vec3 uColor;
uniform vec3 uLightDir;
uniform float uGridSize;  // cote d'un carreau, en metres (0 = pas de grille)
uniform vec3 uGridColor;

out vec4 fragColor;  // couleur finale du pixel

// 1 sur une ligne de la grille, 0 entre deux lignes
float gridLine(vec3 p, vec3 n) {
    // Les deux axes du plan de la face : on ignore celui de la normale
    vec3 a = abs(n);
    vec2 uv = (a.x > 0.5) ? p.zy : (a.y > 0.5) ? p.xz : p.xy;
    uv /= uGridSize;

    // Distance a la ligne la plus proche, convertie en pixels par fwidth
    vec2 dist = abs(fract(uv - 0.5) - 0.5) / fwidth(uv);
    return 1.0 - smoothstep(0.5, 1.5, min(dist.x, dist.y));
}

void main() {
    if (uGridSize > 0.0) {
        // Piece : sans max(), chaque face a sa propre luminosite, meme dos a la lumiere
        vec3 n = normalize(vNormal);
        float light = 0.7 + 0.3 * dot(n, normalize(uLightDir));
        vec3 color = mix(uColor, uGridColor, gridLine(vWorldPos, n));
        fragColor = vec4(color * light, 1.0);
        return;
    }

    // Eclairage de Lambert : 30 % de lumiere ambiante + 70 % selon l'orientation de la face
    float d = max(dot(normalize(vNormal), normalize(uLightDir)), 0.0);
    fragColor = vec4(uColor * (0.3 + 0.7 * d), 1.0);
}
