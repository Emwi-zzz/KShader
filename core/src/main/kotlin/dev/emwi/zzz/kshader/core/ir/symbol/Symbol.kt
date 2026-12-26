package dev.emwi.zzz.kshader.core.ir.symbol

import dev.emwi.zzz.kshader.core.ir.type.ShaderType
import kotlin.jvm.JvmInline

/**
 * Identity of a resolved declaration. IDs must be unique within a program.
 * Names are used for diagnostics and readable output, not symbol resolution.
 */
sealed interface Symbol {
    val id: Int
    val name: String
}

/** Stable resolution key. Declaration names and types do not participate in identity. */
@JvmInline
value class SymbolKey(val id: Int)

val Symbol.key: SymbolKey get() = SymbolKey(id)

sealed interface ValueSymbol : Symbol {
    val type: ShaderType
}

data class InputSymbol(
    override val id: Int,
    override val name: String,
    override val type: ShaderType,
) : ValueSymbol

data class GlobalConstantSymbol(
    override val id: Int,
    override val name: String,
    override val type: ShaderType,
) : ValueSymbol

data class ParameterSymbol(
    override val id: Int,
    override val name: String,
    override val type: ShaderType,
) : ValueSymbol

data class LocalSymbol(
    override val id: Int,
    override val name: String,
    override val type: ShaderType,
    val mutable: Boolean,
) : ValueSymbol

data class FunctionSymbol(
    override val id: Int,
    override val name: String,
    val returnType: ShaderType,
) : Symbol

data class StructFieldSymbol(
    override val id: Int,
    override val name: String,
    override val type: ShaderType,
) : ValueSymbol
