package pro.jayeshseth.shaderengine.sample.benchmark

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import java.lang.management.ManagementFactory
import com.sun.management.OperatingSystemMXBean

@Composable
actual fun rememberPlatformMetrics(): PlatformMetrics {
    var metrics by remember {
        mutableStateOf(
            PlatformMetrics(
                cpuPercent = null,
                ramUsedMb = 0f,
                ramTotalMb = 0f,
                batteryDrainMa = null
            )
        )
    }

    LaunchedEffect(Unit) {
        val osBean = try {
            ManagementFactory.getOperatingSystemMXBean() as? OperatingSystemMXBean
        } catch (_: Throwable) {
            null
        }

        while (isActive) {
            delay(500)
            val cpuLoad = osBean?.processCpuLoad?.toFloat()
            val cpu = if (cpuLoad != null && cpuLoad >= 0f) {
                (cpuLoad * 100f).coerceIn(0f, 100f)
            } else null

            val runtime = Runtime.getRuntime()
            val usedMb = (runtime.totalMemory() - runtime.freeMemory()).toFloat() / (1024 * 1024)
            val totalMb = runtime.maxMemory().toFloat() / (1024 * 1024)

            metrics = PlatformMetrics(
                cpuPercent = cpu,
                ramUsedMb = usedMb,
                ramTotalMb = totalMb,
                batteryDrainMa = null // Desktop has no standard battery fuel gauge
            )
        }
    }

    return metrics
}
