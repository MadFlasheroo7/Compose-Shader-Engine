package pro.jayeshseth.shaderengine.transitions

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.zIndex
import pro.jayeshseth.shaderengine.core.rememberShaderController
import pro.jayeshseth.shaderengine.modifiers.shaderCanvas

/**
 * Declarative container for GPU-accelerated dual-input transitions between two Composable views.
 *
 * Captures outgoing ([fromContent]) and incoming ([toContent]) hierarchies into hardware
 * layers and blends them in real time using a dual-input AGSL/SkSL fragment shader
 * (`uniform shader imageA; uniform shader imageB;`).
 *
 * Designed as a pure stateless component: receives [progress] directly from the call site.
 * Gesture scrubbing and spring-physics snapping can be attached via [Modifier.transitionDraggable].
 *
 * Pre-warms shader compilation at composition scope to prevent first-frame dropped frames,
 * and uses a session-based snapshot lifecycle to eliminate repetitive GPU readbacks during scrubbing.
 *
 * Example:
 * ```kotlin
 * val state = rememberTransitionState()
 *
 * ShaderTransitionLayout(
 *     progress = state.progress,
 *     transition = ShaderTransitions.WaterDroplets,
 *     modifier = Modifier.transitionDraggable(state),
 *     fromContent = { OutgoingScreen() },
 *     toContent = { IncomingScreen() }
 * )
 * ```
 *
 * @param progress Transition progress between `0.0f` (100% [fromContent]) and `1.0f` (100% [toContent]).
 * @param transition The [ShaderTransition] defining the GPU fragment shader logic.
 * @param modifier The layout modifier applied to the transition container.
 * @param fromContent Composable slot representing the outgoing view.
 * @param toContent Composable slot representing the incoming view.
 */
@Composable
fun ShaderTransitionLayout(
    progress: Float,
    transition: ShaderTransition,
    modifier: Modifier = Modifier,
    fromContent: @Composable () -> Unit,
    toContent: @Composable () -> Unit
) {
    val controller = rememberShaderController(transition.shaderCode)

    val layerA = rememberGraphicsLayer()
    val layerB = rememberGraphicsLayer()
    var bitmapA by remember { mutableStateOf<ImageBitmap?>(null) }
    var bitmapB by remember { mutableStateOf<ImageBitmap?>(null) }
    var currentSize by remember { mutableStateOf(IntSize.Zero) }
    var capturedSize by remember { mutableStateOf(IntSize.Zero) }

    val currentP = progress.coerceIn(0f, 1f)
    val isTransitioning = currentP > 0.0001f && currentP < 0.9999f

    LaunchedEffect(layerA, layerB, currentSize) {
        if (currentSize.width > 0 && currentSize.height > 0) {
            withFrameNanos { }
            withFrameNanos { }
            try {
                bitmapA = layerA.toImageBitmap()
                bitmapB = layerB.toImageBitmap()
                capturedSize = currentSize
            } catch (_: Throwable) {
            }
        }
    }

    LaunchedEffect(isTransitioning) {
        if (isTransitioning && currentSize.width > 0 && currentSize.height > 0) {
            if (layerA.size != currentSize || layerB.size != currentSize) {
                withFrameNanos { }
            }
            try {
                bitmapA = layerA.toImageBitmap()
                bitmapB = layerB.toImageBitmap()
                capturedSize = currentSize
            } catch (_: Throwable) {
                withFrameNanos { }
                try {
                    bitmapA = layerA.toImageBitmap()
                    bitmapB = layerB.toImageBitmap()
                    capturedSize = currentSize
                } catch (_: Throwable) {
                }
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            bitmapA = null
            bitmapB = null
        }
    }

    Box(
        modifier = modifier
            .clipToBounds()
            .onSizeChanged { newSize ->
                if (newSize != capturedSize) {
                    bitmapA = null
                    bitmapB = null
                }
                currentSize = newSize
            }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .zIndex(if (currentP < 0.5f) 1f else 0f)
                .drawWithContent {
                    layerA.record {
                        this@drawWithContent.drawContent()
                    }
                    if (currentP <= 0.0001f) {
                        drawLayer(layerA)
                    }
                }
        ) {
            fromContent()
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .zIndex(if (currentP >= 0.5f) 1f else 0f)
                .drawWithContent {
                    layerB.record {
                        this@drawWithContent.drawContent()
                    }
                    if (currentP >= 0.9999f) {
                        drawLayer(layerB)
                    }
                }
        ) {
            toContent()
        }

        if (isTransitioning) {
            val bA = bitmapA
            val bB = bitmapB
            val boundCache = remember(controller) { BoundBitmapCache() }

            if (bA != null && bB != null && (boundCache.bitmapA !== bA || boundCache.bitmapB !== bB)) {
                controller.uniformBuffer.bitmap("imageA", bA)
                controller.uniformBuffer.bitmap("uImageA", bA)
                controller.uniformBuffer.bitmap("imageB", bB)
                controller.uniformBuffer.bitmap("uImageB", bB)
                boundCache.bitmapA = bA
                boundCache.bitmapB = bB
            }

            if (bA != null && bB != null) {
                val viewportSize = Size(currentSize.width.toFloat(), currentSize.height.toFloat())
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .zIndex(2f)
                        .shaderCanvas(controller) {
                            vec2("resolution", viewportSize.width, viewportSize.height)
                            vec2("uResolution", viewportSize.width, viewportSize.height)
                            float("time", controller.timeSeconds)
                            float("uTime", controller.timeSeconds)

                            float("progress", currentP)
                            float("uProgress", currentP)

                            transition.bindUniforms?.invoke(
                                this,
                                currentP,
                                viewportSize,
                                controller.timeSeconds
                            )
                        }
                )
            } else {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .zIndex(2f)
                ) {
                    if (currentP < 0.5f) {
                        drawLayer(layerA)
                    } else {
                        drawLayer(layerB)
                    }
                }
            }
        }
    }
}

private class BoundBitmapCache(
    var bitmapA: ImageBitmap? = null,
    var bitmapB: ImageBitmap? = null
)

@Preview
@Composable
private fun ShaderTransitionLayoutPreview() {
    ShaderTransitionLayout(
        progress = 0.5f,
        transition = ShaderTransitions.WaterDroplets,
        modifier = Modifier.fillMaxSize(),
        fromContent = {
            Box(Modifier.fillMaxSize().background(Color(0xFF312E81)))
        },
        toContent = {
            Box(Modifier.fillMaxSize().background(Color(0xFF064E3B)))
        }
    )
}
