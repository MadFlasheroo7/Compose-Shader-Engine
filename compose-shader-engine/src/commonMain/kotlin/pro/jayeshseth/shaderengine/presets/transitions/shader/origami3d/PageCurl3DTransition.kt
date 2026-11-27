package pro.jayeshseth.shaderengine.presets.transitions.shader.origami3d

/**
 * 3D cylindrical diagonal page curl with rolling surface coordinates and shadow cast.
 */
object PageCurl3DTransition {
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

            float2 curlDir = float2(0.707106, 0.707106);
            float origin = (1.0 - progress) * 1.8 - 0.4;
            float d = dot(uv, curlDir) - origin;

            float radius = 0.15;
            float cylinderLen = PI * radius;

            half4 colB = imageB.eval(fragCoord);

            if (d < 0.0) {
                return imageA.eval(fragCoord);
            } else if (d < cylinderLen) {
                float theta = d / radius;
                float proj = dot(uv, curlDir);
                float2 perp = uv - curlDir * proj;

                float curledProj = origin + sin(theta) * radius;
                float2 curledUV = perp + curlDir * curledProj;
                float2 coordA = clamp(curledUV * resolution, float2(0.0, 0.0), resolution);

                half4 colA = imageA.eval(coordA);

                float ridge = pow(clamp(sin(theta), 0.0, 1.0), 3.0);
                half3 specular = half3(1.0, 1.0, 1.0) * half(ridge * 0.45);

                half3 finalRGB = min(clamp(colA.rgb + specular * half(colA.a), half3(0.0, 0.0, 0.0), half3(1.0, 1.0, 1.0)), half3(colA.a));
                return half4(finalRGB, colA.a);
            } else {
                float shadowDist = d - cylinderLen;
                float shadow = smoothstep(0.0, 0.18, shadowDist);
                half3 shadedB = colB.rgb * half(0.65 + 0.35 * shadow);
                shadedB = min(clamp(shadedB, half3(0.0, 0.0, 0.0), half3(1.0, 1.0, 1.0)), half3(colB.a));
                return half4(shadedB, colB.a);
            }
        }
    """
}
