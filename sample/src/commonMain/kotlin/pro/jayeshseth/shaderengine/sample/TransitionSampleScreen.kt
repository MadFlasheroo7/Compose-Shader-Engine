package pro.jayeshseth.shaderengine.sample

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import shaderengine.sample.generated.resources.Res
import shaderengine.sample.generated.resources.compose_multiplatform
import pro.jayeshseth.shaderengine.sample.benchmark.rememberTelemetrySnapshot
import pro.jayeshseth.shaderengine.sample.components.BenchmarkPanel
import pro.jayeshseth.shaderengine.sample.components.ConfigPanel
import pro.jayeshseth.shaderengine.sample.components.ShowcaseAdaptiveLayout
import pro.jayeshseth.shaderengine.sample.components.currentDeviceConfiguration
import pro.jayeshseth.shaderengine.sample.theme.SampleTheme
import pro.jayeshseth.shaderengine.sample.theme.ShaderEngineTheme
import pro.jayeshseth.shaderengine.transitions.CanvasTransitionLayout
import pro.jayeshseth.shaderengine.transitions.CanvasTransitions
import pro.jayeshseth.shaderengine.transitions.ShaderTransitionLayout
import pro.jayeshseth.shaderengine.transitions.ShaderTransitions
import pro.jayeshseth.shaderengine.transitions.rememberTransitionState
import pro.jayeshseth.shaderengine.transitions.transitionDraggable
import kotlin.math.abs
import kotlin.math.roundToInt

private enum class TransitionTypeTab {
    SHADER,
    CANVAS;

    fun label(): String = when (this) {
        SHADER -> "Shader (${ShaderTransitions.all.size})"
        CANVAS -> "Canvas (${CanvasTransitions.all.size})"
    }
}

private enum class ShowcaseTab(val label: String) {
    CONFIG("Config"),
    BENCHMARK("Benchmark")
}

