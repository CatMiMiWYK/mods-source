#version 150

uniform float Time;
uniform float Aspect;
uniform float Alpha;
uniform float Exposure;
uniform float Zoom;
uniform float Vignette;
uniform float Pitch;
uniform float TideRate;
uniform float CausticGain;
uniform float Murk;
uniform vec2 Center;

in vec2 texCoord0;

out vec4 fragColor;

const float TAU = 6.28318530718;

const float SWELL_RATE = 0.047;
const float SURGE_RATE = 0.119;

const vec3 COL_MOON = vec3(0.945, 0.918, 0.820);
const vec3 COL_MIST = vec3(0.875, 0.835, 0.902);
const vec3 COL_GLINT = vec3(0.725, 0.741, 0.894);

//Fragment Shader helping credit goes to 1NSOMNIAC - Thanks a lot!
float hash12(vec2 p) {
    vec3 p3 = fract(vec3(p.xyx) * 0.1031);
    p3 += dot(p3, p3.yzx + 33.33);
    return fract((p3.x + p3.y) * p3.z);
}

vec2 hash22(vec2 p) {
    vec3 p3 = fract(vec3(p.xyx) * vec3(0.1031, 0.1030, 0.0973));
    p3 += dot(p3, p3.yzx + 33.33);
    return fract((p3.xx + p3.yz) * p3.zy);
}

float valueNoise(vec2 p) {
    vec2 i = floor(p);
    vec2 w = fract(p);
    w = w * w * (3.0 - 2.0 * w);
    float a = hash12(i);
    float b = hash12(i + vec2(1.0, 0.0));
    float c = hash12(i + vec2(0.0, 1.0));
    float d = hash12(i + vec2(1.0, 1.0));
    return mix(mix(a, b, w.x), mix(c, d, w.x), w.y);
}

float fbm3(vec2 p) {
    float total = 0.0;
    float amp = 0.55;
    mat2 rot = mat2(1.62, 1.20, -1.20, 1.62);
    for (int i = 0; i < 3; i++) {
        total += amp * valueNoise(p);
        p = rot * p;
        amp *= 0.5;
    }
    return total;
}

float ridged(float n, float sharpness) {
    return pow(clamp(1.0 - abs(n * 2.0 - 1.0), 0.0, 1.0), sharpness);
}

vec2 worleyF12(vec2 p, float churn) {
    vec2 base = floor(p);
    vec2 local = fract(p);
    float f1 = 8.0;
    float f2 = 8.0;

    for (int y = -1; y <= 1; y++) {
        for (int x = -1; x <= 1; x++) {
            vec2 offset = vec2(float(x), float(y));
            vec2 seed = hash22(base + offset);

            float ang = churn * (0.55 + seed.y * 0.90) + seed.x * TAU;
            vec2 site = vec2(0.5) + vec2(cos(ang), sin(ang)) * 0.34;

            float d = length(offset + site - local);
            if (d < f1) {
                f2 = f1;
                f1 = d;
            } else if (d < f2) {
                f2 = d;
            }
        }
    }
    return vec2(f1, f2);
}

float causticWeb(vec2 p, float scale, float churn, float width) {
    vec2 f = worleyF12(p * scale, churn);
    float web = 1.0 - smoothstep(0.0, width, f.y - f.x);
    return web * web;
}

vec2 tideDrag(vec2 p, vec2 pull, float amp) {
    vec2 perp = vec2(-pull.y, pull.x);
    float a = sin(dot(p, pull) * 0.85 - Time * SWELL_RATE * TAU * TideRate);
    float b = sin(dot(p, perp) * 1.35 + Time * SURGE_RATE * TAU * TideRate * 0.5);
    float c = fbm3(p * 0.42 + pull * Time * 0.035) - 0.5;
    return p + pull * (a * 0.70 + c * 0.85) * amp + perp * b * amp * 0.42;
}

