package pro.jayeshseth.shaderengine.sample.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableChipColors
import androidx.compose.material3.Shapes
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

val CardSurfaceColor = Color(0xFF212121)

enum class SampleTheme(
    val primary: Color,
    val onPrimary: Color,
    val secondary: Color,
    val cardGradientColors: List<Color>,
) {
    TRANSITION(
        primary = Color(0xFF00E5FF),
        onPrimary = Color(0xFF002026),
        secondary = Color(0xFF38BDF8),
        cardGradientColors = listOf(Color(0xFF004D61), Color(0xFF00838F), Color(0xFF00E5FF)),
    ),
    CANVAS(
        primary = Color(0xFF00E676),
        onPrimary = Color(0xFF00210E),
        secondary = Color(0xFF34D399),
        cardGradientColors = listOf(Color(0xFF003D1F), Color(0xFF00A152), Color(0xFF00E676)),
    ),
    CONTENT(
        primary = Color(0xFFFF5C78),
        onPrimary = Color.White,
        secondary = Color(0xFFFF5252),
        cardGradientColors = listOf(Color(0xFF5C0018), Color(0xFFB71C1C), Color(0xFFFF1744)),
    );

    val primaryContainer: Color
        get() = primary.copy(alpha = 0.2f).compositeOver(CardSurfaceColor)
}

val LocalSampleTheme = staticCompositionLocalOf<SampleTheme?> { null }

val ShaderDarkColors = darkColorScheme(
    primary = Color(0xFF818CF8),
    onPrimary = Color(0xFF0F172A),
    primaryContainer = Color.DarkGray,
    onPrimaryContainer = Color(0xFFE0E7FF),
    secondary = Color(0xFF38BDF8),
    onSecondary = Color(0xFF0C4A6E),
    secondaryContainer = Color(0xFF0369A1),
    onSecondaryContainer = Color(0xFFE0F2FE),
    tertiary = Color(0xFFF472B6),
    onTertiary = Color(0xFF831843),
    tertiaryContainer = Color(0xFF9D174D),
    onTertiaryContainer = Color(0xFFFCE7F3),
    background = Color(0xFF07090E),
    onBackground = Color(0xFFF1F5F9),
    surface = CardSurfaceColor,
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF2C2C2C),
    onSurfaceVariant = Color(0xFF94A3B8),
    surfaceContainerLowest = Color(0xFF141414),
    surfaceContainerLow = Color(0xFF1B1B1B),
    surfaceContainer = CardSurfaceColor,
    surfaceContainerHigh = CardSurfaceColor,
    surfaceContainerHighest = Color(0xFF2E2E2E),
    outline = Color(0xFF3A3A3A),
    outlineVariant = Color(0xFF2E2E2E)
)

val ShaderEngineBackgroundBrush = Brush.linearGradient(
    colors = listOf(
        Color.DarkGray,
        Color.Black,
        Color.DarkGray
    )
)

val ShaderEngineShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun sampleFilterChipColors(): SelectableChipColors = FilterChipDefaults.filterChipColors(
    containerColor = MaterialTheme.colorScheme.surfaceContainer,
    labelColor = Color.White,
    selectedContainerColor = MaterialTheme.colorScheme.primary,
    selectedLabelColor = MaterialTheme.colorScheme.surfaceContainer,
    selectedLeadingIconColor = MaterialTheme.colorScheme.surfaceContainer,
)

@Composable
fun sampleFilterChipBorder(selected: Boolean): BorderStroke? = if (selected) {
    null
} else {
    FilterChipDefaults.filterChipBorder(
        enabled = true,
        selected = false,
        borderColor = MaterialTheme.colorScheme.outline,
        borderWidth = 1.dp,
    )
}

@Composable
fun ShaderEngineTheme(
    sampleTheme: SampleTheme? = null,
    content: @Composable () -> Unit
) {
    val colorScheme = if (sampleTheme == null) {
        ShaderDarkColors
    } else {
        ShaderDarkColors.copy(
            primary = sampleTheme.primary,
            onPrimary = sampleTheme.onPrimary,
            primaryContainer = sampleTheme.primaryContainer,
            onPrimaryContainer = sampleTheme.primary,
            secondary = sampleTheme.secondary,
        )
    }

    CompositionLocalProvider(LocalSampleTheme provides sampleTheme) {
        MaterialTheme(
            colorScheme = colorScheme,
            shapes = ShaderEngineShapes,
            content = content
        )
    }
}

@Preview
@Composable
private fun ShaderEngineThemePreview() {
    ShaderEngineTheme {
        Surface {
            Text("Shader Engine Theme Preview", modifier = Modifier.padding(16.dp))
        }
    }
}
