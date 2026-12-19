package dev.emwi.zzz.kshader.common.annotation

enum class ShaderType{
    FRAGMENT,
}
@Target(AnnotationTarget.CLASS)
annotation class Shader(
    val shaderType: ShaderType = ShaderType.FRAGMENT,
)