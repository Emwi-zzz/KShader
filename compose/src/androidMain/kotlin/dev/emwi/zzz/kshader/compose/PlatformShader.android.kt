package dev.emwi.zzz.kshader.compose

import android.graphics.RenderEffect as AndroidRenderEffect
import android.graphics.RuntimeShader
import android.os.Build
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.asComposeRenderEffect
import dev.emwi.zzz.kshader.common.ShaderUniform
import dev.emwi.zzz.kshader.common.ShaderUniformValue

actual class PlatformShader actual constructor(shaderCode: String) {
    private val runtimeShader: Any? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && shaderCode.isNotBlank()) {
            RuntimeShader(shaderCode)
        } else {
            null
        }
    private val childCache = mutableMapOf<String, PlatformShader>()

    actual val isSupported: Boolean
        get() = runtimeShader != null

    actual fun updateUniforms(uniforms: List<ShaderUniform>) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val shader = runtimeShader as? RuntimeShader ?: return
        for (uniform in uniforms) {
            when (val value = uniform.value) {
                is ShaderUniformValue.BoolValue -> shader.setIntUniform(uniform.name, if (value.value) 1 else 0)
                is ShaderUniformValue.IntValue -> shader.setIntUniform(uniform.name, value.value)
                is ShaderUniformValue.FloatValue -> shader.setFloatUniform(uniform.name, value.value.toFloat())
                is ShaderUniformValue.HalfValue -> shader.setFloatUniform(uniform.name, value.value)
                is ShaderUniformValue.FloatVecValue -> shader.setFloatUniform(uniform.name, value.values)
                is ShaderUniformValue.IntVecValue -> shader.setIntUniform(uniform.name, value.values)
                is ShaderUniformValue.ChildShaderValue -> {
                    val child = childCache.getOrPut(value.effect.shaderCode) {
                        PlatformShader(value.effect.shaderCode)
                    }
                    child.updateUniforms(value.effect.uniforms)
                    (child.runtimeShader as? RuntimeShader)?.let {
                        shader.setInputShader(uniform.name, it)
                    }
                }
            }
        }
    }

    actual fun toBrush(): Brush? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return null
        val shader = runtimeShader as? RuntimeShader ?: return null
        return ShaderBrush(shader)
    }

    actual fun asRenderEffect(uniformName: String): RenderEffect? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return null
        val shader = runtimeShader as? RuntimeShader ?: return null
        return AndroidRenderEffect.createRuntimeShaderEffect(shader, uniformName).asComposeRenderEffect()
    }
}
