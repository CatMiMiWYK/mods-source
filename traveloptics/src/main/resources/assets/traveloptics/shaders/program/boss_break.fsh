#version 150

uniform sampler2D DiffuseSampler;
uniform vec2 InSize;
uniform float Strength;
uniform float Progress;
uniform float Impact;

in vec2 texCoord;

out vec4 fragColor;

float hash21(vec2 p) {
    vec3 v = fract(vec3(p.xyx) * 0.1031);
    v += dot(v, v.yzx + 33.33);
    return fract((v.x + v.y) * v.z);
}

float wave(float dist, float front, float width) {
    float band = abs(dist - front) / width;
    return exp(-band * band * 2.4);
}

void main() {
    vec2 uv = texCoord;
    float aspect = InSize.x / max(InSize.y, 1.0);

    vec2 delta = uv - vec2(0.5);
    vec2 scaled = vec2(delta.x * aspect, delta.y);
    float dist = length(scaled);
    vec2 dir = dist > 0.0001 ? scaled / dist : vec2(0.0, 0.0);
    vec2 tangent = vec2(-dir.y, dir.x);

    float energy = clamp(Strength, 0.0, 1.0);
    float crush = clamp(Impact, 0.0, 1.0);

    vec3 accent = vec3(0.46, 0.26, 0.72);

    float frontA = Progress * 1.05;
    float frontB = (Progress - 0.09) * 0.82;
    float frontC = (Progress - 0.20) * 0.58;

    float waveA = wave(dist, frontA, 0.115) * (1.0 - Progress);
    float waveB = frontB > 0.0 ? wave(dist, frontB, 0.155) * (1.0 - Progress) * 0.62 : 0.0;
    float waveC = frontC > 0.0 ? wave(dist, frontC, 0.210) * (1.0 - Progress) * 0.34 : 0.0;
    float waveSum = waveA + waveB + waveC;

    float crushCurve = crush * crush;
    vec2 warped = uv;
    warped -= dir * crushCurve * 0.055 * (0.30 + dist * 1.4) / vec2(aspect, 1.0);
    warped += dir * (waveA * 0.030 + waveB * 0.016) / vec2(aspect, 1.0);
    warped -= dir * waveC * 0.010 / vec2(aspect, 1.0);

    float shear = (waveA - waveB) * energy * 0.012;
    warped += tangent * shear / vec2(aspect, 1.0);

    float smear = (crushCurve * 0.055 + waveSum * 0.030) * smoothstep(0.05, 0.62, dist);
    float split = (0.0010 + crushCurve * 0.014 + waveSum * 0.016) * smoothstep(0.04, 0.55, dist);

    vec3 col = vec3(0.0);
    float total = 0.0;
    for (int i = 0; i < 6; i++) {
        float t = float(i) / 5.0;
        vec2 sampleUv = warped - dir * smear * t / vec2(aspect, 1.0);
        float offset = split * (0.5 + t * 0.5);
        float weight = 1.0 - t * 0.62;

        col.r += texture(DiffuseSampler, sampleUv + dir * offset / vec2(aspect, 1.0)).r * weight;
        col.g += texture(DiffuseSampler, sampleUv).g * weight;
        col.b += texture(DiffuseSampler, sampleUv - dir * offset / vec2(aspect, 1.0)).b * weight;
        total += weight;
    }
    col /= total;

    float lum = dot(col, vec3(0.2126, 0.7152, 0.0722));
    float drain = energy * 0.62;
    vec3 drained = mix(col, vec3(lum), drain);
    drained = mix(drained, vec3(lum) * accent * 2.1, drain * 0.42);
    col = drained;

    float rebound = smoothstep(0.42, 0.72, Progress) * (1.0 - smoothstep(0.72, 1.0, Progress));
    col += (col - vec3(lum)) * rebound * 0.55;

    col *= 1.0 - waveSum * 0.34;
    col += accent * waveSum * 0.16;
    col += accent * waveA * waveA * 0.10;

    float vignette = smoothstep(0.18, 0.86, dist);
    col *= 1.0 - vignette * (energy * 0.48 + crushCurve * 0.40);

    col = (col - vec3(0.5)) * (1.0 + 0.24 * energy + crushCurve * 0.18) + vec3(0.5);

    float grain = hash21(uv * InSize + floor(Progress * 24.0) * 71.0) - 0.5;
    col += grain * 0.038 * energy;

    fragColor = vec4(clamp(col, 0.0, 1.0), 1.0);
}