#version 120
#include "/sky.glsl"
uniform mat4 gbufferProjectionInverse;
uniform vec3 sunPosition, upPosition;
uniform float viewWidth, viewHeight, rainStrength;
varying vec4 color;
void main() {
    vec4 p = gbufferProjectionInverse * vec4(gl_FragCoord.xy / vec2(viewWidth, viewHeight) * 2.0 - 1.0, 1.0, 1.0);
    vec3 c = sky(normalize(p.xyz / p.w), normalize(sunPosition), normalize(upPosition));
    if (color.r == color.g && color.g == color.b && color.r > 0.0) c += color.rgb;
    gl_FragData[0] = vec4(mix(c, vec3(dot(c, vec3(0.33))) * 0.7, rainStrength), 1.0);
}