float lightSHafts(vec2 screen, vec2 moonScreen, float spring) {
    vec2 d = screen - moonScreen;
    float r = length(d);
    if (r < 0.0001) {
        return 1.0;
    }

    vec2 unit = d / r;
    float ang = atan(unit.y, unit.x);
    float drift = fbm3(unit * 2.4 + vec2(Time * 0.032, 0.0));

    float rays = 0.5 + 0.5 * sin(ang * 9.0 + drift * 11.0 + Time * 0.062);
    rays *= 0.5 + 0.5 * sin(ang * 15.0 - drift * 6.0 - Time * 0.041);
    rays *= rays;

    float fall = exp(-r * 0.78) * smoothstep(0.02, 0.34, r);
    return rays * fall * (0.62 + spring * 0.55);
}

vec3 driftingMotes(vec2 screen, vec2 pull, float swell) {
    vec3 acc = vec3(0.0);

    for (int i = 0; i < 3; i++) {
        float fi = float(i);
        float scale = 7.0 + fi * 8.5;

        vec2 q = screen * scale;
        q += pull * swell * (2.4 - fi * 0.65);
        q.y += Time * (0.075 + fi * 0.035) * scale * 0.05;
        q.x += sin(Time * 0.21 + fi * 2.0 + q.y * 0.18) * 0.55;

        vec2 cell = floor(q);
        float present = hash12(cell + fi * 31.0);
        if (present < 0.912) {
            continue;
        }

        float r = length(fract(q) - hash22(cell + fi * 7.0));
        float glow = exp(-r * r * (900.0 - fi * 240.0));
        float shimmer = 0.45 + 0.55 * sin(Time * (0.55 + present * 1.6) + present * 40.0);

        acc += mix(COL_MIST, COL_GLINT, present) * glow * shimmer * (0.52 - fi * 0.12);
    }

    return acc;
}

vec3 bubbleStream(vec2 screen, vec2 pull, float swell) {
    vec3 acc = vec3(0.0);

    for (int i = 0; i < 2; i++) {
        float fi = float(i);
        float scale = 4.2 + fi * 3.6;

        vec2 q = screen * scale;
        q.y += Time * (0.20 + fi * 0.11) * scale * 0.11;
        q.x += sin(Time * 0.52 + fi * 2.3 + q.y * 0.70) * 0.30;
        q += pull * swell * 0.35;

        vec2 cell = floor(q);
        float present = hash12(cell + fi * 61.0);
        if (present < 0.945) {
            continue;
        }

        vec2 f = fract(q) - hash22(cell + fi * 13.0);
        float rad = 0.055 + present * 0.055;
        float d = length(f);

        float e = (d - rad) / (rad * 0.52);
        float ring = exp(-e * e);
        float fill = 1.0 - smoothstep(rad * 0.55, rad, d);

        vec2 hl = f - vec2(-rad * 0.34, rad * 0.34);
        float spark = exp(-dot(hl, hl) / (rad * rad * 0.10));

        acc += (COL_MIST * ring * 0.55 + COL_GLINT * fill * 0.10 + COL_MOON * spark * 0.60)
        * (0.85 - fi * 0.25);
    }

    return acc;
}

