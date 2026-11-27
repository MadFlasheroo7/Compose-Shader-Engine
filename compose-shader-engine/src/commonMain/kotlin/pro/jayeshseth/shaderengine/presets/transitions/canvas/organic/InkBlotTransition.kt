package pro.jayeshseth.shaderengine.presets.transitions.canvas.organic

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.unit.dp
import pro.jayeshseth.shaderengine.transitions.CanvasTransition
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/** Organic harmonic ink blot spread reveal. */
internal val inkBlotCanvasTransition: CanvasTransition =
    CanvasTransition("Ink Blot") { progress, layerA, layerB ->
        drawLayer(layerA)
        if (progress > 0.001f) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val maxR = hypot(size.width, size.height) * 0.72f
            val baseR = progress * maxR
            val steps = 48
            val blotPath = Path().apply {
                for (i in 0 until steps) {
                    val theta = (i.toFloat() / steps) * (2f * PI.toFloat())
                    val organic = 1f + 0.18f * sin(theta * 5f + progress * 4f) +
                            0.10f * cos(theta * 9f - progress * 3f)
                    val r = baseR * organic
                    val px = cx + cos(theta) * r
                    val py = cy + sin(theta) * r
                    if (i == 0) moveTo(px, py) else lineTo(px, py)
                }
                close()
            }
            clipPath(blotPath) {
                drawLayer(layerB)
            }
            drawPath(
                path = blotPath,
                color = Color(0xFF818CF8).copy(alpha = 0.45f * (1f - progress)),
                style = Stroke(width = 4.dp.toPx())
            )
        }
    }
