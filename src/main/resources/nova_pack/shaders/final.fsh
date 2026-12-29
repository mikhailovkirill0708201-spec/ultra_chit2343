#version 120
uniform sampler2D colortex0;
varying vec2 uv;
void main() {
    vec3 c = texture2D(colortex0, uv).rgb;
    c = mix(vec3(dot(c, vec3(0.3, 0.59, 0.11))), c, 1.12);
    gl_FragColor = vec4(c, 1.0);
}
