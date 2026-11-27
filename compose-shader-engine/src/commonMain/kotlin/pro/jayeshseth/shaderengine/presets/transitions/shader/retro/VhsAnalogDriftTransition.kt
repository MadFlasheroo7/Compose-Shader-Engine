package pro.jayeshseth.shaderengine.presets.transitions.shader.retro

/**
 * Analog VHS tape tracking distortion, horizontal sync tear, chromatic drift, and static noise.
 */
object VhsAnalogDriftTransition {
    const val SHADER = """
        uniform shader imageA;
        uniform shader imageB;
        uniform float2 resolution;
        uniform float progress;
        uniform float time;

        float hash11(float p) {
            p = fract(p * 0.1031);
            p *= p + 33.33;
            p *= p + p;
            return fract(p);
        }

        half4 main(float2 fragCoord) {
            if (progress <= 0.0) return imageA.eval(fragCoord);
            if (progress >= 1.0) return imageB.eval(fragCoord);

            float2 uv = fragCoord / resolution;

            float bandY = fract(time * 0.7);
            float inBand = smoothstep(0.12, 0.0, abs(uv.y - bandY));
            float trackingJitter = (hash11(floor(fragCoord.y * 0.25) + time * 100.0) - 0.5) * inBand * progress * 60.0;

            float syncTear = sin(progress * 3.14159) * (hash11(time * 40.0) - 0.5) * 25.0;
            float totalShift = trackingJitter + syncTear;

            float chromaOffset = progress * 14.0;
            float2 coordR = clamp(fragCoord + float2(totalShift + chromaOffset, 0.0), float2(0.0), resolution);
            float2 coordG = clamp(fragCoord + float2(totalShift, 0.0), float2(0.0), resolution);
            float2 coordB = clamp(fragCoord + float2(totalShift - chromaOffset, 0.0), float2(0.0), resolution);

            half4 colA = half4(imageA.eval(coordR).r, imageA.eval(coordG).g, imageA.eval(coordB).b, 1.0);
            half4 colB = half4(imageB.eval(coordR).r, imageB.eval(coordG).g, imageB.eval(coordB).b, 1.0);

            float staticNoise = hash11(fragCoord.x * 0.1 + fragCoord.y * 3.7 + time * 80.0) * inBand * 0.25;

            half4 blended = mix(colA, colB, half(progress));
            blended.rgb += half3(staticNoise);

            return clamp(blended, half4(0.0), half4(1.0));
        }
    """
}
