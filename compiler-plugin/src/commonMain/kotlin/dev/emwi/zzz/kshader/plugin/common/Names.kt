package dev.emwi.zzz.kshader.plugin.common

import dev.emwi.zzz.kshader.plugin.helpers.classId
import org.jetbrains.kotlin.name.ClassId
import org.jetbrains.kotlin.name.FqName
import org.jetbrains.kotlin.name.Name

const val SHADER_ENTRY_POINT_NAME: String = "main"

object KShaderClassId {
    val shaderAnnotation = dev.emwi.zzz.kshader.common.annotation.Shader::class.classId
    val compiledShaderInterface = ClassId(FqName("dev.emwi.zzz.kshader.runtime"), Name.identifier("CompiledShader"))
    val shaderEffect = ClassId(FqName("dev.emwi.zzz.kshader.common"), Name.identifier("ShaderEffect"))
    val shaderUniform = ClassId(FqName("dev.emwi.zzz.kshader.common"), Name.identifier("ShaderUniform"))
    val shaderUniformValue = ClassId(FqName("dev.emwi.zzz.kshader.common"), Name.identifier("ShaderUniformValue"))
}