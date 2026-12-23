package dev.emwi.zzz.kshader.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.RenderEffect
import dev.emwi.zzz.kshader.common.ShaderEffect
import dev.emwi.zzz.kshader.common.ShaderUniform

expect class PlatformShader(shaderCode: String) {
    val isSupported: Boolean
    fun updateUniforms(uniforms: List<ShaderUniform>)
    fun toBrush(): Brush?
    fun asRenderEffect(uniformName: String): RenderEffect?
}

@Composable
fun rememberPlatformShader(effect: ShaderEffect): PlatformShader {
    return remember(effect.shaderCode) {
        PlatformShader(effect.shaderCode)
    }
}
