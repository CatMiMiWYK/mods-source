#version 150

uniform float Time;
uniform float Alpha;
uniform float Progress;
uniform vec3 Tint;

in vec2 texCoord0;
out vec4 fragColor;

float needles(vec2 p, float sharp) {
    float h = 1.0 / (1.0 + abs(p.y) * sharp) * max(0.0, 1.0 - abs(p.x));
    float v = 1.0 / (1.0 + abs(p.x) * sharp) * max(0.0, 1.0 - abs(p.y));
    return h + v;
}

void main() {
    vec2 uv = (texCoord0 - 0.5) * 2.0;
    float dist = length(uv);

    float burst = min(Progress / 0.45, 1.0);

    float grow = max(smoothstep(0.0, 0.12, Progress), 0.001);
    float decay = 1.0 - smoothstep(0.42, 0.95, Progress);

    float spin = Time * 0.9;
    float c = cos(spin);
    float s = sin(spin);
    vec2 rotated = vec2(uv.x * c - uv.y * s, uv.x * s + uv.y * c);

    float primary = needles(uv / grow, 22.0);
    float diagonal = needles(rotated / grow * 1.9, 30.0) * 0.40;
    float core = exp(-dist * 10.0 / grow) * 1.5;

    float ringRadius = burst * 0.92;
    float ring = (1.0 - smoothstep(0.0, 0.085, abs(dist - ringRadius))) * (1.0 - burst) * 0.75;

    float intensity = (primary + diagonal + core) * decay + ring;
    intensity *= 1.0 - smoothstep(0.80, 1.0, dist);
    intensity = max(intensity, 0.0);

    vec3 color = mix(Tint, vec3(1.0), clamp(core * 0.65 + primary * 0.30, 0.0, 1.0));

    fragColor = vec4(color, clamp(intensity, 0.0, 1.0) * Alpha);
}