package pro.jayeshseth.shaderengine.presets.transitions.canvas.geometric

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.layer.drawLayer
import pro.jayeshseth.shaderengine.transitions.CanvasTransition
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos

/** Staggered 3D checkerboard tile flip with dynamic shading. */
internal val checkerFlipCanvasTransition: CanvasTransition =
    CanvasTransition("Checker Flip") { progress, layerA, layerB ->
        val cols = 6
        val rows = 8
        val tileW = size.width / cols
        val tileH = size.height / rows
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val delay = ((r + c).toFloat() / (rows + cols)) * 0.55f
                val tileP = ((progress - delay) / 0.45f).coerceIn(0f, 1f)
                val cosA = cos(tileP * PI.toFloat())
                val absCos = abs(cosA).coerceAtLeast(0.05f)
                val left = c * tileW
                val top = r * tileH
                val pivot = Offset(left + tileW / 2f, top + tileH / 2f)

                clipRect(left, top, left + tileW + 0.5f, top + tileH + 0.5f) {
                    scale(scaleX = absCos, scaleY = 1f, pivot = pivot) {
                        if (cosA >= 0f) drawLayer(layerA) else if (progress > 0.001f) drawLayer(
                            layerB
                        )
                    }
                    val shade = (1f - absCos) * 0.5f
                    if (shade > 0.01f) {
                        drawRect(
                            color = Color.Black.copy(alpha = shade),
                            topLeft = Offset(left, top),
                            size = Size(tileW, tileH)
                        )
                    }
                }
            }
        }
    }
