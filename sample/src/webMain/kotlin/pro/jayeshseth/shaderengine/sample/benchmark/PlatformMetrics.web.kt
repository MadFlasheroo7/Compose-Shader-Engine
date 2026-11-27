package pro.jayeshseth.shaderengine.sample.benchmark

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

@Composable
actual fun rememberPlatformMetrics(): PlatformMetrics {
    return remember {
        PlatformMetrics(
            cpuPercent = null,
            ramUsedMb = 0f,
            ramTotalMb = 0f,
            batteryDrainMa = null
        )
    }
}
