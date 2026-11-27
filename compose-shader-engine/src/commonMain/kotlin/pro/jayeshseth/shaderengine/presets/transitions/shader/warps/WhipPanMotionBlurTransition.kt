package pro.jayeshseth.shaderengine.presets.transitions.shader.warps

/**
 * High-speed camera Whip-Pan horizontal directional motion blur between screens.
 */
object WhipPanMotionBlurTransition {
    const val SHADER = """
        uniform shader imageA;
        uniform shader imageB;
        uniform float2 resolution;
        uniform float progress;
        uniform float time;

        half4 main(float2 fragCoord) {
            if (progress <= 0.0) return imageA.eval(fragCoord);
            if (progress >= 1.0) return imageB.eval(fragCoord);

            float2 safeRes = max(resolution, float2(1.0));
            float vel = sin(progress * 3.14159);
            float streakPx = vel * safeRes.x * 0.09;

            float slideA = -progress * safeRes.x;
            float slideB = (1.0 - progress) * safeRes.x;

            half4 acc = half4(0.0);
            for (int i = -3; i <= 3; i++) {
                float fi = float(i) / 3.0;
                float sampleX = fragCoord.x + fi * streakPx;

                float xA = sampleX - slideA * 0.35;
                float xB = sampleX - slideB * 0.35;
                half4 cA = imageA.eval(clamp(float2(xA, fragCoord.y), float2(0.0), safeRes));
                half4 cB = imageB.eval(clamp(float2(xB, fragCoord.y), float2(0.0), safeRes));
                acc += mix(cA, cB, half(smoothstep(0.25, 0.75, progress)));
            }
            return acc / half(7.0);
        }
    """
}
