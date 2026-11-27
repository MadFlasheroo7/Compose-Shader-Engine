package pro.jayeshseth.shaderengine.sample

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import pro.jayeshseth.shaderengine.core.rememberShaderController
import pro.jayeshseth.shaderengine.modifiers.shaderRenderEffect
import pro.jayeshseth.shaderengine.presets.CyberpunkHologramPreset
import pro.jayeshseth.shaderengine.sample.theme.ShaderEngineBackgroundBrush
import pro.jayeshseth.shaderengine.sample.theme.ShaderEngineTheme

/**
 * Root Composable for the Compose Shader Engine sample app.
 * Configured with Navigation 3 managing the backstack.
 */
@Composable
fun App() {
    ShaderEngineTheme {
        var isEasterEggUnlocked by remember { mutableStateOf(false) }
        var isCrtOverdriveEnabled by remember { mutableStateOf(false) }
        val crtController = rememberShaderController(CyberpunkHologramPreset.SHADER)

        val rootModifier = Modifier
            .fillMaxSize()
            .background(brush = ShaderEngineBackgroundBrush)
            .let { base ->
                if (isCrtOverdriveEnabled) {
                    base.shaderRenderEffect(crtController) {
                        float("barrelWarp", 0.08f)
                        float("scanlineDark", 0.28f)
                        float("glitchRate", 0.03f)
                        float("uSpecularBoost", 1.15f)
                    }
                } else {
                    base
                }
            }

        Box(modifier = rootModifier) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Color.Transparent,
                contentColor = MaterialTheme.colorScheme.onBackground
            ) {
                val backStack = remember { mutableStateListOf<Any>(ScreenRoute.Home) }

                val navAnimSpec = tween<androidx.compose.ui.unit.IntOffset>(
                    durationMillis = 350,
                    easing = FastOutSlowInEasing
                )

                NavDisplay(
                    backStack = backStack,
                    onBack = {
                        if (backStack.size > 1) {
                            backStack.removeAt(backStack.lastIndex)
                        }
                    },
                    transitionSpec = {
                        slideInHorizontally(animationSpec = navAnimSpec) { it } togetherWith
                            slideOutHorizontally(animationSpec = navAnimSpec) { -it }
                    },
                    popTransitionSpec = {
                        slideInHorizontally(animationSpec = navAnimSpec) { -it } togetherWith
                            slideOutHorizontally(animationSpec = navAnimSpec) { it }
                    },
                    predictivePopTransitionSpec = {
                        slideInHorizontally(animationSpec = navAnimSpec) { -it } togetherWith
                            slideOutHorizontally(animationSpec = navAnimSpec) { it }
                    },
                    entryProvider = { key ->
                        when (key) {
                            is ScreenRoute.Home -> NavEntry(key) {
                                HomeScreen(
                                    onNavigateTo = { route -> backStack.add(route) }
                                )
                            }

                            is ScreenRoute.Transitions -> NavEntry(key) {
                                TransitionSampleScreen(
                                    onBack = {
                                        if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
                                    }
                                )
                            }

                            is ScreenRoute.Canvas -> NavEntry(key) {
                                CanvasSampleScreen(
                                    onBack = {
                                        if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
                                    }
                                )
                            }

                            is ScreenRoute.Content -> NavEntry(key) {
                                ContentSampleScreen(
                                    onBack = {
                                        if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
                                    }
                                )
                            }

                            is ScreenRoute.About -> NavEntry(key) {
                                AboutScreen(
                                    onBack = {
                                        if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
                                    },
                                    isEasterEggUnlocked = isEasterEggUnlocked,
                                    isCrtOverdriveEnabled = isCrtOverdriveEnabled,
                                    onUnlockEasterEgg = {
                                        isEasterEggUnlocked = true
                                        isCrtOverdriveEnabled = true
                                    },
                                    onToggleCrtOverdrive = { isCrtOverdriveEnabled = it }
                                )
                            }

                            else -> error("Unknown navigation route: $key")
                        }
                    }
                )
            }
        }
    }
}

@Preview
@Composable
private fun AppPreview() {
    App()
}
