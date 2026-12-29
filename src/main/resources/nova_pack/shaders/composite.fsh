#version 120
#include "/settings.glsl"
#include "/sky.glsl"
uniform sampler2D colortex0, colortex1, depthtex0;
uniform mat4 gbufferProjection, gbufferProjectionInverse, gbufferModelView, gbufferModelViewInverse;
uniform vec3 sunPosition, upPosition, cameraPosition;
uniform float frameTimeCounter;
uniform ivec2 eyeBrightnessSmooth;
uniform int isEyeInWater;
varying vec2 uv;
vec3 view(vec2 c, float d) {
    vec4 p = gbufferProjectionInverse * vec4(vec3(c, d) * 2.0 - 1.0, 1.0);
    return p.xyz / p.w;
}
void main() {
    vec3 col = texture2D(colortex0, uv).rgb;
    float depth = texture2D(depthtex0, uv).r;
    vec3 v = view(uv, depth);
#if QUALITY >= 1
    if (depth < 1.0 && isEyeInWater == 0 && texture2D(colortex1, uv).r > 0.5) {
        vec3 w = (gbufferModelViewInverse * vec4(v, 1.0)).xyz + cameraPosition;
        vec3 n = vec3(sin(w.x * 1.6 + frameTimeCounter * 1.4) * 0.025, 1.0, cos(w.z * 1.9 + frameTimeCounter * 1.1) * 0.025);
        n = normalize(mat3(gbufferModelView) * n);
        vec3 r = reflect(normalize(v), n);
        vec3 refl = sky(r, normalize(sunPosition), normalize(upPosition)) * clamp(float(eyeBrightnessSmooth.y) / 240.0, 0.0, 1.0);
#if QUALITY == 2
        vec3 p = v;
        float len = 0.4;
        for (int i = 0; i < 32; i++) {
            p += r * len;
            len *= 1.12;
            vec4 q = gbufferProjection * vec4(p, 1.0);
            vec3 sc = q.xyz / q.w * 0.5 + 0.5;
            if (q.w <= 0.0 || sc.x < 0.0 || sc.x > 1.0 || sc.y < 0.0 || sc.y > 1.0) break;
            float sd = texture2D(depthtex0, sc.xy).r;
            float gap = view(sc.xy, sd).z - p.z;
            if (sd < 1.0 && gap > 0.0 && gap < len * 1.5) { refl = texture2D(colortex0, sc.xy).rgb; break; }
        }
#endif
        float fresnel = 0.15 + 0.75 * pow(1.0 - max(dot(-normalize(v), n), 0.0), 4.0);
        col = mix(col, refl, fresnel);
    }
    if (depth < 1.0 && isEyeInWater == 0) {
        float cave = 1.0 - smoothstep(20.0, 180.0, float(eyeBrightnessSmooth.y));
        col = mix(col, vec3(0.09, 0.10, 0.13), cave * (1.0 - exp(-length(v) * 0.025)) * 0.8);
    }
#endif
    /* DRAWBUFFERS:0 */
    gl_FragData[0] = vec4(col, 1.0);
}
