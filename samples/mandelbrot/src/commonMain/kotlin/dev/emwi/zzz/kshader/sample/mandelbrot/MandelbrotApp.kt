package dev.emwi.zzz.kshader.sample.mandelbrot

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Button
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import dev.emwi.zzz.kshader.common.annotation.Shader
import dev.emwi.zzz.kshader.compose.drawWithShader
import dev.emwi.zzz.kshader.runtime.builtin.function.cos
import dev.emwi.zzz.kshader.runtime.builtin.type.Float2
import dev.emwi.zzz.kshader.runtime.builtin.type.Half4
import dev.emwi.zzz.kshader.runtime.builtin.type.x
import dev.emwi.zzz.kshader.runtime.builtin.type.y
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Interactive Mandelbrot set shader compiled with the KShader @Shader plugin.
 */
@Shader
class MandelbrotShader(
    val center: Float2,
    val zoom: Float,
    val iResolution: Float2,
) {
    fun main(fragCoord: Float2): Half4 {
        val minDim = if (iResolution.x < iResolution.y) iResolution.x else iResolution.y
        val scale = 3.0 / (minDim * zoom)
        val cx = center.x + (fragCoord.x - iResolution.x * 0.5) * scale
        val cy = center.y + (fragCoord.y - iResolution.y * 0.5) * scale

        var zx = 0.0
        var zy = 0.0
        var iter = 0.0
        var escaped = false

        for (i in 0 until 128) {
            if (!escaped) {
                val zx2 = zx * zx
                val zy2 = zy * zy
                if (zx2 + zy2 > 4.0) {
                    escaped = true
                } else {
                    zy = 2.0 * zx * zy + cy
                    zx = zx2 - zy2 + cx
                    iter = iter + 1.0
                }
            }
        }

        if (!escaped) {
            return Half4(0.02f, 0.02f, 0.05f, 1.0f)
        }

        val t = iter / 128.0
        val r = 0.5 + 0.5 * cos(3.0 + t * 25.0 + 0.0)
        val g = 0.5 + 0.5 * cos(3.0 + t * 25.0 + 2.094)
        val b = 0.5 + 0.5 * cos(3.0 + t * 25.0 + 4.188)
        return Half4(r.toFloat(), g.toFloat(), b.toFloat(), 1.0f)
    }
}

private const val DEFAULT_CENTER_X = -0.5
private const val DEFAULT_CENTER_Y = 0.0
private const val DEFAULT_ZOOM = 1.0
private const val MIN_ZOOM = 0.25
private const val MAX_ZOOM = 100_000.0

@Composable
fun MandelbrotApp() {
    MaterialTheme {
        var centerX by remember { mutableDoubleStateOf(DEFAULT_CENTER_X) }
        var centerY by remember { mutableDoubleStateOf(DEFAULT_CENTER_Y) }
        var zoom by remember { mutableDoubleStateOf(DEFAULT_ZOOM) }
        var viewportSize by remember { mutableStateOf(IntSize.Zero) }

        fun resetView() {
            centerX = DEFAULT_CENTER_X
            centerY = DEFAULT_CENTER_Y
            zoom = DEFAULT_ZOOM
        }

        fun applyZoomAt(screenX: Double, screenY: Double, factor: Double) {
            val w = viewportSize.width.toDouble()
            val h = viewportSize.height.toDouble()
            if (w <= 0.0 || h <= 0.0) return

            val minDim = if (w < h) w else h
            val oldScale = 3.0 / (minDim * zoom)
            val worldX = centerX + (screenX - w * 0.5) * oldScale
            val worldY = centerY + (screenY - h * 0.5) * oldScale

            val newZoom = (zoom * factor).coerceIn(MIN_ZOOM, MAX_ZOOM)
            val newScale = 3.0 / (minDim * newZoom)
            zoom = newZoom
            centerX = worldX - (screenX - w * 0.5) * newScale
            centerY = worldY - (screenY - h * 0.5) * newScale
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { viewportSize = it }
                // Android pinch-to-zoom & finger drag + web touch/trackpad pan/zoom
                .pointerInput(Unit) {
                    detectTransformGestures { centroid, pan, gestureZoom, _ ->
                        val w = viewportSize.width.toDouble()
                        val h = viewportSize.height.toDouble()
                        if (w <= 0.0 || h <= 0.0) return@detectTransformGestures

                        val minDim = if (w < h) w else h
                        val scale = 3.0 / (minDim * zoom)
                        centerX -= pan.x.toDouble() * scale
                        centerY -= pan.y.toDouble() * scale

                        if (gestureZoom != 1f) {
                            applyZoomAt(
                                screenX = centroid.x.toDouble(),
                                screenY = centroid.y.toDouble(),
                                factor = gestureZoom.toDouble(),
                            )
                        }
                    }
                }
                // Web mouse wheel / touchpad scroll zoom anchored at pointer position
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            if (event.type == PointerEventType.Scroll) {
                                val change = event.changes.firstOrNull() ?: continue
                                val scrollY = change.scrollDelta.y
                                if (scrollY != 0f) {
                                    val factor = 1.15.pow(-scrollY.toDouble())
                                    applyZoomAt(
                                        screenX = change.position.x.toDouble(),
                                        screenY = change.position.y.toDouble(),
                                        factor = factor,
                                    )
                                    change.consume()
                                }
                            }
                        }
                    }
                }
                // Double-tap / double-click resets view
                .pointerInput(Unit) {
                    detectTapGestures(onDoubleTap = { resetView() })
                }
                .drawWithShader {
                    MandelbrotShader(
                        center = Float2(centerX, centerY),
                        zoom = zoom.toFloat(),
                        iResolution = Float2(size.width.toDouble(), size.height.toDouble()),
                    )
                },
        ) {
            Surface(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(16.dp),
                shape = RoundedCornerShape(24.dp),
                color = Color(0xAA0F172A),
                elevation = 4.dp,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${formatZoom(zoom)}x",
                        modifier = Modifier.width(88.dp),
                        color = Color.White,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                        textAlign = TextAlign.Center,
                    )
                    Button(onClick = { resetView() }) {
                        Text("Reset")
                    }
                }
            }
        }
    }
}

private fun formatZoom(value: Double): String {
    val hundredths = (value * 100.0).roundToInt()
    val whole = hundredths / 100
    val frac = hundredths % 100
    val fracStr = if (frac < 10) "0$frac" else "$frac"
    return "$whole.$fracStr"
}
