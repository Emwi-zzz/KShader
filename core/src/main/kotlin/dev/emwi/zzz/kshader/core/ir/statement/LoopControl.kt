package dev.emwi.zzz.kshader.core.ir.statement

import dev.emwi.zzz.kshader.core.ir.SourceLocation

data class Break(
    override val source: SourceLocation? = null,
) : Statement

data class Continue(
    override val source: SourceLocation? = null,
) : Statement
