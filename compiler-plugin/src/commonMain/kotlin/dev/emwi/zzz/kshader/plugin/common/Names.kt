package dev.emwi.zzz.kshader.plugin.common

import org.jetbrains.kotlin.name.ClassId
import org.jetbrains.kotlin.name.FqName
import org.jetbrains.kotlin.name.Name

object KShaderClassId {
    val shaderAnnotation = ClassId(FqName("dev.emwi.zzz.kshader.runtime.annotation"), Name.identifier("Shader"))
    val compiledShaderInterface = ClassId(FqName("dev.emwi.zzz.kshader.runtime"), Name.identifier("CompiledShader"))
}