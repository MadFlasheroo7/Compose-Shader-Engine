package pro.jayeshseth.shaderengine.core

import android.os.Build
import android.util.Log
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.SolidColor

actual class PlatformRuntimeShader actual constructor(shaderSource: String) {

    private val delegate: ShaderDelegate? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            try {
                TiramisuShaderDelegate(ShaderPreprocessor.preprocessForAndroid(shaderSource))
            } catch (e: Throwable) {
                Log.e(
                    "PlatformRuntimeShader",
                    "AGSL compilation failed for shader:\n$shaderSource",
                    e
                )
                null
            }
        } else {
            null
        }

    internal fun getNativeShader(): android.graphics.Shader? = delegate?.getNativeShader()

    actual fun setFloatUniform(name: String, v1: Float) {
        delegate?.setFloatUniform(name, v1)
    }

    actual fun setFloatUniform(name: String, v1: Float, v2: Float) {
        delegate?.setFloatUniform(name, v1, v2)
    }

    actual fun setFloatUniform(name: String, v1: Float, v2: Float, v3: Float) {
        delegate?.setFloatUniform(name, v1, v2, v3)
    }

    actual fun setFloatUniform(name: String, v1: Float, v2: Float, v3: Float, v4: Float) {
        delegate?.setFloatUniform(name, v1, v2, v3, v4)
    }

    actual fun setIntUniform(name: String, v1: Int) {
        delegate?.setIntUniform(name, v1)
    }

    actual fun setInputShader(name: String, shader: PlatformRuntimeShader) {
        delegate?.setInputShader(name, shader)
    }

    actual fun setInputShader(name: String, imageBitmap: ImageBitmap) {
        delegate?.setInputBitmap(name, imageBitmap)
    }

    actual fun setInputBitmap(name: String, bitmap: ImageBitmap) {
        delegate?.setInputBitmap(name, bitmap)
    }

    actual fun toBrush(): Brush {
        return delegate?.toBrush() ?: SolidColor(Color.Transparent)
    }

    actual fun toRenderEffect(
        contentUniformName: String,
        innerEffect: RenderEffect?
    ): RenderEffect? {
        return delegate?.toRenderEffect(contentUniformName, innerEffect)
    }
}