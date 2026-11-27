package pro.jayeshseth.shaderengine.sample.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Screen posture and form factor classification.
 */
enum class DeviceConfiguration {
    MOBILE_PORTRAIT,
    MOBILE_LANDSCAPE,
    TABLET_PORTRAIT,
    TABLET_LANDSCAPE,
    DESKTOP;

    val isMobile: Boolean
        get() = this in listOf(MOBILE_PORTRAIT, MOBILE_LANDSCAPE)

    val isWideScreen: Boolean
        get() = this in listOf(TABLET_LANDSCAPE, DESKTOP, MOBILE_LANDSCAPE)

    companion object {
        val COMPACT_WIDTH = 600.dp
        val EXPANDED_WIDTH = 840.dp
        val EXTRA_EXPANDED_WIDTH = 1200.dp
        val COMPACT_HEIGHT = 480.dp
        val EXPANDED_HEIGHT = 900.dp

        fun fromWindowInfo(widthDp: Dp, heightDp: Dp): DeviceConfiguration {
            return when {
                widthDp < COMPACT_WIDTH && heightDp >= COMPACT_HEIGHT -> MOBILE_PORTRAIT
                widthDp >= COMPACT_WIDTH && heightDp < COMPACT_HEIGHT -> MOBILE_LANDSCAPE
                widthDp < EXPANDED_WIDTH && heightDp < EXPANDED_HEIGHT -> TABLET_PORTRAIT
                widthDp in COMPACT_WIDTH..EXPANDED_WIDTH && heightDp >= EXPANDED_HEIGHT -> TABLET_PORTRAIT
                widthDp in EXPANDED_WIDTH..EXTRA_EXPANDED_WIDTH && heightDp in COMPACT_HEIGHT..EXPANDED_HEIGHT -> TABLET_LANDSCAPE
                widthDp >= EXTRA_EXPANDED_WIDTH -> DESKTOP
                else -> DESKTOP
            }
        }
    }
}

/**
 * Reactive composable returning the current [DeviceConfiguration] based on container dimensions.
 */
@Composable
fun currentDeviceConfiguration(): DeviceConfiguration {
    val windowInfo = LocalWindowInfo.current
    val density = LocalDensity.current
    val sizePx = windowInfo.containerSize
    val widthDp = with(density) { sizePx.width.toDp() }
    val heightDp = with(density) { sizePx.height.toDp() }
    return remember(widthDp, heightDp) { DeviceConfiguration.fromWindowInfo(widthDp, heightDp) }
}
