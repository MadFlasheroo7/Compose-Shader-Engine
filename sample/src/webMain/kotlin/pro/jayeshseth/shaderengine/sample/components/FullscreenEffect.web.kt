package pro.jayeshseth.shaderengine.sample.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import kotlinx.browser.document
import org.w3c.dom.events.Event

@Composable
actual fun PlatformFullscreenEffect(
    isFullscreen: Boolean,
    onExitFullscreen: () -> Unit
) {
    DisposableEffect(Unit) {
        val listener: (Event) -> Unit = {
            if (document.fullscreenElement == null) {
                onExitFullscreen()
            }
        }
        document.addEventListener("fullscreenchange", listener)
        onDispose {
            document.removeEventListener("fullscreenchange", listener)
        }
    }

    DisposableEffect(isFullscreen) {
        if (isFullscreen) {
            if (document.fullscreenElement == null) {
                document.documentElement?.requestFullscreen()
            }
        } else {
            if (document.fullscreenElement != null) {
                document.exitFullscreen()
            }
        }
        onDispose {
            if (isFullscreen && document.fullscreenElement != null) {
                document.exitFullscreen()
            }
        }
    }
}
