package pro.jayeshseth.shaderengine.presets.transitions.shader.warps

/**
 * Directional sinusoidal ripple pushing outgoing content to reveal incoming content.
 */
object DisplacementWaveTransition {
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

            float diag = (uv.x + uv.y) * 0.5;
            float waveFront = progress * 1.5 - 0.25;
            float dist = diag - waveFront;

            float wave = sin(dist * 28.0 - time * 3.0) * exp(-abs(dist) * 9.0);
            float envelope = sin(progress * PI);
            float rippleIntensity = wave * envelope * 45.0;

            float2 dir = normalize(float2(1.0, 0.75));
            float2 disp = dir * rippleIntensity;

            float2 coordA = clamp(fragCoord + disp, float2(0.0, 0.0), resolution);
            float2 coordB = clamp(fragCoord - disp * 0.7, float2(0.0, 0.0), resolution);

            float caOffset = abs(rippleIntensity) * 0.35;
            half4 colA_R = imageA.eval(clamp(coordA + float2(caOffset, 0.0), float2(0.0, 0.0), resolution));
            half4 colA_G = imageA.eval(coordA);
            half4 colA_B = imageA.eval(clamp(coordA - float2(caOffset, 0.0), float2(0.0, 0.0), resolution));
            half4 colA = half4(colA_R.r, colA_G.g, colA_B.b, colA_G.a);

            half4 colB = imageB.eval(coordB);

            float mask = smoothstep(-0.06, 0.06, dist);
            half4 blended = mix(colB, colA, half(mask));

            float crest = pow(max(0.0, wave), 3.0) * envelope;
            half3 shimmer = half3(0.5, 0.85, 1.0) * half(crest * 0.6);
            half3 finalRGB = min(clamp(blended.rgb + shimmer * half(blended.a), half3(0.0, 0.0, 0.0), half3(1.0, 1.0, 1.0)), half3(blended.a));

            return half4(finalRGB, blended.a);
        }
    """
}
