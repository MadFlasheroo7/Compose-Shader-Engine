package pro.jayeshseth.shaderengine.sample

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Job
import pro.jayeshseth.shaderengine.core.rememberShaderController
import pro.jayeshseth.shaderengine.modifiers.shaderPointerInput
import pro.jayeshseth.shaderengine.modifiers.shaderRenderEffect
import pro.jayeshseth.shaderengine.presets.ChromaticFerrofluidPreset
import pro.jayeshseth.shaderengine.presets.CyberpunkHologramPreset
import pro.jayeshseth.shaderengine.presets.FrostedPrismGlassPreset
import pro.jayeshseth.shaderengine.presets.HexagonalPrismLensPreset
import pro.jayeshseth.shaderengine.presets.LiquidGlassPreset
import pro.jayeshseth.shaderengine.presets.MagnifyingDomePreset
import pro.jayeshseth.shaderengine.presets.NightVisionPreset
import pro.jayeshseth.shaderengine.presets.RainyWindowPreset
import pro.jayeshseth.shaderengine.presets.ShockwaveRipplePreset
import pro.jayeshseth.shaderengine.presets.UnderwaterCausticsPreset
import pro.jayeshseth.shaderengine.sample.components.ExitFullscreenPill
import pro.jayeshseth.shaderengine.sample.components.FullscreenActionButton
import pro.jayeshseth.shaderengine.sample.components.PlatformFullscreenEffect
import pro.jayeshseth.shaderengine.sample.components.ShaderParamSpec
import pro.jayeshseth.shaderengine.sample.components.ShaderParamsCard
import pro.jayeshseth.shaderengine.sample.components.ShowcaseAdaptiveLayout
import pro.jayeshseth.shaderengine.sample.components.animateResetToDefaults
import pro.jayeshseth.shaderengine.sample.components.bindToUniforms
import pro.jayeshseth.shaderengine.sample.components.currentDeviceConfiguration
import pro.jayeshseth.shaderengine.sample.theme.SampleTheme
import pro.jayeshseth.shaderengine.sample.theme.ShaderEngineTheme
import pro.jayeshseth.shaderengine.sample.theme.sampleFilterChipBorder
import pro.jayeshseth.shaderengine.sample.theme.sampleFilterChipColors

