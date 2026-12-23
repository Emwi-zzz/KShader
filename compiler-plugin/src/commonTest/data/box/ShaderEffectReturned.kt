import dev.emwi.zzz.kshader.common.ShaderEffect
import dev.emwi.zzz.kshader.common.ShaderUniformValue
import dev.emwi.zzz.kshader.common.annotation.Shader

@Shader
class PulseShader(val time: Double, val count: Int)

fun box(): String {
    val effect: ShaderEffect = PulseShader.invoke(time = 1.5, count = 3)
    if (effect.compiledShader !== PulseShader) return "Fail: compiledShader mismatch"
    if (effect.uniforms.size != 2) return "Fail: expected 2 uniforms, got ${effect.uniforms.size}"

    val u0 = effect.uniforms[0]
    val u1 = effect.uniforms[1]
    if (u0.name != "time" || u0.value != ShaderUniformValue.FloatValue(1.5)) {
        return "Fail: unexpected first uniform $u0"
    }
    if (u1.name != "count" || u1.value != ShaderUniformValue.IntValue(3)) {
        return "Fail: unexpected second uniform $u1"
    }
    return "OK"
}
