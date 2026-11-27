package pro.jayeshseth.shaderengine.sample.benchmark

import androidx.compose.runtime.Immutable

/**
 * Snapshot of real-time hardware telemetry and rendering performance.
 *
 * @param fps Current rendering frames per second.
 * @param frameTimeMs Average render duration per frame in milliseconds.
 * @param cpuPercent App CPU utilization percentage, or null if restricted/unsupported.
 * @param ramUsedMb Total allocated memory (JVM heap + native Skia allocations) in MB.
 * @param ramTotalMb Maximum memory headroom in MB.
 * @param gpuBudgetPercent Frame budget usage percentage (relative to 16.6ms / 60Hz or 8.3ms / 120Hz).
 * @param batteryDrainMa Instantaneous current drain in mA (Android BatteryManager), or null if absent/unsupported.
 * @param fpsHistory Recent rolling history of FPS samples for sparkline charts.
 * @param cpuHistory Recent rolling history of CPU samples for sparkline charts.
 * @param ramHistory Recent rolling history of RAM samples for sparkline charts.
 */
@Immutable
data class TelemetrySnapshot(
    val fps: Float = 60f,
    val frameTimeMs: Float = 16.6f,
    val cpuPercent: Float? = null,
    val ramUsedMb: Float = 0f,
    val ramTotalMb: Float = 0f,
    val gpuBudgetPercent: Float = 0f,
    val batteryDrainMa: Float? = null,
    val fpsHistory: List<Float> = emptyList(),
    val cpuHistory: List<Float> = emptyList(),
    val ramHistory: List<Float> = emptyList()
)
