package pro.jayeshseth.shaderengine.presets.transitions.shader.origami3d

/**
 * Hexagonal prism wipe rotating individual cells around their 3D axes with specular glint.
 */
object HexagonalPrismWipeTransition {
    const val SHADER = """
        uniform shader imageA;
        uniform shader imageB;
        uniform float2 resolution;
        uniform float progress;
        uniform float time;

        const float PI = 3.14159265359;

        float2 hexCoord(float2 p) {
            float2 r = float2(1.0, 1.73205);
            float2 h = r * 0.5;
            float2 a = mod(p, r) - h;
            float2 b = mod(p - h, r) - h;
            return dot(a, a) < dot(b, b) ? a : b;
        }

        half4 main(float2 fragCoord) {
            if (progress <= 0.0) return imageA.eval(fragCoord);
            if (progress >= 1.0) return imageB.eval(fragCoord);

            float2 uv = fragCoord / resolution;

            float hexScale = 14.0;
            float2 hexP = uv * hexScale;
            float2 localH = hexCoord(hexP);
            float2 cellCenter = hexP - localH;

            float distFromCorner = length(cellCenter / hexScale);
            float delay = distFromCorner * 0.35;
            float localProgress = clamp((progress - delay) / 0.65, 0.0, 1.0);

            float angle = localProgress * PI;
            float cosA = cos(angle);

            float absCos = max(abs(cosA), 0.05);
            float2 rotLocal = float2(localH.x / absCos, localH.y);
            float2 sampledUV = (cellCenter + rotLocal) / hexScale;
            float2 sampledCoord = clamp(sampledUV * resolution, float2(0.0, 0.0), resolution);

            half4 col;
            if (cosA >= 0.0) {
                col = imageA.eval(sampledCoord);
            } else {
                col = imageB.eval(sampledCoord);
            }

            float shade = absCos * 0.7 + 0.3;
            float glint = pow(1.0 - abs(cosA), 4.0);
            half3 finalRGB = col.rgb * half(shade) + half3(0.6, 0.8, 1.0) * half(glint * 0.5);
            finalRGB = min(clamp(finalRGB, half3(0.0, 0.0, 0.0), half3(1.0, 1.0, 1.0)), half3(col.a));

            return half4(finalRGB, col.a);
        }
    """
}
