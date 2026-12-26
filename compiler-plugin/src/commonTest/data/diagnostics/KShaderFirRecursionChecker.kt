// RUN_PIPELINE_TILL: FRONTEND

import dev.emwi.zzz.kshader.common.annotation.Shader

@Shader
class DirectRecursionShader {
    fun f(x: Int): Int {
        return <!RECURSION_NOT_ALLOWED_IN_SHADER!>f(x - 1)<!>
    }
}

@Shader
class MutualRecursionShader {
    fun a(x: Int): Int {
        return b(x - 1)
    }

    fun b(x: Int): Int {
        return <!RECURSION_NOT_ALLOWED_IN_SHADER!>a(x - 1)<!>
    }
}

@Shader
class NonRecursiveShader {
    fun leaf(x: Int): Int = x + 1
    fun helper(x: Int): Int = leaf(x) * 2
    fun main(x: Int): Int = helper(x) + leaf(x)
}

@Shader
class ThreeCycleShader {
    fun a(x: Int): Int = b(x)
    fun b(x: Int): Int = c(x)
    fun c(x: Int): Int = <!RECURSION_NOT_ALLOWED_IN_SHADER!>a(x)<!>
}

@Shader
class BranchRecursionShader {
    fun fact(n: Int): Int = if (n <= 1) 1 else n * <!RECURSION_NOT_ALLOWED_IN_SHADER!>fact(n - 1)<!>
}

@Shader
class DiamondDagShader {
    fun shared(x: Int): Int = x + 1
    fun left(x: Int): Int = shared(x) * 2
    fun right(x: Int): Int = shared(x) + 3
    fun main(x: Int): Int = left(x) + right(x)
}

class RegularRecursiveClass {
    fun f(x: Int): Int = if (x <= 0) 0 else f(x - 1)
}

/* GENERATED_FIR_TAGS: additiveExpression, classDeclaration, functionDeclaration, integerLiteral,
multiplicativeExpression */
