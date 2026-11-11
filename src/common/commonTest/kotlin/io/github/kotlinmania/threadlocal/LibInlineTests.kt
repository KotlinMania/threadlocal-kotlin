// port-lint: tests src/lib.rs
package io.github.kotlinmania.threadlocal

import io.github.kotlinmania.threadlocal.atomics.AtomicUsize
import io.github.kotlinmania.threadlocal.atomics.Ordering
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

private fun makeCreate(): () -> ULong {
    val count = AtomicUsize.new(0uL)
    return { count.fetchAdd(1uL, Ordering.Relaxed) }
}

public class LibInlineTests {
    @Test
    public fun sameThread() {
        val create = makeCreate()
        val local = ThreadLocal.new<ULong>()
        assertNull(local.get())
        assertEquals("ThreadLocal { local_data: null }", local.toString())
        repeat(3) {
            assertEquals(0uL, local.getOr(create))
            assertEquals(0uL, local.get())
        }
        assertEquals("ThreadLocal { local_data: 0 }", local.toString())
        local.clear()
        assertNull(local.get())
    }

    // different_thread, iter and miri_iter_soundness_check use OS threads in the target CrossThreadTest suites.
    // test_drop and test_earlyreturn_buckets require deterministic Rust Drop, which managed Kotlin cannot reproduce.
    // is_sync requires the Rust Sync trait and compile-time alias checking.
}
