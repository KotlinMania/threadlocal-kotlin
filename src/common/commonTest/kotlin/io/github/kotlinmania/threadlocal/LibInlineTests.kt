// port-lint: tests src/lib.rs
package io.github.kotlinmania.threadlocal

import io.github.kotlinmania.threadlocal.atomics.AtomicUsize
import io.github.kotlinmania.threadlocal.atomics.Ordering
import org.rustlang.runtime.RustDrop
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private fun makeCreate(): () -> ULong {
    val count = AtomicUsize.new(0uL)
    return { count.fetchAdd(1uL, Ordering.Relaxed) }
}

public class LibInlineTests {
    @Test
    public fun sameThread() {
        val create = makeCreate()
        val local = ThreadLocal.new<ULong>()
        assertTrue(local.get().isNone())
        assertEquals("ThreadLocal { local_data: None }", local.toString())
        repeat(3) {
            assertEquals(0uL, local.getOr(create).read())
            assertEquals(0uL, local.get().unwrap().read())
        }
        assertEquals("ThreadLocal { local_data: Some(0) }", local.toString())
        local.clear()
        assertTrue(local.get().isNone())
    }

    // different_thread, iter and miri_iter_soundness_check use OS threads in the target CrossThreadTest suites.

    // is_sync requires the Rust Sync trait and compile-time alias checking.

    @Test
    public fun testDrop() {
        class Dropped(
            val count: AtomicUsize,
        ) : RustDrop {
            override fun rustDrop() {
                count.fetchAdd(1uL, Ordering.Relaxed)
            }
        }
        val local = ThreadLocal.new<Dropped>()
        val dropped = AtomicUsize.new(0uL)
        local.getOr { Dropped(dropped) }
        check(dropped.load(Ordering.Relaxed) == 0uL)
        local.rustDrop()
        check(dropped.load(Ordering.Relaxed) == 1uL)
    }

    @Test
    public fun testEarlyreturnBuckets() {
        class Dropped(
            val count: AtomicUsize,
        ) : RustDrop {
            override fun rustDrop() {
                count.fetchAdd(1uL, Ordering.Relaxed)
            }
        }
        val dropped = AtomicUsize.new(0uL)
        val thread = Thread.new(1234uL)
        check(thread.bucket > 1)
        val local = ThreadLocal.new<Dropped>()
        local.insert(thread, Dropped(dropped))
        check(
            local
                .iter()
                .next()
                .read()
                .count
                .load(Ordering.Relaxed) == 0uL,
        )
        check(
            local
                .iterMut()
                .next()
                .value.count
                .load(Ordering.Relaxed) == 0uL,
        )
        local.rustDrop()
        check(dropped.load(Ordering.Relaxed) == 1uL)
    }
}
