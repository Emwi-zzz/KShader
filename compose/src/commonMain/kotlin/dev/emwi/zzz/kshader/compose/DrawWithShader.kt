package dev.emwi.zzz.kshader.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import dev.emwi.zzz.kshader.common.ShaderEffect

/**
 * Draws the given [shader] behind the composable's content.
 */
fun Modifier.drawWithShader(shader: ShaderEffect): Modifier = composed {
    val platformShader = rememberPlatformShader(shader)
    drawBehind {
        if (!platformShader.isSupported) return@drawBehind
        platformShader.updateUniforms(shader.uniforms)
        val brush = platformShader.toBrush() ?: return@drawBehind
        drawRect(brush = brush)
    }
}

/**
 * Draws the shader returned by [shader] behind the composable's content.
 *
 * State reads inside [shader] happen during the draw phase, avoiding recomposition on animated frames.
 */
fun Modifier.drawWithShader(shader: DrawScope.() -> ShaderEffect): Modifier = composed {
    val cache = remember { mutableMapOf<String, PlatformShader>() }
    drawBehind {
        val effect = shader()
        val platformShader = cache.getOrPut(effect.shaderCode) { PlatformShader(effect.shaderCode) }
        if (!platformShader.isSupported) return@drawBehind
        platformShader.updateUniforms(effect.uniforms)
        val brush = platformShader.toBrush() ?: return@drawBehind
        drawRect(brush = brush)
    }
}

/**
 * Draws the shader returned by [shader] on top of the composable's content.
 */
fun Modifier.shaderOverlay(shader: DrawScope.() -> ShaderEffect): Modifier = composed {
    val cache = remember { mutableMapOf<String, PlatformShader>() }
    drawWithContent {
        drawContent()
        val effect = shader()
        val platformShader = cache.getOrPut(effect.shaderCode) { PlatformShader(effect.shaderCode) }
        if (!platformShader.isSupported) return@drawWithContent
        platformShader.updateUniforms(effect.uniforms)
        val brush = platformShader.toBrush() ?: return@drawWithContent
        drawRect(brush = brush)
    }
}

/**
 * Applies a fragment shader as a Compose [androidx.compose.ui.graphics.RenderEffect] to this composable's layer.
 */
fun Modifier.shaderRenderEffect(
    shader: ShaderEffect,
    uniformName: String = "content",
): Modifier = composed {
    val platformShader = rememberPlatformShader(shader)
    graphicsLayer {
        if (!platformShader.isSupported) return@graphicsLayer
        platformShader.updateUniforms(shader.uniforms)
        renderEffect = platformShader.asRenderEffect(uniformName)
    }
}

/**
 * Applies a fragment shader as a Compose [androidx.compose.ui.graphics.RenderEffect],
 * reading [androidx.compose.runtime.State] in the layer block.
 */
fun Modifier.shaderRenderEffect(
    uniformName: String = "content",
    shader: () -> ShaderEffect,
): Modifier = composed {
    val cache = remember { mutableMapOf<String, PlatformShader>() }
    graphicsLayer {
        val effect = shader()
        val platformShader = cache.getOrPut(effect.shaderCode) { PlatformShader(effect.shaderCode) }
        if (!platformShader.isSupported) return@graphicsLayer
        platformShader.updateUniforms(effect.uniforms)
        renderEffect = platformShader.asRenderEffect(uniformName)
    }
}
