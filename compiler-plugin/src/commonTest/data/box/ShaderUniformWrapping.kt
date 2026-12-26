import dev.emwi.zzz.kshader.common.ShaderEffect
import dev.emwi.zzz.kshader.common.ShaderUniformValue
import dev.emwi.zzz.kshader.common.annotation.Shader
import dev.emwi.zzz.kshader.runtime.builtin.type.ChildShader
import dev.emwi.zzz.kshader.runtime.builtin.type.Float2
import dev.emwi.zzz.kshader.runtime.builtin.type.Half4
import dev.emwi.zzz.kshader.runtime.builtin.type.Int2

@Shader
class InnerShader(val gain: Float) {
    fun main(coord: Float2): Half4 = Half4(gain, gain, gain, 1.0f)
}

@Shader
class OuterShader(
    val flag: Boolean,
    val ratio: Float,
    val offset: Float2,
    val grid: Int2,
    val bg: ChildShader,
) {
    fun main(coord: Float2): Half4 = bg.eval(coord)
}

fun box(): String {
    if (!InnerShader.shaderCode.contains("uniform half gain;")) {
        return "Fail: missing gain uniform in InnerShader:\n${InnerShader.shaderCode}"
    }
    val inner: ShaderEffect = InnerShader(gain = 0.5f)
    val outer: ShaderEffect = OuterShader(
        flag = true,
        ratio = 0.25f,
        offset = Float2(1.0, 2.0),
        grid = Int2(3, 4),
        bg = ChildShader(inner),
    )

    if (outer.uniforms.size != 5) return "Fail: expected 5 uniforms, got ${outer.uniforms.size}"
    if (outer.uniforms[0].value != ShaderUniformValue.BoolValue(true)) return "Fail: flag"
    if (outer.uniforms[1].value != ShaderUniformValue.HalfValue(0.25f)) return "Fail: ratio"
    if (outer.uniforms[2].value != ShaderUniformValue.FloatVecValue(floatArrayOf(1.0f, 2.0f))) return "Fail: offset"
    if (outer.uniforms[3].value != ShaderUniformValue.IntVecValue(intArrayOf(3, 4))) return "Fail: grid"
    val childVal = outer.uniforms[4].value as? ShaderUniformValue.ChildShaderValue
        ?: return "Fail: bg is not ChildShaderValue"
    if (childVal.effect !== inner) return "Fail: child effect mismatch"

    return "OK"
}
