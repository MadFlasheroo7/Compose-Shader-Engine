package pro.jayeshseth.shaderengine.presets.transitions.shader.fluids

/**
 * Cohesive Liquid Mercury Metaballs merging via smooth-minimum SDF blending with chrome
 * specular highlights and convex glass refraction over imageB.
 */
object MercuryBlobMorphTransition {
    const val SHADER = """
        uniform shader imageA;
        uniform shader imageB;
        uniform float2 resolution;
        uniform float progress;
        uniform float time;

        float smin(float a, float b, float k) {
            float h = clamp(0.5 + 0.5 * (b - a) / max(k, 0.001), 0.0, 1.0);
            return mix(b, a, h) - k * h * (1.0 - h);
        }

        float blobField(float2 p, float prog, float t) {
            float rScale = prog * 1.45;
            float2 c0 = float2(0.5, 0.5) + float2(sin(t * 0.7), cos(t * 0.6)) * 0.04;
            float2 c1 = mix(float2(0.15, 0.25), float2(0.45, 0.48), smoothstep(0.0, 0.9, prog));
            float2 c2 = mix(float2(0.85, 0.28), float2(0.55, 0.45), smoothstep(0.05, 0.92, prog));
            float2 c3 = mix(float2(0.22, 0.80), float2(0.48, 0.56), smoothstep(0.08, 0.95, prog));
            float2 c4 = mix(float2(0.82, 0.78), float2(0.52, 0.54), smoothstep(0.10, 0.96, prog));

            float d = length(p - c0) - rScale * 0.42;
            d = smin(d, length(p - c1) - rScale * 0.38, 0.14);
            d = smin(d, length(p - c2) - rScale * 0.36, 0.14);
            d = smin(d, length(p - c3) - rScale * 0.38, 0.14);
            d = smin(d, length(p - c4) - rScale * 0.40, 0.14);
            return d;
        }

        half4 main(float2 fragCoord) {
            if (progress <= 0.0) return imageA.eval(fragCoord);
            if (progress >= 1.0) return imageB.eval(fragCoord);

            float2 safeRes = max(resolution, float2(1.0));
            float minDim = min(safeRes.x, safeRes.y);
            float2 p = (fragCoord - safeRes * 0.5) / minDim + 0.5;

            float d = blobField(p, progress, time);
            float eps = 0.004;
            float nx = blobField(p + float2(eps, 0.0), progress, time) -
                       blobField(p - float2(eps, 0.0), progress, time);
            float ny = blobField(p + float2(0.0, eps), progress, time) -
                       blobField(p - float2(0.0, eps), progress, time);
            float2 nrm = normalize(float2(nx, ny) + float2(0.0001));

            // Meniscus rim zone around boundary d == 0
            float rim = exp(-abs(d) * 55.0);
            float inB = smoothstep(0.012, -0.012, d);

            float2 dispB = -nrm * rim * 22.0;
            float2 dispA = nrm * rim * 14.0;

            half4 colA = imageA.eval(clamp(fragCoord + dispA, float2(0.0), safeRes));
            half4 colB = imageB.eval(clamp(fragCoord + dispB, float2(0.0), safeRes));

            half4 base = mix(colA, colB, half(inB));
            // Chrome specular highlight + thin silver meniscus rim
            float spec = pow(max(0.0, dot(nrm, normalize(float2(-0.6, -0.8)))), 5.0) * rim;
            half3 chromeRim = half3(0.85, 0.93, 1.0) * half(spec * 1.45 + rim * 0.25);

            half3 finalRgb = min(base.rgb + chromeRim * base.a, half3(base.a));
            return half4(finalRgb, base.a);
        }
    """
}