/**
 * Modern Showcase screen featuring:
 * - Adaptive layout (Portrait weighted split vs Landscape 55%/45% split)
 * - Category switcher & transition dropdown selector in header
 * - Viewport with live "FPS • frame time" badge overlay
 * - Config tab with playback controls, speed presets, duration slider, and direction toggle
 * - Benchmark tab with real-time CPU, RAM, GPU budget, Battery telemetry & sparkline charts
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransitionSampleScreen(
    onBack: () -> Unit
) {
    ShaderEngineTheme(sampleTheme = SampleTheme.TRANSITION) {
        val deviceConfig = currentDeviceConfiguration()
        val isWideScreen = deviceConfig.isWideScreen

        // Category and transition selection
        var selectedCategory by remember { mutableStateOf(TransitionTypeTab.SHADER) }
        var activeShaderTransition by remember { mutableStateOf(ShaderTransitions.WaterDroplets) }
        var activeCanvasTransition by remember { mutableStateOf(CanvasTransitions.DiamondGrid) }
        var isDropdownOpen by remember { mutableStateOf(false) }

        // Showcase active tab
        var activeShowcaseTab by remember { mutableStateOf(ShowcaseTab.CONFIG) }

        // Playback, appearance, and gesture drag state
        var isAutoPlaying by remember { mutableStateOf(false) }
        var durationMs by remember { mutableIntStateOf(1500) }
        var showBorder by remember { mutableStateOf(false) }
        var showBackground by remember { mutableStateOf(false) }
        var dragEnabled by remember { mutableStateOf(true) }
        var dragOrientation by remember { mutableStateOf(Orientation.Horizontal) }
        var reverseDirection by remember { mutableStateOf(false) }
        var snapToEdges by remember { mutableStateOf(true) }

        val borderAlpha by animateFloatAsState(
            targetValue = if (showBorder) 1f else 0f,
            animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing),
            label = "ViewportBorderAlpha"
        )
        val borderWidth by animateDpAsState(
            targetValue = if (showBorder) 1.5.dp else 0.dp,
            animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing),
            label = "ViewportBorderWidth"
        )

        val coroutineScope = rememberCoroutineScope()
        val transitionState = rememberTransitionState(0.0f)

        LaunchedEffect(transitionState.isDragging) {
            if (transitionState.isDragging) {
                isAutoPlaying = false
            }
        }

        // Dynamic TransitionState ping-pong loop that responds immediately to duration changes
        LaunchedEffect(isAutoPlaying, durationMs) {
            if (isAutoPlaying) {
                while (isActive) {
                    val target = if (transitionState.progress >= 0.99f) 0.0f else 1.0f
                    val distance = abs(target - transitionState.progress)
                    val currentSegmentDuration = (durationMs * distance).toInt().coerceAtLeast(50)

                    transitionState.animateTo(
                        target = target,
                        animationSpec = tween(durationMillis = currentSegmentDuration, easing = FastOutSlowInEasing)
                    )

                    val reverseTarget = if (target == 1.0f) 0.0f else 1.0f
                    transitionState.animateTo(
                        target = reverseTarget,
                        animationSpec = tween(durationMillis = durationMs, easing = FastOutSlowInEasing)
                    )
                }
            }
        }

        val currentProgress = transitionState.progress

        // Telemetry monitor
        val telemetry by rememberTelemetrySnapshot()

        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = "Transitions",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Black
                            )

                            // Category Switcher tabs
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.padding(top = 2.dp)
                            ) {
                                TransitionTypeTab.entries.forEach { cat ->
                                    val isCatSelected = selectedCategory == cat
                                    Text(
                                        text = cat.label(),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (isCatSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isCatSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.clickable { selectedCategory = cat }
                                    )
                                }
                            }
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
                        // Right-center aligned transition dropdown selector with standard 16.dp padding
                        Box(
                            modifier = Modifier.padding(end = 16.dp),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.surfaceContainer)
                                    .border(
                                        width = 0.5.dp,
                                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { isDropdownOpen = true }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = if (selectedCategory == TransitionTypeTab.SHADER) activeShaderTransition.name else activeCanvasTransition.name,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "▾",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            DropdownMenu(
                                expanded = isDropdownOpen,
                                onDismissRequest = { isDropdownOpen = false },
                                containerColor = MaterialTheme.colorScheme.surfaceContainer
                            ) {
                                if (selectedCategory == TransitionTypeTab.SHADER) {
                                    ShaderTransitions.all.forEach { transition ->
                                        val isSelected = activeShaderTransition.name == transition.name
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = transition.name,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                                )
                                            },
                                            onClick = {
                                                activeShaderTransition = transition
                                                isDropdownOpen = false
                                            }
                                        )
                                    }
                                } else {
                                    CanvasTransitions.all.forEach { transition ->
                                        val isSelected = activeCanvasTransition.name == transition.name
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = transition.name,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                                )
                                            },
                                            onClick = {
                                                activeCanvasTransition = transition
                                                isDropdownOpen = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    )
                )
            },
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing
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
                        val borderModifier = if (borderWidth > 0.dp) {
                            Modifier.border(
                                width = borderWidth,
                                brush = Brush.linearGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.75f * borderAlpha),
                                        Color.Transparent,
                                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f * borderAlpha)
                                    )
                                ),
                                shape = RoundedCornerShape(24.dp)
                            )
                        } else {
                            Modifier
                        }
                        // Preview Viewport with Live Badge, Drag Scrubbing, and Animated Neon Rim
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(bottom = if (isWideScreen) bottomInset else 0.dp)
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .then(borderModifier)
                                .transitionDraggable(
                                    state = transitionState,
                                    orientation = dragOrientation,
                                    enabled = dragEnabled,
                                    reverseDirection = reverseDirection,
                                    snapToEdges = snapToEdges
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (selectedCategory == TransitionTypeTab.SHADER) {
                                ShaderTransitionLayout(
                                    progress = currentProgress,
                                    transition = activeShaderTransition,
                                    modifier = Modifier.fillMaxSize(),
                                    fromContent = { TransitionCardA(showBackground = showBackground) },
                                    toContent = { TransitionCardB(showBackground = showBackground) }
                                )
                            } else {
                                CanvasTransitionLayout(
                                    progress = currentProgress,
                                    transition = activeCanvasTransition,
                                    modifier = Modifier.fillMaxSize(),
                                    fromContent = { TransitionCardA(showBackground = showBackground) },
                                    toContent = { TransitionCardB(showBackground = showBackground) }
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(12.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.Black.copy(alpha = 0.65f))
                                    .border(0.5.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (telemetry.fps >= 55f) Color(0xFF10B981)
                                                else if (telemetry.fps >= 30f) Color(0xFFF59E0B)
                                                else Color(0xFFEF4444)
                                            )
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "${telemetry.fps.roundToInt()} FPS • ${((telemetry.frameTimeMs * 10).roundToInt() / 10f)}ms",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    },
                    controlsContent = {
                        Column(modifier = Modifier.fillMaxSize()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(MaterialTheme.colorScheme.surfaceContainer)
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                ShowcaseTab.entries.forEach { tab ->
                                    val isSelected = activeShowcaseTab == tab
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                                else Color.Transparent
                                            )
                                            .clickable { activeShowcaseTab = tab }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                                            else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            when (activeShowcaseTab) {
                                ShowcaseTab.CONFIG -> {
                                    ConfigPanel(
                                        progress = currentProgress,
                                        onProgressChange = { newProgress ->
                                            isAutoPlaying = false
                                            coroutineScope.launch {
                                                transitionState.snapTo(newProgress.coerceIn(0f, 1f))
                                            }
                                        },
                                        isPlaying = isAutoPlaying,
                                        onTogglePlay = {
                                            isAutoPlaying = !isAutoPlaying
                                        },
                                        onPlayOnce = {
                                            isAutoPlaying = false
                                            coroutineScope.launch {
                                                val target = if (transitionState.progress >= 0.99f) 0.0f else 1.0f
                                                transitionState.animateTo(
                                                    target = target,
                                                    animationSpec = tween(durationMillis = durationMs, easing = FastOutSlowInEasing)
                                                )
                                            }
                                        },
                                        durationMs = durationMs,
                                        onDurationChange = { durationMs = it },
                                        showBorder = showBorder,
                                        onToggleShowBorder = { showBorder = !showBorder },
                                        showBackground = showBackground,
                                        onToggleShowBackground = { showBackground = !showBackground },
                                        dragEnabled = dragEnabled,
                                        onToggleDragEnabled = { dragEnabled = !dragEnabled },
                                        dragOrientation = dragOrientation,
                                        onDragOrientationChange = { dragOrientation = it },
                                        reverseDirection = reverseDirection,
                                        onToggleReverseDirection = { reverseDirection = !reverseDirection },
                                        snapToEdges = snapToEdges,
                                        onToggleSnapToEdges = { snapToEdges = !snapToEdges },
                                        modifier = Modifier.fillMaxSize(),
                                        bottomContentPadding = bottomInset
                                    )
                                }

                                ShowcaseTab.BENCHMARK -> {
                                    BenchmarkPanel(
                                        telemetry = telemetry,
                                        modifier = Modifier.fillMaxSize(),
                                        bottomContentPadding = bottomInset
                                    )
                                }
                            }
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun TransitionCardA(
    showBackground: Boolean = false
) {
    val backgroundAlpha by animateFloatAsState(
        targetValue = if (showBackground) 1f else 0f,
        animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing),
        label = "CardABackgroundAlpha"
    )
    val cardABrush = remember {
        Brush.verticalGradient(
            colors = listOf(Color(0xFF0F172A), Color(0xFF1E293B))
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawBehind {
                if (backgroundAlpha > 0f) {
                    drawRect(brush = cardABrush, alpha = backgroundAlpha)
                }
            }
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Image(
                painter = painterResource(Res.drawable.compose_multiplatform),
                contentDescription = "Compose Logo",
                modifier = Modifier.size(96.dp)
            )

            Text(
                text = "Compose",
                fontSize = 36.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Shader Engine",
                style = TextStyle(
                    fontSize = 36.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.alpha(0f)
            )
        }
    }
}

@Composable
private fun TransitionCardB(
    showBackground: Boolean = false
) {
    val backgroundAlpha by animateFloatAsState(
        targetValue = if (showBackground) 1f else 0f,
        animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing),
        label = "CardBBackgroundAlpha"
    )
    val cardBBrush = remember {
        Brush.verticalGradient(
            colors = listOf(Color(0xFF1E1B4B), Color(0xFF0F172A))
        )
    }

    val infiniteTransition = rememberInfiniteTransition(label = "ShaderBrushGradient")
    val shift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 600f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2500),
            repeatMode = RepeatMode.Reverse
        ),
        label = "GradientShift"
    )
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val shaderGradientBrush = Brush.linearGradient(
        colors = listOf(
            primaryColor,
            Color(0xFF781AFF),
            secondaryColor,
            primaryColor
        ),
        start = Offset(shift - 300f, 0f),
        end = Offset(shift + 300f, 200f)
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawBehind {
                if (backgroundAlpha > 0f) {
                    drawRect(brush = cardBBrush, alpha = backgroundAlpha)
                }
            }
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Image(
                painter = painterResource(Res.drawable.compose_multiplatform),
                contentDescription = "Compose Logo",
                modifier = Modifier.size(96.dp)
            )

            Text(
                text = "Compose",
                fontSize = 36.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Shader Engine",
                style = TextStyle(
                    brush = shaderGradientBrush,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview
@Composable
private fun TransitionSampleScreenPreview() {
    ShaderEngineTheme {
        Surface {
            TransitionSampleScreen(onBack = {})
        }
    }
}

@Preview
@Composable
private fun TransitionCardAPreview() {
    ShaderEngineTheme {
        TransitionCardA()
    }
}

@Preview
@Composable
private fun TransitionCardBPreview() {
    ShaderEngineTheme {
        TransitionCardB()
    }
}
