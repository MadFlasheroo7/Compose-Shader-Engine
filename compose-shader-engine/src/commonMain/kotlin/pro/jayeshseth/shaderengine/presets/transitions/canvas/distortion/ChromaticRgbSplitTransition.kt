package pro.jayeshseth.shaderengine.presets.transitions.canvas.distortion

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.unit.dp
import pro.jayeshseth.shaderengine.transitions.CanvasTransition
import kotlin.math.PI
import kotlin.math.sin

/** 3-pass channel isolation and lateral offset RGB chromatic dispersion. */
internal val chromaticRgbSplitCanvasTransition: CanvasTransition =
    CanvasTransition("Chromatic RGB Split") { progress, layerA, layerB ->
        val dx = sin(progress * PI.toFloat()) * 26.dp.toPx()
        val bounds = Rect(0f, 0f, size.width, size.height)
        val alphaA = (1f - progress).coerceIn(0f, 1f)

        if (alphaA > 0.01f) {
            val redPaint = Paint().apply {
                colorFilter = ColorFilter.colorMatrix(
                    ColorMatrix(
                        floatArrayOf(
                            1f, 0f, 0f, 0f, 0f,
                            0f, 0f, 0f, 0f, 0f,
                            0f, 0f, 0f, 0f, 0f,
                            0f, 0f, 0f, alphaA, 0f
                        )
                    )
                )
            }
            drawContext.canvas.saveLayer(bounds, redPaint)
            translate(left = -dx, top = 0f) { drawLayer(layerA) }
            drawContext.canvas.restore()

            val greenPaint = Paint().apply {
                colorFilter = ColorFilter.colorMatrix(
                    ColorMatrix(
                        floatArrayOf(
                            0f, 0f, 0f, 0f, 0f,
                            0f, 1f, 0f, 0f, 0f,
                            0f, 0f, 0f, 0f, 0f,
                            0f, 0f, 0f, alphaA, 0f
                        )
                    )
                )
                blendMode = BlendMode.Plus
            }
            drawContext.canvas.saveLayer(bounds, greenPaint)
            drawLayer(layerA)
            drawContext.canvas.restore()

            val bluePaint = Paint().apply {
                colorFilter = ColorFilter.colorMatrix(
                    ColorMatrix(
                        floatArrayOf(
                            0f, 0f, 0f, 0f, 0f,
                            0f, 0f, 0f, 0f, 0f,
                            0f, 0f, 1f, 0f, 0f,
                            0f, 0f, 0f, alphaA, 0f
                        )
                    )
                )
                blendMode = BlendMode.Plus
            }
            drawContext.canvas.saveLayer(bounds, bluePaint)
            translate(left = dx, top = 0f) { drawLayer(layerA) }
            drawContext.canvas.restore()
        }

        val alphaB = (progress * progress).coerceIn(0f, 1f)
        if (alphaB > 0.01f) {
            val paintB = Paint().apply { alpha = alphaB }
            drawContext.canvas.saveLayer(bounds, paintB)
            drawLayer(layerB)
            drawContext.canvas.restore()
        }
    }
