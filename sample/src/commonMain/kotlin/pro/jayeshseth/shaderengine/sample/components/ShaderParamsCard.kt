package pro.jayeshseth.shaderengine.sample.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import pro.jayeshseth.shaderengine.core.UniformBuffer
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Metadata describing a single tunable shader uniform slider.
 */
data class ShaderParamSpec(
    val key: String,
    val label: String,
    val defaultValue: Float,
    val valueRange: ClosedFloatingPointRange<Float>,
    val uniformNames: List<String> = listOf(key),
    val uniformScale: Float = 1f,
    val suffix: String = "",
    val decimals: Int = 2,
)

/**
 * Binds every [ShaderParamSpec] in this list from [state] into the [UniformBuffer].
 */
fun List<ShaderParamSpec>.bindToUniforms(
    buffer: UniformBuffer,
    state: Map<String, Float>,
) {
    forEach { spec ->
        val rawValue = state[spec.key] ?: spec.defaultValue
        val uniformValue = rawValue * spec.uniformScale
        spec.uniformNames.forEach { uniformName ->
            buffer.float(uniformName, uniformValue)
        }
    }
}

/**
 * Animates all parameters in [params] back to their default values concurrently.
 */
fun CoroutineScope.animateResetToDefaults(
    params: List<ShaderParamSpec>,
    state: SnapshotStateMap<String, Float>,
): Job = launch {
    params.forEach { spec ->
        val startVal = state[spec.key] ?: spec.defaultValue
        if (startVal != spec.defaultValue) {
            launch {
                Animatable(startVal).animateTo(
                    targetValue = spec.defaultValue,
                    animationSpec = tween(
                        durationMillis = 350,
                        easing = FastOutSlowInEasing
                    )
                ) {
                    state[spec.key] = value
                }
            }
        }
    }
}

private fun formatParamValue(value: Float, decimals: Int, suffix: String = ""): String {
    if (decimals <= 0) return "${value.roundToInt()}$suffix"
    var factor = 1
    repeat(decimals) { factor *= 10 }
    val scaled = (value * factor).roundToInt()
    val intPart = scaled / factor
    val fracPart = abs(scaled % factor).toString().padStart(decimals, '0')
    return "$intPart.$fracPart$suffix"
}

/**
 * Scrollable parameter tuning card with an animated Reset action.
 */
@Composable
fun ShaderParamsCard(
    title: String,
    params: List<ShaderParamSpec>,
    state: SnapshotStateMap<String, Float>,
    onParamChange: (key: String, value: Float) -> Unit,
    onResetClick: () -> Unit,
    modifier: Modifier = Modifier,
    bottomContentPadding: Dp = 0.dp,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 8.dp + bottomContentPadding)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                shape = RoundedCornerShape(20.dp)
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Reset",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onResetClick)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            params.forEach { spec ->
                val currentValue = state[spec.key] ?: spec.defaultValue
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(spec.label, style = MaterialTheme.typography.bodySmall)
                    Text(
                        text = formatParamValue(currentValue, spec.decimals, spec.suffix),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Slider(
                    value = currentValue,
                    onValueChange = { onParamChange(spec.key, it) },
                    valueRange = spec.valueRange,
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary,
                        inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                )
            }
        }
    }
}
