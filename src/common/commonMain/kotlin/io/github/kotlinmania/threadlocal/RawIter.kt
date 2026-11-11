// Copyright 2017 Amanieu d'Antras
//
// Licensed under the Apache License, Version 2.0, <LICENSE-APACHE or
// http://apache.org/licenses/LICENSE-2.0> or the MIT license <LICENSE-MIT or
// http://opensource.org/licenses/MIT>, at your option. This file may not be
// copied, modified, or distributed except according to those terms.

package io.github.kotlinmania.threadlocal

import io.github.kotlinmania.threadlocal.atomics.Ordering

internal class RawIter(
    public var yielded: ULong,
    public var bucket: Int,
    public var bucketSize: ULong,
    public var index: ULong,
) {
    fun <T> nextEntry(threadLocal: ThreadLocal<T>): Entry<T>? {
        while (bucket < BUCKETS) {
            val entries = threadLocal.buckets[bucket].load()
            if (entries != null) {
                while (index < bucketSize) {
                    val entry = entries[index.toInt()]
                    index += 1uL
                    if (entry.present.load(Ordering.Acquire)) {
                        yielded += 1uL
                        return entry
                    }
                }
            }
            nextBucket()
        }
        return null
    }

    public fun <T> nextMut(threadLocal: ThreadLocal<T>): Entry<T>? {
        if (threadLocal.values.load(Ordering.Relaxed) == this.yielded) {
            return null
        }
        while (this.bucket < BUCKETS) {
            val bucket = threadLocal.buckets[this.bucket]
            val bucket1 = bucket.load()
            if (!(bucket1 == null)) {
                while (this.index < this.bucketSize) {
                    val entry = bucket1[this.index.toInt()]
                    this.index += 1uL
                    if (entry.present.load(Ordering.Relaxed)) {
                        this.yielded += 1uL
                        return entry
                    }
                }
            }
            this.nextBucket()
        }
        return null
    }

    public fun nextBucket() {
        this.bucketSize = this.bucketSize shl 1
        this.bucket += 1
        this.index = 0uL
    }

    public fun <T> sizeHint(threadLocal: ThreadLocal<T>): Pair<ULong, ULong?> {
        val total = threadLocal.values.load(Ordering.Acquire)
        return Pair(total - this.yielded, null)
    }

    public fun <T> sizeHintFrozen(threadLocal: ThreadLocal<T>): Pair<ULong, ULong?> {
        val total = threadLocal.values.load(Ordering.Relaxed)
        val remaining = total - this.yielded
        return Pair(remaining, remaining)
    }

    override fun toString(): String =
        "RawIter { yielded: $yielded, bucket: $bucket, bucket_size: $bucketSize, index: $index }"

    public companion object {
        public fun new(): RawIter = RawIter(yielded = 0uL, bucket = 0, bucketSize = 1uL, index = 0uL)
    }
}
