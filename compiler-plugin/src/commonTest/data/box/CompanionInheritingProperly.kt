import dev.emwi.zzz.kshader.runtime.annotation.Shader
import dev.emwi.zzz.kshader.runtime.CompiledShader

@Shader
class ShaderClass

fun box(): String {
    val comp = ShaderClass

    return if (comp is CompiledShader) "OK" else "Fail:\nShaderClass's companion object do not inherit CompiledShader interface"
}