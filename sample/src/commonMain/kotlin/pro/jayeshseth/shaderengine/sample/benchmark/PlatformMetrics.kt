package pro.jayeshseth.shaderengine.sample.benchmark

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable

@Immutable
data class PlatformMetrics(
    val cpuPercent: Float?,
    val ramUsedMb: Float,
    val ramTotalMb: Float,
    val batteryDrainMa: Float?
)

/**
 * Platform-specific composable sampling hardware and system metrics periodically.
 */
@Composable
expect fun rememberPlatformMetrics(): PlatformMetrics
