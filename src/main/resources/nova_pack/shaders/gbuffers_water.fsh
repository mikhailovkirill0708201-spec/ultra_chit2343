#version 120
uniform sampler2D texture, lightmap;
varying vec2 uv, lm;
varying vec4 color;
varying float block;
void main() {
    vec4 c = texture2D(texture, uv) * color;
    c.rgb *= texture2D(lightmap, lm).rgb;
    float water = step(abs(block - 10002.0), 0.5);
    /* DRAWBUFFERS:01 */
    gl_FragData[0] = c;
    gl_FragData[1] = vec4(water, 0.0, 0.0, 1.0);
}
