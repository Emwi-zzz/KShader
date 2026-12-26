package dev.emwi.zzz.kshader.runtime.builtin.type

import dev.emwi.zzz.kshader.common.Builtin
import dev.emwi.zzz.kshader.common.ShaderEffect
import dev.emwi.zzz.kshader.common.annotation.IntrinsicType
import dev.emwi.zzz.kshader.common.annotation.ShaderIntrinsic
import dev.emwi.zzz.kshader.common.annotation.ShaderIntrinsicType

@ShaderIntrinsicType(IntrinsicType.CHILD_SHADER)
class ChildShader(val effect: ShaderEffect) {
    @ShaderIntrinsic(Builtin.EVAL)
    fun eval(coord: Float2): Half4 = error("Shader intrinsic")
}
