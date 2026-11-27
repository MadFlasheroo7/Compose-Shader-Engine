package pro.jayeshseth.shaderengine.presets.transitions.shader.fluids

/**
 * Wax Lava Lamp: buoyant vertically rising translucent wax capsules merging smoothly with smin
 * and warm subsurface glow.
 */
object WaxLavaLampTransition {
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

        half4 main(float2 fragCoord) {
            if (progress <= 0.0) return imageA.eval(fragCoord);
            if (progress >= 1.0) return imageB.eval(fragCoord);

            float2 safeRes = max(resolution, float2(1.0));
            float minDim = min(safeRes.x, safeRes.y);
            float2 p = (fragCoord - safeRes * 0.5) / minDim + 0.5;

            float rGrow = progress * 1.4;
            float2 b1 = float2(0.28 + 0.05 * sin(time * 0.8), 1.1 - progress * 1.15);
            float2 b2 = float2(0.72 - 0.05 * cos(time * 0.7), 1.2 - progress * 1.25);
            float2 b3 = float2(0.50, 0.95 - progress * 0.85);
            float2 b4 = float2(0.42, 0.25 + progress * 0.35);

            float d = length(p - b1) - rGrow * 0.42;
            d = smin(d, length(p - b2) - rGrow * 0.38, 0.16);
            d = smin(d, length(p - b3) - rGrow * 0.46, 0.18);
            d = smin(d, length(p - b4) - rGrow * 0.34, 0.16);

            float rim = exp(-abs(d) * 32.0);
            float inB = smoothstep(0.02, -0.02, d);

            float2 refractOffset = float2(sin(p.y * 14.0), cos(p.x * 14.0)) * (rim * 18.0);
            half4 colA = imageA.eval(clamp(fragCoord + refractOffset, float2(0.0), safeRes));
            half4 colB = imageB.eval(clamp(fragCoord - refractOffset * 0.8, float2(0.0), safeRes));

            half4 base = mix(colA, colB, half(inB));
            half3 waxGlow = mix(half3(1.0, 0.35, 0.55), half3(1.0, 0.72, 0.22), half(p.y)) * half(rim * 0.75 * base.a);
            return half4(min(base.rgb + waxGlow, half3(base.a)), base.a);
        }
    """
}
