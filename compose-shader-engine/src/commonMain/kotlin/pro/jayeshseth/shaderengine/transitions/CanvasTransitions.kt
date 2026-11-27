package pro.jayeshseth.shaderengine.transitions

import pro.jayeshseth.shaderengine.presets.transitions.canvas.distortion.chromaticRgbSplitCanvasTransition
import pro.jayeshseth.shaderengine.presets.transitions.canvas.distortion.meshRippleCanvasTransition
import pro.jayeshseth.shaderengine.presets.transitions.canvas.geometric.checkerFlipCanvasTransition
import pro.jayeshseth.shaderengine.presets.transitions.canvas.geometric.diamondGridCanvasTransition
import pro.jayeshseth.shaderengine.presets.transitions.canvas.organic.halftoneDissolveCanvasTransition
import pro.jayeshseth.shaderengine.presets.transitions.canvas.organic.inkBlotCanvasTransition
import pro.jayeshseth.shaderengine.presets.transitions.canvas.organic.pixelBayerDitherCanvasTransition

/**
 * Curated catalog of 7 shader-free visual transitions running down to Android API 21+.
 *
 * Implemented using pure Compose vector geometry, clipping paths, vertex meshes, and layer transformations.
 */
object CanvasTransitions {

    val DiamondGrid: CanvasTransition = diamondGridCanvasTransition

    val MeshRipple: CanvasTransition = meshRippleCanvasTransition

    val ChromaticRgbSplit: CanvasTransition = chromaticRgbSplitCanvasTransition

    val PixelBayerDither: CanvasTransition = pixelBayerDitherCanvasTransition

    val HalftoneDissolve: CanvasTransition = halftoneDissolveCanvasTransition

    val CheckerFlip: CanvasTransition = checkerFlipCanvasTransition

    val InkBlot: CanvasTransition = inkBlotCanvasTransition

    val all: List<CanvasTransition> = listOf(
        DiamondGrid,
        MeshRipple,
        ChromaticRgbSplit,
        PixelBayerDither,
        HalftoneDissolve,
        CheckerFlip,
        InkBlot
    )
}
