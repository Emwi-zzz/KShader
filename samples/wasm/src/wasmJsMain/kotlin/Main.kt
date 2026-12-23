package dev.emwi.zzz.kotlin.sksl.sample

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.ComposeViewport
import dev.emwi.zzz.kshader.common.annotation.Shader
import dev.emwi.zzz.kshader.compose.drawWithShader
import dev.emwi.zzz.kshader.runtime.builtin.function.cos
import dev.emwi.zzz.kshader.runtime.builtin.function.length
import dev.emwi.zzz.kshader.runtime.builtin.function.sin
import dev.emwi.zzz.kshader.runtime.builtin.type.Float2
import dev.emwi.zzz.kshader.runtime.builtin.type.Float2x2
import dev.emwi.zzz.kshader.runtime.builtin.type.Float3
import dev.emwi.zzz.kshader.runtime.builtin.type.Half4
import dev.emwi.zzz.kshader.runtime.builtin.type.minus
import dev.emwi.zzz.kshader.runtime.builtin.type.times
import dev.emwi.zzz.kshader.runtime.builtin.type.x
import dev.emwi.zzz.kshader.runtime.builtin.type.xy
import dev.emwi.zzz.kshader.runtime.builtin.type.y
import dev.emwi.zzz.kshader.runtime.builtin.type.z
import kotlinx.browser.document

/**
 * The @notargs raymarching tunnel shader written in Kotlin using the @Shader compiler plugin.
 * Source: https://twitter.com/notargs/status/1250468645030858753
 */
@Shader
class TunnelShader(
    val iTime: Double,
    val iResolution: Float2,
) {
    fun f(p: Float3): Double {
        val pz = p.z - iTime * 10.0
        val a = pz * 0.1
        val pxy = p.xy * Float2x2(cos(a), sin(a), -sin(a), cos(a))
        return 0.1 - length(cos(pxy) + sin(Float2(p.y, pz)))
    }

    fun main(fragCoord: Float2): Half4 {
        val d = 0.5 - Float3(fragCoord.xy, 1.0) / iResolution.y
        var p = Float3(0.0)
        for (i in 0 until 32) {
            p = p + d * f(p)
        }
        val col = (sin(p) + Float3(2.0, 5.0, 12.0)) / length(p)
        return Half4(col.x.toFloat(), col.y.toFloat(), col.z.toFloat(), 1.0f)
    }
}

@Composable
fun TunnelShaderView() {
    val timeSeconds by produceState(0f) {
        val startNanos = withFrameNanos { it }
        while (true) {
            withFrameNanos { frameTimeNanos ->
                value = (frameTimeNanos - startNanos) / 1_000_000_000f
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawWithShader {
                TunnelShader.invoke(
                    iTime = timeSeconds.toDouble(),
                    iResolution = Float2(size.width.toDouble(), size.height.toDouble()),
                )
            },
    )
}

@Composable
fun App() {
    MaterialTheme {
        TunnelShaderView()
    }
}

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    val container = document.getElementById("compose-container")
    if (container != null) {
        ComposeViewport("compose-container") {
            App()
        }
    } else {
        ComposeViewport {
            App()
        }
    }
}
