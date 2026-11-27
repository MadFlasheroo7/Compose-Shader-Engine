package pro.jayeshseth.shaderengine.sample.benchmark

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import kotlinx.coroutines.isActive

/**
 * Reactive collector that tracks Compose frame rendering rate and correlates it with platform metrics.
 */
@Composable
fun rememberTelemetrySnapshot(): State<TelemetrySnapshot> {
    val platformMetrics = rememberPlatformMetrics()
    val currentPlatformMetrics by rememberUpdatedState(platformMetrics)
    val snapshotState = remember { mutableStateOf(TelemetrySnapshot()) }

    var lastNanos by remember { mutableStateOf(0L) }
    val frameTimes = remember { mutableListOf<Float>() }
    var fpsHistory by remember { mutableStateOf(listOf<Float>()) }
    var cpuHistory by remember { mutableStateOf(listOf<Float>()) }
    var ramHistory by remember { mutableStateOf(listOf<Float>()) }

    LaunchedEffect(Unit) {
        var lastCalcTime = 0L
        while (isActive) {
            withFrameNanos { nowNanos ->
                if (lastNanos > 0L) {
                    val frameDurationMs = (nowNanos - lastNanos) / 1_000_000f
                    frameTimes.add(frameDurationMs)
                }
                lastNanos = nowNanos

                if (nowNanos - lastCalcTime >= 500_000_000L) { // 500ms sample window
                    if (frameTimes.isNotEmpty()) {
                        val avgFrameTime = frameTimes.average().toFloat()
                        val calculatedFps = (1000f / avgFrameTime.coerceAtLeast(1f)).coerceIn(1f, 240f)
                        val gpuBudget = ((avgFrameTime / 16.667f) * 100f).coerceAtLeast(0f)

                        val metrics = currentPlatformMetrics
                        fpsHistory = (fpsHistory + calculatedFps).takeLast(25)
                        metrics.cpuPercent?.let { cpu ->
                            cpuHistory = (cpuHistory + cpu).takeLast(25)
                        }
                        ramHistory = (ramHistory + metrics.ramUsedMb).takeLast(25)

                        snapshotState.value = TelemetrySnapshot(
                            fps = calculatedFps,
                            frameTimeMs = avgFrameTime,
                            cpuPercent = metrics.cpuPercent,
                            ramUsedMb = metrics.ramUsedMb,
                            ramTotalMb = metrics.ramTotalMb,
                            gpuBudgetPercent = gpuBudget,
                            batteryDrainMa = metrics.batteryDrainMa,
                            fpsHistory = fpsHistory,
                            cpuHistory = cpuHistory,
                            ramHistory = ramHistory
                        )
                        frameTimes.clear()
                    }
                    lastCalcTime = nowNanos
                }
            }
        }
    }

    return snapshotState
}
