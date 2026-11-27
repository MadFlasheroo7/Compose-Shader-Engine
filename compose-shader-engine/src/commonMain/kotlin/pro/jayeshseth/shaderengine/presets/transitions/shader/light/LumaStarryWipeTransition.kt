package pro.jayeshseth.shaderengine.presets.transitions.shader.light

/**
 * Luminance-driven threshold dissolve with glittering starburst glares.
 */
object LumaStarryWipeTransition {
    const val SHADER = """
        uniform shader imageA;
        uniform shader imageB;
        uniform float2 resolution;
        uniform float progress;
        uniform float time;

        const float PI = 3.14159265359;

        float hash21(float2 p) {
            float3 p3 = fract(float3(p.xyx) * 0.1031);
            p3 += float3(dot(p3, p3.yzx + 33.33));
            return fract((p3.x + p3.y) * p3.z);
        }

        half4 main(float2 fragCoord) {
            if (progress <= 0.0) return imageA.eval(fragCoord);
            if (progress >= 1.0) return imageB.eval(fragCoord);

            float2 uv = fragCoord / resolution;

            half4 colA = imageA.eval(fragCoord);
            half4 colB = imageB.eval(fragCoord);

            float lumaA = dot(colA.rgb, half3(0.299, 0.587, 0.114));
            float wipeLuma = uv.x * 0.3 + lumaA * 0.7;
            float threshold = progress * 1.3 - 0.15;
            float diff = wipeLuma - threshold;

            float edge = 1.0 - clamp(abs(diff) / 0.08, 0.0, 1.0);

            float2 cell = floor(fragCoord / 32.0);
            float2 cellLocal = fract(fragCoord / 32.0) - float2(0.5, 0.5);
            float starSeed = hash21(cell);
            float hasStar = step(0.65, starSeed) * edge;

            float spike = max(0.0, 1.0 - abs(cellLocal.x) * 12.0) * max(0.0, 1.0 - abs(cellLocal.y) * 2.0)
                        + max(0.0, 1.0 - abs(cellLocal.y) * 12.0) * max(0.0, 1.0 - abs(cellLocal.x) * 2.0);
            float twinkle = sin(time * 8.0 + starSeed * 6.28) * 0.5 + 0.5;
            half3 starGlow = half3(0.9, 0.95, 1.0) * half(spike * hasStar * twinkle * 2.2);

            float mask = smoothstep(-0.02, 0.02, diff);
            half4 blended = mix(colB, colA, half(mask));

            half3 finalRGB = min(clamp(blended.rgb + starGlow * half(blended.a), half3(0.0, 0.0, 0.0), half3(1.0, 1.0, 1.0)), half3(blended.a));
            return half4(finalRGB, blended.a);
        }
    """
}
