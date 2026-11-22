#version 150

uniform sampler2D DiffuseSampler;
uniform float Strength;
uniform float EffectTime;
uniform float RevealProgress;
uniform float FringeStrength;

in vec2 texCoord;
out vec4 fragColor;

//Fragment Shader helping credit goes to 1NSOMNIAC - Thanks a lot!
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

float contrastCurve(float x) {
    x = clamp(x, 0.0, 1.0);
    x = x * 0.95;
    float s = x * x * (3.0 - 2.0 * x);
    x = mix(x, s, 0.4);
    x = pow(x, 1.1);
    return clamp(x * 1.1, 0.0, 1.0);
}

void main() {
    vec2 uv = texCoord;
    vec2 center = vec2(0.5, 0.5);
    vec2 offset = uv - center;
    float dist = length(offset);
    float angle = atan(offset.y, offset.x);

    vec4 original = texture(DiffuseSampler, uv);

    float maxRadius = 0.75;
    float revealRadius = RevealProgress * maxRadius;

    vec2 noiseCoord = vec2(cos(angle) * 3.0, sin(angle) * 3.0) + vec2(1.3, 2.7);
    vec2 warpedCoord = noiseCoord + vec2(fbm(noiseCoord + EffectTime * 0.08), fbm(noiseCoord + vec2(5.2, 1.3) + EffectTime * 0.06));
    float edgeNoise = fbm(warpedCoord);
    float tearOffset = (edgeNoise - 0.5) * 0.16;

    float effectiveRadius = revealRadius + tearOffset;
    float feather = 0.025;
    float insideMask = smoothstep(effectiveRadius + feather, effectiveRadius - feather, dist);

    float distToEdge = abs(dist - effectiveRadius);
    float borderMask = smoothstep(0.045, 0.0, distToEdge);
    float borderActivity = smoothstep(0.0, 0.15, RevealProgress) * smoothstep(1.0, 0.85, RevealProgress);
    float darkBorder = borderMask * 0.75 * borderActivity;

    float tendrilZone = smoothstep(effectiveRadius - 0.01, effectiveRadius + 0.12, dist)
    * smoothstep(effectiveRadius + 0.22, effectiveRadius + 0.10, dist);
    float tendrilAngle = angle / 6.2832 + 0.5;
    float tendrilSlot = fract(tendrilAngle * 12.0);
    float tendrilSeed = floor(tendrilAngle * 12.0);
    float tendrilStrength = hash(tendrilSeed * 3.71 + 0.3);
    float tendrilWidth = 0.06 + tendrilStrength * 0.04;
    float tendrilMask = smoothstep(tendrilWidth, 0.0, abs(tendrilSlot - 0.5));
    float tendrils = tendrilMask * tendrilStrength * tendrilZone * borderActivity * 0.55;

    float luma = dot(original.rgb, vec3(0.299, 0.587, 0.114));
    float contrastLuma = contrastCurve(luma);
    vec3 bw = vec3(contrastLuma);
    vec3 desatColor = mix(original.rgb, bw, Strength);

    float blurAmount = FringeStrength * dist * dist * 0.06;
    const int blurSamples = 8;
    vec3 blurred = vec3(0.0);
    float blurTotal = 0.0;
    vec2 blurDir = normalize(offset + vec2(0.0001));
    for (int i = 0; i < blurSamples; i++) {
        float t = float(i) / float(blurSamples - 1);
        t = (t - 0.5) * 2.0;
        float w = 1.0 - abs(t) * 0.5;
        vec3 s = texture(DiffuseSampler, uv + blurDir * blurAmount * t).rgb;
        float sLuma = dot(s, vec3(0.299, 0.587, 0.114));
        blurred += vec3(contrastCurve(sLuma)) * w;
        blurTotal += w;
    }
    blurred /= blurTotal;

    float blurBlend = smoothstep(0.25, 0.55, dist) * FringeStrength;
    vec3 fxColor = mix(desatColor, blurred, blurBlend);

    float innerDark = smoothstep(0.18, 0.0, abs(dist - effectiveRadius)) * insideMask * 0.5;
    fxColor *= 1.0 - innerDark;

    float vignette = dist * dist * 1.6 * Strength;
    fxColor *= 1.0 - clamp(vignette, 0.0, 0.7);

    float grain = hash(dot(uv, vec2(127.1, 311.7)) + EffectTime * 0.1) * 0.05 - 0.025;
    fxColor += grain * Strength * FringeStrength;

    vec3 outputColor = mix(original.rgb, fxColor, insideMask);
    outputColor *= 1.0 - darkBorder;
    outputColor *= 1.0 - tendrils * (1.0 - insideMask);

    fragColor = vec4(outputColor, 1.0);
}