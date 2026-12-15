package dev.emwi.zzz.kshader.core.ast.statement

data class UniformDeclaration(
    val name: String,
    val type: String
) : Statement