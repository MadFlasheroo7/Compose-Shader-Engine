package pro.jayeshseth.shaderengine.sample

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import org.jetbrains.compose.resources.painterResource
import pro.jayeshseth.shaderengine.sample.components.LocalDesktopWindowState
import shaderengine.sample.generated.resources.Res
import shaderengine.sample.generated.resources.app_icon

fun main() = application {
    val windowState = rememberWindowState()
    Window(
        onCloseRequest = ::exitApplication,
        state = windowState,
        title = "Compose Shader Engine Playground",
        icon = painterResource(Res.drawable.app_icon),
    ) {
        CompositionLocalProvider(LocalDesktopWindowState provides windowState) {
            App()
        }
    }
}
