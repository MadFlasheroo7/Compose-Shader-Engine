package pro.jayeshseth.shaderengine.presets.transitions.shader.retro

/**
 * Horizontal digital scanline slice tearing with RGB channel split.
 */
object CyberGlitchSliceTransition {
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

            float bands = 32.0;
            float bandId = floor(uv.y * bands);
            float sliceTime = floor(time * 12.0) + floor(progress * 16.0);
            float seed = hash21(float2(bandId, sliceTime));

            float env = sin(progress * PI);
            float isGlitched = step(0.4, seed);
            float sliceOffset = (seed - 0.5) * 85.0 * env * isGlitched;

            float jitter = (fract(sin(uv.y * 300.0 + time * 20.0) * 43758.5453) - 0.5) * 6.0 * env;
            float totalShift = sliceOffset + jitter;

            float rgbSplit = totalShift * 0.65 + env * 12.0 * (seed - 0.5);

            float2 coordR = clamp(fragCoord + float2(totalShift + rgbSplit, 0.0), float2(0.0, 0.0), resolution);
            float2 coordG = clamp(fragCoord + float2(totalShift, 0.0), float2(0.0, 0.0), resolution);
            float2 coordB = clamp(fragCoord + float2(totalShift - rgbSplit, 0.0), float2(0.0, 0.0), resolution);

            float wipeX = uv.x + (seed - 0.5) * 0.35 * env;
            float wipeThreshold = progress;

            half rA = imageA.eval(coordR).r;
            half gA = imageA.eval(coordG).g;
            half bA = imageA.eval(coordB).b;
            half aA = imageA.eval(coordG).a;
            half4 glitchA = half4(rA, gA, bA, aA);

            half rB = imageB.eval(coordR).r;
            half gB = imageB.eval(coordG).g;
            half bB = imageB.eval(coordB).b;
            half aB = imageB.eval(coordB).a;
            half4 glitchB = half4(rB, gB, bB, aB);

            float blend = smoothstep(wipeThreshold - 0.05, wipeThreshold + 0.05, wipeX);
            half4 result = mix(glitchB, glitchA, half(blend));

            float scanline = sin(uv.y * resolution.y * 1.5) * 0.5 + 0.5;
            result.rgb *= half(1.0 - scanline * 0.12 * env);

            if (isGlitched > 0.5 && env > 0.2) {
                half3 cyberGlow = mix(half3(0.0, 0.9, 1.0), half3(1.0, 0.0, 0.6), half(seed));
                result.rgb += cyberGlow * half(env * 0.18);
            }

            result.rgb = min(clamp(result.rgb, half3(0.0, 0.0, 0.0), half3(1.0, 1.0, 1.0)), half3(result.a));
            return result;
        }
    """
}
