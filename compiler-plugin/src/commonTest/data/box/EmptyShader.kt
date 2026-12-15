import dev.emwi.zzz.kshader.runtime.annotation.Shader

@Shader
class EmptyShader

fun box(): String {
    val actual = EmptyShader.shaderCode
    val expected = ""

    return if (actual == expected) "OK" else "Fail:\nExpected: $expected\nActual:   $actual"
}
