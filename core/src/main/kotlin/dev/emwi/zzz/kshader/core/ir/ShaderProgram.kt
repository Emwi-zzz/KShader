package dev.emwi.zzz.kshader.core.ir

import dev.emwi.zzz.kshader.core.ir.expression.Expression
import dev.emwi.zzz.kshader.core.ir.statement.Block
import dev.emwi.zzz.kshader.core.ir.symbol.FunctionSymbol
import dev.emwi.zzz.kshader.core.ir.symbol.GlobalConstantSymbol
import dev.emwi.zzz.kshader.core.ir.symbol.InputSymbol
import dev.emwi.zzz.kshader.core.ir.symbol.ParameterSymbol
import dev.emwi.zzz.kshader.core.ir.symbol.SymbolKey
import dev.emwi.zzz.kshader.core.ir.symbol.key
import dev.emwi.zzz.kshader.core.ir.type.ShaderType

/** A complete, resolved shader program. Runtime uniform values are not part of this model. */
data class ShaderProgram(
    val name: String,
    val stage: ShaderStage = ShaderStage.FRAGMENT,
    val inputs: List<ShaderInput>,
    val constants: List<GlobalConstant> = emptyList(),
    val functions: List<ShaderFunction>,
    val entryPoint: SymbolKey,
    override val source: SourceLocation? = null,
) : IrNode {
    constructor(
        name: String,
        stage: ShaderStage = ShaderStage.FRAGMENT,
        inputs: List<ShaderInput>,
        constants: List<GlobalConstant> = emptyList(),
        functions: List<ShaderFunction>,
        entryPoint: FunctionSymbol,
        source: SourceLocation? = null,
    ) : this(name, stage, inputs, constants, functions, entryPoint.key, source)

    val entryFunction: ShaderFunction
        get() = functions.first { it.symbol.key == entryPoint }

    init {
        require(functions.any { it.symbol.key == entryPoint }) {
            "The entry point must reference a function declared in this program"
        }
    }
}

data class ShaderInput(
    val symbol: InputSymbol,
    val binding: InputBinding = InputBinding(symbol.name),
    override val source: SourceLocation? = null,
) : IrNode

/** Stable external binding information shared by generated source and runtime metadata. */
data class InputBinding(
    val name: String,
    val index: Int? = null,
    val color: Boolean = false,
) {
    init {
        require(name.isNotBlank()) { "Input binding name cannot be blank" }
        require(index == null || index >= 0) { "Input binding index cannot be negative" }
    }
}

data class GlobalConstant(
    val symbol: GlobalConstantSymbol,
    val initializer: Expression,
    override val source: SourceLocation? = null,
) : IrNode

data class ShaderFunction(
    val symbol: FunctionSymbol,
    val parameters: List<ParameterSymbol>,
    val body: Block,
    override val source: SourceLocation? = null,
) : IrNode {
    val returnType: ShaderType get() = symbol.returnType
}
