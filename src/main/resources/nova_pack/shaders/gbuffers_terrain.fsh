#version 120
#include "/settings.glsl"
const int shadowMapResolution = 2048;
const float shadowDistance = 96.0;
uniform sampler2D texture, lightmap, shadowtex0;
uniform mat4 shadowModelView, shadowProjection;
uniform int heldBlockLightValue, heldBlockLightValue2;
varying vec2 uv, lm;
varying vec4 color;
varying vec3 pos;
void main() {
    vec4 c = texture2D(texture, uv) * color;
    if (c.a < 0.1) discard;
    vec3 light = texture2D(lightmap, lm).rgb;
#if QUALITY == 2
    vec4 s = shadowProjection * (shadowModelView * vec4(pos, 1.0));
    float d = length(s.xy) * 0.85 + 0.15;
    vec3 q = vec3(s.xy / d, s.z * 0.2) * 0.5 + 0.5;
    if (q.x > 0.0 && q.x < 1.0 && q.y > 0.0 && q.y < 1.0 && q.z < 1.0) {
        float lit = 0.0;
        for (int x = -1; x <= 1; x++)
            for (int y = -1; y <= 1; y++)
                lit += step(q.z - 0.0004, texture2D(shadowtex0, q.xy + vec2(x, y) / 2048.0).r);
        light *= mix(1.0, mix(0.55, 1.1, lit / 9.0), smoothstep(0.5, 0.95, lm.y));
    }
#endif
    float held = float(max(heldBlockLightValue, heldBlockLightValue2));
    light = max(light, vec3(1.0, 0.75, 0.45) * clamp((held - length(pos)) / 12.0, 0.0, 1.0));
    /* DRAWBUFFERS:01 */
    gl_FragData[0] = vec4(c.rgb * light, c.a);
    gl_FragData[1] = vec4(0.0, 0.0, 0.0, 1.0);
}
