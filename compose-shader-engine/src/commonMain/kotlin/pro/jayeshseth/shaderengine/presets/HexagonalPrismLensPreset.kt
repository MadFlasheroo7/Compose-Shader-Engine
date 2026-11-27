package pro.jayeshseth.shaderengine.presets

/**
 * Production-grade Hexagonal Prism Optical Lens Shader.
 *
 * Implements:
 * - 3D rotating planar hexagonal honeycomb cell partitioning.
 * - Local coordinate perspective rotation with inter-cell seam grooves.
 * - Diamond specular reflections and facet edge highlights.
 * - Interactive pointer tracking with distance-based falloff and wave dynamics.
 */
object HexagonalPrismLensPreset {

    const val SHADER = """
        uniform shader content;
        uniform float2 resolution;
        uniform float time;
        uniform float2 pointer;
        uniform float pointerStrength;

        uniform float hexScale;       // Size of each hexagonal cell (16.0 to 100.0)
        uniform float rotationPower;  // 3D facet rotation amplitude (0.0 to 2.0)
        uniform float radius;         // Interactive influence radius (0.1 to 1.5)
        uniform float uSpecularBoost; // Diamond facet edge glint overdrive

        const float PI = 3.14159265359;

        float2 hexCoord(float2 p) {
            float2 r = float2(1.0, 1.73205);
            float2 h = r * 0.5;
            float2 a = mod(p, r) - h;
            float2 b = mod(p - h, r) - h;
            return dot(a, a) < dot(b, b) ? a : b;
        }

        half4 main(float2 fragCoord) {
            float2 p = fragCoord;
            float2 center = pointer;
            float dist = distance(p, center);
            float maxR = min(resolution.x, resolution.y) * radius;

            float influence = smoothstep(maxR, 0.0, dist) * pointerStrength;

            float scale = max(hexScale, 16.0);
            float2 hexP = (fragCoord - center) / scale;
            float2 localH = hexCoord(hexP);
            float2 cellCenter = (hexP - localH) * scale + center;
            float cellDist = distance(cellCenter, center);

            float wavePhase = (cellDist / scale) * 2.0 - time * 4.0;
            float angle = sin(wavePhase) * influence * rotationPower * PI * 0.5;

            float cosA = cos(angle);
            float absCos = max(abs(cosA), 0.08);

            // Planar hexagonal metric: 0.0 at center, 0.5 at all 6 edges
            float2 pAbs = abs(localH);
            float hexDist = max(pAbs.x, dot(pAbs, float2(0.5, 0.8660254)));

            float hexMask = smoothstep(0.50, 0.47, hexDist);
            float hexSeam = smoothstep(0.42, 0.48, hexDist);

            // 3D perspective rotated local coordinate within hex cell
            float2 rotLocal = float2(localH.x / absCos, localH.y);
            float2 cellSampledCoord = cellCenter + rotLocal * scale;
            float2 disp = (cellSampledCoord - fragCoord) * hexMask * influence;

            float2 displacedCoord = clamp(fragCoord + disp, float2(0.0), resolution);
            half4 contentCol = content.eval(displacedCoord);

            // 3D facet directional shading & diamond edge glints
            float shade = absCos * 0.5 + 0.5;
            float glint = pow(1.0 - abs(cosA), 4.0) * (1.0 - hexSeam * 0.4);
            float edgeGleam = hexSeam * glint * uSpecularBoost * 2.0;

            float3 prismSpecular = float3(0.65, 0.85, 1.0) * (glint * 0.8 + edgeGleam) * influence;
            float3 finalRgb = contentCol.rgb * mix(1.0, shade, influence) + prismSpecular * contentCol.a;
            finalRgb = min(finalRgb, float3(contentCol.a));

            return half4(half3(finalRgb), contentCol.a);
        }
    """
}
