import dev.emwi.zzz.kshader.runtime.annotation.Shader

@Shader
class SkiaShaderTest(val x: Float) {
}

fun main(){
    SkiaShaderTest.invoke(1f)
    print(SkiaShaderTest.skslString)
}