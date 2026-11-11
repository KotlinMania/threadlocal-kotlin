package io.github.kotlinmania.threadlocal

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class IteratorDebugTest {
    private class Payload(
        val value: Int,
    ) {
        override fun toString(): String = error("Iterator formatting must not inspect the stored value")
    }

    @Test
    fun emptyStateUsesStructuredDiagnostics() {
        assertEquals(
            "RawIter { yielded: 0, bucket: 0, bucket_size: 1, index: 0 }",
            RawIter.new().toString(),
        )
        assertEquals(
            "IterMut { raw: RawIter { yielded: 0, bucket: 0, bucket_size: 1, index: 0 } }",
            IterMut(ThreadLocal<Payload>()).toString(),
        )
    }

    @Test
    fun sparseIteratorDiagnosticsTrackProgressWithoutFormattingValues() {
        val local = ThreadLocal<Payload>()
        local.insert(Thread.new(3), Payload(11))
        local.insert(Thread.new(1234), Payload(23))
        val iterator = IterMut(local)
        assertEquals(
            "IterMut { raw: RawIter { yielded: 0, bucket: 0, bucket_size: 1, index: 0 } }",
            iterator.toString(),
        )
        assertEquals(11, iterator.next().value)
        assertEquals(
            "IterMut { raw: RawIter { yielded: 1, bucket: 2, bucket_size: 4, index: 1 } }",
            iterator.toString(),
        )
        assertEquals(23, iterator.next().value)
        val exhausted = "IterMut { raw: RawIter { yielded: 2, bucket: 10, bucket_size: 1024, index: 212 } }"
        assertEquals(exhausted, iterator.toString())
        assertFailsWith<NoSuchElementException> { iterator.next() }
        assertEquals(exhausted, iterator.toString())
    }
}
