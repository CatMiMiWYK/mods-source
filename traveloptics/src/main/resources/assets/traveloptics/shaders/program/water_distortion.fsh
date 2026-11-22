#version 150

uniform sampler2D DiffuseSampler;
uniform float Strength;
uniform float EffectTime;

in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec2 center = vec2(0.5, 0.5);

    float wave1 = sin(texCoord.x * 12.0 + EffectTime * 1.5) * cos(texCoord.y * 8.0 - EffectTime * 1.2);
    float wave2 = sin(texCoord.x * 18.0 - EffectTime * 2.0) * sin(texCoord.y * 15.0 + EffectTime * 1.8);
    float wave3 = cos(texCoord.x * 10.0 + texCoord.y * 10.0 + EffectTime * 1.0);

    float combinedWave = (wave1 * 0.5 + wave2 * 0.3 + wave3 * 0.2);

    float caustic1 = sin(texCoord.x * 25.0 + EffectTime * 3.0) * cos(texCoord.y * 25.0 - EffectTime * 2.5);
    float caustic2 = sin(texCoord.x * 30.0 - EffectTime * 2.0 + texCoord.y * 20.0);
    float caustics = (caustic1 + caustic2) * 0.5;
    caustics = smoothstep(0.5, 0.9, caustics);

    vec2 distortion = vec2(
    sin(texCoord.y * 15.0 + EffectTime * 2.0 + wave1 * 3.14) * 0.01,
    cos(texCoord.x * 15.0 - EffectTime * 1.8 + wave2 * 3.14) * 0.01
    ) * Strength;

    distortion.x += combinedWave * Strength * 0.008;
    distortion.y += sin(EffectTime * 1.5 + texCoord.x * 10.0) * Strength * 0.006;

    vec2 distortedCoord = texCoord + distortion;

    vec4 color = texture(DiffuseSampler, distortedCoord);

    float waterTint = Strength * 0.25;
    color.r *= (1.0 - waterTint * 0.3);
    color.g *= (1.0 + waterTint * 0.15);
    color.b *= (1.0 + waterTint * 0.4);

    color.rgb += vec3(caustics * Strength * 0.04);

    float vignette = 1.0 - length(texCoord - center) * 0.3;
    color.rgb *= mix(1.0, vignette, Strength * 0.4);

    fragColor = color;
}