package dev.emwi.zzz.kshader.plugin.helpers

import org.jetbrains.kotlin.descriptors.runtime.structure.classId
import org.jetbrains.kotlin.name.ClassId
import org.jetbrains.kotlin.name.FqName
import kotlin.reflect.KClass


internal val KClass<*>.classId : ClassId
    get() = this.java.classId

internal val KClass<*>.fqName : FqName
    get() = classId.asSingleFqName()