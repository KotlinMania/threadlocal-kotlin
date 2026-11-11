// Copyright 2017 Amanieu d'Antras
//
// Licensed under the Apache License, Version 2.0, <LICENSE-APACHE or
// http://apache.org/licenses/LICENSE-2.0> or the MIT license <LICENSE-MIT or
// http://opensource.org/licenses/MIT>, at your option. This file may not be
// copied, modified, or distributed except according to those terms.


package io.github.kotlinmania.threadlocal

public open class RawIter(
    public var yielded: Int,
    public var bucket: Int,
    public var bucketSize: Int,
    public var index: Int,
) {
    public open fun <T> next(threadLocal: ThreadLocal<T>): T? {
        while (this.bucket < BUCKETS) {
            val bucket = threadLocal.buckets.getUnchecked(this.bucket)
            val bucket1 = bucket.load(Ordering.Acquire)
            if (!(bucket1 == null)) {
                while (this.index < this.bucketSize) {
                    val entry = bucket1.add(this.index)
                    this.index += 1
                    if (entry.present.load(Ordering.Acquire)) {
                        this.yielded += 1
                        return (entry.value.get())
                    }
                }
            }
            this.nextBucket()
        }
        return null
    }

    public open fun <T> nextMut(threadLocal: ThreadLocal<T>): Entry<T>? {
        if (threadLocal.values.getMut() == this.yielded) {
            return null
        }
        while (true) {
            val bucket = threadLocal.buckets.getUncheckedMut(this.bucket)
            val bucket1 = bucket.getMut()
            if (!(bucket1 == null)) {
                while (this.index < this.bucketSize) {
                    val entry = bucket1.add(this.index)
                    this.index += 1
                    if (entry.present.getMut()) {
                        this.yielded += 1
                        return entry
                    }
                }
            }
            this.nextBucket()
        }
    }

    public open fun nextBucket() {
        this.bucketSize = this.bucketSize shl 1
        this.bucket += 1
        this.index = 0
    }

    public open fun <T> sizeHint(threadLocal: ThreadLocal<T>): Pair<Int, Int?> {
        val total = threadLocal.values.load(Ordering.Acquire)
        return Pair(total - this.yielded, null)
    }

    public open fun <T> sizeHintFrozen(threadLocal: ThreadLocal<T>): Pair<Int, Int?> {
        val total = (((((threadLocal.values as Any?) as AtomicUsize?) as Any?) as Int?))!!
        val remaining = total - this.yielded
        return Pair(remaining, remaining)
    }

    public companion object {
        public fun new(): RawIter = RawIter(yielded = 0, bucket = 0, bucketSize = 1, index = 0)
    }
}
