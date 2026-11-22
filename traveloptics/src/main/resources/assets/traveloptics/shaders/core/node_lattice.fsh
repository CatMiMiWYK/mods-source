#version 150

uniform float Time;
uniform float Aspect;
uniform float Alpha;
uniform vec3 Tint;
uniform float Activity;
uniform float Corruption;
uniform float Settled;
uniform float Seed;

in vec2 texCoord0;
out vec4 fragColor;

//Fragment Shader helping credit goes to 1NSOMNIAC - Thanks a lot!
float hashLine(float n) {
    return fract(sin(n * 78.233 + Seed * 41.17) * 43758.5453);
}

float hashCell(vec2 p) {
    return fract(sin(dot(p, vec2(12.9898, 78.233)) + Seed * 19.31) * 43758.5453);
}

float traceMask(float coord, float width) {
    float d = abs(fract(coord) - 0.5);
    return 1.0 - smoothstep(0.0, width, d);
}

float wrapDistance(float a, float b) {
    float d = abs(a - b);
    return min(d, 1.0 - d);
}

void main() {
    vec2 uv = texCoord0;

    float band = floor(uv.y * 26.0);
    float tearRoll = hashLine(band + floor(Time * 7.0) * 3.7);
    float tearOn = step(1.0 - Corruption * 0.30, tearRoll);
    uv.x += tearOn * (hashLine(band) - 0.5) * 0.08 * Corruption;

    const float gridX = 7.0;
    const float gridY = 5.0;
    const float traceWidth = 0.045;

    vec2 grid = vec2(uv.x * gridX, uv.y * gridY);
    vec2 cell = floor(grid);

    float cellRoll = hashCell(cell);
    float cellAlive = step(Corruption * 0.55, cellRoll);

    float horizontal = traceMask(grid.y, traceWidth * gridY * 0.18);
    float vertical = traceMask(grid.x, traceWidth * gridX * 0.18) * 0.45;
    float lattice = max(horizontal, vertical) * cellAlive;

    float rowSeed = hashLine(cell.y * 3.1);
    float direction = step(0.5, rowSeed) * 2.0 - 1.0;
    float speed = 0.05 + Activity * 0.30;
    float packetPos = fract(rowSeed + Time * speed * direction);
    float packetDist = wrapDistance(uv.x, packetPos);

    const float packetWidth = 0.055;

    float packet = 1.0 - smoothstep(0.0, packetWidth, packetDist);
    packet *= horizontal * cellAlive;

    float trail = 1.0 - smoothstep(0.0, packetWidth * 4.0, packetDist);
    trail *= horizontal * cellAlive * 0.35;

    vec2 corePos = vec2(0.5, 0.5);
    float coreDist = length((uv - corePos) * vec2(Aspect, 1.0));
    float breathe = 0.85 + 0.15 * sin(Time * (0.8 + Settled * 0.6) + Seed);
    float core = 1.0 - smoothstep(0.0, 0.62 * breathe, coreDist);
    core = core * core;

    float intensity = 0.0;
    intensity += lattice * (0.16 + Activity * 0.10);
    intensity += trail;
    intensity += packet * (0.55 + Activity * 0.45);
    intensity += core * (0.20 + Settled * 0.22);

    float staticRoll = hashCell(floor(uv * vec2(120.0, 90.0)) + floor(Time * 12.0));
    intensity += (staticRoll - 0.5) * 0.09 * (0.25 + Corruption);

    float scan = 0.94 + 0.06 * sin(uv.y * 190.0 + Time * 1.6);
    intensity *= scan;

    intensity = max(intensity, 0.0);

    vec3 color = Tint * intensity;
    color += Tint * core * Settled * 0.10;

    const float edgeFade = 0.16;

    float fadeX = smoothstep(0.0, edgeFade, uv.x) * smoothstep(0.0, edgeFade, 1.0 - uv.x);
    float fadeY = smoothstep(0.0, edgeFade, uv.y) * smoothstep(0.0, edgeFade, 1.0 - uv.y);
    float edge = fadeX * fadeY;

    float outAlpha = clamp(intensity * 1.5, 0.0, 1.0) * edge * Alpha;

    fragColor = vec4(color, outAlpha);
}