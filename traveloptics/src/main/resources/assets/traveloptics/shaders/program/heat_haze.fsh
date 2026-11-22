#version 150

uniform sampler2D DiffuseSampler;
uniform float Strength;
uniform float EffectTime;

in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec2 center = vec2(0.5, 0.5);
    vec2 offset = texCoord - center;
    float distance = length(offset);

    float wave1 = sin(texCoord.y * 20.0 + EffectTime * 3.0) * 0.5 + 0.5;
    float wave2 = sin(texCoord.y * 35.0 - EffectTime * 2.5) * 0.5 + 0.5;
    float wave3 = cos(texCoord.y * 15.0 + EffectTime * 4.0) * 0.5 + 0.5;

    float combinedWave = (wave1 + wave2 * 0.6 + wave3 * 0.4) / 2.0;

    float verticalDistortion = combinedWave * Strength * 0.008;

    float horizontalShimmer = sin(texCoord.x * 30.0 + EffectTime * 3.5 + wave1 * 6.28) * Strength * 0.004;

    float heatIntensity = 1.0 - abs(texCoord.y - 0.6) * 0.8;
    heatIntensity = clamp(heatIntensity, 0.0, 1.0);

    vec2 distortedCoord = texCoord;
    distortedCoord.x += horizontalShimmer * heatIntensity;
    distortedCoord.y += verticalDistortion * heatIntensity;

    vec4 color = texture(DiffuseSampler, distortedCoord);

    float heatTint = Strength * 0.15 * heatIntensity;
    color.r += heatTint * 0.3;
    color.g += heatTint * 0.15;

    color.rgb += vec3(heatTint * 0.1);

    fragColor = color;
}