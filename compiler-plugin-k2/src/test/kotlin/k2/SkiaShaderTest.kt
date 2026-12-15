package dev.emwi.zzz.kotlin.sksl.k2

import com.tschuchort.compiletesting.KotlinCompilation
import com.tschuchort.compiletesting.SourceFile
import org.jetbrains.kotlin.compiler.plugin.ExperimentalCompilerApi
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCompilerApi::class)
class SkiaShaderTest {

    @Test
    fun `plugin generates skslString on annotated class companion`() {
        val annotationSource = SourceFile.kotlin(
            "SkiaShader.kt",
            """
        package dev.emwi.zzz.kshader.anotation
        annotation class SkiaShader
        """.trimIndent()
        )

        val shaderSource = SourceFile.kotlin(
            "ValidSkslShader.kt",
            """
        package dev.emwi.zzz.kotlin.sksl.k2
        import dev.emwi.zzz.kshader.anotation.SkiaShader

        @SkiaShader
        class ValidSkslShader {
            fun main() {
            
            }
        }
        """.trimIndent()
        )

        val result = KotlinCompilation().apply {
            sources = listOf(annotationSource, shaderSource)
            compilerPluginRegistrars = listOf(SkiaShaderCompilerPluginRegistrar())
            inheritClassPath = true
            messageOutputStream = System.out
        }.compile()

        assertEquals(KotlinCompilation.ExitCode.OK, result.exitCode, result.messages)
        println(result.compiledClassAndResourceFiles.map { it.name })

        // Load the outer class and its generated Companion class
        val shaderClass = result.classLoader.loadClass("dev.emwi.zzz.kotlin.sksl.k2.ValidSkslShader")
        val companionClass = result.classLoader.loadClass("dev.emwi.zzz.kotlin.sksl.k2.ValidSkslShader\$Companion")

        // Retrieve the static `Companion` singleton instance from the outer class
        val companionInstance = shaderClass.getField("Companion").get(null)

        // Invoke `getSkslString()` on the companion instance
        val generatedSksl = companionClass.getMethod("getSkslString").invoke(companionInstance) as String

        assertEquals("// generated SkSL for ValidSkslShader", generatedSksl)
    }
}