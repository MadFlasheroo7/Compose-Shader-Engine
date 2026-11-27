package pro.jayeshseth.shaderengine.presets.transitions.shader.fluids

/**
 * Oil-on-Water Iridescent Slick: fluid curl shear with thin-film pearlescent rainbow interference.
 */
object OilSlickSwirlTransition {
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

            float n1 = noise(uv * 5.0 + float2(time * 0.2, -time * 0.15));
            float n2 = noise(uv * 9.0 + float2(n1 * 2.5, -n1 * 2.0));
            float slick = n1 * 0.55 + n2 * 0.45;

            float cut = progress * 1.25 - 0.125;
            float diff = slick - cut;
            float band = exp(-abs(diff) * 18.0);

            float2 shear = float2(cos(n2 * 6.2831), sin(n2 * 6.2831)) * (band * 32.0);
            half4 colA = imageA.eval(clamp(fragCoord + shear, float2(0.0), safeRes));
            half4 colB = imageB.eval(clamp(fragCoord - shear, float2(0.0), safeRes));

            float showB = smoothstep(0.04, -0.04, diff);
            half4 base = mix(colA, colB, half(showB));

            // Soap-bubble / oil-film cosine spectral rainbow interference
            float3 rainbow = 0.5 + 0.5 * cos(float3(0.0, 2.094, 4.188) + slick * 16.0 + diff * 24.0 + time * 1.5);
            half3 oilGlow = half3(rainbow) * half(band * 0.65 * base.a);
            return half4(min(base.rgb + oilGlow, half3(base.a)), base.a);
        }
    """
}
