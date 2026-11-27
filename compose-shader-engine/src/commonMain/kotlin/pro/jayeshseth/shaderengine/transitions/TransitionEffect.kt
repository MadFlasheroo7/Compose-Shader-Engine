package pro.jayeshseth.shaderengine.transitions

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.layer.GraphicsLayer
import pro.jayeshseth.shaderengine.core.UniformBuffer

/**
 * Root contract for visual transitions between two Composable views.
 *
 * Implementations declare whether they evaluate via hardware GPU shaders ([ShaderTransition])
 * or 100% shader-free Compose vector geometry ([CanvasTransition]).
 */
@Immutable
sealed interface TransitionEffect {
    val name: String
}

/**
 * Dual-input GPU fragment shader transition evaluated via AGSL (Android API 33+) or SkSL (Desktop/iOS/Web).
 *
 * Declares fragment shader code that samples `imageA` and `imageB` using normalized `progress` (0.0 .. 1.0).
 *
 * The engine automatically binds the following built-in uniforms on every frame:
 * - `imageA`, `uImageA`: Outgoing screen texture sampler
 * - `imageB`, `uImageB`: Incoming screen texture sampler
 * - `progress`, `uProgress`: Interpolation progress (0.0 .. 1.0)
 * - `resolution`, `uResolution`: Viewport dimensions in physical pixels (`vec2`)
 * - `time`, `uTime`: Continuous elapsed animation clock in seconds (`float`)
 *
 * Custom uniforms can be bound via the optional [bindUniforms] trailing lambda.
 *
 * Example:
 * ```kotlin
 * val CustomTransition = ShaderTransition("CustomWarp", SHADER_CODE) { progress, size, time ->
 *     float("uWarpFactor", 2.5f)
 *     vec2("uCenter", size.width / 2f, size.height / 2f)
 * }
 * ```
 *
 * @param name Diagnostic identifier for this transition.
 * @param shaderCode AGSL/SkSL fragment shader declaring `imageA`, `imageB`, `progress`, etc.
 * @param bindUniforms Optional trailing lambda to set custom uniforms.
 */
data class ShaderTransition(
    override val name: String,
    val shaderCode: String,
    val bindUniforms: (UniformBuffer.(progress: Float, size: Size, timeSeconds: Float) -> Unit)? = null
) : TransitionEffect

/**
 * Pure Canvas visual transition running 100% shader-free down to Android API 21+.
 *
 * Evaluates visual blending purely using Compose vector geometry, clipping paths ([clipPath], [clipRect]),
 * and layer transformations with zero AGSL, JNI, or GPU shader requirements.
 *
 * Draws [layerA] and [layerB] directly using Compose [DrawScope] with zero raster snapshot overhead,
 * or optionally consumes an [ImageBitmap] snapshot of [layerA] via [drawWithSnapshot] for mesh vertex
 * deformations such as [CanvasTransitions.MeshRipple].
 *
 * Example:
 * ```kotlin
 * val DiamondTransition = CanvasTransition("Diamond Grid") { progress, layerA, layerB ->
 *     drawLayer(layerA)
 *     clipPath(...) {
 *         drawLayer(layerB)
 *     }
 * }
 * ```
 *
 * @param name Diagnostic identifier for this transition.
 * @param drawWithSnapshot Optional draw pass receiving an [ImageBitmap] snapshot of [layerA] for vertex mesh transitions.
 * @param draw Vector draw pass using Compose [DrawScope] with direct [GraphicsLayer] access.
 */
data class CanvasTransition(
    override val name: String,
    val drawWithSnapshot: (DrawScope.(
        progress: Float,
        layerA: GraphicsLayer,
        layerB: GraphicsLayer,
        bitmapA: ImageBitmap?
    ) -> Unit)? = null,
    val draw: DrawScope.(
        progress: Float,
        layerA: GraphicsLayer,
        layerB: GraphicsLayer
    ) -> Unit = { _, _, _ -> }
) : TransitionEffect {
    internal val requiresSnapshot: Boolean get() = drawWithSnapshot != null
}
