package pro.jayeshseth.shaderengine.presets.transitions.shader.fluids

/**
 * Ink-in-Water Curl Bloom: iterative domain-warped fBm tendrils gently diffusing imageB
 * outward with feathered liquid dispersion.
 */
object InkWaterDiffusionTransition {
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

        float fbm(float2 p) {
            float v = 0.0;
            float a = 0.5;
            for (int i = 0; i < 4; i++) {
                v += a * noise(p);
                p = float2(0.8 * p.x - 0.6 * p.y, 0.6 * p.x + 0.8 * p.y) * 2.02;
                a *= 0.5;
            }
            return v;
        }

        half4 main(float2 fragCoord) {
            if (progress <= 0.0) return imageA.eval(fragCoord);
            if (progress >= 1.0) return imageB.eval(fragCoord);

            float2 safeRes = max(resolution, float2(1.0));
            float2 uv = fragCoord / safeRes;
            float2 center = uv - float2(0.5);

            float q = fbm(uv * 4.5 + float2(time * 0.08, -time * 0.06));
            float r = fbm(uv * 5.0 + float2(q * 2.1, -q * 1.9));

            // Ink diffusion front expanding organically from center
            float dist = length(center) * 0.85;
            float inkField = dist - r * 0.42 + 0.12;
            float cut = progress * 1.05 - 0.15;

            float feather = smoothstep(cut + 0.12, cut - 0.12, inkField);
            float swirlMask = exp(-abs(inkField - cut) * 18.0);

            float2 curl = float2(r - 0.5, q - 0.5) * swirlMask * 42.0;
            half4 colA = imageA.eval(clamp(fragCoord + curl, float2(0.0), safeRes));
            half4 colB = imageB.eval(clamp(fragCoord - curl * 0.7, float2(0.0), safeRes));

            half4 mixed = mix(colA, colB, half(feather));
            half3 inkTint = half3(0.08, 0.28, 0.55) * half(swirlMask * 0.35 * mixed.a);
            return half4(min(mixed.rgb + inkTint, half3(mixed.a)), mixed.a);
        }
    """
}
