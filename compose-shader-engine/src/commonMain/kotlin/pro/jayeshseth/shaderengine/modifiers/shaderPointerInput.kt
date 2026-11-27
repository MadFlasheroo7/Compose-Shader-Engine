package pro.jayeshseth.shaderengine.modifiers

import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.SuspendingPointerInputModifierNode
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.node.DelegatingNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.platform.InspectorInfo
import pro.jayeshseth.shaderengine.core.ShaderController

/**
 * Interactive touch and instantaneous velocity gesture listener that drives the physics
 * of a [ShaderController] using modern [Modifier.Node] architecture.
 */
fun Modifier.shaderPointerInput(controller: ShaderController): Modifier =
    this.then(ShaderPointerInputElement(controller))

private data class ShaderPointerInputElement(
    val controller: ShaderController
) : ModifierNodeElement<ShaderPointerInputNode>() {
    override fun create(): ShaderPointerInputNode = ShaderPointerInputNode(controller)
    override fun update(node: ShaderPointerInputNode) {
        node.update(controller)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "shaderPointerInput"
        properties["controller"] = controller
    }
}

private class ShaderPointerInputNode(
    var controller: ShaderController
) : DelegatingNode() {

    private val pointerInputNode = delegate(
        SuspendingPointerInputModifierNode {
            val velocityTracker = VelocityTracker()
            try {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull() ?: continue

                        if (change.pressed) {
                            velocityTracker.addPosition(change.uptimeMillis, change.position)
                            val v = velocityTracker.calculateVelocity()
                            controller.updatePointer(
                                position = change.position,
                                velocity = Offset(v.x, v.y),
                                isPressed = true
                            )
                        } else if (change.previousPressed && !change.pressed) {
                            controller.onPointerUp()
                            velocityTracker.resetTracking()
                        }
                    }
                }
            } finally {
                controller.onPointerUp()
                velocityTracker.resetTracking()
            }
        }
    )

    fun update(controller: ShaderController) {
        if (this.controller != controller) {
            this.controller = controller
            pointerInputNode.resetPointerInputHandler()
        }
    }

    override fun onDetach() {
        super.onDetach()
        controller.onPointerUp()
    }
}