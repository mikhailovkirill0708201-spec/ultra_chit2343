vec3 sky(vec3 dir, vec3 sun, vec3 up) {
    float h = max(dot(dir, up), 0.0), sh = dot(sun, up), s = max(dot(dir, sun), 0.0);
    float day = smoothstep(-0.15, 0.2, sh), dusk = 1.0 - smoothstep(0.0, 0.4, abs(sh));
    vec3 top = mix(vec3(0.01, 0.015, 0.05), vec3(0.22, 0.45, 0.85), day);
    vec3 low = mix(vec3(0.04, 0.05, 0.10), vec3(0.65, 0.80, 0.95), day);
    low = mix(low, vec3(1.0, 0.52, 0.30), dusk * (0.4 + 0.6 * s));
    top = mix(top, vec3(0.35, 0.30, 0.55), dusk * 0.5);
    vec3 c = mix(low, top, pow(h, 0.45));
    return c + vec3(1.0, 0.75, 0.45) * (pow(s, 600.0) * 1.5 + pow(s, 12.0) * 0.25) * step(-0.05, sh);
}
