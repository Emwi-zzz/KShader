package dev.emwi.zzz.kshader.plugin.fir

import dev.emwi.zzz.kshader.plugin.common.KShaderClassId
import org.jetbrains.kotlin.fir.extensions.predicate.DeclarationPredicate

object KShaderFirPredicates {
    val shader = DeclarationPredicate.create {
        annotated(KShaderClassId.shaderAnnotation.asSingleFqName())
    }
}