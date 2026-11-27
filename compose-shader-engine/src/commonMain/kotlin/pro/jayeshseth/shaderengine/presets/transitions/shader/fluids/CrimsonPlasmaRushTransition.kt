package pro.jayeshseth.shaderengine.presets.transitions.shader.fluids

/**
 * Fluid Plasma Surge: deep crimson-violet fluid currents surging along domain-warped ribbons
 * with glossy liquid highlights.
 */
object CrimsonPlasmaRushTransition {
    const val SHADER = """
        uniform shader imageA;
        uniform shader imageB;
        uniform float2 resolution;
        uniform float progress;
        uniform float time;

        float hash21(float2 p) {
            float3 p3 = fract(float3(p.xyx) * 0.1031);
            p3 += dot(p3, p3.yzx + 33.33);
            return fract((p3.x + p3.y) * p3.z);
        }

        float noise(float2 p) {
            float2 i = floor(p);
            float2 f = fract(p);
            float2 u = f * f * (3.0 - 2.0 * f);
            return mix(
                mix(hash21(i + float2(0.0, 0.0)), hash21(i + float2(1.0, 0.0)), u.x),
                mix(hash21(i + float2(0.0, 1.0)), hash21(i + float2(1.0, 1.0)), u.x),
                u.y
            );
        }

        half4 main(float2 fragCoord) {
            if (progress <= 0.0) return imageA.eval(fragCoord);
            if (progress >= 1.0) return imageB.eval(fragCoord);

            float2 safeRes = max(resolution, float2(1.0));
            float2 uv = fragCoord / safeRes;

            float wave1 = noise(uv * 5.0 + float2(-time * 0.4, time * 0.2));
            float wave2 = noise(uv * 10.0 + float2(wave1 * 2.0, -wave1 * 1.5));
            float current = uv.x * 0.45 + wave2 * 0.55;
            float threshold = progress * 1.3 - 0.15;
            float diff = current - threshold;

            float crest = exp(-abs(diff) * 24.0);
            float2 surge = float2(cos(wave2 * 6.28), sin(wave1 * 6.28)) * (crest * 24.0);

            half4 colA = imageA.eval(clamp(fragCoord + surge, float2(0.0), safeRes));
            half4 colB = imageB.eval(clamp(fragCoord - surge * 0.7, float2(0.0), safeRes));

            float showB = smoothstep(0.04, -0.04, diff);
            half4 base = mix(colA, colB, half(showB));

            half3 rubySheen = mix(half3(0.85, 0.10, 0.35), half3(0.55, 0.18, 0.95), half(wave1)) * half(crest * 0.95 * base.a);
            return half4(min(base.rgb + rubySheen, half3(base.a)), base.a);
        }
    """
}
