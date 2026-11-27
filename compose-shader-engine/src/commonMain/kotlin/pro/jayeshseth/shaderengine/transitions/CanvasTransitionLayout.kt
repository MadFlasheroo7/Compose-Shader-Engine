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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.zIndex

/**
 * Declarative container for 100% shader-free visual transitions between two Composable views.
 *
 * Executes transitions using Compose vector geometry, clipping paths ([clipPath], [clipRect]),
 * and layer transformations with zero AGSL, JNI, or GPU shader requirements. Provides complete universal
 * compatibility across Android 5.0+ (API 21+), Desktop JVM, iOS, and Web.
 *
 * Designed as a pure stateless component: receives [progress] directly from the call site.
 * Gesture scrubbing and animation physics can be attached via [Modifier.transitionDraggable].
 *
 * Example:
 * ```kotlin
 * val state = rememberTransitionState()
 *
 * CanvasTransitionLayout(
 *     progress = state.progress,
 *     transition = CanvasTransitions.DiamondGrid,
 *     modifier = Modifier.transitionDraggable(state),
 *     fromContent = { OutgoingScreen() },
 *     toContent = { IncomingScreen() }
 * )
 * ```
 *
 * @param progress Transition progress between `0.0f` (100% [fromContent]) and `1.0f` (100% [toContent]).
 * @param transition The [CanvasTransition] specifying the geometric pattern (Diamond Grid, Mesh Ripple, RGB Split, etc.).
 * @param modifier The layout modifier applied to the transition container.
 * @param fromContent Composable slot representing the outgoing view.
 * @param toContent Composable slot representing the incoming view.
 */
@Composable
fun CanvasTransitionLayout(
    progress: Float,
    transition: CanvasTransition,
    modifier: Modifier = Modifier,
    fromContent: @Composable () -> Unit,
    toContent: @Composable () -> Unit
) {
    val layerA = rememberGraphicsLayer()
    val layerB = rememberGraphicsLayer()
    var bitmapA by remember { mutableStateOf<ImageBitmap?>(null) }
    var currentSize by remember { mutableStateOf(IntSize.Zero) }
    var capturedSize by remember { mutableStateOf(IntSize.Zero) }

    val currentP = progress.coerceIn(0f, 1f)
    val isTransitioning = currentP > 0.0001f && currentP < 0.9999f
    val needsSnapshot = transition.requiresSnapshot

    LaunchedEffect(needsSnapshot, layerA, currentSize) {
        if (needsSnapshot && currentSize.width > 0 && currentSize.height > 0) {
            withFrameNanos { }
            withFrameNanos { }
            try {
                bitmapA = layerA.toImageBitmap()
                capturedSize = currentSize
            } catch (_: Throwable) {
            }
        } else if (!needsSnapshot) {
            bitmapA = null
            capturedSize = IntSize.Zero
        }
    }

    LaunchedEffect(needsSnapshot, isTransitioning) {
        if (needsSnapshot && isTransitioning && currentSize.width > 0 && currentSize.height > 0) {
            if (layerA.size != currentSize) {
                withFrameNanos { }
            }
            try {
                bitmapA = layerA.toImageBitmap()
                capturedSize = currentSize
            } catch (_: Throwable) {
                withFrameNanos { }
                try {
                    bitmapA = layerA.toImageBitmap()
                    capturedSize = currentSize
                } catch (_: Throwable) {
                }
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            bitmapA = null
        }
    }

    Box(
        modifier = modifier
            .clipToBounds()
            .onSizeChanged { newSize ->
                if (newSize != capturedSize) {
                    bitmapA = null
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
            val drawWithSnapshot = transition.drawWithSnapshot
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(2f)
            ) {
                if (drawWithSnapshot != null) {
                    drawWithSnapshot.invoke(this, currentP, layerA, layerB, bitmapA)
                } else {
                    transition.draw(this, currentP, layerA, layerB)
                }
            }
        }
    }
}

@Preview
@Composable
private fun CanvasTransitionLayoutPreview() {
    CanvasTransitionLayout(
        progress = 0.5f,
        transition = CanvasTransitions.DiamondGrid,
        modifier = Modifier.fillMaxSize(),
        fromContent = {
            Box(Modifier.fillMaxSize().background(Color(0xFF312E81)))
        },
        toContent = {
            Box(Modifier.fillMaxSize().background(Color(0xFF064E3B)))
        }
    )
}
