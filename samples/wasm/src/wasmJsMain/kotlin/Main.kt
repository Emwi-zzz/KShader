package dev.emwi.zzz.kotlin.kshader.sample

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.Button
import androidx.compose.material.DropdownMenu
import androidx.compose.material.DropdownMenuItem
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Slider
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.ComposeViewport
import dev.emwi.zzz.kshader.common.ShaderEffect
import dev.emwi.zzz.kshader.common.annotation.Shader
import dev.emwi.zzz.kshader.compose.drawWithShader
import dev.emwi.zzz.kshader.runtime.builtin.function.cos
import dev.emwi.zzz.kshader.runtime.builtin.function.length
import dev.emwi.zzz.kshader.runtime.builtin.function.sin
import dev.emwi.zzz.kshader.runtime.builtin.function.smoothstep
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
import kotlin.math.roundToInt

/**
 * The @notargs raymarching tunnel shader written in Kotlin using the @Shader compiler plugin.
 * Source: https://twitter.com/notargs/status/1250468645030858753
 */
@Shader
class TunnelShader(
    val iTime: Float,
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

@Shader
class PlasmaShader(
    val iTime: Float,
    val iResolution: Float2,
) {
    fun main(fragCoord: Float2): Half4 {
        val uv = Float2(fragCoord.x / iResolution.x, fragCoord.y / iResolution.y)
        val p = uv * 6.0 - 3.0
        val v = sin(p.x + iTime) + sin(p.y + iTime * 0.7) + sin(length(p) - iTime * 1.5)
        val r = 0.5 + 0.5 * sin(v)
        val g = 0.5 + 0.5 * sin(v + 2.094)
        val b = 0.5 + 0.5 * sin(v + 4.188)
        return Half4(r.toFloat(), g.toFloat(), b.toFloat(), 1.0f)
    }
}

@Shader
class RippleShader(
    val iTime: Float,
    val iResolution: Float2,
) {
    fun main(fragCoord: Float2): Half4 {
        val aspect = iResolution.x / iResolution.y
        val p = Float2(
            (fragCoord.x / iResolution.x - 0.5) * 2.0 * aspect,
            (fragCoord.y / iResolution.y - 0.5) * 2.0,
        )
        val d = length(p)
        val wave = 0.5 + 0.5 * sin(d * 20.0 - iTime * 4.0)
        val ring = smoothstep(0.2, 0.9, wave)
        val fade = 1.0 / (1.0 + d * d * 1.8)
        val r = ring * fade * 0.25 + 0.04
        val g = ring * fade * 0.8 + 0.06
        val b = (0.35 + 0.65 * ring) * fade + 0.1
        return Half4(r.toFloat(), g.toFloat(), b.toFloat(), 1.0f)
    }
}

@Shader
class MetaballsShader(
    val iTime: Float,
    val iResolution: Float2,
) {
    fun main(fragCoord: Float2): Half4 {
        val aspect = iResolution.x / iResolution.y
        val p = Float2(
            (fragCoord.x / iResolution.x - 0.5) * 2.0 * aspect,
            (fragCoord.y / iResolution.y - 0.5) * 2.0,
        )
        val c1 = Float2(sin(iTime * 0.9) * 0.65, cos(iTime * 1.1) * 0.45)
        val c2 = Float2(cos(iTime * 0.7) * 0.7, sin(iTime * 0.8) * 0.5)
        val c3 = Float2(sin(iTime * 0.6 + 2.0) * 0.5, cos(iTime * 0.9 + 1.0) * 0.55)
        val field = 0.14 / (length(p - c1) + 0.05) +
            0.14 / (length(p - c2) + 0.05) +
            0.12 / (length(p - c3) + 0.05)
        val glow = smoothstep(0.75, 1.35, field)
        val r = 0.06 + glow * 0.92
        val g = 0.08 + glow * (0.35 + 0.25 * sin(iTime))
        val b = 0.18 + glow * 0.72
        return Half4(r.toFloat(), g.toFloat(), b.toFloat(), 1.0f)
    }
}

@Shader
class CheckerWarpShader(
    val iTime: Float,
    val iResolution: Float2,
) {
    fun main(fragCoord: Float2): Half4 {
        val aspect = iResolution.x / iResolution.y
        val uv = Float2(
            (fragCoord.x / iResolution.x - 0.5) * 2.0 * aspect,
            (fragCoord.y / iResolution.y - 0.5) * 2.0,
        )
        val warp = Float2(
            uv.x + 0.25 * sin(uv.y * 4.0 + iTime * 1.6),
            uv.y + 0.25 * cos(uv.x * 4.0 - iTime * 1.3),
        )
        val checker = sin(warp.x * 10.0) * sin(warp.y * 10.0)
        val mask = smoothstep(-0.1, 0.1, checker)
        val tint = 0.5 + 0.5 * sin(length(uv) * 3.0 - iTime)
        val r = 0.08 + mask * (0.45 + 0.45 * tint)
        val g = 0.1 + mask * (0.85 - 0.35 * tint)
        val b = 0.18 + mask * 0.75
        return Half4(r.toFloat(), g.toFloat(), b.toFloat(), 1.0f)
    }
}

enum class ShaderPreset(
    val label: String,
    val createEffect: (time: Float, resolution: Float2) -> ShaderEffect,
) {
    Tunnel("Tunnel", { time, resolution -> TunnelShader(time, resolution) }),
    Plasma("Plasma", { time, resolution -> PlasmaShader(time, resolution) }),
    Ripple("Ripple", { time, resolution -> RippleShader(time, resolution) }),
    Metaballs("Metaballs", { time, resolution -> MetaballsShader(time, resolution) }),
    CheckerWarp("Checker Warp", { time, resolution -> CheckerWarpShader(time, resolution) }),
}

@Composable
fun ShaderGalleryView() {
    var time by rememberSaveable { mutableFloatStateOf(0f) }
    var isActive by rememberSaveable { mutableStateOf(false) }
    var selectedPreset by remember { mutableStateOf(ShaderPreset.Tunnel) }
    var menuExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(isActive) {
        if (!isActive) return@LaunchedEffect
        var lastFrameNanos = withFrameNanos { it }
        while (true) {
            withFrameNanos { frameNanos ->
                val deltaSeconds = (frameNanos - lastFrameNanos) / 1_000_000_000f
                time = (time + deltaSeconds) % 100f
                lastFrameNanos = frameNanos
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .drawWithShader {
                selectedPreset.createEffect(time, Float2(size.width.toDouble(), size.height.toDouble()))
            }
    ) {
        Slider(
            value = time.coerceIn(0f, 100f),
            onValueChange = { time = it },
            valueRange = 0f..100f
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Button(onClick = { isActive = !isActive }) {
                Text(if (isActive) "STOP" else "GO")
            }
            Text(
                text = formatTwoDecimals(time),
                modifier = Modifier.width(64.dp),
                style = TextStyle(fontFeatureSettings = "tnum"),
                textAlign = TextAlign.Center,
            )
            Box {
                Button(onClick = { menuExpanded = true }) {
                    Text(selectedPreset.label)
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                ) {
                    ShaderPreset.entries.forEach { preset ->
                        DropdownMenuItem(
                            onClick = {
                                selectedPreset = preset
                                menuExpanded = false
                            },
                        ) {
                            Text(preset.label)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun App() {
    MaterialTheme {
        ShaderGalleryView()
    }
}

private fun formatTwoDecimals(value: Float): String {
    val hundredths = (value * 100f).roundToInt()
    val whole = hundredths / 100
    val frac = (hundredths % 100).let { if (it < 0) -it else it }
    val fracStr = if (frac < 10) "0$frac" else "$frac"
    return "$whole.$fracStr"
}

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    ComposeViewport {
        App()
    }
}
