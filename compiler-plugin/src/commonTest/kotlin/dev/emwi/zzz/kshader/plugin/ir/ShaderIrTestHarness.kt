package dev.emwi.zzz.kshader.plugin.ir

import com.tschuchort.compiletesting.KotlinCompilation
import com.tschuchort.compiletesting.SourceFile
import dev.emwi.zzz.kshader.core.ir.ShaderProgram
import org.jetbrains.kotlin.backend.common.extensions.IrGenerationExtension
import org.jetbrains.kotlin.backend.common.extensions.IrPluginContext
import org.jetbrains.kotlin.compiler.plugin.CompilerPluginRegistrar
import org.jetbrains.kotlin.compiler.plugin.ExperimentalCompilerApi
import org.jetbrains.kotlin.config.CompilerConfiguration
import org.jetbrains.kotlin.ir.IrElement
import org.jetbrains.kotlin.ir.declarations.IrClass
import org.jetbrains.kotlin.ir.declarations.IrDeclarationContainer
import org.jetbrains.kotlin.ir.declarations.IrModuleFragment
import org.jetbrains.kotlin.ir.visitors.IrVisitorVoid
import org.jetbrains.kotlin.ir.visitors.acceptChildrenVoid
import org.jetbrains.kotlin.ir.visitors.acceptVoid
import kotlin.test.assertEquals

@OptIn(ExperimentalCompilerApi::class)
fun compileToShaderIr(
    source: String,
    className: String,
    entryPointName: String = "main",
    extraSources: List<SourceFile> = emptyList(),
): ShaderProgram {
    var resultProgram: ShaderProgram? = null
    var capturedError: Throwable? = null

    val captureRegistrar = object : CompilerPluginRegistrar() {
        override val pluginId: String = "dev.emwi.zzz.kshader.test-capture"
        override val supportsK2: Boolean = true

        override fun ExtensionStorage.registerExtensions(configuration: CompilerConfiguration) {
            IrGenerationExtension.registerExtension(object : IrGenerationExtension {
                override fun generate(moduleFragment: IrModuleFragment, pluginContext: IrPluginContext) {
                    val targetClass = moduleFragment.findClassByName(className)
                        ?: error("Class '$className' not found in compiled module")
                    try {
                        resultProgram = targetClass.toShaderIr(entryPointName)
                    } catch (t: Throwable) {
                        capturedError = t
                    }
                }
            })
        }
    }

    val compilation = KotlinCompilation().apply {
        sources = listOf(SourceFile.kotlin("TestShader.kt", source)) + extraSources
        compilerPluginRegistrars = listOf(captureRegistrar)
        inheritClassPath = true
        messageOutputStream = System.out
        kotlincArguments = listOf("-opt-in=dev.emwi.zzz.kshader.common.annotation.InternalKShaderApi")
    }

    val result = compilation.compile()
    assertEquals(
        KotlinCompilation.ExitCode.OK,
        result.exitCode,
        "Test Kotlin code failed to compile:\n${result.messages}",
    )

    capturedError?.let { throw it }
    return requireNotNull(resultProgram) { "ShaderProgram was not produced for class '$className'" }
}

private fun IrModuleFragment.findClassByName(name: String): IrClass? {
    var found: IrClass? = null
    acceptVoid(object : IrVisitorVoid() {
        override fun visitElement(element: IrElement) {
            if (found != null) return
            if (element is IrDeclarationContainer || element is IrModuleFragment) {
                element.acceptChildrenVoid(this)
            }
        }

        override fun visitClass(declaration: IrClass) {
            if (found != null) return
            if (declaration.name.asString() == name) {
                found = declaration
                return
            }
            super.visitClass(declaration)
        }
    })
    return found
}
