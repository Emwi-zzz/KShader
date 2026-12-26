import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    `maven-publish`
}

val generatedSwizzlesDir = layout.buildDirectory.dir("generated/kshader/commonMain/kotlin")

val generateSwizzles = tasks.register("generateSwizzles") {
    val outputDir = generatedSwizzlesDir
    outputs.dir(outputDir)

    doLast {
        val packageName = "dev.emwi.zzz.kshader.runtime.builtin.type"
        val targetFile = outputDir.get().file("dev/emwi/zzz/kshader/runtime/builtin/type/Swizzles.kt").asFile
        targetFile.parentFile.mkdirs()

        val families = listOf(
            listOf('x', 'y', 'z', 'w'),
            listOf('r', 'g', 'b', 'a'),
            listOf('s', 't', 'p', 'q'),
        )
        val vectorKinds = listOf("Bool", "Int", "Float", "Half")

        fun buildCombinations(chars: List<Char>, length: Int): List<String> {
            if (length == 1) return chars.map { it.toString() }
            val prev = buildCombinations(chars, length - 1)
            return buildList(prev.size * chars.size) {
                for (prefix in prev) {
                    for (c in chars) {
                        add(prefix + c)
                    }
                }
            }
        }

        val sb = StringBuilder()
        sb.appendLine("@file:Suppress(\"unused\", \"RedundantVisibilityModifier\")")
        sb.appendLine("package $packageName")
        sb.appendLine()
        sb.appendLine("import dev.emwi.zzz.kshader.common.annotation.ShaderSwizzle")
        sb.appendLine()

        for (kind in vectorKinds) {
            for (dim in 2..4) {
                val receiver = "$kind$dim"
                for (family in families) {
                    val allowed = family.take(dim)
                    for (outLen in 2..4) {
                        val returnType = "$kind$outLen"
                        for (mask in buildCombinations(allowed, outLen)) {
                            val isUnique = mask.toSet().size == mask.length
                            sb.appendLine("@ShaderSwizzle(\"$mask\")")
                            if (isUnique) {
                                sb.appendLine("var $receiver.$mask: $returnType")
                                sb.appendLine("    get() = error(\"Shader intrinsic\")")
                                sb.appendLine("    set(value) = error(\"Shader intrinsic\")")
                            } else {
                                sb.appendLine("val $receiver.$mask: $returnType")
                                sb.appendLine("    get() = error(\"Shader intrinsic\")")
                            }
                            sb.appendLine()
                        }
                    }
                }
            }
        }

        targetFile.writeText(sb.toString())
    }
}

kotlin {
    compilerOptions {
        optIn.add("dev.emwi.zzz.kshader.common.annotation.InternalKShaderApi")
    }

    jvmToolchain(25)

    jvm {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
    }
    js {
        browser()
        nodejs()
    }
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser()
        nodejs()
        d8()
    }
    sourceSets {
        commonMain {
            kotlin.srcDir(generateSwizzles.map { generatedSwizzlesDir.get() })
            dependencies {
                implementation(project(":common"))
            }
        }
    }
}
