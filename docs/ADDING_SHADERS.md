# Adding New Shaders to Compose Shader Engine

This guide covers the step-by-step workflow for adding both **Canvas (Generative)** shaders and **Content (Optical Lens)** shaders so they run across Android (AGSL) and Skia targets (Desktop, iOS, Web).

---

## 1. Cross-Platform AGSL / SkSL Rules

Before writing a shader, follow these rules so `ShaderPreprocessor` can run your code on both Android AGSL and Skia SkSL:

- Use `float2`, `float3`, `float4`, `half4`, and `float2x2` (compatible with both AGSL and SkSL).
- Entrypoint signature:
  - **Canvas shader:** `half4 main(float2 fragCoord)`
  - **Content (Lens) shader:** `half4 main(float2 fragCoord)` with `uniform shader content;` and `content.eval(coord)`
- Replace GLSL/ShaderToy names with engine-bound uniforms:
  - `iResolution` -> `uniform float2 resolution;` (or `uResolution`)
  - `iTime` -> `uniform float time;` (or `uTime`)
  - `iMouse` -> `uniform float2 pointer;` (or `uTouch`)
  - Extra built-ins: `uniform float2 velocity;`, `uniform float pointerStrength;` (`uStrength`), `uniform float uSpecularBoost;`
- Turn tunable parameters into `uniform float <name>;` instead of Kotlin `${...}` string interpolation (which would force shader recompilation on every slider move).
- Keep loop bounds (`for (int i = 0; i < N; i++)`) as `const int` constants.
- Guard denominators with `max(..., 0.00001)` to avoid `NaN` artifacts.

---

## 2. Adding a Canvas (Generative) Shader

1. **Create the preset object** in `sample/src/commonMain/kotlin/pro/jayeshseth/shaderengine/sample/presets/<YourShader>Preset.kt`:
   ```kotlin
   package pro.jayeshseth.shaderengine.sample.presets

   object MyCanvasPreset {
       const val SHADER = """
           uniform float2 resolution;
           uniform float time;
           uniform float2 pointer;

           uniform float speed;
           uniform float intensity;

           half4 main(float2 fragCoord) {
               float2 uv = fragCoord / max(resolution, float2(1.0));
               // ... procedural math ...
               return half4(uv.x, uv.y, 0.5, 1.0);
           }
       """
   }
   ```

2. **Register it in `CanvasPresetItem`** inside `sample/src/commonMain/kotlin/pro/jayeshseth/shaderengine/sample/CanvasSampleScreen.kt` with its own `ShaderParamSpec` list:
   ```kotlin
   MY_CANVAS(
       title = "My Canvas",
       shaderCode = MyCanvasPreset.SHADER,
       params = listOf(
           ShaderParamSpec("speed", "Speed", 1.0f, 0.1f..3.0f, suffix = "x", decimals = 1),
           ShaderParamSpec("intensity", "Intensity", 0.8f, 0.0f..2.0f, decimals = 2),
       )
   )
   ```
   `CanvasSampleScreen` automatically creates an isolated `SnapshotStateMap` per preset, renders its sliders, and binds each `ShaderParamSpec`'s `uniformNames` to `UniformBuffer` inside `.shaderCanvas(controller) { ... }`.

3. **Use directly anywhere in your app** with `rememberShaderController`:
   ```kotlin
   val controller = rememberShaderController(MyCanvasPreset.SHADER)
   Box(
       modifier = Modifier
           .fillMaxSize()
           .shaderPointerInput(controller)
           .shaderCanvas(controller) {
               float("speed", 1.0f)
               float("intensity", 0.8f)
           }
   )
   ```

---

## 3. Adding a Content (Optical Lens) Shader

Content shaders wrap live, interactive Compose UI using `Modifier.shaderRenderEffect`.

1. **Create the preset object** in `compose-shader-engine/src/commonMain/kotlin/pro/jayeshseth/shaderengine/presets/<YourLens>Preset.kt` (for library presets) or in `sample/.../presets/`:
   ```kotlin
   package pro.jayeshseth.shaderengine.presets

   object MyLensPreset {
       const val SHADER = """
           uniform shader content;
           uniform float2 resolution;
           uniform float time;
           uniform float2 pointer;
           uniform float pointerStrength;

           uniform float refraction;

           half4 main(float2 fragCoord) {
               float2 uv = fragCoord / max(resolution, float2(1.0));
               float2 offset = (uv - 0.5) * refraction * 10.0;
               return content.eval(fragCoord + offset);
           }
       """
   }
   ```
   > **Note:** `ShaderRenderEffect` automatically binds `content`, `resolution` (`uResolution`), `time` (`uTime`), `pointer` (`uTouch`), `velocity` (`uVelocity`), and `pointerStrength` (`uStrength`).

2. **Register it in `LensPresetItem`** inside `sample/src/commonMain/kotlin/pro/jayeshseth/shaderengine/sample/ContentSampleScreen.kt`:
   ```kotlin
   MY_LENS(
       title = "My Lens",
       shaderCode = MyLensPreset.SHADER,
       p1Label = "Refraction",
       p2Label = "Secondary FX"
   )
   ```
   And bind any custom uniform name inside `.shaderRenderEffect(controller) { ... }` (for example `float("refraction", param1)`).

3. **Use directly on any composable**:
   ```kotlin
   val controller = rememberShaderController(MyLensPreset.SHADER)
   Box(
       modifier = Modifier
           .shaderPointerInput(controller)
           .shaderRenderEffect(controller) {
               float("refraction", 1.0f)
           }
   ) {
       // Live clickable Compose UI
   }
   ```
