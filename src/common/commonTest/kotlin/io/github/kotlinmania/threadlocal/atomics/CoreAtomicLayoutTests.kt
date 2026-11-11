// port-lint: tests ../rust_lang/library/coretests/tests/atomic.rs
package io.github.kotlinmania.threadlocal.atomics

import kotlin.test.Test

public class CoreAtomicLayoutTests {
    @Test
    public fun atomicAlignment() {
        for ((alignment, size) in atomicAlignmentPairs()) check(alignment == size)
    }
}
