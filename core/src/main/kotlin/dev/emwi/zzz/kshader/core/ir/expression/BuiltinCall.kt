package dev.emwi.zzz.kshader.core.ir.expression

import dev.emwi.zzz.kshader.common.Builtin
import dev.emwi.zzz.kshader.common.annotation.InternalKShaderApi
import dev.emwi.zzz.kshader.core.ir.SourceLocation
import dev.emwi.zzz.kshader.core.ir.type.ShaderType

data class BuiltinCall @OptIn(InternalKShaderApi::class) constructor(
    val builtin: Builtin,
    val arguments: List<Expression>,
    override val type: ShaderType,
    override val source: SourceLocation? = null,
) : Expression
