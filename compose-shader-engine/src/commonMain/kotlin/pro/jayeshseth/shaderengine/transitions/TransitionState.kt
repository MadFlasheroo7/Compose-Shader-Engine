package pro.jayeshseth.shaderengine.transitions

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.onSizeChanged
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * State holder that coordinates interactive transition progress, touch tracking,
 * and physics animations.
 *
 * Exposes [progress] between `0.0f` (100% outgoing content) and `1.0f` (100% incoming content).
 *
 * @param initialProgress Initial progress value between `0.0f` and `1.0f`.
 */
@Stable
class TransitionState(initialProgress: Float = 0f) {
    internal val animatable = Animatable(initialProgress.coerceIn(0f, 1f))

    /**
     * Current transition interpolation progress between `0.0f` and `1.0f`.
     */
    val progress: Float get() = animatable.value

    /**
     * Whether a pointer drag gesture is actively scrubbing the transition.
     */
    var isDragging: Boolean by mutableStateOf(false)
        internal set

    /**
     * Whether the transition is currently in progress (`0.0001f < progress < 0.9999f`).
     */
    val isTransitioning: Boolean get() = progress in 0.0001f..0.9999f

    /**
     * Immediately snaps the transition to [target].
     */
    suspend fun snapTo(target: Float) {
        animatable.snapTo(target.coerceIn(0f, 1f))
    }

    /**
     * Animates the transition to [target] using the provided [animationSpec].
     */
    suspend fun animateTo(
        target: Float,
        animationSpec: AnimationSpec<Float> = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        )
    ) {
        animatable.animateTo(target.coerceIn(0f, 1f), animationSpec)
    }
}

/**
 * Creates and remembers a [TransitionState] across recompositions.
 *
 * @param initialProgress Initial interpolation progress between `0.0f` and `1.0f`.
 */
@Composable
fun rememberTransitionState(initialProgress: Float = 0f): TransitionState {
    return remember { TransitionState(initialProgress) }
}

/**
 * Attaches pointer drag scrubbing to drive a [TransitionState].
 *
 * When dragging begins, updates [TransitionState.isDragging] and scrubs [TransitionState.progress]
 * proportionally to container dimensions. When the gesture releases and [snapToEdges] is true,
 * smoothly animates to either `0.0f` or `1.0f` with spring physics.
 *
 * @param state The [TransitionState] to manipulate.
 * @param orientation The axis along which drag gestures are detected (defaults to [Orientation.Horizontal]).
 * @param enabled Whether drag gestures are enabled.
 * @param reverseDirection Inverts gesture scrubbing direction.
 * @param interactionSource Optional [MutableInteractionSource] for observing drag interactions.
 * @param startDragImmediately Whether dragging should start immediately on touch down without waiting for touch slop.
 * @param snapToEdges Automatically snaps to `0.0f` or `1.0f` upon drag release.
 * @param snapAnimationSpec Animation spec used when snapping to an edge upon drag release.
 * @param onDragStarted Optional callback invoked when dragging starts with the pointer start [Offset].
 * @param onDragStopped Optional callback invoked when dragging stops with the release velocity.
 * @param onSettled Optional callback invoked when the snap animation settles (`0` for outgoing, `1` for incoming).
 */
fun Modifier.transitionDraggable(
    state: TransitionState,
    orientation: Orientation = Orientation.Horizontal,
    enabled: Boolean = true,
    reverseDirection: Boolean = false,
    interactionSource: MutableInteractionSource? = null,
    startDragImmediately: Boolean = false,
    snapToEdges: Boolean = true,
    snapAnimationSpec: AnimationSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessLow
    ),
    onDragStarted: (suspend CoroutineScope.(startedPosition: Offset) -> Unit)? = null,
    onDragStopped: (suspend CoroutineScope.(velocity: Float) -> Unit)? = null,
    onSettled: ((targetEdge: Int) -> Unit)? = null
): Modifier = this.composed {
    val scope = rememberCoroutineScope()
    var containerDimension by remember { mutableFloatStateOf(1f) }

    this
        .onSizeChanged { size ->
            containerDimension = if (orientation == Orientation.Horizontal) {
                size.width.toFloat().coerceAtLeast(1f)
            } else {
                size.height.toFloat().coerceAtLeast(1f)
            }
        }
        .draggable(
            orientation = orientation,
            enabled = enabled,
            interactionSource = interactionSource,
            startDragImmediately = startDragImmediately,
            state = rememberDraggableState { delta ->
                val directedDelta = if (reverseDirection) -delta else delta
                val progressDelta = directedDelta / containerDimension
                scope.launch {
                    state.snapTo(state.progress + progressDelta)
                }
            },
            onDragStarted = { startedPosition ->
                state.isDragging = true
                onDragStarted?.invoke(this, startedPosition)
            },
            onDragStopped = { velocity ->
                onDragStopped?.invoke(this, velocity)
                scope.launch {
                    try {
                        if (snapToEdges) {
                            // If user swiped with significant velocity, prefer the fling direction
                            val target = when {
                                velocity > 1000f -> if (reverseDirection) 0f else 1f
                                velocity < -1000f -> if (reverseDirection) 1f else 0f
                                else -> if (state.progress >= 0.5f) 1f else 0f
                            }
                            state.animateTo(target, snapAnimationSpec)
                            onSettled?.invoke(if (target >= 1f) 1 else 0)
                        }
                    } finally {
                        state.isDragging = false
                    }
                }
            }
        )
}
