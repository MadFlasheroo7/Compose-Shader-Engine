package pro.jayeshseth.shaderengine.presets.transitions.shader.warps

/**
 * Optical Cinema Rack-Focus Bokeh Cross-Dissolve.
 * Defocuses imageA into luminous circular bokeh discs as imageB snaps cleanly into sharp focus.
 */
object BokehRackFocusTransition {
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
            float maxBlur = min(safeRes.x, safeRes.y) * 0.045;
            float blurA = progress * maxBlur;
            float blurB = (1.0 - progress) * maxBlur;

            half4 colA = half4(0.0);
            if (blurA < 0.5) {
                colA = imageA.eval(fragCoord);
            } else {
                float angleStep = 0.785398;
                for (int i = 0; i < 8; i++) {
                    float a = float(i) * angleStep;
                    float2 off = float2(cos(a), sin(a)) * blurA;
                    colA += imageA.eval(clamp(fragCoord + off, float2(0.0), safeRes));
                    colA += imageA.eval(clamp(fragCoord + off * 0.55, float2(0.0), safeRes));
                }
                colA /= half(16.0);
            }

            half4 colB = half4(0.0);
            if (blurB < 0.5) {
                colB = imageB.eval(fragCoord);
            } else {
                float angleStep = 0.785398;
                for (int i = 0; i < 8; i++) {
                    float a = float(i) * angleStep;
                    float2 off = float2(cos(a), sin(a)) * blurB;
                    colB += imageB.eval(clamp(fragCoord + off, float2(0.0), safeRes));
                    colB += imageB.eval(clamp(fragCoord + off * 0.55, float2(0.0), safeRes));
                }
                colB /= half(16.0);
            }

            float blend = smoothstep(0.1, 0.9, progress);
            return mix(colA, colB, half(blend));
        }
    """
}
