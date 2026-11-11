// port-lint: tests thread_id.rs
package io.github.kotlinmania.threadlocal

import kotlin.test.Test
import kotlin.test.assertEquals

class ThreadTest {
    @Test
    fun testThread() {
        var thread = Thread.new(0)
        assertEquals(0uL, thread.id)
        assertEquals(0, thread.bucket)
        assertEquals(1uL, thread.bucketSize)
        assertEquals(0uL, thread.index)

        thread = Thread.new(1)
        assertEquals(1uL, thread.id)
        assertEquals(1, thread.bucket)
        assertEquals(2uL, thread.bucketSize)
        assertEquals(0uL, thread.index)

        thread = Thread.new(2)
        assertEquals(2uL, thread.id)
        assertEquals(1, thread.bucket)
        assertEquals(2uL, thread.bucketSize)
        assertEquals(1uL, thread.index)

        thread = Thread.new(3)
        assertEquals(3uL, thread.id)
        assertEquals(2, thread.bucket)
        assertEquals(4uL, thread.bucketSize)
        assertEquals(0uL, thread.index)

        thread = Thread.new(19)
        assertEquals(19uL, thread.id)
        assertEquals(4, thread.bucket)
        assertEquals(16uL, thread.bucketSize)
        assertEquals(4uL, thread.index)
    }
}
