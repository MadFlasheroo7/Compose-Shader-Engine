package pro.jayeshseth.shaderengine.sample.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pro.jayeshseth.shaderengine.sample.benchmark.TelemetrySnapshot
import pro.jayeshseth.shaderengine.sample.theme.ShaderEngineTheme
import kotlin.math.roundToInt

@Composable
fun BenchmarkPanel(
    telemetry: TelemetrySnapshot,
    modifier: Modifier = Modifier,
    bottomContentPadding: Dp = 0.dp
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(
                start = 16.dp,
                top = 16.dp,
                end = 16.dp,
                bottom = 16.dp + bottomContentPadding
            ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Section Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp)
            ) {
                Text(
                    text = "Hardware Telemetry",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Live diagnostics & frame performance",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Live Pulse Pill
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF10B981).copy(alpha = 0.15f))
                    .border(0.5.dp, Color(0xFF10B981).copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF10B981))
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "ACTIVE",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF10B981)
                    )
                }
            }
        }

        // 1. FPS & Frame Duration Card with Sparkline
        MetricCard(
            title = "Rendering Rate & Latency",
            icon = Icons.Rounded.Speed,
            primaryValue = "${telemetry.fps.roundToInt()} FPS",
            secondaryValue = "${((telemetry.frameTimeMs * 10).roundToInt() / 10f)} ms",
            statusColor = if (telemetry.fps >= 55f) Color(0xFF10B981) else if (telemetry.fps >= 30f) Color(0xFFF59E0B) else Color(0xFFEF4444)
        ) {
            SparklineGraph(
                data = telemetry.fpsHistory,
                minBound = 0f,
                maxBound = 120f,
                lineColor = MaterialTheme.colorScheme.primary,
                fillColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            )
        }

        // 2. CPU Load Card
        MetricCard(
            title = "Process CPU Utilization",
            icon = Icons.Rounded.Memory,
            primaryValue = telemetry.cpuPercent?.let { "${((it * 10).roundToInt() / 10f)}%" } ?: "N/A",
            secondaryValue = if (telemetry.cpuPercent != null) "Per-Process Load" else "Sensor Restricted",
            statusColor = telemetry.cpuPercent?.let {
                if (it < 40f) Color(0xFF10B981) else if (it < 75f) Color(0xFFF59E0B) else Color(0xFFEF4444)
            } ?: Color(0xFF94A3B8)
        ) {
            if (telemetry.cpuPercent != null && telemetry.cpuHistory.isNotEmpty()) {
                SparklineGraph(
                    data = telemetry.cpuHistory,
                    minBound = 0f,
                    maxBound = 100f,
                    lineColor = Color(0xFF38BDF8),
                    fillColor = Color(0xFF38BDF8).copy(alpha = 0.2f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                )
            } else {
                Text(
                    text = "App-level CPU time unavailable on current platform.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        }

        // 3. Memory (JVM Heap + Native Skia)
        MetricCard(
            title = "Memory Allocation (Heap + Native)",
            icon = Icons.Rounded.Storage,
            primaryValue = "${telemetry.ramUsedMb.roundToInt()} MB",
            secondaryValue = if (telemetry.ramTotalMb > 0f) "/ ${telemetry.ramTotalMb.roundToInt()} MB Limit" else "",
            statusColor = Color(0xFF38BDF8)
        ) {
            SparklineGraph(
                data = telemetry.ramHistory,
                minBound = 0f,
                maxBound = if (telemetry.ramTotalMb > 0f) telemetry.ramTotalMb else 256f,
                lineColor = Color(0xFFF472B6),
                fillColor = Color(0xFFF472B6).copy(alpha = 0.2f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            )
        }

        // 4. GPU Frame Budget & Battery Side-by-Side
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // GPU Budget
            CompactMetricCard(
                title = "Frame Budget",
                value = "${telemetry.gpuBudgetPercent.roundToInt()}%",
                subtitle = if (telemetry.gpuBudgetPercent <= 100f) "In Budget" else "Over Budget",
                color = if (telemetry.gpuBudgetPercent <= 100f) Color(0xFF10B981) else Color(0xFFEF4444),
                modifier = Modifier.weight(1f)
            ) {
                LinearProgressIndicator(
                    progress = { (telemetry.gpuBudgetPercent / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = if (telemetry.gpuBudgetPercent <= 100f) Color(0xFF10B981) else Color(0xFFEF4444),
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }

            // Battery Current
            CompactMetricCard(
                title = "Battery Drain",
                value = telemetry.batteryDrainMa?.let { "${it.roundToInt()} mA" } ?: "N/A",
                subtitle = if (telemetry.batteryDrainMa != null) "Current Draw" else "No Fuel Gauge",
                color = if (telemetry.batteryDrainMa != null) Color(0xFFF59E0B) else Color(0xFF94A3B8),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun MetricCard(
    title: String,
    icon: ImageVector,
    primaryValue: String,
    secondaryValue: String,
    statusColor: Color,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(
                        statusColor.copy(alpha = 0.4f),
                        Color.Transparent,
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f)
                    )
                ),
                shape = RoundedCornerShape(20.dp)
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = statusColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = primaryValue,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        color = statusColor,
                        maxLines = 1,
                        softWrap = false
                    )
                    if (secondaryValue.isNotBlank()) {
                        Text(
                            text = secondaryValue,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            content()
        }
    }
}

@Composable
private fun CompactMetricCard(
    title: String,
    value: String,
    subtitle: String,
    color: Color,
    modifier: Modifier = Modifier,
    extraContent: (@Composable () -> Unit)? = null
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .border(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                RoundedCornerShape(16.dp)
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black,
                color = color,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (extraContent != null) {
                Spacer(modifier = Modifier.height(4.dp))
                extraContent()
            }
        }
    }
}

@Composable
fun SparklineGraph(
    data: List<Float>,
    minBound: Float,
    maxBound: Float,
    lineColor: Color,
    fillColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        if (data.size < 2) return@Canvas

        val w = size.width
        val h = size.height
        val stepX = w / (data.size - 1).coerceAtLeast(1)

        val range = (maxBound - minBound).coerceAtLeast(1f)

        val points = data.mapIndexed { index, value ->
            val normalizedY = ((value - minBound) / range).coerceIn(0f, 1f)
            val x = index * stepX
            val y = h - (normalizedY * h)
            androidx.compose.ui.geometry.Offset(x, y)
        }

        // Draw fill under line
        val fillPath = Path().apply {
            moveTo(0f, h)
            points.forEach { lineTo(it.x, it.y) }
            lineTo(w, h)
            close()
        }
        drawPath(fillPath, brush = Brush.verticalGradient(listOf(fillColor, Color.Transparent)))

        // Draw stroke line
        val strokePath = Path().apply {
            moveTo(points.first().x, points.first().y)
            for (i in 1 until points.size) {
                lineTo(points[i].x, points[i].y)
            }
        }
        drawPath(strokePath, color = lineColor, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
    }
}

@Preview
@Composable
private fun BenchmarkPanelPreview() {
    ShaderEngineTheme {
        Surface {
            BenchmarkPanel(
                telemetry = TelemetrySnapshot(
                    fps = 60f,
                    frameTimeMs = 16.6f,
                    cpuPercent = 25f,
                    ramUsedMb = 180f,
                    ramTotalMb = 512f,
                    gpuBudgetPercent = 45f,
                    batteryDrainMa = null
                )
            )
        }
    }
}

@Preview
@Composable
private fun MetricCardPreview() {
    ShaderEngineTheme {
        MetricCard(
            title = "FPS & Frame Time",
            icon = Icons.Rounded.Speed,
            primaryValue = "60 FPS",
            secondaryValue = "16.6 ms/frame",
            statusColor = Color(0xFF10B981),
            content = {}
        )
    }
}

@Preview
@Composable
private fun CompactMetricCardPreview() {
    ShaderEngineTheme {
        CompactMetricCard(
            title = "RAM",
            value = "180 MB",
            subtitle = "Heap footprint",
            color = Color(0xFF38BDF8)
        )
    }
}

@Preview
@Composable
private fun SparklineGraphPreview() {
    ShaderEngineTheme {
        SparklineGraph(
            data = listOf(30f, 45f, 60f, 55f, 58f, 60f),
            minBound = 0f,
            maxBound = 60f,
            lineColor = Color(0xFF10B981),
            fillColor = Color(0x3310B981),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        )
    }
}
