package dev.emwi.zzz.kshader.plugin.test.runners

import org.jetbrains.kotlin.test.directives.CodegenTestDirectives
import org.jetbrains.kotlin.test.directives.model.SimpleDirective

//internal expect val ignoreDexingDirective: SimpleDirective

internal val ignoreDexingDirective: SimpleDirective
    get() = CodegenTestDirectives.IGNORE_DEXING