package pro.jayeshseth.shaderengine.modifiers

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.invalidateMeasurement
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.Constraints
import pro.jayeshseth.shaderengine.core.ShaderController
import pro.jayeshseth.shaderengine.core.UniformBuffer

/**
 * Applies a hardware-accelerated shader as a post-processing filter over any live Compose
 * Composable hierarchy using modern [Modifier.Node] architecture.
 *
 * All state reads happen strictly within the layer block, ensuring 0 recompositions at 60/120 FPS.
 */
fun Modifier.shaderRenderEffect(
    controller: ShaderController,
    contentUniformName: String = "content",
    innerEffect: RenderEffect? = null,
    uniforms: (UniformBuffer.(controller: ShaderController) -> Unit)? = null
): Modifier = this.then(
    ShaderRenderEffectElement(
        controller = controller,
        contentUniformName = contentUniformName,
        innerEffect = innerEffect,
        uniforms = uniforms
    )
)

private data class ShaderRenderEffectElement(
    val controller: ShaderController,
    val contentUniformName: String = "content",
    val innerEffect: RenderEffect? = null,
    val uniforms: (UniformBuffer.(controller: ShaderController) -> Unit)? = null
) : ModifierNodeElement<ShaderRenderEffectNode>() {
    override fun create(): ShaderRenderEffectNode = ShaderRenderEffectNode(
        controller = controller,
        contentUniformName = contentUniformName,
        innerEffect = innerEffect,
        uniforms = uniforms
    )

    override fun update(node: ShaderRenderEffectNode) {
        node.update(
            controller = controller,
            contentUniformName = contentUniformName,
            innerEffect = innerEffect,
            uniforms = uniforms
        )
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "shaderRenderEffect"
        properties["controller"] = controller
        properties["contentUniformName"] = contentUniformName
        properties["innerEffect"] = innerEffect
    }
}

private class ShaderRenderEffectNode(
    private var controller: ShaderController,
    private var contentUniformName: String,
    private var innerEffect: RenderEffect?,
    private var uniforms: (UniformBuffer.(controller: ShaderController) -> Unit)?
) : Modifier.Node(), LayoutModifierNode {

    fun update(
        controller: ShaderController,
        contentUniformName: String,
        innerEffect: RenderEffect?,
        uniforms: (UniformBuffer.(controller: ShaderController) -> Unit)?
    ) {
        this.controller = controller
        this.contentUniformName = contentUniformName
        this.innerEffect = innerEffect
        this.uniforms = uniforms
        invalidateMeasurement()
    }

    override fun MeasureScope.measure(
        measurable: Measurable,
        constraints: Constraints
    ): MeasureResult {
        val placeable = measurable.measure(constraints)
        return layout(placeable.width, placeable.height) {
            placeable.placeWithLayer(0, 0) {
                val buffer = controller.uniformBuffer

                // Inject standard geometric and dynamic uniforms (both canonical u* and standard names)
                buffer.vec2("uResolution", size.width, size.height)
                buffer.vec2("resolution", size.width, size.height)

                buffer.float("uTime", controller.timeSeconds)
                buffer.float("time", controller.timeSeconds)

                buffer.vec2("uTouch", controller.smoothPointer)
                buffer.vec2("pointer", controller.smoothPointer)

                buffer.vec2("uVelocity", controller.pointerVelocity)
                buffer.vec2("velocity", controller.pointerVelocity)

                buffer.float("uStrength", controller.pointerStrength)
                buffer.float("pointerStrength", controller.pointerStrength)

                buffer.float("uSpecularBoost", 1.0f)

                uniforms?.invoke(buffer, controller)

                val effect = controller.platformShader.toRenderEffect(
                    contentUniformName = contentUniformName,
                    innerEffect = innerEffect
                )
                renderEffect = effect
            }
        }
    }
}