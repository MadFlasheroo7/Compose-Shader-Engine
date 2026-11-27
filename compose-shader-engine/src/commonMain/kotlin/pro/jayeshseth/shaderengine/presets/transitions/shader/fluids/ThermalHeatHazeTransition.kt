package pro.jayeshseth.shaderengine.presets.transitions.shader.fluids

/**
 * Rising thermal heat shimmer displacement revealing incoming content.
 */
object ThermalHeatHazeTransition {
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

            float wave1 = sin(uv.x * 24.0 + time * 6.0 + uv.y * 12.0);
            float wave2 = cos(uv.x * 48.0 - time * 9.0 + uv.y * 20.0);
            float heatDisplacement = (wave1 + wave2 * 0.5) * sin(progress * PI) * 18.0;

            float2 displacedCoordA = clamp(fragCoord + float2(heatDisplacement * 0.5, heatDisplacement), float2(0.0), resolution);
            float2 displacedCoordB = clamp(fragCoord - float2(heatDisplacement * 0.3, heatDisplacement * 0.6), float2(0.0), resolution);

            half4 colA = imageA.eval(displacedCoordA);
            half4 colB = imageB.eval(displacedCoordB);

            float meltLine = (1.0 - uv.y) * 0.7 + (wave1 * 0.15);
            float threshold = progress * 1.3 - 0.15;
            float blendMask = smoothstep(threshold - 0.15, threshold + 0.15, meltLine);

            return mix(colB, colA, half(blendMask));
        }
    """
}
