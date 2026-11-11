// Copyright 2017 Amanieu d'Antras
//
// Licensed under the Apache License, Version 2.0, <LICENSE-APACHE or
// http://apache.org/licenses/LICENSE-2.0> or the MIT license <LICENSE-MIT or
// http://opensource.org/licenses/MIT>, at your option. This file may not be
// copied, modified, or distributed except according to those terms.


// port-lint: source src/thread_id.rs
package io.github.kotlinmania.threadlocal

/**
 * Data which is unique to the current thread while it is running.
 * A thread ID may be reused after a thread exits.
 */
internal data class Thread(
    /**
     * The thread ID obtained from the thread ID manager.
     */
    internal val id: ULong,
    /**
     * The bucket this thread's local storage will be in.
     */
    internal val bucket: Int,
    /**
     * The size of the bucket this thread's local storage will be in.
     */
    internal val bucketSize: ULong,
    /**
     * The index into the bucket this thread's local storage is in.
     */
    internal val index: ULong,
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
