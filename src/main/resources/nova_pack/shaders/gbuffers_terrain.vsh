#version 120
#include "/settings.glsl"
attribute vec4 mc_Entity;
uniform mat4 gbufferModelView, gbufferModelViewInverse;
uniform vec3 cameraPosition;
uniform float frameTimeCounter;
varying vec2 uv, lm;
varying vec4 color;
varying vec3 pos;
varying float block;
void main() {
    uv = (gl_TextureMatrix[0] * gl_MultiTexCoord0).xy;
    lm = (gl_TextureMatrix[1] * gl_MultiTexCoord1).xy;
    color = gl_Color;
    block = mc_Entity.x;
    vec4 p = gbufferModelViewInverse * (gl_ModelViewMatrix * gl_Vertex);
#if QUALITY == 2
    if (abs(block - 10001.0) < 0.5) {
        vec3 w = p.xyz + cameraPosition;
        p.x += sin(frameTimeCounter * 1.7 + w.x + w.y) * 0.04;
        p.z += sin(frameTimeCounter * 1.3 + w.z + w.y) * 0.04;
    }
#endif
    pos = p.xyz;
    gl_Position = gl_ProjectionMatrix * gbufferModelView * p;
}
