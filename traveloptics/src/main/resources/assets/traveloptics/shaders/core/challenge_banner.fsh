#version 150

uniform float Time;
uniform float Alpha;
uniform float Reveal;
uniform float Shape;
uniform vec3 Tint;

in vec2 texCoord0;
out vec4 fragColor;

void main() {
    vec2 uv = texCoord0;
    float fromCenter = abs(uv.x - 0.5) * 2.0;
    float v = abs(uv.y - 0.5) * 2.0;

    float wipe = 1.0 - smoothstep(Reveal - 0.06, Reveal, fromCenter);

    float spread = 1.0 - fromCenter;
    float horizontal = spread * spread * (0.40 + 0.60 * smoothstep(0.0, 0.35, spread));

    float vertical;
    float edgeLine;

    if (Shape < 0.5) {
        vertical = 1.0 - smoothstep(0.50, 1.0, v);
        edgeLine = 1.0 - smoothstep(0.0, 0.11, abs(v - 0.87));
    } else {
        float dx = abs(uv.x - 0.5);
        float diamond = 1.0 - smoothstep(0.0, 1.0, dx * 26.0 + v * 0.85);
        vertical = (1.0 - smoothstep(0.18, 0.52, v)) * 0.9 + diamond * 1.3;
        edgeLine = 0.0;
    }

    float sheenPos = fract(Time * 0.20);
    float sheen = (1.0 - smoothstep(0.0, 0.13, abs(uv.x - sheenPos))) * horizontal * 0.40;
    float pulse = 0.90 + 0.10 * sin(Time * 1.7);

    float intensity = (vertical * 0.85 + edgeLine * 1.05) * horizontal + sheen;
    intensity *= wipe * pulse;
    intensity = max(intensity, 0.0);

    vec3 color = mix(Tint, vec3(1.0), clamp(edgeLine * 0.55 + sheen * 1.1, 0.0, 1.0));

    fragColor = vec4(color, clamp(intensity, 0.0, 1.0) * Alpha);
}