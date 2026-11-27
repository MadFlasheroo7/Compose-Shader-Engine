package pro.jayeshseth.shaderengine.presets.transitions.shader.origami3d

/**
 * 3D venetian blinds with rotating slats and depth shading.
 */
object VenetianBlinds3DTransition {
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

            float numSlats = 18.0;
            float slatIndex = floor(uv.y * numSlats);
            float localY = fract(uv.y * numSlats) - 0.5;

            float delay = (slatIndex / numSlats) * 0.25;
            float localProgress = clamp((progress - delay) / 0.75, 0.0, 1.0);

            float angle = localProgress * PI;
            float cosA = cos(angle);
            float absCos = max(abs(cosA), 0.06);

            float slatCenterY = (slatIndex + 0.5) / numSlats;
            float sampledY = slatCenterY + (localY / absCos) / numSlats;
            float2 sampledCoord = clamp(float2(uv.x, sampledY) * resolution, float2(0.0, 0.0), resolution);

            half4 col;
            if (cosA >= 0.0) {
                col = imageA.eval(sampledCoord);
            } else {
                col = imageB.eval(sampledCoord);
            }

            float bevel = 1.0 - abs(localY * 2.0);
            float shade = (absCos * 0.75 + 0.25) * (0.8 + 0.2 * bevel);
            half3 finalRGB = col.rgb * half(shade);
            finalRGB = min(clamp(finalRGB, half3(0.0, 0.0, 0.0), half3(1.0, 1.0, 1.0)), half3(col.a));

            return half4(finalRGB, col.a);
        }
    """
}
