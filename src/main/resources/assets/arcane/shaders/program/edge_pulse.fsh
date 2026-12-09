#version 150

// Contorno do pulso de bordas do Eco (F6). Sobel na profundidade linear, multiplicado por uma faixa gaussiana em volta de
// dist == Radius e por um rastro que decai atras dela. As constantes abaixo espelham as de ArcanePost / PulseMath
// (ArcanePostAssetsTest confere os valores). NAO visto em jogo: a compilacao deste GLSL so e confirmada no runClient.

uniform sampler2D DiffuseSampler;
uniform sampler2D DepthSampler;

uniform vec2 OutSize;

uniform float CenterX;
uniform float CenterY;
uniform float CenterZ;
uniform float Radius;
uniform float Band;
uniform float Trail;
uniform float Near;
uniform float Far;
uniform float TanHalfFov;
uniform float Aspect;
uniform float Intensity;
uniform float ColorR;
uniform float ColorG;
uniform float ColorB;

in vec2 texCoord;

out vec4 fragColor;

const float TRAIL_WEIGHT = 0.7;
const float BAND_WEIGHT = 0.5;
const float EDGE_LO = 0.06;
const float EDGE_HI = 0.22;
const float EDGE_GAIN = 1.4;
const float EDGE_WHITE = 0.35;
const float SKY_DEPTH = 0.9999;
const float MIN_Z = 0.5;

// profundidade do buffer (0 a 1) para distancia ao longo do eixo da camera, em blocos
float linearDepth(float d) {
    float ndc = d * 2.0 - 1.0;
    return 2.0 * Near * Far / (Far + Near - ndc * (Far - Near));
}

float depthAt(vec2 uv) {
    return linearDepth(textureLod(DepthSampler, uv, 0.0).r);
}

void main() {
    vec4 base = textureLod(DiffuseSampler, texCoord, 0.0);
    float d0 = textureLod(DepthSampler, texCoord, 0.0).r;
    float z = linearDepth(d0);

    // posicao do pixel no espaco da camera (frente = -z) e distancia ate o centro do anel
    vec2 ndc = texCoord * 2.0 - 1.0;
    vec3 pos = vec3(ndc.x * TanHalfFov * Aspect * z, ndc.y * TanHalfFov * z, -z);
    float dist = length(pos - vec3(CenterX, CenterY, CenterZ));

    // mascara do anel: rastro atras da frente mais a faixa em volta dela (a mesma conta de PulseMath.ringMask)
    float behind = Radius - dist;
    float q = (dist - Radius) / max(Band, 0.001);
    float band = exp(-q * q);
    float trail = behind >= 0.0 ? exp(-behind / max(Trail, 0.001)) : 0.0;
    float mask = min(1.0, trail * TRAIL_WEIGHT + band * BAND_WEIGHT) * Intensity;

    if (mask < 0.004 || d0 >= SKY_DEPTH) {
        fragColor = vec4(base.rgb, 1.0);
        return;
    }

    // Sobel 3x3 na profundidade linear, relativo a distancia (um degrau de 1 bloco pesa menos longe)
    vec2 px = 1.0 / OutSize;
    float a = depthAt(texCoord + px * vec2(-1.0, -1.0));
    float b = depthAt(texCoord + px * vec2( 0.0, -1.0));
    float c = depthAt(texCoord + px * vec2( 1.0, -1.0));
    float d = depthAt(texCoord + px * vec2(-1.0,  0.0));
    float f = depthAt(texCoord + px * vec2( 1.0,  0.0));
    float g = depthAt(texCoord + px * vec2(-1.0,  1.0));
    float h = depthAt(texCoord + px * vec2( 0.0,  1.0));
    float i = depthAt(texCoord + px * vec2( 1.0,  1.0));
    float gx = (c + 2.0 * f + i) - (a + 2.0 * d + g);
    float gy = (g + 2.0 * h + i) - (a + 2.0 * b + c);
    float edge = smoothstep(EDGE_LO, EDGE_HI, length(vec2(gx, gy)) / max(z, MIN_Z));

    vec3 glow = mix(vec3(ColorR, ColorG, ColorB), vec3(1.0), EDGE_WHITE);
    fragColor = vec4(min(base.rgb + glow * (edge * mask * EDGE_GAIN), vec3(1.0)), 1.0);
}
