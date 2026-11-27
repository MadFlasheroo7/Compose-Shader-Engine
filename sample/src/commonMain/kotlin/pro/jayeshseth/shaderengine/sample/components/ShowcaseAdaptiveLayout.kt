package pro.jayeshseth.shaderengine.sample.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import pro.jayeshseth.shaderengine.sample.theme.ShaderEngineTheme

/**
 * Adaptive container that switches between a side-by-side 55% | 45% split on wide screens
 * and a weighted vertical stack on portrait screens, preserving internal state with [movableContentOf].
 */
@Composable
fun ShowcaseAdaptiveLayout(
    isWideScreen: Boolean,
    modifier: Modifier = Modifier,
    portraitPreviewWeight: Float = 0.44f,
    previewContent: @Composable () -> Unit,
    controlsContent: @Composable () -> Unit
) {
    val currentPreview by rememberUpdatedState(previewContent)
    val currentControls by rememberUpdatedState(controlsContent)
    val movablePreview = remember {
        movableContentOf { currentPreview() }
    }
    val movableControls = remember {
        movableContentOf { currentControls() }
    }

    AnimatedContent(
        targetState = isWideScreen,
        transitionSpec = {
            fadeIn(tween(300, easing = FastOutSlowInEasing)) togetherWith
                fadeOut(tween(300, easing = FastOutSlowInEasing))
        },
        modifier = modifier.fillMaxSize(),
        label = "ShowcaseAdaptiveSplit"
    ) { isWide ->
        if (isWide) {
            // Landscape / Foldable Split Pane (55% | 45%)
            Row(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(0.55f)
                ) {
                    movablePreview()
                }
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(0.45f)
                ) {
                    movableControls()
                }
            }
        } else {
            // Standard Portrait Phone (Weighted Split: top preview card, bottom controls)
            Column(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(portraitPreviewWeight)
                ) {
                    movablePreview()
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f - portraitPreviewWeight)
                ) {
                    movableControls()
                }
            }
        }
    }
}

@Preview
@Composable
private fun ShowcaseAdaptiveLayoutPreview() {
    ShaderEngineTheme {
        ShowcaseAdaptiveLayout(
            isWideScreen = false,
            previewContent = {
                Box(Modifier.fillMaxSize().background(Color.DarkGray))
            },
            controlsContent = {
                Box(Modifier.fillMaxSize().background(Color.LightGray))
            }
        )
    }
}
