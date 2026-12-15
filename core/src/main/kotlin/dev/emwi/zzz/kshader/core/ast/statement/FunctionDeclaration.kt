package dev.emwi.zzz.kshader.core.ast.statement

import dev.emwi.zzz.kshader.core.ast.Block

data class Parameter(
    val name: String,
    val type: String
)

data class FunctionDeclaration(
    val name: String,
    val returnType: String,
    val parameters: List<Parameter>,
    val body: Block
) : Statement