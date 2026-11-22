#version 150

uniform sampler2D DiffuseSampler;
uniform vec2 InSize;
uniform float Strength;
uniform float Flash;
uniform float Intensity;
uniform float Progress;

in vec2 texCoord;

out vec4 fragColor;

float hash11(float p) {
    p = fract(p * 0.1031);
    p *= p + 33.33;
    p *= p + p;
    return fract(p);
}

vec3 chromaFetch(vec2 uv, vec2 dir, float amount) {
    float r = texture(DiffuseSampler, uv + dir * amount).r;
    float g = texture(DiffuseSampler, uv).g;
    float b = texture(DiffuseSampler, uv - dir * amount).b;
    return vec3(r, g, b);
}

void main() {
    vec2 uv = texCoord;
    vec2 delta = uv - vec2(0.5);
    float dist = length(delta);
    vec2 dir = dist > 0.0001 ? delta / dist : vec2(0.0, 0.0);

    float energy = clamp(Strength, 0.0, 1.0);
    float power = clamp(Intensity, 0.0, 2.0);

    float centerGuard = smoothstep(0.14, 0.46, dist);

    float ringRadius = 0.32 + Progress * 1.05;
    float ringBand = 1.0 - smoothstep(0.0, 0.15, abs(dist - ringRadius));
    float ring = ringBand * (1.0 - Progress) * centerGuard;

    vec2 warped = uv + dir * ring * 0.048 * power;
    warped -= dir * energy * 0.016 * power * dist * centerGuard;

    float blurAmount = (energy * 0.060 + ring * 0.034) * power * smoothstep(0.20, 0.76, dist);
    float aberration = (0.0016 + (energy * 0.011 + ring * 0.019) * centerGuard) * (0.6 + power * 0.7);

    vec3 col = vec3(0.0);
    float total = 0.0;
    for (int i = 0; i < 8; i++) {
        float t = float(i) / 7.0;
        vec2 offsetUv = warped - dir * blurAmount * t;
        float weight = 1.0 - t * 0.65;
        col += chromaFetch(offsetUv, dir, aberration * (0.55 + t * 0.45)) * weight;
        total += weight;
    }
    col /= total;

    vec3 accent = mix(vec3(0.16, 0.52, 0.60), vec3(0.58, 0.48, 0.24), clamp(power - 1.0, 0.0, 1.0));

    col += accent * ring * 0.26 * power;

    float angle = atan(delta.y, delta.x);
    float lane = floor((angle + 3.14159265) * 11.0);
    float laneRand = hash11(lane);
    float laneMask = smoothstep(0.26, 0.68, dist) * energy * power;
    col += accent * smoothstep(0.58, 1.0, laneRand) * laneMask * 0.16;

    float vignette = smoothstep(0.28, 0.90, dist);
    col *= 1.0 - vignette * energy * 0.42 * power;
    col += accent * vignette * ring * 0.18;

    float lum = dot(col, vec3(0.2126, 0.7152, 0.0722));
    col += (col - vec3(lum)) * (0.50 * energy * power * mix(0.45, 1.0, centerGuard));
    col = (col - vec3(0.5)) * (1.0 + 0.28 * energy) + vec3(0.5);

    float flashAmount = clamp(Flash, 0.0, 1.0);
    col += accent * flashAmount * 0.20;
    col += vec3(1.0) * flashAmount * 0.035;

    float grain = hash11(uv.x * 311.7 + uv.y * 731.3 + Progress * 97.0) - 0.5;
    col += grain * 0.035 * energy;

    fragColor = vec4(clamp(col, 0.0, 1.0), 1.0);
}