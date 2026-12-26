package dev.emwi.zzz.kshader.plugin.fir.chekers.diagnostics

import org.jetbrains.kotlin.diagnostics.KtDiagnosticsContainer
import org.jetbrains.kotlin.diagnostics.rendering.BaseDiagnosticRendererFactory
import org.jetbrains.kotlin.diagnostics.error1
import org.jetbrains.kotlin.fir.types.ConeKotlinType
import org.jetbrains.kotlin.psi.KtElement


object KShaderFirDiagnostics : KtDiagnosticsContainer() {
    val WRONG_SHADER_ANNOTATION_TARGET by error1<KtElement, ConeKotlinType>()
    val RECURSION_NOT_ALLOWED_IN_SHADER by error1<KtElement, String>()

    override fun getRendererFactory(): BaseDiagnosticRendererFactory {
        return KShaderDiagnosticRendererFactory
    }

}