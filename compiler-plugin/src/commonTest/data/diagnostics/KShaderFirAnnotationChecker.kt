// RUN_PIPELINE_TILL: FRONTEND

import dev.emwi.zzz.kshader.runtime.annotation.Shader

@Shader
class ShaderClass

<!WRONG_SHADER_ANNOTATION_TARGET!>@Shader<!>
open class ShaderOpenClass
<!WRONG_SHADER_ANNOTATION_TARGET!>@Shader<!>
interface ShaderInterface

<!WRONG_SHADER_ANNOTATION_TARGET!>@Shader<!>
sealed class ShaderSealedClass

<!WRONG_SHADER_ANNOTATION_TARGET!>@Shader<!>
enum class ShaderEnumClass

<!WRONG_SHADER_ANNOTATION_TARGET!>@Shader<!>
sealed interface ShaderSealedInterface

/* GENERATED_FIR_TAGS: classDeclaration, enumDeclaration, interfaceDeclaration, sealed */