private enum class LensPresetItem(
    val title: String,
    val shaderCode: String,
    val params: List<ShaderParamSpec>,
) {
    LIQUID_GLASS(
        title = "Liquid Glass",
        shaderCode = LiquidGlassPreset.SHADER,
        params = listOf(
            ShaderParamSpec("refraction", "Bevel Refraction", 1.0f, 0.2f..2.0f, decimals = 2),
            ShaderParamSpec("lensSize", "Pill Size", 0.30f, 0.15f..0.45f, decimals = 2),
            ShaderParamSpec("dispersion", "Edge Dispersion", 0.50f, 0.0f..1.0f, decimals = 2),
            ShaderParamSpec("uSpecularBoost", "Specular Glint", 1.20f, 1.0f..3.0f, decimals = 2),
        )
    ),
    UNDERWATER_CAUSTICS(
        title = "Underwater Caustics",
        shaderCode = UnderwaterCausticsPreset.SHADER,
        params = listOf(
            ShaderParamSpec("refraction", "Wave Refraction", 0.85f, 0.2f..2.0f, decimals = 2),
            ShaderParamSpec("causticIntensity", "Caustic Shimmer", 0.65f, 0.0f..1.0f, decimals = 2),
            ShaderParamSpec("waterTint", "Aqua Depth Tint", 0.35f, 0.0f..0.8f, decimals = 2),
        )
    ),
    FERROFLUID(
        title = "Ferrofluid Lens",
        shaderCode = ChromaticFerrofluidPreset.SHADER,
        params = listOf(
            ShaderParamSpec("dispersion", "Chromatic Dispersion", 0.80f, 0.0f..2.0f, decimals = 2),
            ShaderParamSpec("warpIntensity", "Fluid Turbulence", 1.00f, 0.0f..2.0f, decimals = 2),
            ShaderParamSpec("surfaceTension", "Surface Tension", 1.00f, 0.1f..2.0f, decimals = 2),
            ShaderParamSpec("uSpecularBoost", "Specular Boost", 1.50f, 0.5f..3.0f, decimals = 2),
        )
    ),
    PRISM_GLASS(
        title = "Prism Glass",
        shaderCode = FrostedPrismGlassPreset.SHADER,
        params = listOf(
            ShaderParamSpec("refraction", "Refraction", 0.65f, 0.0f..1.0f, decimals = 2),
            ShaderParamSpec("dispersion", "Prism Dispersion", 0.55f, 0.0f..1.0f, decimals = 2),
            ShaderParamSpec("roughness", "Surface Roughness", 0.35f, 0.0f..1.0f, decimals = 2),
            ShaderParamSpec("uSpecularBoost", "Specular Boost", 1.50f, 1.0f..2.5f, decimals = 2),
        )
    ),
    KINETIC_RIPPLE(
        title = "Kinetic Ripple",
        shaderCode = ShockwaveRipplePreset.SHADER,
        params = listOf(
            ShaderParamSpec("amplitude", "Ripple Amplitude", 0.65f, 0.0f..1.0f, decimals = 2),
            ShaderParamSpec("frequency", "Wave Frequency", 0.45f, 0.0f..1.0f, decimals = 2),
            ShaderParamSpec("dispersion", "Chromatic Split", 0.50f, 0.0f..1.0f, decimals = 2),
            ShaderParamSpec("uSpecularBoost", "Specular Boost", 1.50f, 1.0f..2.5f, decimals = 2),
        )
    ),
    CYBERPUNK_CRT(
        title = "Cyberpunk CRT",
        shaderCode = CyberpunkHologramPreset.SHADER,
        params = listOf(
            ShaderParamSpec("barrelWarp", "Barrel Curvature", 0.45f, 0.0f..1.0f, decimals = 2),
            ShaderParamSpec("scanlineDark", "Scanline Depth", 0.50f, 0.0f..1.0f, decimals = 2),
            ShaderParamSpec("glitchRate", "Glitch Rate", 0.25f, 0.0f..1.0f, decimals = 2),
            ShaderParamSpec("uSpecularBoost", "Screen Glare", 1.40f, 1.0f..2.5f, decimals = 2),
        )
    ),
    MAGNIFYING_DOME(
        title = "Magnifying Loupe",
        shaderCode = MagnifyingDomePreset.SHADER,
        params = listOf(
            ShaderParamSpec("p1", "Magnification Power", 1.65f, 1.2f..2.5f, decimals = 2),
            ShaderParamSpec("p2", "Dome Radius", 0.30f, 0.15f..0.45f, decimals = 2),
            ShaderParamSpec("p3", "Edge Dispersion", 0.02f, 0.0f..0.05f, decimals = 3),
        )
    ),
    RAINY_WINDOW(
        title = "Rainy Window",
        shaderCode = RainyWindowPreset.SHADER,
        params = listOf(
            ShaderParamSpec("p1", "Droplet Scale", 1.10f, 0.5f..2.0f, decimals = 2),
            ShaderParamSpec("p2", "Refraction Strength", 0.07f, 0.02f..0.15f, decimals = 3),
            ShaderParamSpec("p3", "Condensation Mist", 0.35f, 0.0f..1.0f, decimals = 2),
        )
    ),
    NIGHT_VISION(
        title = "Night Vision",
        shaderCode = NightVisionPreset.SHADER,
        params = listOf(
            ShaderParamSpec("p1", "Sensor Gain", 1.80f, 1.0f..3.0f, decimals = 2),
            ShaderParamSpec("p2", "Scintillation Noise", 0.15f, 0.05f..0.35f, decimals = 2),
            ShaderParamSpec("p3", "Optical Vignette", 0.55f, 0.2f..0.9f, decimals = 2),
        )
    ),
    HEXAGONAL_PRISM(
        title = "Hexagonal Prism",
        shaderCode = HexagonalPrismLensPreset.SHADER,
        params = listOf(
            ShaderParamSpec("hexScale", "Hex Cell Size", 42.0f, 16.0f..100.0f, decimals = 0),
            ShaderParamSpec("rotationPower", "Rotation Power", 1.00f, 0.0f..2.0f, decimals = 2),
            ShaderParamSpec("radius", "Influence Radius", 0.75f, 0.1f..1.5f, decimals = 2),
            ShaderParamSpec("uSpecularBoost", "Diamond Glint", 1.50f, 1.0f..2.5f, decimals = 2),
        )
    )
}

