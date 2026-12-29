#version 120
#include "/settings.glsl"
varying vec2 uv;
varying vec4 color;
void main() {
    uv = gl_MultiTexCoord0.xy;
    color = gl_Color;
    gl_Position = ftransform();
    gl_Position.xy /= length(gl_Position.xy) * 0.85 + 0.15;
    gl_Position.z *= 0.2;
#if QUALITY < 2
    gl_Position = vec4(10.0, 10.0, 10.0, 1.0);
#endif
}