void main() {
    float invZoom = 2.0 / max(Zoom, 0.05);
    vec2 screen = vec2((texCoord0.x - 0.5) * Aspect, 0.5 - texCoord0.y) * invZoom;
    vec2 moonScreen = vec2((Center.x - 0.5) * Aspect, 0.5 - Center.y) * invZoom;

    float phase = fract(Time / 96.0);
    float spring = 0.40 + 0.60 * abs(cos(phase * TAU));
    vec2 pull = vec2(cos(phase * TAU), sin(phase * TAU));

    float swell = sin(Time * SWELL_RATE * TAU * TideRate) * spring;
    float surge = sin(Time * SURGE_RATE * TAU * TideRate + 1.3) * spring;

    float sway = sin(Time * 0.081) * 0.018 + sin(Time * 0.043 + 1.1) * 0.011;
    float pitched = Pitch + sway;

    float cp = cos(pitched);
    float sp = sin(pitched);
    vec3 forward = vec3(0.0, sp, cp);
    vec3 upAxis = vec3(0.0, cp, -sp);

    const float focal = 1.55;
    vec3 dir = normalize(forward * focal + vec3(1.0, 0.0, 0.0) * screen.x + upAxis * screen.y);

    float toSky = dir.y;

    const vec3 colAbyss = vec3(0.062, 0.061, 0.098);
    const vec3 colDark = vec3(0.294, 0.290, 0.439);
    const vec3 colDeep = vec3(0.439, 0.435, 0.624);
    const vec3 colMid = vec3(0.557, 0.553, 0.757);

    vec3 col = mix(colAbyss, colDark, smoothstep(-0.85, 0.05, toSky));

    float silt = fbm3(vec2(screen.x * 0.42, screen.y * 2.60 + swell * 0.30) + 61.0);
    col += mix(colAbyss, colDeep, smoothstep(0.40, 0.88, silt)) * 0.34;

    if (toSky > 0.012) {
        const float surfaceH = 3.40;
        const float fogDensity = 0.115;

        float dist = surfaceH / max(toSky, 0.012);
        float fog = exp(-dist * fogDensity * Murk);

        vec2 plane = vec2(dir.x, dir.z) * dist;
        vec2 near = tideDrag(plane, pull, 0.62 * (0.55 + spring * 0.75));
        vec2 far = tideDrag(plane * 0.55 + pull * surge * 0.55, pull, 0.34);

        float width = mix(0.50, 0.30, spring);

        const float webNear = 0.62;
        const float webFar = 0.27;

        float coarse = causticWeb(far, webFar, Time * 0.12, width * 1.5);
        float fine = causticWeb(near, webNear, Time * 0.30, width);
        float cross = causticWeb(near + 23.0, webNear * 1.75, -Time * 0.21, width * 0.85);
        float web = clamp(coarse * 0.55 + fine * 0.70 + fine * cross * 1.35, 0.0, 1.8);

        vec3 moonDir = normalize(forward * focal + vec3(1.0, 0.0, 0.0) * moonScreen.x + upAxis * moonScreen.y);
        vec2 moonPlane = vec2(moonDir.x, moonDir.z) * (surfaceH / max(moonDir.y, 0.05));

        vec2 ripple = near - moonPlane;
        float glowR = length(ripple) * 0.42;
        float pool = exp(-glowR * glowR * 0.55);
        float disc = exp(-glowR * glowR * 9.0);

        col = mix(col, mix(colDark, colMid, 0.55), fog * 0.80);
        col += colMid * fog * (0.16 + pool * 0.55);
        col += mix(COL_GLINT, COL_MIST, web * 0.6) * web * fog * CausticGain * (0.24 + pool * 0.70);
        col += COL_MOON * pow(web, 3.0) * fog * pool * spring * 0.85;
        col += COL_MOON * disc * fog * (0.34 + spring * 0.30);
        col += mix(COL_MIST, COL_MOON, 0.5) * ridged(fbm3(near * 1.9 + Time * 0.05), 5.0) * fog * pool * 0.22;

        float window = smoothstep(0.62, 0.94, toSky);
        col += mix(COL_GLINT, COL_MIST, window) * window * fog * 0.20;
    }

    col += mix(COL_GLINT, COL_MOON, 0.45) * lightSHafts(screen, moonScreen, spring) * 0.26;
    col += bubbleStream(screen, pull, swell) * (0.55 + smoothstep(-0.7, 0.5, toSky) * 0.75);
    col += driftingMotes(screen, pull, swell) * (0.55 + smoothstep(-0.6, 0.4, toSky) * 0.65);

    col *= Exposure;
    col = col / (col + vec3(0.90));
    col = pow(col, vec3(0.92));

    float luma = dot(col, vec3(0.30, 0.59, 0.11));
    col += colDeep * (1.0 - smoothstep(0.0, 0.22, luma)) * 0.11;
    col = mix(vec3(luma), col, 1.10);

    vec2 offCenter = (texCoord0 - 0.5) * 2.0 * vec2(0.55, 1.0);
    col *= clamp(1.0 - Vignette * dot(offCenter, offCenter), 0.0, 1.0);

    fragColor = vec4(col, Alpha);
}
