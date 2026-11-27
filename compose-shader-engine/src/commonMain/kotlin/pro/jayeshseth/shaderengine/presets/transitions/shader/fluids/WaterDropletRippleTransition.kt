package pro.jayeshseth.shaderengine.presets.transitions.shader.fluids

/**
 * Expanding concentric water droplet ripples with surface displacement and caustics.
 */
object WaterDropletRippleTransition {
    const val SHADER = """
        uniform shader imageA;
        uniform shader imageB;
        uniform float2 resolution;
        uniform float progress;
        uniform float time;

        const float PI = 3.14159265359;

        half4 main(float2 fragCoord) {
            if (progress <= 0.0) return imageA.eval(fragCoord);
            if (progress >= 1.0) return imageB.eval(fragCoord);

            float2 uv = fragCoord / resolution;

            float2 c1 = float2(0.35, 0.38);
            float2 c2 = float2(0.68, 0.62);
            float2 c3 = float2(0.48, 0.80);

            float d1 = length(uv - c1);
            float d2 = length(uv - c2);
            float d3 = length(uv - c3);

            float2 dir1 = d1 > 0.0001 ? (uv - c1) / d1 : float2(0.0, 0.0);
            float2 dir2 = d2 > 0.0001 ? (uv - c2) / d2 : float2(0.0, 0.0);
            float2 dir3 = d3 > 0.0001 ? (uv - c3) / d3 : float2(0.0, 0.0);

            float p1 = clamp(progress * 1.3, 0.0, 1.0);
            float p2 = clamp(progress * 1.25 - 0.1, 0.0, 1.0);
            float p3 = clamp(progress * 1.2 - 0.2, 0.0, 1.0);

            float w1 = sin(clamp(d1 - p1 * 0.9, -0.2, 0.2) * 45.0 - time * 2.0) * exp(-d1 * 3.5) * (1.0 - p1);
            float w2 = sin(clamp(d2 - p2 * 0.9, -0.2, 0.2) * 50.0 - time * 2.0) * exp(-d2 * 3.5) * (1.0 - p2);
            float w3 = sin(clamp(d3 - p3 * 0.9, -0.2, 0.2) * 40.0 - time * 2.0) * exp(-d3 * 3.5) * (1.0 - p3);

            float totalWave = (w1 + w2 + w3) * sin(progress * PI);
            float2 totalDisp = (dir1 * w1 + dir2 * w2 + dir3 * w3) * (sin(progress * PI) * 55.0);

            float2 coordA = clamp(fragCoord + totalDisp, float2(0.0, 0.0), resolution);
            float2 coordB = clamp(fragCoord - totalDisp * 0.6, float2(0.0, 0.0), resolution);

            half4 colA = imageA.eval(coordA);
            half4 colB = imageB.eval(coordB);

            float waveThreshold = progress * 1.4 - 0.2;
            float distFromCenters = min(d1, min(d2, d3));
            float mask = smoothstep(waveThreshold - 0.08, waveThreshold + 0.08, distFromCenters);

            half4 blended = mix(colB, colA, half(mask));

            float caustic = pow(clamp(totalWave * 2.5, 0.0, 1.0), 2.0);
            half3 shimmer = half3(0.5, 0.85, 1.0) * half(caustic * 0.45);
            half3 finalRGB = min(clamp(blended.rgb + shimmer * half(blended.a), half3(0.0, 0.0, 0.0), half3(1.0, 1.0, 1.0)), half3(blended.a));

            return half4(finalRGB, blended.a);
        }
    """
}
