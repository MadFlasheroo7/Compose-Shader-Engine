package pro.jayeshseth.shaderengine.sample

/**
 * Type-safe navigation destinations for the Compose Shader Engine sample app.
 */
sealed interface ScreenRoute {
    data object Home : ScreenRoute
    data object Transitions : ScreenRoute
    data object Canvas : ScreenRoute
    data object Content : ScreenRoute
    data object About : ScreenRoute
}
