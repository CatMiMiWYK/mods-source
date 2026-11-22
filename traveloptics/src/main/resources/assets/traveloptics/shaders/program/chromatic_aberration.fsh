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

    vec2 direction = normalize(offset);

    float aberration = Strength * distance * 0.015;

    float wave = sin(EffectTime * 2.0 + distance * 12.0) * 0.2 + 0.8;
    aberration *= wave;

    vec2 redOffset = texCoord + direction * aberration * 1.5;
    vec2 greenOffset = texCoord;
    vec2 blueOffset = texCoord - direction * aberration * 1.5;

    float r = texture(DiffuseSampler, redOffset).r;
    float g = texture(DiffuseSampler, greenOffset).g;
    float b = texture(DiffuseSampler, blueOffset).b;
    float a = texture(DiffuseSampler, greenOffset).a;

    fragColor = vec4(r, g, b, a);
}