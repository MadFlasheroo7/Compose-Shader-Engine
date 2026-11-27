package pro.jayeshseth.shaderengine.core

import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asComposeRenderEffect
import android.graphics.RenderEffect as AndroidRenderEffect

/**
 * Internal hardware abstraction contract for Android-specific shader rendering.
 *
 * Decouples the public multiplatform [PlatformRuntimeShader] API from device-specific
 * API levels (API 33+ Tiramisu vs legacy API 21-32 fallback).
 */
internal interface ShaderDelegate {
    fun getNativeShader(): android.graphics.Shader?
    fun setFloatUniform(name: String, v1: Float)
    fun setFloatUniform(name: String, v1: Float, v2: Float)
    fun setFloatUniform(name: String, v1: Float, v2: Float, v3: Float)
    fun setFloatUniform(name: String, v1: Float, v2: Float, v3: Float, v4: Float)
    fun setIntUniform(name: String, v1: Int)
    fun setInputShader(name: String, shader: PlatformRuntimeShader)
    fun setInputBitmap(name: String, bitmap: ImageBitmap)
    fun toBrush(): Brush
    fun toRenderEffect(contentUniformName: String, innerEffect: RenderEffect?): RenderEffect?
}

private val UNIFORM_REGEX = Regex("""uniform\s+\w+\s+(\w+)""")

private fun extractUniformNames(source: String): Set<String> {
    return UNIFORM_REGEX.findAll(source).map { it.groupValues[1] }.toSet()
}

/**
 * Concrete Android 13+ (API 33 Tiramisu) implementation backed by [android.graphics.RuntimeShader].
 *
 * Key responsibilities:
 * - Pre-parses AGSL source via [declaredUniforms] to guard against Android native crashes
 *   caused by setting uniforms stripped during AGSL dead-code optimization.
 * - Bridges Compose [ImageBitmap] instances to native [android.graphics.BitmapShader] samplers.
 * - Wraps hardware [android.graphics.RenderEffect] creation and multi-effect chaining.
 * - Caches a single [ShaderBrush] to ensure zero allocations per frame tick.
 */
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
internal class TiramisuShaderDelegate(agslSource: String) : ShaderDelegate {
    private val declaredUniforms = extractUniformNames(agslSource)
    private val runtimeShader = RuntimeShader(agslSource)
    private val cachedBrush = ShaderBrush(runtimeShader)

    override fun getNativeShader(): android.graphics.Shader = runtimeShader

    override fun setFloatUniform(name: String, v1: Float) {
        if (name !in declaredUniforms) return
        runCatching { runtimeShader.setFloatUniform(name, v1) }
    }

    override fun setFloatUniform(name: String, v1: Float, v2: Float) {
        if (name !in declaredUniforms) return
        runCatching { runtimeShader.setFloatUniform(name, v1, v2) }
    }

    override fun setFloatUniform(name: String, v1: Float, v2: Float, v3: Float) {
        if (name !in declaredUniforms) return
        runCatching { runtimeShader.setFloatUniform(name, v1, v2, v3) }
    }

    override fun setFloatUniform(name: String, v1: Float, v2: Float, v3: Float, v4: Float) {
        if (name !in declaredUniforms) return
        runCatching { runtimeShader.setFloatUniform(name, v1, v2, v3, v4) }
    }

    override fun setIntUniform(name: String, v1: Int) {
        if (name !in declaredUniforms) return
        runCatching { runtimeShader.setIntUniform(name, v1) }
    }

    override fun setInputShader(name: String, shader: PlatformRuntimeShader) {
        if (name !in declaredUniforms) return
        val childNative = shader.getNativeShader() ?: return
        runCatching {
            runtimeShader.setInputShader(name, childNative)
        }
    }

    override fun setInputBitmap(name: String, bitmap: ImageBitmap) {
        if (name !in declaredUniforms) return
        runCatching {
            val androidBitmap = bitmap.asAndroidBitmap()
            val bitmapShader = android.graphics.BitmapShader(
                androidBitmap,
                android.graphics.Shader.TileMode.CLAMP,
                android.graphics.Shader.TileMode.CLAMP
            )
            runtimeShader.setInputShader(name, bitmapShader)
        }
    }

    override fun toBrush(): Brush = cachedBrush

    override fun toRenderEffect(
        contentUniformName: String,
        innerEffect: RenderEffect?
    ): RenderEffect? {
        return try {
            val shaderEffect = AndroidRenderEffect.createRuntimeShaderEffect(
                runtimeShader,
                contentUniformName
            )
            val finalEffect = if (innerEffect != null) {
                AndroidRenderEffect.createChainEffect(
                    shaderEffect,
                    innerEffect.asAndroidRenderEffect()
                )
            } else {
                shaderEffect
            }
            finalEffect.asComposeRenderEffect()
        } catch (e: Throwable) {
            println("================ ANDROID RENDER EFFECT ERROR ================")
            println(e.message)
            println("========================================================")
            null
        }
    }
}