// port-lint: tests src/thread_id.rs
package io.github.kotlinmania.threadlocal

public class ThreadIdInlineTests {
    @kotlin.test.Test
    public fun testThread() {
        val thread = Thread.new(0uL)
        check(thread.id == 0uL)
        check(thread.bucket == 0)
        check(thread.bucketSize == 1uL)
        check(thread.index == 0uL)
        val thread1 = Thread.new(1uL)
        check(thread1.id == 1uL)
        check(thread1.bucket == 1)
        check(thread1.bucketSize == 2uL)
        check(thread1.index == 0uL)
        val thread2 = Thread.new(2uL)
        check(thread2.id == 2uL)
        check(thread2.bucket == 1)
        check(thread2.bucketSize == 2uL)
        check(thread2.index == 1uL)
        val thread3 = Thread.new(3uL)
        check(thread3.id == 3uL)
        check(thread3.bucket == 2)
        check(thread3.bucketSize == 4uL)
        check(thread3.index == 0uL)
        val thread4 = Thread.new(19uL)
        check(thread4.id == 19uL)
        check(thread4.bucket == 4)
        check(thread4.bucketSize == 16uL)
        check(thread4.index == 4uL)
    }
}
