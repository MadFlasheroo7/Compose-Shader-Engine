package pro.jayeshseth.shaderengine.presets.transitions.canvas.distortion

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.VertexMode
import androidx.compose.ui.graphics.Vertices
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.unit.dp
import pro.jayeshseth.shaderengine.transitions.CanvasTransition
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/** 2D vertex-mesh liquid ripple deformation along an expanding circular wavefront. */
internal val meshRippleCanvasTransition: CanvasTransition = CanvasTransition(
    name = "Mesh Ripple",
    drawWithSnapshot = { progress, layerA, layerB, bitmapA ->
        val cx = size.width / 2f
        val cy = size.height / 2f
        val maxD = (hypot(size.width, size.height) / 2f).coerceAtLeast(1f)

        // 1. Draw Card A as base
        drawLayer(layerA)

        // 2. Reveal Card B strictly through expanding wavefront
        val waveFront = progress * maxD * 1.35f
        if (waveFront > 1f) {
            val wavePath = Path().apply {
                addOval(Rect(cx - waveFront, cy - waveFront, cx + waveFront, cy + waveFront))
            }
            clipPath(wavePath) {
                drawLayer(layerB)
            }
        }

        // 3. Deformed liquid ripple mesh along the wave boundary
        if (bitmapA != null && bitmapA.width > 0 && bitmapA.height > 0 && progress > 0.01f && progress < 0.99f) {
            val cols = 18
            val rows = 18
            val cellW = size.width / cols
            val cellH = size.height / rows
            val positions = ArrayList<Offset>((cols + 1) * (rows + 1))
            val texCoords = ArrayList<Offset>((cols + 1) * (rows + 1))
            val colors = ArrayList<Color>((cols + 1) * (rows + 1))
            val indices = ArrayList<Int>(cols * rows * 6)

            val waveAmp = sin(progress * PI.toFloat()) * 38.dp.toPx()
            val bandDenominator = (maxD * 0.4f).coerceAtLeast(1f)

            for (r in 0..rows) {
                for (c in 0..cols) {
                    val ox = c * cellW
                    val oy = r * cellH
                    val d = hypot(ox - cx, oy - cy)
                    val angle = if (d > 0.001f) atan2(oy - cy, ox - cx) else 0f
                    val distFromFront = (d - waveFront) / bandDenominator
                    val waveEnvelope = (1f - abs(distFromFront)).coerceIn(0f, 1f)
                    val disp = sin(d * 0.032f - progress * 12f) * waveAmp * waveEnvelope
                    val px = ox + cos(angle) * disp
                    val py = oy + sin(angle) * disp

                    positions.add(Offset(px, py))
                    texCoords.add(
                        Offset(
                            (c.toFloat() / cols) * bitmapA.width,
                            (r.toFloat() / rows) * bitmapA.height
                        )
                    )
                    colors.add(Color.White)
                }
            }

            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    val i0 = r * (cols + 1) + c
                    val i1 = i0 + 1
                    val i2 = (r + 1) * (cols + 1) + c
                    val i3 = i2 + 1
                    indices.add(i0); indices.add(i1); indices.add(i2)
                    indices.add(i1); indices.add(i3); indices.add(i2)
                }
            }

            val vertices = Vertices(
                vertexMode = VertexMode.Triangles,
                positions = positions,
                textureCoordinates = texCoords,
                colors = colors,
                indices = indices
            )
            val meshPaint = Paint().apply {
                shader = ImageShader(bitmapA)
                alpha = (sin(progress * PI.toFloat()) * 0.75f).coerceIn(0f, 1f)
            }
            drawContext.canvas.drawVertices(vertices, BlendMode.SrcOver, meshPaint)
        }
    }
)
