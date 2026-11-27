package pro.jayeshseth.shaderengine.sample.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowState

val LocalDesktopWindowState = staticCompositionLocalOf<WindowState?> { null }

@Composable
actual fun PlatformFullscreenEffect(
    isFullscreen: Boolean,
    onExitFullscreen: () -> Unit
) {
    val windowState = LocalDesktopWindowState.current ?: return
    val previousPlacement = remember { mutableListOf(windowState.placement) }

    DisposableEffect(isFullscreen, windowState) {
        if (isFullscreen) {
            if (windowState.placement != WindowPlacement.Fullscreen) {
                previousPlacement[0] = windowState.placement
            }
            windowState.placement = WindowPlacement.Fullscreen
        } else if (windowState.placement == WindowPlacement.Fullscreen) {
            windowState.placement = previousPlacement[0]
        }

        onDispose {
            if (isFullscreen && windowState.placement == WindowPlacement.Fullscreen) {
                windowState.placement = previousPlacement[0]
            }
        }
    }
}
