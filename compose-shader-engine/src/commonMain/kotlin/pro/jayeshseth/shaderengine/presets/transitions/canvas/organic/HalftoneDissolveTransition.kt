package pro.jayeshseth.shaderengine.presets.transitions.canvas.organic

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.unit.dp
import pro.jayeshseth.shaderengine.transitions.CanvasTransition

/** Print-style circular halftone screen dissolution. */
internal val halftoneDissolveCanvasTransition: CanvasTransition =
    CanvasTransition("Halftone Dot") { progress, layerA, layerB ->
        drawLayer(layerA)
        val dotSpacing = 20.dp.toPx()
        val cols = (size.width / dotSpacing).toInt() + 1
        val rows = (size.height / dotSpacing).toInt() + 1
        val maxRadius = dotSpacing * 0.85f
        val halftonePath = Path()

        for (r in 0..rows) {
            for (c in 0..cols) {
                val cx = c * dotSpacing
                val cy = r * dotSpacing
                val threshold = (c.toFloat() / cols * 0.6f + r.toFloat() / rows * 0.4f)
                val localP = ((progress * 1.5f) - threshold).coerceIn(0f, 1f)
                if (localP > 0.001f) {
                    val rad = localP * maxRadius
                    halftonePath.addOval(Rect(cx - rad, cy - rad, cx + rad, cy + rad))
                }
            }
        }
        if (progress > 0.001f) {
            clipPath(halftonePath) {
                drawLayer(layerB)
            }
        }
    }
