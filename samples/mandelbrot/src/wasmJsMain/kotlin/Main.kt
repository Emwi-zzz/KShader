import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import dev.emwi.zzz.kshader.sample.mandelbrot.MandelbrotApp

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    ComposeViewport {
        MandelbrotApp()
    }
}
