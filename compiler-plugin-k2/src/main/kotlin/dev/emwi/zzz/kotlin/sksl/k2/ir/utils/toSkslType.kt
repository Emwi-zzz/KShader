package dev.emwi.zzz.kotlin.sksl.k2.ir.utils

import org.jetbrains.kotlin.builtins.KotlinBuiltIns.isFloat
import org.jetbrains.kotlin.ir.types.IrType
import org.jetbrains.kotlin.ir.types.isFloat

fun IrType.toSkslType(): String {

    return when {
        isFloat() -> "float"
        else -> toString()
    }
}