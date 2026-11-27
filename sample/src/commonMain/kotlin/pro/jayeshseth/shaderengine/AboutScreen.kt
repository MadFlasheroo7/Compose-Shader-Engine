package pro.jayeshseth.shaderengine

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.painterResource
import pro.jayeshseth.shaderengine.core.rememberShaderController
import pro.jayeshseth.shaderengine.modifiers.shaderCanvas
import pro.jayeshseth.shaderengine.modifiers.shaderPointerInput
import pro.jayeshseth.shaderengine.presets.CosmicNebulaPreset
import pro.jayeshseth.shaderengine.presets.InterstellarPreset
import pro.jayeshseth.shaderengine.presets.RaymarchedCorePreset
import pro.jayeshseth.shaderengine.theme.ShaderEngineTheme
import shaderengine.sample.generated.resources.Res
import shaderengine.sample.generated.resources.compose_multiplatform

private const val GITHUB_URL = "https://github.com/MadFlasheroo7/Compose-Shader-Engine"
private const val WEB_DEMO_URL = "https://shaderengine.jayeshseth.pro"
private const val X_URL = "https://x.com/Madflasheroo7"
private const val LINKEDIN_URL = "https://www.linkedin.com/in/jayesh-seth/"
private const val ISSUES_URL = "https://github.com/MadFlasheroo7/Compose-Shader-Engine/issues"

