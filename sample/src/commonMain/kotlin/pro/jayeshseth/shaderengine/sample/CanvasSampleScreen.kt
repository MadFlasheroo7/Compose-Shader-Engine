package pro.jayeshseth.shaderengine.sample

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Job
import pro.jayeshseth.shaderengine.core.rememberShaderController
import pro.jayeshseth.shaderengine.modifiers.shaderCanvas
import pro.jayeshseth.shaderengine.modifiers.shaderPointerInput
import pro.jayeshseth.shaderengine.sample.components.ExitFullscreenPill
import pro.jayeshseth.shaderengine.sample.components.FullscreenActionButton
import pro.jayeshseth.shaderengine.sample.components.PlatformFullscreenEffect
import pro.jayeshseth.shaderengine.sample.components.ShaderParamSpec
import pro.jayeshseth.shaderengine.sample.components.ShaderParamsCard
import pro.jayeshseth.shaderengine.sample.components.ShowcaseAdaptiveLayout
import pro.jayeshseth.shaderengine.sample.components.animateResetToDefaults
import pro.jayeshseth.shaderengine.sample.components.bindToUniforms
import pro.jayeshseth.shaderengine.sample.components.currentDeviceConfiguration
import pro.jayeshseth.shaderengine.sample.presets.CosmicNebulaPreset
import pro.jayeshseth.shaderengine.sample.presets.InterstellarPreset
import pro.jayeshseth.shaderengine.sample.presets.RaymarchedCorePreset
import pro.jayeshseth.shaderengine.sample.theme.SampleTheme
import pro.jayeshseth.shaderengine.sample.theme.ShaderEngineTheme
import pro.jayeshseth.shaderengine.sample.theme.sampleFilterChipBorder
import pro.jayeshseth.shaderengine.sample.theme.sampleFilterChipColors

private enum class CanvasPresetItem(
    val title: String,
    val shaderCode: String,
    val params: List<ShaderParamSpec>,
) {
    QUANTUM_CORE(
        title = "Quantum Core 3D",
        shaderCode = RaymarchedCorePreset.SHADER,
        params = listOf(
            ShaderParamSpec("speed", "Animation Speed", 1.0f, 0.1f..3.0f, suffix = "x", decimals = 1),
            ShaderParamSpec("complexity", "Complexity", 1.0f, 0.2f..2.5f, decimals = 1),
            ShaderParamSpec("glow", "Specular / Glow", 1.2f, 0.2f..3.0f, listOf("glow", "uSpecularBoost"), decimals = 1),
        )
    ),
    COSMIC_NEBULA(
        title = "Cosmic Nebula",
        shaderCode = CosmicNebulaPreset.SHADER,
        params = listOf(
            ShaderParamSpec("speed", "Animation Speed", 1.0f, 0.1f..3.0f, suffix = "x", decimals = 1),
            ShaderParamSpec("turbulence", "Turbulence", 1.0f, 0.2f..2.5f, decimals = 1),
            ShaderParamSpec("vortex", "Vortex Pull", 1.2f, 0.2f..3.0f, listOf("vortex", "uSpecularBoost"), decimals = 1),
        )
    ),
    INTERSTELLAR(
        title = "Interstellar",
        shaderCode = InterstellarPreset.SHADER,
        params = listOf(
            ShaderParamSpec("speed", "Warp Speed", 0.01f, 0.0f..0.10f, suffix = "x", decimals = 3),
            ShaderParamSpec("zoom", "Zoom", 0.80f, 0.30f..2.00f, decimals = 2),
            ShaderParamSpec("brightness", "Brightness", 0.0015f, 0.0005f..0.005f, decimals = 4),
            ShaderParamSpec("saturation", "Saturation", 0.85f, 0.0f..1.50f, decimals = 2),
            ShaderParamSpec("formuparam", "Form Param", 0.53f, 0.35f..0.75f, decimals = 2),
            ShaderParamSpec("stepsize", "Step Size", 0.10f, 0.05f..0.30f, decimals = 2),
            ShaderParamSpec("tile", "Tile Density", 0.85f, 0.40f..1.50f, decimals = 2),
            ShaderParamSpec("darkmatter", "Dark Matter", 0.30f, 0.0f..1.00f, decimals = 2),
            ShaderParamSpec("distfading", "Distance Fading", 0.73f, 0.40f..0.95f, decimals = 2),
        )
    )
}

/**
 * Interactive Studio showcasing generative & procedural fragment shaders:
 * - 3D Signed Distance Field (SDF) sphere tracing
 * - Multi-octave domain warping fluids
 * - Volumetric starfield raymarching (Interstellar)
 * - Dynamic touch and cursor vortex physics
 * - Isolated per-shader real-time parameter tuning
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CanvasSampleScreen(
    onBack: () -> Unit
) {
    ShaderEngineTheme(sampleTheme = SampleTheme.CANVAS) {
        val isWideScreen = currentDeviceConfiguration().isWideScreen
        var activePreset by remember { mutableStateOf(CanvasPresetItem.QUANTUM_CORE) }
        var isFullscreen by remember { mutableStateOf(false) }
        val coroutineScope = rememberCoroutineScope()
        var resetJob by remember { mutableStateOf<Job?>(null) }

        PlatformFullscreenEffect(
            isFullscreen = isFullscreen,
            onExitFullscreen = { isFullscreen = false }
        )

        // Each shader owns its own isolated parameter state map so values never bleed across presets
        val presetStates = remember {
            CanvasPresetItem.entries.associateWith { preset ->
                mutableStateMapOf<String, Float>().apply {
                    preset.params.forEach { put(it.key, it.defaultValue) }
                }
            }
        }
        val activeState = presetStates.getValue(activePreset)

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
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                                    Color.Transparent,
                                    MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)
                                )
                            ),
                            shape = shape
                        )
                }

                Box(
                    modifier = frameModifier
                        .background(Color.Black)
                        .shaderPointerInput(activeCtrl)
                        .shaderCanvas(activeCtrl) { _ ->
                            preset.params.bindToUniforms(this, stateMap)
                        }
                ) {
                    if (!fullscreen) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.Black.copy(alpha = 0.65f))
                                .border(0.5.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Touch or drag to manipulate vortex",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.White.copy(alpha = 0.92f)
                                )
                            }
                        }
                    } else {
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
                                text = "Canvas Shaders",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Procedural & Generative Math FX",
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
                    portraitPreviewWeight = 0.60f,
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
                                CanvasPresetItem.entries.forEach { preset ->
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
                                title = "Shader Parameters",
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

@Preview
@Composable
private fun CanvasSampleScreenPreview() {
    ShaderEngineTheme {
        Surface {
            CanvasSampleScreen(onBack = {})
        }
    }
}
