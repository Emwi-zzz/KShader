package helpers

import dev.emwi.zzz.kshader.plugin.helpers.classId
import dev.emwi.zzz.kshader.plugin.helpers.fqName
import org.jetbrains.kotlin.name.ClassId
import org.jetbrains.kotlin.name.FqName
import kotlin.test.Test
import kotlin.test.assertEquals

class TestClass

class ClassIdTest {
    @Test
    fun `classId produced properly`() {
        val expected = ClassId(FqName("helpers"), FqName("TestClass"), isLocal = false)
        val actual = TestClass::class.classId
        assertEquals(expected, actual)
    }

    @Test
    fun `fqName produced properly`() {
        val expected = FqName("helpers.TestClass")
        val actual = TestClass::class.fqName
        assertEquals(expected, actual)
    }
}