package pro.jayeshseth.shaderengine.transitions

import pro.jayeshseth.shaderengine.presets.transitions.shader.fluids.CrimsonPlasmaRushTransition
import pro.jayeshseth.shaderengine.presets.transitions.shader.fluids.GlacierIceThawTransition
import pro.jayeshseth.shaderengine.presets.transitions.shader.fluids.InkWaterDiffusionTransition
import pro.jayeshseth.shaderengine.presets.transitions.shader.fluids.MercuryBlobMorphTransition
import pro.jayeshseth.shaderengine.presets.transitions.shader.fluids.OilSlickSwirlTransition
import pro.jayeshseth.shaderengine.presets.transitions.shader.fluids.ThermalHeatHazeTransition
import pro.jayeshseth.shaderengine.presets.transitions.shader.fluids.WaterDropletRippleTransition
import pro.jayeshseth.shaderengine.presets.transitions.shader.fluids.WaxLavaLampTransition
import pro.jayeshseth.shaderengine.presets.transitions.shader.light.LumaStarryWipeTransition
import pro.jayeshseth.shaderengine.presets.transitions.shader.origami3d.HexagonalPrismWipeTransition
import pro.jayeshseth.shaderengine.presets.transitions.shader.origami3d.PageCurl3DTransition
import pro.jayeshseth.shaderengine.presets.transitions.shader.origami3d.VenetianBlinds3DTransition
import pro.jayeshseth.shaderengine.presets.transitions.shader.retro.CyberGlitchSliceTransition
import pro.jayeshseth.shaderengine.presets.transitions.shader.retro.VhsAnalogDriftTransition
import pro.jayeshseth.shaderengine.presets.transitions.shader.warps.BokehRackFocusTransition
import pro.jayeshseth.shaderengine.presets.transitions.shader.warps.DisplacementWaveTransition
import pro.jayeshseth.shaderengine.presets.transitions.shader.warps.WhipPanMotionBlurTransition

/**
 * Curated catalog of 17 dual-input GPU fragment shader transitions evaluated via AGSL or SkSL.
 */
object ShaderTransitions {

    val WaterDroplets: ShaderTransition = ShaderTransition(
        name = "Water Droplets",
        shaderCode = WaterDropletRippleTransition.SHADER
    )

    val ThermalHeatHaze: ShaderTransition = ShaderTransition(
        name = "Thermal Heat Haze",
        shaderCode = ThermalHeatHazeTransition.SHADER
    )

    val MercuryMetaballs: ShaderTransition = ShaderTransition(
        name = "Mercury Metaballs",
        shaderCode = MercuryBlobMorphTransition.SHADER
    )

    val InkWaterBloom: ShaderTransition = ShaderTransition(
        name = "Ink Water Bloom",
        shaderCode = InkWaterDiffusionTransition.SHADER
    )

    val OilSlickSwirl: ShaderTransition = ShaderTransition(
        name = "Oil Slick Swirl",
        shaderCode = OilSlickSwirlTransition.SHADER
    )

    val GlacierIceThaw: ShaderTransition = ShaderTransition(
        name = "Glacier Ice Thaw",
        shaderCode = GlacierIceThawTransition.SHADER
    )

    val WaxLavaLamp: ShaderTransition = ShaderTransition(
        name = "Wax Lava Lamp",
        shaderCode = WaxLavaLampTransition.SHADER
    )

    val FluidPlasmaSurge: ShaderTransition = ShaderTransition(
        name = "Fluid Plasma Surge",
        shaderCode = CrimsonPlasmaRushTransition.SHADER
    )

    val PageCurl3D: ShaderTransition = ShaderTransition(
        name = "Page Curl 3D",
        shaderCode = PageCurl3DTransition.SHADER
    )

    val HexagonalPrism: ShaderTransition = ShaderTransition(
        name = "Hexagonal Prism",
        shaderCode = HexagonalPrismWipeTransition.SHADER
    )

    val VenetianBlinds: ShaderTransition = ShaderTransition(
        name = "Venetian Blinds",
        shaderCode = VenetianBlinds3DTransition.SHADER
    )

    val DisplacementWave: ShaderTransition = ShaderTransition(
        name = "Displacement Wave",
        shaderCode = DisplacementWaveTransition.SHADER
    )

    val BokehRackFocus: ShaderTransition = ShaderTransition(
        name = "Bokeh Rack Focus",
        shaderCode = BokehRackFocusTransition.SHADER
    )

    val WhipPanBlur: ShaderTransition = ShaderTransition(
        name = "Whip Pan Blur",
        shaderCode = WhipPanMotionBlurTransition.SHADER
    )

    val VhsAnalogDrift: ShaderTransition = ShaderTransition(
        name = "VHS Analog Drift",
        shaderCode = VhsAnalogDriftTransition.SHADER
    )

    val CyberGlitchSlice: ShaderTransition = ShaderTransition(
        name = "Cyber Glitch Slice",
        shaderCode = CyberGlitchSliceTransition.SHADER
    )

    val LumaStarryWipe: ShaderTransition = ShaderTransition(
        name = "Luma Starry Wipe",
        shaderCode = LumaStarryWipeTransition.SHADER
    )

    val all: List<ShaderTransition> = listOf(
        WaterDroplets,
        ThermalHeatHaze,
        MercuryMetaballs,
        InkWaterBloom,
        OilSlickSwirl,
        GlacierIceThaw,
        WaxLavaLamp,
        FluidPlasmaSurge,
        PageCurl3D,
        HexagonalPrism,
        VenetianBlinds,
        DisplacementWave,
        BokehRackFocus,
        WhipPanBlur,
        VhsAnalogDrift,
        CyberGlitchSlice,
        LumaStarryWipe
    )
}
