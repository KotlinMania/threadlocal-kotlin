// port-lint: tests tmp/thread_local-1.1.9/src/lib.rs (first crate documentation example)
package io.github.kotlinmania.threadlocal

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

public class LibDocTests {
    @Test
    public fun basicUsage() {
        val tls = ThreadLocal.new<UInt>()
        try {
            assertTrue(tls.get().isNone())
            assertEquals(5u, tls.getOr { 5u }.read())
            assertEquals(5u, tls.get().unwrap().read())
        } finally {
            tls.rustDrop()
        }
    }
}
