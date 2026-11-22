#version 150

uniform sampler2D DiffuseSampler;
uniform float Strength;
uniform float EffectTime;
uniform float CenterRadius;
uniform float WaveSpeed;
uniform float WaveCount;

in vec2 texCoord;
out vec4 fragColor;

//Fragment Shader helping credit goes to 1NSOMNIAC - Thanks a lot!
float hash(float n) {
    return fract(sin(n) * 43758.5453);
}

float impactBrightness(vec3 col) {
    float gray = max(col.r, max(col.g, col.b));
    float thresh = 0.5;
    float threshLerp = 0.3;
    float aboveThresh = step(thresh, gray);
    float belowAmount = max(0.0, thresh - gray);
    float normalized = clamp(belowAmount / threshLerp, 0.0, 1.0);
    float s = 1.0 - normalized;
    float transitionValue = s * s * (3.0 - 2.0 * s);
    float result = mix(transitionValue, 1.0, aboveThresh);
    return result * 0.65;
}

void main() {
    vec2 center = vec2(0.5, 0.5);
    vec2 offset = texCoord - center;
    float dist = length(offset);
    vec2 dir = normalize(offset + vec2(0.0001));

    float angle = atan(offset.y, offset.x);
    float centerMask = smoothstep(CenterRadius, CenterRadius + 0.12, dist);

    float totalDisplace = 0.0;
    float totalRingVis = 0.0;

    for (int i = 0; i < 3; i++) {
        float phase = float(i) / WaveCount;
        float ringPos = fract(EffectTime * WaveSpeed + phase) * 0.8;

        float diff = dist - ringPos;
        float ring = smoothstep(0.0, 0.12, diff) * smoothstep(0.28, 0.12, diff);

        float ringFade = 1.0 - (ringPos / 0.8);
        float ringStrength = ring * ringFade * Strength;

        totalDisplace += ringStrength * 0.025;
        totalRingVis  += ringStrength;
    }

    totalDisplace *= centerMask;
    totalRingVis  *= centerMask;

    vec2 displacedCoord = texCoord + dir * totalDisplace;

    float blurAmount = Strength * dist * 0.10 * centerMask;

    const int samples = 12;
    vec4 color = vec4(0.0);
    float total = 0.0;

    for (int i = 0; i < samples; i++) {
        float t = float(i) / float(samples - 1);
        float tBiased = t * 0.7 + 0.3;
        tBiased = (tBiased - 0.5) * 2.0;

        vec2 sampleCoord = displacedCoord + dir * blurAmount * tBiased;
        float weight = 1.0 - abs(tBiased) * 0.4;
        color += texture(DiffuseSampler, sampleCoord) * weight;
        total += weight;
    }

    color /= total;

    float brightness = impactBrightness(color.rgb);
    float invertBrightness = 1.0 - brightness;

    float energyLines = 0.0;
    for (int i = 0; i < 8; i++) {
        float fi = float(i);

        float rawTravel = EffectTime * WaveSpeed * 2.0 + hash(fi * 3.1);
        float cycle = floor(rawTravel);
        float lineTravel = fract(rawTravel);

        float lineAngle = hash(fi * 1.7 + cycle * 7.3 + 0.3) * 6.2832;
        float lineWidth = 0.007 + hash(fi * 2.3 + cycle * 5.1) * 0.005;

        float angleDiff = abs(mod(angle - lineAngle + 3.14159, 6.2832) - 3.14159);
        float lineShape = smoothstep(lineWidth, 0.0, angleDiff);

        float lineDist = lineTravel * 0.85;
        float lineLength = 0.18 + hash(fi * 1.1 + cycle * 3.7) * 0.12;
        float lineBody = smoothstep(0.0, 0.04, dist - (lineDist - lineLength))
        * smoothstep(0.0, 0.04, lineDist - dist);

        float lineFade = 1.0 - lineTravel;
        energyLines += lineShape * lineBody * lineFade * centerMask;
    }

    color.rgb = mix(color.rgb, vec3(invertBrightness), totalRingVis * 0.18);

    float lineAlpha = clamp(energyLines * Strength * 0.55, 0.0, 0.6);
    color.rgb = mix(color.rgb, vec3(invertBrightness), lineAlpha);

    float vignetteBase = dist * dist * 0.9 * Strength;
    float breathe = sin(EffectTime * WaveSpeed * 2.0) * 0.06 + 0.94;
    color.rgb *= 1.0 - clamp(vignetteBase * breathe, 0.0, 0.5);

    fragColor = color;
}