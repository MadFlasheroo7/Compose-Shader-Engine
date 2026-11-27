package pro.jayeshseth.shaderengine.modifiers

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.platform.InspectorInfo
import pro.jayeshseth.shaderengine.core.ShaderController
import pro.jayeshseth.shaderengine.core.UniformBuffer

/**
 * Draws a standalone procedural shader background behind or inside a composable.
 * Driven via modern [Modifier.Node] architecture with dynamic per-frame brush evaluation.
 * Zero recomposition cost during frame ticks.
 */
fun Modifier.shaderCanvas(
    controller: ShaderController,
    uniforms: (UniformBuffer.(controller: ShaderController) -> Unit)? = null
): Modifier = this.then(ShaderCanvasElement(controller, uniforms))

private data class ShaderCanvasElement(
    val controller: ShaderController,
    val uniforms: (UniformBuffer.(controller: ShaderController) -> Unit)? = null
) : ModifierNodeElement<ShaderCanvasNode>() {
    override fun create(): ShaderCanvasNode = ShaderCanvasNode(controller, uniforms)
    override fun update(node: ShaderCanvasNode) {
        node.update(controller, uniforms)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "shaderCanvas"
        properties["controller"] = controller
    }
}

private class ShaderCanvasNode(
    private var controller: ShaderController,
    private var uniforms: (UniformBuffer.(controller: ShaderController) -> Unit)?
) : Modifier.Node(), DrawModifierNode {

    fun update(
        controller: ShaderController,
        uniforms: (UniformBuffer.(controller: ShaderController) -> Unit)?
    ) {
        this.controller = controller
        this.uniforms = uniforms
        invalidateDraw()
    }

    override fun ContentDrawScope.draw() {
        val buffer = controller.uniformBuffer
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

        val brush = controller.platformShader.toBrush()
        drawRect(brush = brush)
        drawContent()
    }
}