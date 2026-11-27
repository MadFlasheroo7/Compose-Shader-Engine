package pro.jayeshseth.shaderengine.sample.components

import androidx.compose.runtime.Composable

@Composable
actual fun PlatformFullscreenEffect(
    isFullscreen: Boolean,
    onExitFullscreen: () -> Unit
) = Unit
