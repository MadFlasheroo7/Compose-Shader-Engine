package pro.jayeshseth.shaderengine.sample.benchmark

import android.content.Context
import android.os.BatteryManager
import android.os.Debug
import android.os.Process
import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.math.abs

@Composable
actual fun rememberPlatformMetrics(): PlatformMetrics {
    val context = LocalContext.current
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

    LaunchedEffect(context) {
        var prevCpuTime = Process.getElapsedCpuTime()
        var prevTime = SystemClock.elapsedRealtime()
        val numCores = Runtime.getRuntime().availableProcessors().coerceAtLeast(1)
        val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager

        while (isActive) {
            delay(500)
            val currentCpuTime = Process.getElapsedCpuTime()
            val currentTime = SystemClock.elapsedRealtime()

            val deltaCpu = currentCpuTime - prevCpuTime
            val deltaTime = currentTime - prevTime

            val cpu = if (deltaTime > 0) {
                ((deltaCpu.toFloat() / (deltaTime * numCores)) * 100f).coerceIn(0f, 100f)
            } else null

            prevCpuTime = currentCpuTime
            prevTime = currentTime

            val runtime = Runtime.getRuntime()
            val heapUsed = (runtime.totalMemory() - runtime.freeMemory()).toFloat() / (1024 * 1024)
            val nativeUsed = Debug.getNativeHeapAllocatedSize().toFloat() / (1024 * 1024)
            val totalUsedMb = heapUsed + nativeUsed
            val maxRamMb = runtime.maxMemory().toFloat() / (1024 * 1024)

            val rawCurrentUa = batteryManager?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW) ?: 0
            val batteryMa = if (rawCurrentUa != 0 && rawCurrentUa != Int.MIN_VALUE && rawCurrentUa != Int.MAX_VALUE) {
                abs(rawCurrentUa).toFloat() / 1000f
            } else null

            metrics = PlatformMetrics(
                cpuPercent = cpu,
                ramUsedMb = totalUsedMb,
                ramTotalMb = maxRamMb,
                batteryDrainMa = batteryMa
            )
        }
    }

    return metrics
}
