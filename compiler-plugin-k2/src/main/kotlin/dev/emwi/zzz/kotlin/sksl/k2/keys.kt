package dev.emwi.zzz.kotlin.sksl.k2

import org.jetbrains.kotlin.GeneratedDeclarationKey

sealed class SkslShaderKey : GeneratedDeclarationKey()

data object ShaderCompanionKey: SkslShaderKey()

data object SkslStringKey: SkslShaderKey()

data object ShaderCompanionInvokeKey: SkslShaderKey()