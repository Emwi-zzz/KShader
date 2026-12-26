package dev.emwi.zzz.kshader.plugin.fir.chekers

import dev.emwi.zzz.kshader.plugin.common.KShaderClassId
import dev.emwi.zzz.kshader.plugin.fir.KShaderFirPredicates
import dev.emwi.zzz.kshader.plugin.fir.chekers.diagnostics.KShaderFirDiagnostics
import org.jetbrains.kotlin.descriptors.Modality
import org.jetbrains.kotlin.descriptors.isClass
import org.jetbrains.kotlin.diagnostics.DiagnosticReporter
import org.jetbrains.kotlin.diagnostics.reportOn
import org.jetbrains.kotlin.fir.analysis.checkers.MppCheckerKind
import org.jetbrains.kotlin.fir.analysis.checkers.context.CheckerContext
import org.jetbrains.kotlin.fir.analysis.checkers.declaration.FirRegularClassChecker
import org.jetbrains.kotlin.fir.declarations.FirRegularClass
import org.jetbrains.kotlin.fir.declarations.getAnnotationByClassId
import org.jetbrains.kotlin.fir.declarations.utils.modality
import org.jetbrains.kotlin.fir.extensions.predicateBasedProvider
import org.jetbrains.kotlin.fir.types.resolvedType

class KShaderFirAnnotationChecker : FirRegularClassChecker(MppCheckerKind.Common) {
    context(context: CheckerContext, reporter: DiagnosticReporter)
    override fun check(declaration: FirRegularClass) {
        val isShaderAnnotated = context.session.predicateBasedProvider.matches(KShaderFirPredicates.shaderClass, declaration)
        if (!isShaderAnnotated) return

        val isInvalidTarget = !declaration.classKind.isClass || declaration.modality != Modality.FINAL

        if (isInvalidTarget) {
            val annotation = declaration.symbol.getAnnotationByClassId(KShaderClassId.shaderAnnotation, context.session)
                ?: error("Unexpected missing annotation for declaration: ${declaration.symbol.classId.asSingleFqName()}")

            reporter.reportOn(
                source = annotation.source ?: declaration.source,
                factory = KShaderFirDiagnostics.WRONG_SHADER_ANNOTATION_TARGET,
                a = annotation.resolvedType,
            )
        }
    }
}