// port-lint: tests unreachable.rs
package io.github.kotlinmania.threadlocal

import io.github.kotlinmania.threadlocal.unreachable.uncheckedUnwrap
import io.github.kotlinmania.threadlocal.unreachable.uncheckedUnwrapErr
import io.github.kotlinmania.threadlocal.unreachable.uncheckedUnwrapNone
import io.github.kotlinmania.threadlocal.unreachable.uncheckedUnwrapOk
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class UnreachableTest {
    @Test
    fun testUncheckedOption() {
        val some: Int? = 42
        assertEquals(42, some.uncheckedUnwrap())
        val none: Int? = null
        none.uncheckedUnwrapNone()

        assertFailsWith<IllegalStateException> {
            none.uncheckedUnwrap()
        }
        assertFailsWith<IllegalStateException> {
            some.uncheckedUnwrapNone()
        }
    }

    @Test
    fun testUncheckedResult() {
        val ok = Result.success(42)
        assertEquals(42, ok.uncheckedUnwrapOk())

        val err = Result.failure<Int>(IllegalStateException("failed"))
        assertEquals("failed", err.uncheckedUnwrapErr().message)

        assertFailsWith<IllegalStateException> {
            err.uncheckedUnwrapOk()
        }
        assertFailsWith<IllegalStateException> {
            ok.uncheckedUnwrapErr()
        }
    }
}
