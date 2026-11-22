#version 150

uniform sampler2D SceneSampler;
uniform sampler2D DepthSampler;
uniform vec2 ScreenSize;
uniform vec2 NearFar;
uniform vec3 Color;
uniform vec3 FlashColor;
uniform float Progress;
uniform float FlashProgress;
uniform float Seed;
uniform float Extent;
uniform float FlashExtent;
uniform float FlashStrength;

in vec2 localPos;
out vec4 fragColor;

const float FADE_SPAN = 1.6;

// Original thanks so 1NSOMNIAC - this is a variation of exlosion_burst.fsh
float hash(float n) {
    return fract(sin(n) * 43758.5453);
}

float hash2(vec2 p) {
    return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453);
}

float noise(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    float a = hash2(i);
    float b = hash2(i + vec2(1.0, 0.0));
    float c = hash2(i + vec2(0.0, 1.0));
    float d = hash2(i + vec2(1.0, 1.0));
    return mix(mix(a, b, f.x), mix(c, d, f.x), f.y);
}

float fbm(vec2 p) {
    float v = 0.0;
    float amp = 0.5;
    for (int i = 0; i < 4; i++) {
        v += noise(p) * amp;
        p = p * 2.1 + vec2(1.7, 9.2);
        amp *= 0.5;
    }
    return v;
}

float angularNoise(float angle, float scale, float seed) {
    return fbm(vec2(cos(angle), sin(angle)) * scale + seed);
}

float shell(float radius, float center, float width) {
    float d = (radius - center) / max(width, 0.001);
    return exp(-d * d);
}

float linearize(float depth) {
    float z = depth * 2.0 - 1.0;
    return (2.0 * NearFar.x * NearFar.y) / (NearFar.y + NearFar.x - z * (NearFar.y - NearFar.x));
}

void main() {
    float pxPerUnit = 1.0 / max(fwidth(localPos.x), 1e-6);
    float presence = smoothstep(3.0, 24.0, pxPerUnit);

    float radius = length(localPos);
    if (radius > 1.0) discard;

    float angle = atan(localPos.y, localPos.x);
    vec2 dir = radius > 1e-4 ? localPos / radius : vec2(1.0, 0.0);
    vec2 tangent = vec2(-dir.y, dir.x);
    float span = max(Extent, 1e-4);

    float t = clamp(Progress, 0.0, 1.0);
    float invT = 1.0 - t;

    float birth = smoothstep(0.0, 0.10, t);
    float life = smoothstep(0.0, 0.15, invT);
    life *= life;

    float tear = (angularNoise(angle, 2.6, Seed * 13.0) - 0.5) * 0.30;

    float front = span * pow(invT, 0.50) * (1.0 + tear);
    float thickness = max(front * 0.16 + 0.012, 0.01);

    float shock = shell(radius, front, thickness);

    float waveReach = front * smoothstep(0.0, 0.3, invT);
    float wave = shell(radius, waveReach * (1.0 + tear * 0.5), thickness * 2.0 + 0.02) * smoothstep(0.0, 0.1, invT);

    float wake = smoothstep(front * 1.5, front, radius) * (1.0 - smoothstep(span, front * 1.5, radius));

    float core = exp(-radius * mix(20.0, 80.0, invT)) * pow(t, 2.5);
    core *= mix(1.0, smoothstep(0.0, span * 0.4, radius), smoothstep(0.05, 0.35, invT));

    float sweep = smoothstep(0.55, 1.0, angularNoise(angle, 1.4, Seed * 17.0 + 3.0));
    float glare = shock * sweep;

    float fp = clamp(FlashProgress, 0.0, 1.0);
    float fx = radius / max(FlashExtent, 1e-4);
    float tail = 1.0 - smoothstep(0.0, FADE_SPAN, fx);
    float flash = exp(-fx * fx * 1.9) * tail * tail * tail * (1.0 - fp) * exp(-fp * 3.5) * FlashStrength;

    vec2 turbCoord = localPos * 3.4 + Seed * 9.0 + dir * t * 3.0;
    vec2 turb = vec2(fbm(turbCoord), fbm(turbCoord.yx + vec2(5.2, 1.3))) - 0.5;

    float pullForce = exp(-invT * 7.0) * exp(-radius / span * 1.2);
    float suck = smoothstep(0.0, 0.7, t) * wake;

    vec2 pull = -normalize(dir * (1.0 + pullForce * 0.9) + turb * (0.6 + pullForce) + tangent * turb.y * exp(-invT * 3.0));

    float displace = (shock * 0.085 + wave * 0.055 + pullForce * 0.065 + suck * 0.045) * life * birth;
    float smear = (shock * 0.9 + wave * 0.6 + pullForce * 1.1 + wake * 0.22) * life * birth;
    float aberration = (shock * 0.30 + wave * 0.22 + pullForce * 0.25) * life * 0.020 * birth;

    vec2 unit = pxPerUnit / ScreenSize;
    vec2 screenUv = gl_FragCoord.xy / ScreenSize;
    vec2 offset = pull * displace * unit;
    vec2 sweepStep = pull * smear * 0.05 * unit;
    vec2 chroma = pull * aberration * unit;

    vec3 refracted = vec3(0.0);
    float weightSum = 0.0;
    for (int i = 0; i < 8; i++) {
        float spread = float(i) / 7.0;
        float weight = 1.0 - spread * 0.7;
        vec2 tap = screenUv + offset + sweepStep * (spread - 0.35);
        refracted.r += texture(SceneSampler, tap + chroma).r * weight;
        refracted.g += texture(SceneSampler, tap).g * weight;
        refracted.b += texture(SceneSampler, tap - chroma).b * weight;
        weightSum += weight;
    }
    refracted /= weightSum;

    vec3 hot = mix(Color, vec3(1.0), 0.85);

    vec3 glow = Color * (shock * 0.6 + wave * 0.5) * life * birth;
    glow += hot * (core * 1.5 + glare * 0.6) * life * birth;
    glow *= mix(0.4, 1.0, presence);

    float shade = clamp(wake * 0.40 * life - shock * 0.15 - wave * 0.10, 0.0, 0.7) * birth;
    vec3 result = refracted * (1.0 - shade) + glow;

    float grain = hash(dot(screenUv, vec2(127.1, 311.7)) - t * 12.0) * 0.05 - 0.025;
    result += grain * life * birth;

    vec3 flashTint = clamp(FlashColor * flash * 1.5, 0.0, 1.0);
    result = 1.0 - (1.0 - result) * (1.0 - flashTint);

    float sceneDepth = linearize(texture(DepthSampler, screenUv).r);
    float depthFade = smoothstep(0.0, 0.6, sceneDepth - linearize(gl_FragCoord.z));

    vec3 background = texture(SceneSampler, screenUv).rgb;
    float body = birth * (1.0 - smoothstep(0.86, 1.0, radius));

    float envelope = max(body, flash) * depthFade * mix(0.45, 1.0, presence);
    fragColor = vec4(mix(background, clamp(result, 0.0, 1.0), envelope), 1.0);
}