package pro.jayeshseth.shaderengine.presets.transitions.shader.fluids

/**
 * Glacier Ice Thaw: crystalline frost facets melt along dendritic cold streams into clear
 * thaw water revealing imageB with crisp cyan ice specular glints.
 */
object GlacierIceThawTransition {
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
            v += 0.5 * noise(p); p *= 2.05;
            v += 0.25 * noise(p); p *= 2.02;
            v += 0.125 * noise(p);
            return v;
        }

        half4 main(float2 fragCoord) {
            if (progress <= 0.0) return imageA.eval(fragCoord);
            if (progress >= 1.0) return imageB.eval(fragCoord);

            float2 safeRes = max(resolution, float2(1.0));
            float2 uv = fragCoord / safeRes;

            float dendrite = fbm(uv * 11.0 + float2(fbm(uv * 5.0) * 1.4, 0.0));
            float meltField = uv.y * 0.35 + dendrite * 0.65;
            float threshold = progress * 1.32 - 0.16;
            float diff = meltField - threshold;

            // Frost crystal rim & icy refraction
            float frostBand = exp(-abs(diff) * 28.0);
            float crystal = noise(uv * 48.0);
            float2 waterWarp = float2(sin(uv.y * 26.0 + time * 3.0), cos(uv.x * 22.0)) * (frostBand * 12.0);

            half4 colA = imageA.eval(clamp(fragCoord + (crystal - 0.5) * frostBand * 10.0, float2(0.0), safeRes));
            half4 colB = imageB.eval(clamp(fragCoord + waterWarp, float2(0.0), safeRes));

            float showB = smoothstep(0.03, -0.03, diff);
            half4 base = mix(colA, colB, half(showB));

            half3 frostTint = half3(0.70, 0.94, 1.0) * half(frostBand * (0.45 + crystal * 0.65) * base.a);
            return half4(min(base.rgb + frostTint, half3(base.a)), base.a);
        }
    """
}
