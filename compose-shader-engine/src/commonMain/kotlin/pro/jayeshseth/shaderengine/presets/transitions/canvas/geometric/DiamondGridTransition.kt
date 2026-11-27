package pro.jayeshseth.shaderengine.presets.transitions.canvas.geometric

import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.unit.dp
import pro.jayeshseth.shaderengine.transitions.CanvasTransition
import kotlin.math.hypot

/** Staggered diamond grid aperture pattern. */
internal val diamondGridCanvasTransition: CanvasTransition =
    CanvasTransition("Diamond Grid") { progress, layerA, layerB ->
        drawLayer(layerA)
        val tileSize = 52.dp.toPx()
        val cols = (size.width / tileSize).toInt() + 1
        val rows = (size.height / tileSize).toInt() + 1
        val maxD = hypot(cols / 2f, rows / 2f).coerceAtLeast(1f)
        val diamondPath = Path()

        for (c in 0..cols) {
            for (r in 0..rows) {
                val cx = (c + 0.5f) * tileSize
                val cy = (r + 0.5f) * tileSize
                val dist = hypot(c - cols / 2f, r - rows / 2f) / maxD
                val delay = dist * 0.45f
                val localP = ((progress - delay) / 0.55f).coerceIn(0f, 1f)
                if (localP <= 0f) continue

                val rad = localP * (tileSize * 0.75f)
                diamondPath.moveTo(cx, cy - rad)
                diamondPath.lineTo(cx + rad, cy)
                diamondPath.lineTo(cx, cy + rad)
                diamondPath.lineTo(cx - rad, cy)
                diamondPath.close()
            }
        }
        clipPath(diamondPath) {
            drawLayer(layerB)
        }
    }
