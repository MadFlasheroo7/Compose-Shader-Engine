package pro.jayeshseth.shaderengine.sample.presets

/**
 * Interstellar (Star Nest) Generative Canvas Preset.
 *
 * Volumetric fractal starfield raymarcher adapted from Star Nest by Pablo Roman Andrioli
 * for cross-platform AGSL (Android) and SkSL (Desktop, iOS, Web).
 */
object InterstellarPreset {

    const val SHADER = """
        // Star Nest by Pablo Roman Andrioli
        uniform float2 resolution;
        uniform float time;
        uniform float2 pointer;

        uniform float formuparam;
        uniform float stepsize;
        uniform float zoom;
        uniform float tile;
        uniform float speed;
        uniform float brightness;
        uniform float darkmatter;
        uniform float distfading;
        uniform float saturation;

        const int iterations = 17;
        const int volsteps = 20;

        half4 main(float2 fragCoord) {
            float2 uv = fragCoord / max(resolution, float2(1.0)) - 0.5;
            uv.y *= resolution.y / max(resolution.x, 1.0);
            float3 dir = float3(uv * zoom, 1.0);
            float t = time * speed + 0.25;

            float a1 = 0.5 + pointer.x / max(resolution.x, 1.0) * 2.0;
            float a2 = 0.8 + pointer.y / max(resolution.y, 1.0) * 2.0;
            float2x2 rot1 = float2x2(cos(a1), sin(a1), -sin(a1), cos(a1));
            float2x2 rot2 = float2x2(cos(a2), sin(a2), -sin(a2), cos(a2));
            dir.xz *= rot1;
            dir.xy *= rot2;

            float3 from = float3(1.0, 0.5, 0.5);
            from += float3(t * 2.0, t, -2.0);
            from.xz *= rot1;
            from.xy *= rot2;

            float s = 0.1;
            float fade = 1.0;
            float3 v = float3(0.0);
            for (int r = 0; r < volsteps; r++) {
                float3 p = from + s * dir * 0.5;
                p = abs(float3(tile) - mod(p, float3(tile * 2.0)));
                float pa = 0.0;
                float a = 0.0;
                for (int i = 0; i < iterations; i++) {
                    p = abs(p) / max(dot(p, p), 0.00001) - formuparam;
                    a += abs(length(p) - pa);
                    pa = length(p);
                }
                float dm = max(0.0, darkmatter - a * a * 0.001);
                a *= a * a;
                if (r > 6) fade *= 1.0 - dm;
                v += fade;
                v += float3(s, s * s, s * s * s * s) * a * brightness * fade;
                fade *= distfading;
                s += stepsize;
            }
            v = mix(float3(length(v)), v, saturation);
            return half4(v * 0.01, 1.0);
        }
    """
}
