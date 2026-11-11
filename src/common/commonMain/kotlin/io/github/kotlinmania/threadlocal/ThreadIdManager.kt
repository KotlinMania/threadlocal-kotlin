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
internal class ThreadIdManager(public var freeFrom: Int, public var freeList: BinaryHeap<Reverse<Int>>?) {
    internal fun alloc(): Int {
        return when (val matchVal = this.freeList?.let({ heap -> heap.pop() })) {
            null -> {
                // `freeFrom` can't overflow as each thread takes up at least 2 bytes of memory and
                // thus we can't even have `Int.MAX / 2 + 1` threads.
                val id = this.freeFrom
                this.freeFrom += 1
                id
            }
            else -> {
                val id1 = matchVal
                id1.first
            }
        }
    }

    internal fun free(id: Int) {
        this.freeList.getOrInsertWith(BinaryHeap::new).push(Reverse(id))
    }

    public companion object {
        internal fun new(): ThreadIdManager {
            return ThreadIdManager(freeFrom = 0, freeList = null)
        }
    }
}

internal var THREAD_ID_MANAGER: Mutex<ThreadIdManager> = Mutex.new(ThreadIdManager.new())

