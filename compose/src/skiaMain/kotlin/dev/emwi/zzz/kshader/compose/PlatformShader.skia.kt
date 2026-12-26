package dev.emwi.zzz.kshader.compose

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.asComposeShader
import dev.emwi.zzz.kshader.common.ShaderUniform
import dev.emwi.zzz.kshader.common.ShaderUniformValue
import org.jetbrains.skia.ImageFilter
import org.jetbrains.skia.RuntimeEffect
import org.jetbrains.skia.RuntimeShaderBuilder

actual class PlatformShader actual constructor(shaderCode: String) {
    private val runtimeEffect: RuntimeEffect? = if (shaderCode.isNotBlank()) {
        RuntimeEffect.makeForShader(shaderCode)
    } else {
        null
    }
    private val builder: RuntimeShaderBuilder? = runtimeEffect?.let(::RuntimeShaderBuilder)
    private val childCache = mutableMapOf<String, PlatformShader>()

    actual val isSupported: Boolean
        get() = builder != null

    actual fun updateUniforms(uniforms: List<ShaderUniform>) {
        val target = builder ?: return
        for (uniform in uniforms) {
            when (val value = uniform.value) {
                is ShaderUniformValue.BoolValue -> target.uniform(uniform.name, if (value.value) 1 else 0)
                is ShaderUniformValue.IntValue -> target.uniform(uniform.name, value.value)
                is ShaderUniformValue.FloatValue -> target.uniform(uniform.name, value.value.toFloat())
                is ShaderUniformValue.HalfValue -> target.uniform(uniform.name, value.value)
                is ShaderUniformValue.FloatVecValue -> when (value.values.size) {
                    2 -> target.uniform(uniform.name, value.values[0], value.values[1])
                    3 -> target.uniform(uniform.name, value.values[0], value.values[1], value.values[2])
                    4 -> target.uniform(uniform.name, value.values[0], value.values[1], value.values[2], value.values[3])
                    else -> target.uniform(uniform.name, value.values)
                }
                is ShaderUniformValue.IntVecValue -> when (value.values.size) {
                    2 -> target.uniform(uniform.name, value.values[0], value.values[1])
                    3 -> target.uniform(uniform.name, value.values[0], value.values[1], value.values[2])
                    4 -> target.uniform(uniform.name, value.values[0], value.values[1], value.values[2], value.values[3])
                    else -> target.uniform(uniform.name, FloatArray(value.values.size) { value.values[it].toFloat() })
                }
                is ShaderUniformValue.ChildShaderValue -> {
                    val child = childCache.getOrPut(value.effect.shaderCode) {
                        PlatformShader(value.effect.shaderCode)
                    }
                    child.updateUniforms(value.effect.uniforms)
                    child.builder?.makeShader()?.let { target.child(uniform.name, it) }
                }
            }
        }
    }

    actual fun toBrush(): Brush? {
        val target = builder ?: return null
        return ShaderBrush(target.makeShader().asComposeShader())
    }

    actual fun asRenderEffect(uniformName: String): RenderEffect? {
        val target = builder ?: return null
        return ImageFilter.makeRuntimeShader(
            runtimeShaderBuilder = target,
            shaderName = uniformName,
            input = null,
        ).asComposeRenderEffect()
    }
}
