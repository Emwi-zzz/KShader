package dev.emwi.zzz.kshader.plugin.fir.chekers

import dev.emwi.zzz.kshader.plugin.fir.KShaderFirPredicates
import dev.emwi.zzz.kshader.plugin.fir.chekers.diagnostics.KShaderFirDiagnostics
import org.jetbrains.kotlin.KtSourceElement
import org.jetbrains.kotlin.diagnostics.DiagnosticReporter
import org.jetbrains.kotlin.diagnostics.reportOn
import org.jetbrains.kotlin.fir.FirElement
import org.jetbrains.kotlin.fir.analysis.checkers.MppCheckerKind
import org.jetbrains.kotlin.fir.analysis.checkers.context.CheckerContext
import org.jetbrains.kotlin.fir.analysis.checkers.declaration.FirRegularClassChecker
import org.jetbrains.kotlin.fir.declarations.FirNamedFunction
import org.jetbrains.kotlin.fir.declarations.FirRegularClass
import org.jetbrains.kotlin.fir.declarations.processAllDeclarations
import org.jetbrains.kotlin.fir.expressions.FirFunctionCall
import org.jetbrains.kotlin.fir.extensions.predicateBasedProvider
import org.jetbrains.kotlin.fir.references.toResolvedNamedFunctionSymbol
import org.jetbrains.kotlin.fir.symbols.SymbolInternals
import org.jetbrains.kotlin.fir.symbols.impl.FirNamedFunctionSymbol
import org.jetbrains.kotlin.fir.visitors.FirVisitorVoid

@OptIn(SymbolInternals::class)
class KShaderFirRecursionChecker : FirRegularClassChecker(MppCheckerKind.Common) {
    private data class CallEdge(
        val target: FirNamedFunctionSymbol,
        val source: KtSourceElement?,
    )

    context(context: CheckerContext, reporter: DiagnosticReporter)
    override fun check(declaration: FirRegularClass) {
        if (!context.session.predicateBasedProvider.matches(KShaderFirPredicates.shaderClass, declaration)) return

        val functionsBySymbol = mutableMapOf<FirNamedFunctionSymbol, FirNamedFunction>()
        declaration.processAllDeclarations(context.session) { symbol ->
            val fn = symbol.fir as? FirNamedFunction
            if (fn != null) {
                functionsBySymbol[fn.symbol] = fn
            }
        }
        if (functionsBySymbol.isEmpty()) return

        val callGraph = mutableMapOf<FirNamedFunctionSymbol, List<CallEdge>>()
        for ((symbol, fn) in functionsBySymbol) {
            val edges = mutableListOf<CallEdge>()
            fn.body?.accept(object : FirVisitorVoid() {
                override fun visitElement(element: FirElement) {
                    element.acceptChildren(this)
                }

                override fun visitFunctionCall(functionCall: FirFunctionCall) {
                    val callee = functionCall.calleeReference.toResolvedNamedFunctionSymbol()
                    if (callee != null && callee in functionsBySymbol) {
                        edges += CallEdge(callee, functionCall.source)
                    }
                    super.visitFunctionCall(functionCall)
                }
            })
            callGraph[symbol] = edges
        }

        val stack = mutableListOf<FirNamedFunctionSymbol>()
        val visiting = mutableSetOf<FirNamedFunctionSymbol>()
        val visited = mutableSetOf<FirNamedFunctionSymbol>()

        fun dfs(current: FirNamedFunctionSymbol) {
            visiting += current
            stack += current

            for (edge in callGraph[current].orEmpty()) {
                val target = edge.target
                if (target in visiting) {
                    val cycleStart = stack.indexOf(target)
                    val cycle = (stack.subList(cycleStart, stack.size) + target)
                        .joinToString(" -> ") { it.name.asString() }
                    reporter.reportOn(
                        source = edge.source ?: functionsBySymbol[current]?.source,
                        factory = KShaderFirDiagnostics.RECURSION_NOT_ALLOWED_IN_SHADER,
                        a = cycle,
                    )
                } else if (target !in visited) {
                    dfs(target)
                }
            }

            stack.removeAt(stack.lastIndex)
            visiting -= current
            visited += current
        }

        for (symbol in functionsBySymbol.keys) {
            if (symbol !in visited) {
                dfs(symbol)
            }
        }
    }
}
