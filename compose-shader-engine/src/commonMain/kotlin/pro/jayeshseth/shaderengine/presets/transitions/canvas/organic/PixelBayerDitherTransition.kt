package pro.jayeshseth.shaderengine.presets.transitions.canvas.organic

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.unit.dp
import pro.jayeshseth.shaderengine.transitions.CanvasTransition

/** Ordered 8x8 Bayer dithering matrix dissolution. */
internal val pixelBayerDitherCanvasTransition: CanvasTransition =
    CanvasTransition("Bayer Dither") { progress, layerA, layerB ->
        drawLayer(layerA)
        val bayer8 = intArrayOf(
            0, 32, 8, 40, 2, 34, 10, 42,
            48, 16, 56, 24, 50, 18, 58, 26,
            12, 44, 4, 36, 14, 46, 6, 38,
            60, 28, 52, 20, 62, 30, 54, 22,
            3, 35, 11, 43, 1, 33, 9, 41,
            51, 19, 59, 27, 49, 17, 57, 25,
            15, 47, 7, 39, 13, 45, 5, 37,
            63, 31, 55, 23, 61, 29, 53, 21
        )
        val cellSize = 18.dp.toPx()
        val cols = (size.width / cellSize).toInt() + 1
        val rows = (size.height / cellSize).toInt() + 1
        val ditherPath = Path()

        for (r in 0..rows) {
            for (c in 0..cols) {
                val bayerVal = bayer8[(r % 8) * 8 + (c % 8)] / 64f
                if (progress >= bayerVal) {
                    ditherPath.addRect(
                        Rect(c * cellSize, r * cellSize, (c + 1) * cellSize, (r + 1) * cellSize)
                    )
                }
            }
        }
        clipPath(ditherPath) {
            drawLayer(layerB)
        }
    }
