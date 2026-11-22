#version 150

uniform float Time;
uniform float Aspect;
uniform float Alpha;
uniform vec3 Tint;
uniform float Progress;
uniform float Phase;
uniform vec2 Focus;

in vec2 texCoord0;
out vec4 fragColor;

float hashLine(float n) {
    return fract(sin(n * 78.233 + 11.7) * 43758.5453);
}

float hashCell(vec2 p) {
    return fract(sin(dot(p, vec2(12.9898, 78.233))) * 43758.5453);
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

    float span = length(vec2(Aspect, 1.0));
    float radial = length((uv - Focus) * vec2(Aspect, 1.0)) / span;
    float wobble = sin(radial * 9.0 - Time * 0.8 + hashLine(floor(uv.y * 7.0)) * 6.283) * 0.035;

    float order = mix(radial, 1.0 - radial, Phase) + wobble;
    float front = Progress * 1.34 - 0.17;

    const float frontSoftness = 0.11;
    const float hazeWidth = 0.24;

    float fill = 1.0 - smoothstep(front - frontSoftness, front + frontSoftness, order);
    float haze = 1.0 - smoothstep(front, front + hazeWidth, order);
    float edge = 1.0 - smoothstep(0.0, frontSoftness * 1.6, abs(order - front));

    const float gridX = 14.0;
    const float gridY = 10.0;
    const float traceWidth = 0.045;

    vec2 grid = vec2(uv.x * gridX, uv.y * gridY);
    float horizontal = traceMask(grid.y, traceWidth * gridY * 0.18);
    float vertical = traceMask(grid.x, traceWidth * gridX * 0.18) * 0.40;
    float lattice = max(horizontal, vertical);

    float rowSeed = hashLine(floor(grid.y) * 3.1);
    float direction = step(0.5, rowSeed) * 2.0 - 1.0;
    float packetPos = fract(rowSeed + Time * 0.22 * direction);
    float packetDist = wrapDistance(uv.x, packetPos);

    const float packetWidth = 0.055;

    float packet = (1.0 - smoothstep(0.0, packetWidth, packetDist)) * horizontal;
    float trail = (1.0 - smoothstep(0.0, packetWidth * 4.0, packetDist)) * horizontal * 0.30;

    float intensity = lattice * 0.07 + trail * 0.50 + packet * 0.22;
    intensity *= fill;
    intensity += edge * 0.15;

    float scan = 0.95 + 0.05 * sin(uv.y * 190.0 + Time * 1.6);
    intensity *= scan;

    float grain = (hashCell(floor(uv * vec2(90.0, 60.0)) + floor(Time * 8.0)) - 0.5) * 0.02;
    intensity = max(intensity + grain * fill, 0.0);

    vec3 color = vec3(0.010, 0.009, 0.008) + Tint * intensity;

    float coverage = clamp(fill * 0.97 + haze * 0.09 + edge * 0.10, 0.0, 1.0);

    fragColor = vec4(color, coverage * Alpha);
}