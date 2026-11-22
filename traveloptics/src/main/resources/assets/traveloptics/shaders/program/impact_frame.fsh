#version 150

uniform sampler2D DiffuseSampler;
uniform float Threshold;
uniform float ThresholdLerp;
uniform float ColorBleed;
uniform float EffectMix;
uniform float Aberration;
uniform float Streak;
uniform float HighlightR;
uniform float HighlightG;
uniform float HighlightB;
uniform float ShadowR;
uniform float ShadowG;
uniform float ShadowB;

in vec2 texCoord;
in vec2 oneTexel;
out vec4 fragColor;

vec4 cloneFillHorizonSeam(vec2 uv) {
    vec4 here = texture(DiffuseSampler, uv);
    if (here.a >= 0.5) {
        return here;
    }

    vec4 above = here;
    vec4 below = here;
    float upReach = 0.0;
    float downReach = 0.0;

    for (int i = 1; i <= 32; i++) {
        float offset = float(i) * 2.0 * oneTexel.y;
        if (above.a < 0.5) {
            above = texture(DiffuseSampler, uv + vec2(0.0, offset));
            upReach = offset;
        }
        if (below.a < 0.5) {
            below = texture(DiffuseSampler, uv - vec2(0.0, offset));
            downReach = offset;
        }
    }

    if (above.a < 0.5) {
        return below;
    }
    if (below.a < 0.5) {
        return above;
    }
    return mix(above, below, upReach / (upReach + downReach));
}

vec4 gather(vec2 uv) {
    vec4 sum = cloneFillHorizonSeam(uv);
    if (Streak <= 0.0) {
        return sum;
    }

    vec2 ray = (uv - vec2(0.5)) * Streak;
    for (int i = 1; i <= 6; i++) {
        sum += cloneFillHorizonSeam(uv - ray * float(i) / 6.0);
    }
    return sum / 7.0;
}

vec3 toneOf(vec4 color) {
    float gray = max(color.r, max(color.g, color.b));

    float aboveThresh = step(Threshold, gray);
    float belowAmount = max(0.0, Threshold - gray);

    float transitionValue = 0.0;
    if (ThresholdLerp > 0.0) {
        float normalized = clamp(belowAmount / ThresholdLerp, 0.0, 1.0);
        float s = 1.0 - normalized;
        transitionValue = s * s * (3.0 - 2.0 * s);
    }

    float mask = mix(transitionValue, 1.0, aboveThresh);

    vec3 hue = color.rgb / max(gray, 0.02);
    hue = mix(vec3(1.0), hue, smoothstep(0.02, 0.20, gray));

    vec3 tone = mix(vec3(ShadowR, ShadowG, ShadowB), vec3(HighlightR, HighlightG, HighlightB), mask);
    return tone * mix(vec3(1.0), hue, ColorBleed);
}

void main() {
    vec4 base = cloneFillHorizonSeam(texCoord);

    vec3 tone;
    if (Aberration > 0.0) {
        vec2 shift = (texCoord - vec2(0.5)) * Aberration * 0.03;
        tone = vec3(
        toneOf(gather(texCoord + shift)).r,
        toneOf(gather(texCoord)).g,
        toneOf(gather(texCoord - shift)).b
        );
    } else {
        tone = toneOf(gather(texCoord));
    }

    fragColor = vec4(mix(base.rgb, tone, EffectMix), base.a);
}