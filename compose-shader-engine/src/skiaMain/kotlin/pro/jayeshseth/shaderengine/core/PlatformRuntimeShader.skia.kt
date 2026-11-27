package pro.jayeshseth.shaderengine.core

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.asComposeShader
import androidx.compose.ui.graphics.asSkiaBitmap
import org.jetbrains.skia.FilterTileMode
import org.jetbrains.skia.Image
import org.jetbrains.skia.ImageFilter
import org.jetbrains.skia.RuntimeEffect
import org.jetbrains.skia.RuntimeShaderBuilder
import org.jetbrains.skia.SamplingMode
import org.jetbrains.skia.Shader

private val SKSL_UNIFORM_REGEX = Regex("""uniform\s+\w+\s+(\w+)""")

actual class PlatformRuntimeShader actual constructor(shaderSource: String) {
    private val skslSource = ShaderPreprocessor.preprocessForSkia(shaderSource)
    private val declaredUniforms =
        SKSL_UNIFORM_REGEX.findAll(skslSource).map { it.groupValues[1] }.toSet()
    private val effect = try {
        RuntimeEffect.makeForShader(skslSource)
    } catch (e: Throwable) {
        println("================ SKSL COMPILATION ERROR ================")
        println(e.message)
        println("========================================================")
        null
    }
    private val builder = effect?.let { RuntimeShaderBuilder(it) }

    internal fun makeSkiaShader(): Shader? = builder?.makeShader()

    actual fun setFloatUniform(name: String, v1: Float) {
        if (name !in declaredUniforms) return
        runCatching { builder?.uniform(name, v1) }
    }

    actual fun setFloatUniform(name: String, v1: Float, v2: Float) {
        if (name !in declaredUniforms) return
        runCatching { builder?.uniform(name, v1, v2) }
    }

    actual fun setFloatUniform(name: String, v1: Float, v2: Float, v3: Float) {
        if (name !in declaredUniforms) return
        runCatching {
            builder?.uniform(name, v1, v2, v3)
        }
    }

    actual fun setFloatUniform(name: String, v1: Float, v2: Float, v3: Float, v4: Float) {
        if (name !in declaredUniforms) return
        runCatching { builder?.uniform(name, v1, v2, v3, v4) }
    }

    actual fun setIntUniform(name: String, v1: Int) {
        if (name !in declaredUniforms) return
        runCatching { builder?.uniform(name, v1) }
    }

    actual fun setInputShader(name: String, shader: PlatformRuntimeShader) {
        if (name !in declaredUniforms) return
        val b = builder ?: return
        runCatching {
            val childShader = shader.makeSkiaShader() ?: return
            b.child(name, childShader)
        }
    }

    actual fun setInputShader(name: String, imageBitmap: ImageBitmap) {
        setInputBitmap(name, imageBitmap)
    }

    actual fun setInputBitmap(name: String, bitmap: ImageBitmap) {
        if (name !in declaredUniforms) return
        val b = builder ?: return
        if (bitmap.width <= 0 || bitmap.height <= 0) return
        try {
            val skiaBitmap = bitmap.asSkiaBitmap()
            val skiaImage = Image.makeFromBitmap(skiaBitmap)
            val skiaShader = skiaImage.makeShader(
                FilterTileMode.CLAMP,
                FilterTileMode.CLAMP,
                SamplingMode.DEFAULT,
                null
            )
            b.child(name, skiaShader)
        } catch (e: Throwable) {
            println("setInputBitmap error: ${e.message}")
        }
    }

    actual fun toBrush(): Brush {
        val b = builder ?: return SolidColor(Color.Transparent)
        return try {
            val skiaShader = b.makeShader()
            ShaderBrush(skiaShader.asComposeShader())
        } catch (e: Throwable) {
            SolidColor(Color.Transparent)
        }
    }

    actual fun toRenderEffect(
        contentUniformName: String,
        innerEffect: RenderEffect?
    ): RenderEffect? {
        val b = builder ?: return null
        return try {
            val imageFilter = ImageFilter.makeRuntimeShader(
                runtimeShaderBuilder = b,
                shaderName = contentUniformName,
                input = null
            )
            imageFilter.asComposeRenderEffect()
        } catch (e: Throwable) {
            println("================ toRenderEffect ERROR ================")
            println(e.message)
            println("=====================================================")
            null
        }
    }
}
