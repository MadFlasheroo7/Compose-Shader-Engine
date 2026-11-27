package pro.jayeshseth.shaderengine

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ShaderBrush
import pro.jayeshseth.shaderengine.core.PlatformRuntimeShader
import pro.jayeshseth.shaderengine.core.UniformBuffer
import pro.jayeshseth.shaderengine.transitions.CanvasTransitions
import pro.jayeshseth.shaderengine.transitions.ShaderTransition
import pro.jayeshseth.shaderengine.transitions.ShaderTransitions
import pro.jayeshseth.shaderengine.transitions.TransitionState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TransitionTests {

    @Test
    fun testShaderTransitionsCatalogIntegrity() {
        val transitions = ShaderTransitions.all
        assertEquals(17, transitions.size, "Expected exactly 17 GPU shader transitions in catalog")

        val expectedNames = listOf(
            "Water Droplets",
            "Thermal Heat Haze",
            "Mercury Metaballs",
            "Ink Water Bloom",
            "Oil Slick Swirl",
            "Glacier Ice Thaw",
            "Wax Lava Lamp",
            "Fluid Plasma Surge",
            "Page Curl 3D",
            "Hexagonal Prism",
            "Venetian Blinds",
            "Displacement Wave",
            "Bokeh Rack Focus",
            "Whip Pan Blur",
            "VHS Analog Drift",
            "Cyber Glitch Slice",
            "Luma Starry Wipe"
        )
        assertEquals(expectedNames, transitions.map { it.name })
        assertEquals(expectedNames.size, transitions.map { it.name }.toSet().size, "Transition names must be unique")

        for (transition in transitions) {
            assertNotNull(transition.name)
            assertTrue(transition.shaderCode.isNotBlank(), "Shader code must not be blank for ${transition.name}")
        }
    }

    @Test
    fun testCanvasTransitionsCatalogIntegrity() {
        val transitions = CanvasTransitions.all
        assertEquals(7, transitions.size, "Expected exactly 7 vector canvas transitions in catalog")

        val expectedNames = listOf(
            "Diamond Grid",
            "Mesh Ripple",
            "Chromatic RGB Split",
            "Bayer Dither",
            "Halftone Dot",
            "Checker Flip",
            "Ink Blot"
        )
        assertEquals(expectedNames, transitions.map { it.name })
        assertEquals(expectedNames.size, transitions.map { it.name }.toSet().size, "Canvas transition names must be unique")

        for (transition in transitions) {
            assertNotNull(transition.name)
        }

        assertNotNull(CanvasTransitions.MeshRipple.drawWithSnapshot, "MeshRipple must use drawWithSnapshot")
        transitions.filter { it != CanvasTransitions.MeshRipple }.forEach {
            assertNull(it.drawWithSnapshot, "${it.name} should not require bitmap snapshot")
        }
    }

    @Test
    fun testWaxLavaLampDoesNotShadowBuiltinRefract() {
        assertFalse(
            Regex("""\bfloat2\s+refract\b""").containsMatchIn(ShaderTransitions.WaxLavaLamp.shaderCode),
            "WaxLavaLamp shader must not shadow built-in refract() with a local variable"
        )
    }

    @Test
    fun testAllShaderTransitionsCompileOnDesktopSkia() {
        val dummyChildA = PlatformRuntimeShader("""
            half4 main(float2 fragCoord) {
                return half4(1.0, 0.0, 0.0, 1.0);
            }
        """.trimIndent())
        val dummyChildB = PlatformRuntimeShader("""
            half4 main(float2 fragCoord) {
                return half4(0.0, 1.0, 0.0, 1.0);
            }
        """.trimIndent())

        for (transition in ShaderTransitions.all) {
            val shader = PlatformRuntimeShader(transition.shaderCode)
            shader.setInputShader("imageA", dummyChildA)
            shader.setInputShader("uImageA", dummyChildA)
            shader.setInputShader("imageB", dummyChildB)
            shader.setInputShader("uImageB", dummyChildB)
            shader.setFloatUniform("progress", 0.5f)
            shader.setFloatUniform("uProgress", 0.5f)
            shader.setFloatUniform("resolution", 800f, 600f)
            shader.setFloatUniform("uResolution", 800f, 600f)
            shader.setFloatUniform("time", 1.0f)
            shader.setFloatUniform("uTime", 1.0f)

            val brush = shader.toBrush()
            assertTrue(
                brush is ShaderBrush,
                "Expected ShaderBrush for transition: ${transition.name}, but got $brush"
            )
        }
    }

    @Test
    fun testAllShaderTransitionsWithImageBitmapInputsOnDesktopSkia() {
        val progressPoints = listOf(0.0f, 0.25f, 0.5f, 0.75f, 1.0f)
        val bitmapA = ImageBitmap(64, 64)
        val bitmapB = ImageBitmap(64, 64)

        for (transition in ShaderTransitions.all) {
            val shader = PlatformRuntimeShader(transition.shaderCode)
            shader.setInputBitmap("imageA", bitmapA)
            shader.setInputBitmap("imageB", bitmapB)
            shader.setFloatUniform("resolution", 64f, 64f)
            shader.setFloatUniform("time", 1.0f)

            for (p in progressPoints) {
                shader.setFloatUniform("progress", p)
                val brush = shader.toBrush()
                assertTrue(
                    brush is ShaderBrush,
                    "Expected ShaderBrush for transition ${transition.name} with ImageBitmap at progress $p, but got $brush"
                )
            }
        }
    }

    @Test
    fun testAllShaderTransitionsHandleMinimumViewportSize() {
        val bitmapA = ImageBitmap(1, 1)
        val bitmapB = ImageBitmap(1, 1)
        for (transition in ShaderTransitions.all) {
            val shader = PlatformRuntimeShader(transition.shaderCode)
            shader.setInputBitmap("imageA", bitmapA)
            shader.setInputBitmap("imageB", bitmapB)
            shader.setFloatUniform("resolution", 1f, 1f)
            shader.setFloatUniform("time", 0f)
            shader.setFloatUniform("progress", 0.5f)
            assertTrue(
                shader.toBrush() is ShaderBrush,
                "Expected ShaderBrush at 1x1 viewport for ${transition.name}"
            )
        }
    }

    @Test
    fun testTransitionStateBoundsAndTransitioningFlag() {
        assertEquals(0f, TransitionState(-0.5f).progress)
        assertEquals(1f, TransitionState(1.5f).progress)
        assertFalse(TransitionState(0f).isTransitioning)
        assertFalse(TransitionState(1f).isTransitioning)
        assertTrue(TransitionState(0.5f).isTransitioning)
    }

    @Test
    fun testCustomShaderTransitionDataClassEqualityAndUniformBinding() {
        val shaderCode = """
            uniform shader imageA;
            uniform shader imageB;
            uniform float progress;
            uniform float uCustomParam;
            half4 main(float2 fragCoord) {
                return mix(imageA.eval(fragCoord), imageB.eval(fragCoord), half(progress * uCustomParam));
            }
        """.trimIndent()

        var uniformBound = false
        val customTransition = ShaderTransition("CustomWarp", shaderCode) { progress, size, time ->
            float("uCustomParam", 1.5f)
            uniformBound = true
        }

        assertEquals("CustomWarp", customTransition.name)
        assertEquals(shaderCode, customTransition.shaderCode)

        val shader = PlatformRuntimeShader(customTransition.shaderCode)
        val buffer = UniformBuffer(shader)

        customTransition.bindUniforms?.invoke(buffer, 0.5f, Size(100f, 100f), 0f)
        assertTrue(uniformBound, "Custom uniform binding callback should have been invoked")

        val identicalTransition = ShaderTransition("CustomWarp", shaderCode, bindUniforms = customTransition.bindUniforms)
        assertEquals(customTransition, identicalTransition, "Data class should support structural equality")
    }
}