private enum class HeroShaderPreset(val title: String, val shaderCode: String) {
    COSMIC_NEBULA("Cosmic Nebula", CosmicNebulaPreset.SHADER),
    QUANTUM_CORE("Quantum Core 3D", RaymarchedCorePreset.SHADER),
    INTERSTELLAR("Interstellar", InterstellarPreset.SHADER)
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AboutScreen(
    onBack: () -> Unit,
    isEasterEggUnlocked: Boolean = false,
    isCrtOverdriveEnabled: Boolean = false,
    onUnlockEasterEgg: () -> Unit = {},
    onToggleCrtOverdrive: (Boolean) -> Unit = {}
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val uriHandler = LocalUriHandler.current
    var heroIndex by remember { mutableIntStateOf(0) }
    var secretTapCount by remember { mutableIntStateOf(0) }

    val activeHero = HeroShaderPreset.entries[heroIndex % HeroShaderPreset.entries.size]
    val heroController = rememberShaderController(activeHero.shaderCode)

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                title = {
                    Text(
                        text = "About",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = Color.Black.copy(alpha = 0.45f)
                )
            )
        }
    ) { innerPadding ->
        val layoutDirection = LocalLayoutDirection.current
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = innerPadding.calculateStartPadding(layoutDirection),
                    top = innerPadding.calculateTopPadding(),
                    end = innerPadding.calculateEndPadding(layoutDirection)
                )
                .consumeWindowInsets(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(
                    start = 16.dp,
                    top = 12.dp,
                    end = 16.dp,
                    bottom = 16.dp + innerPadding.calculateBottomPadding()
                ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Interactive Shader Hero Card (Tap background to cycle hidden shaders)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                        RoundedCornerShape(24.dp)
                    ),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .background(Color.Black)
                        .shaderPointerInput(heroController)
                        .shaderCanvas(heroController) {
                            when (activeHero) {
                                HeroShaderPreset.COSMIC_NEBULA -> {
                                    float("speed", 0.9f)
                                    float("turbulence", 1.1f)
                                    float("vortex", 1.2f)
                                    float("uSpecularBoost", 1.2f)
                                }
                                HeroShaderPreset.QUANTUM_CORE -> {
                                    float("speed", 1.0f)
                                    float("complexity", 1.0f)
                                    float("glow", 1.3f)
                                    float("uSpecularBoost", 1.3f)
                                }
                                HeroShaderPreset.INTERSTELLAR -> {
                                    float("speed", 0.015f)
                                    float("zoom", 0.85f)
                                    float("brightness", 0.0018f)
                                    float("saturation", 0.9f)
                                    float("formuparam", 0.53f)
                                    float("stepsize", 0.10f)
                                    float("tile", 0.85f)
                                    float("darkmatter", 0.30f)
                                    float("distfading", 0.73f)
                                }
                            }
                        }
                        .clickable { heroIndex = (heroIndex + 1) % HeroShaderPreset.entries.size }
                        .padding(20.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.55f))
                            .border(0.5.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "${activeHero.title} • Tap",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }

                    Row(
                        modifier = Modifier.align(Alignment.BottomStart),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.Black.copy(alpha = 0.75f))
                                .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(Res.drawable.compose_multiplatform),
                                contentDescription = "Compose Shader Engine Logo",
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Compose Shader Engine",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                            val remaining = (7 - secretTapCount).coerceAtLeast(0)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.Black.copy(alpha = 0.6f))
                                    .border(0.5.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
                                    .clickable {
                                        if (!isEasterEggUnlocked) {
                                            secretTapCount++
                                            if (secretTapCount >= 7) {
                                                onUnlockEasterEgg()
                                            }
                                        }
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = when {
                                        isEasterEggUnlocked -> "v1.0.0-alpha01 • Overdrive Unlocked"
                                        secretTapCount in 3..6 -> "v1.0.0-alpha01 • $remaining more..."
                                        else -> "v1.0.0-alpha01 • Apache 2.0"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.92f),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            // Secret CRT Overdrive Easter Egg Card (unlocked after 7 taps on version badge)
            AnimatedVisibility(visible = isEasterEggUnlocked) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .border(
                            1.dp,
                            Brush.linearGradient(
                                listOf(Color(0xFF00E5FF), Color(0xFFFF1744))
                            ),
                            RoundedCornerShape(20.dp)
                        ),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    ),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f).padding(end = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = Color(0xFF00E5FF)
                            )
                            Column {
                                Text(
                                    text = "CRT Overdrive Mode",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Global retro scanline & CRT shader overlay",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = isCrtOverdriveEnabled,
                            onCheckedChange = onToggleCrtOverdrive,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color(0xFF212121),
                                checkedTrackColor = Color(0xFF00E5FF)
                            )
                        )
                    }
                }
            }

            // 2. Project & Dual-Tier Architecture Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                        RoundedCornerShape(20.dp)
                    ),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Dual-Tier Shader Architecture",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Real-time AGSL (Android 13+), SkSL (Desktop/iOS/Web), and shader-free Pure Canvas transitions running through a zero-recomposition uniform pipeline.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 20.sp
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TechBadge("Kotlin Multiplatform")
                        TechBadge("Compose Multiplatform")
                        TechBadge("AGSL + SkSL")
                        TechBadge("Pure Canvas API 21+")
                        TechBadge("Navigation 3")
                    }
                }
            }

            // 3. Links & Resources Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                        RoundedCornerShape(20.dp)
                    ),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    Text(
                        text = "Links & Community",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                    AboutLinkRow(
                        icon = Icons.Rounded.Code,
                        title = "GitHub Repository",
                        subtitle = "Source code, docs & release artifacts",
                        onClick = { uriHandler.openUri(GITHUB_URL) }
                    )
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    AboutLinkRow(
                        icon = Icons.Rounded.Language,
                        title = "Live Web Demo",
                        subtitle = "Try Compose Shader Engine in your browser",
                        onClick = { uriHandler.openUri(WEB_DEMO_URL) }
                    )
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    AboutLinkRow(
                        icon = Icons.Rounded.Share,
                        title = "X",
                        subtitle = "Follow updates and shader breakdowns",
                        onClick = { uriHandler.openUri(X_URL) }
                    )
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    AboutLinkRow(
                        icon = Icons.Rounded.Person,
                        title = "LinkedIn",
                        subtitle = "Connect with Jayesh Seth",
                        onClick = { uriHandler.openUri(LINKEDIN_URL) }
                    )
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    AboutLinkRow(
                        icon = Icons.Rounded.BugReport,
                        title = "Report an Issue",
                        subtitle = "File bugs or feature requests on GitHub",
                        onClick = { uriHandler.openUri(ISSUES_URL) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TechBadge(label: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun AboutLinkRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f).padding(end = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Preview
@Composable
private fun AboutScreenPreview() {
    ShaderEngineTheme {
        Surface {
            AboutScreen(onBack = {}, isEasterEggUnlocked = true, isCrtOverdriveEnabled = false)
        }
    }
}