/**
 * Interactive Studio showcasing real-time optical lens post-processing filters
 * applied seamlessly over a live, clickable Compose UI tree.
 * Each lens preset maintains its own isolated parameter state.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContentSampleScreen(
    onBack: () -> Unit
) {
    ShaderEngineTheme(sampleTheme = SampleTheme.CONTENT) {
        val isWideScreen = currentDeviceConfiguration().isWideScreen
        var activePreset by remember { mutableStateOf(LensPresetItem.LIQUID_GLASS) }
        var isFullscreen by remember { mutableStateOf(false) }
        val coroutineScope = rememberCoroutineScope()
        var resetJob by remember { mutableStateOf<Job?>(null) }

        PlatformFullscreenEffect(
            isFullscreen = isFullscreen,
            onExitFullscreen = { isFullscreen = false }
        )

        // Isolated per-preset parameter state maps so each lens retains its own values
        val presetStates = remember {
            LensPresetItem.entries.associateWith { preset ->
                mutableStateMapOf<String, Float>().apply {
                    preset.params.forEach { put(it.key, it.defaultValue) }
                }
            }
        }
        val activeState = presetStates.getValue(activePreset)

        // Live interactive states inside the filtered UI
        var liveCounter by remember { mutableIntStateOf(42) }
        var switchState by remember { mutableStateOf(true) }

        val controller = rememberShaderController(activePreset.shaderCode)
        val currentController by rememberUpdatedState(controller)
        val currentPreset by rememberUpdatedState(activePreset)
        val currentState by rememberUpdatedState(activeState)

        val viewportContent = remember {
            movableContentOf<Boolean> { fullscreen ->
                val activeCtrl = currentController
                val preset = currentPreset
                val stateMap = currentState
                val shape = RoundedCornerShape(if (fullscreen) 0.dp else 24.dp)
                val frameModifier = if (fullscreen) {
                    Modifier.fillMaxSize()
                } else {
                    Modifier
                        .fillMaxSize()
                        .clip(shape)
                        .border(
                            width = 1.dp,
                            brush = Brush.linearGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
                                    Color.Transparent,
                                    MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)
                                )
                            ),
                            shape = shape
                        )
                }

                Box(modifier = frameModifier.background(Color(0xFF07090E))) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .shaderPointerInput(activeCtrl)
                            .shaderRenderEffect(activeCtrl) { _ ->
                                preset.params.bindToUniforms(this, stateMap)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val step = 36.dp.toPx()
                            val gridColor = Color(0xFF1E293B)
                            var x = 0f
                            while (x < size.width) {
                                drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1.5f)
                                x += step
                            }
                            var y = 0f
                            while (y < size.height) {
                                drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.5f)
                                y += step
                            }
                        }

                        // Live Interactive UI Card
                        InteractiveDashboardCard(
                            counter = liveCounter,
                            onIncrement = { liveCounter++ },
                            switchChecked = switchState,
                            onSwitchChange = { switchState = it }
                        )
                    }

                    if (fullscreen) {
                        ExitFullscreenPill(
                            onClick = { isFullscreen = false },
                            modifier = Modifier.align(Alignment.TopEnd)
                        )
                    }
                }
            }
        }

        if (isFullscreen) {
            Box(modifier = Modifier.fillMaxSize()) {
                viewportContent(true)
            }
            return@ShaderEngineTheme
        }

        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = "Content Shaders (Lens)",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Post-Processing Optical FX over Compose UI",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    },
                    actions = {
                        FullscreenActionButton(onClick = { isFullscreen = true })
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    )
                )
            }
        ) { innerPadding ->
            val layoutDirection = LocalLayoutDirection.current
            val bottomInset = innerPadding.calculateBottomPadding()
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        start = innerPadding.calculateStartPadding(layoutDirection),
                        top = innerPadding.calculateTopPadding(),
                        end = innerPadding.calculateEndPadding(layoutDirection)
                    )
                    .consumeWindowInsets(innerPadding)
            ) {
                ShowcaseAdaptiveLayout(
                    isWideScreen = isWideScreen,
                    previewContent = {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(bottom = if (isWideScreen) bottomInset else 0.dp)
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            viewportContent(false)
                        }
                    },
                    controlsContent = {
                        Column(modifier = Modifier.fillMaxSize()) {
                            // Preset Chips Carousel
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                LensPresetItem.entries.forEach { preset ->
                                    val isSelected = activePreset == preset
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = {
                                            resetJob?.cancel()
                                            activePreset = preset
                                        },
                                        label = { Text(preset.title) },
                                        colors = sampleFilterChipColors(),
                                        border = sampleFilterChipBorder(isSelected)
                                    )
                                }
                            }

                            // Real-Time Parameter Tuning Panel
                            ShaderParamsCard(
                                title = "Lens Parameters",
                                params = activePreset.params,
                                state = activeState,
                                onParamChange = { key, value ->
                                    resetJob?.cancel()
                                    activeState[key] = value
                                },
                                onResetClick = {
                                    resetJob?.cancel()
                                    resetJob = coroutineScope.animateResetToDefaults(activePreset.params, activeState)
                                },
                                modifier = Modifier.weight(1f),
                                bottomContentPadding = bottomInset
                            )
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun InteractiveDashboardCard(
    counter: Int,
    onIncrement: () -> Unit,
    switchChecked: Boolean,
    onSwitchChange: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth(0.9f)
            .padding(12.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            Brush.linearGradient(
                listOf(
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                    MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f)
                )
            )
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Live Compose Surface",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Click or drag over card",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primary,
                                    MaterialTheme.colorScheme.secondary
                                )
                            )
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.4f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("FX", fontWeight = FontWeight.Black, color = Color.White)
                }
            }

            // Interactive Switch Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .border(0.5.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "High Fidelity Sampling",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Switch(
                    checked = switchChecked,
                    onCheckedChange = onSwitchChange,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                        checkedTrackColor = MaterialTheme.colorScheme.primary
                    )
                )
            }

            // Interactive Button Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Touch Events",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "$counter Hits",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Button(
                    onClick = onIncrement,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Click Me", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Preview
@Composable
private fun ContentSampleScreenPreview() {
    ShaderEngineTheme {
        Surface {
            ContentSampleScreen(onBack = {})
        }
    }
}

@Preview
@Composable
private fun InteractiveDashboardCardPreview() {
    ShaderEngineTheme(sampleTheme = SampleTheme.CONTENT) {
        InteractiveDashboardCard(
            counter = 7,
            onIncrement = {},
            switchChecked = true,
            onSwitchChange = {}
        )
    }
}
