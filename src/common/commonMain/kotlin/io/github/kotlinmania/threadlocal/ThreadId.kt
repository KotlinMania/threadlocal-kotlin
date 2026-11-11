// Copyright 2017 Amanieu d'Antras
//
// Licensed under the Apache License, Version 2.0, <LICENSE-APACHE or
// http://apache.org/licenses/LICENSE-2.0> or the MIT license <LICENSE-MIT or
// http://opensource.org/licenses/MIT>, at your option. This file may not be
// copied, modified, or distributed except according to those terms.


// port-lint: source src/thread_id.rs
package io.github.kotlinmania.threadlocal

/**
 * Thread ID manager which allocates thread IDs. It attempts to aggressively
 * reuse thread IDs where possible to avoid cases where a ThreadLocal grows
 * indefinitely when it is used by many short-lived threads.
 */
public open class ThreadIdManager(public var freeFrom: ULong, public var freeList: BinaryHeap<Reverse<ULong>>?) {
    public open fun alloc(): ULong {
        return when (val matchVal = this.freeList?.let({ heap -> heap.pop() })) {
            null -> {
                // `freeFrom` can't overflow as each thread takes up at least 2 bytes of memory and
                // thus we can't even have `Int.MAX / 2 + 1` threads.
                val id = this.freeFrom
                this.freeFrom += 1uL
                id
            }
            else -> {
                val id1 = matchVal
                id1.first
            }
        }
    }

    public open fun free(id: ULong) {
        this.freeList.getOrInsertWith(BinaryHeap::new).push(Reverse(id))
    }

    public companion object {
        public fun new(): ThreadIdManager {
            return ThreadIdManager(freeFrom = 0uL, freeList = null)
        }
    }
}

public var THREAD_ID_MANAGER: Mutex<ThreadIdManager> = Mutex.new(ThreadIdManager.new())

/**
 * Data which is unique to the current thread while it is running.
 * A thread ID may be reused after a thread exits.
 */
internal open class Thread(
    /**
     * The thread ID obtained from the thread ID manager.
     */
    internal var id: ULong,
    /**
     * The bucket this thread's local storage will be in.
     */
    internal var bucket: Int,
    /**
     * The size of the bucket this thread's local storage will be in.
     */
    internal var bucketSize: ULong,
    /**
     * The index into the bucket this thread's local storage is in.
     */
    internal var index: ULong,
) {
    public companion object {
        internal fun new(id: ULong): Thread {
            val bucket = 63 - (id + 1uL).countLeadingZeroBits()
            val bucketSize = 1uL shl bucket
            val index = id - (bucketSize - 1uL)
            return Thread(id = id, bucket = bucket, bucketSize = bucketSize, index = index)
        }
    }
}

// Guard to ensure the thread ID is released on thread exit.
public open class ThreadGuard(
    // We keep a copy of the thread ID in the ThreadGuard: we can't
    // reliably access THREAD in our Drop impl due to the unpredictable
    // order of TLS destructors.
    public var id: Cell<ULong>,
) {
    public open fun drop() {
        // Release the thread ID. Any further accesses to the thread ID
        // will go through getSlow which will either panic or
        // initialize a new ThreadGuard.
        THREAD.tryWith({ thread -> thread.set(null) })
        THREAD_ID_MANAGER.lock().unwrap().free(this.id.get())
    }
}

/**
 * Returns a thread ID for the current thread, allocating one if needed.
 */
internal fun get(): Thread {
    return THREAD.with({ thread ->
        when (val matchVal = thread.get()) {
            null -> {
                getSlow(thread)
            }
            else -> {
                val thread1 = matchVal
                thread1
            }
        }
    })
}

/**
 * Out-of-line slow path for allocating a thread ID.
 */
public fun getSlow(thread: Cell<Thread?>): Thread {
    val new = Thread.new(THREAD_ID_MANAGER.lock().unwrap().alloc())
    thread.set(new)
    THREAD_GUARD.with({ guard -> guard.id.set(new.id) })
    return new
}
