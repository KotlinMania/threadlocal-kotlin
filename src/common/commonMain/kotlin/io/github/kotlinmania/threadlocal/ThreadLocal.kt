// Copyright 2017 Amanieu d'Antras
//
// Licensed under the Apache License, Version 2.0, <LICENSE-APACHE or
// http://apache.org/licenses/LICENSE-2.0> or the MIT license <LICENSE-MIT or
// http://opensource.org/licenses/MIT>, at your option. This file may not be
// copied, modified, or distributed except according to those terms.

package io.github.kotlinmania.threadlocal

import io.github.kotlinmania.threadlocal.atomics.AtomicUsize
import io.github.kotlinmania.threadlocal.atomics.Ordering
import kotlin.concurrent.atomics.AtomicReference

/**
 * Thread-local variable wrapper
 *
 * See the [module-level documentation](index.html) for more.
 */
public open class ThreadLocal<T> internal constructor(
    /**
     * The buckets in the thread local. The nth bucket contains `2 ^ n`
     * elements. Each bucket is lazily allocated.
     */
    internal var buckets: List<AtomicReference<Array<Entry<T>>?>>,
    /**
     * The number of values in the thread local. This can be less than the real number of values,
     * but is never more.
     */
    internal var values: AtomicUsize,
) : Iterable<T> {
    public constructor() : this(List(BUCKETS) { AtomicReference(null) }, AtomicUsize.new(0uL))
    override fun iterator(): kotlin.collections.Iterator<T> = this.iter().iterator()

    // ThreadLocal is always Sync, even if T isn't

    public open fun drop() {
        // Free each non-null bucket
        for (bucket in this.buckets) {
            val bucketPtr = bucket.exchange(null)
            if ((bucketPtr == null)) {
                continue
            }
            deallocateBucket(bucketPtr)
        }
        values.store(0uL, Ordering.Relaxed)
    }

    /**
     * Returns the element for the current thread, if it exists.
     */
    public open fun get(): T? =
        this.getInner(
            io.github.kotlinmania.threadlocal
                .get(),
        )

    /**
     * Returns the element for the current thread, or creates it if it doesn't
     * exist.
     */
    public open fun getOr(create: () -> T): T = this.getOrTry({ Result.success(create()) }).getOrThrow()

    /**
     * Returns the element for the current thread, or creates it if it doesn't
     * exist. If `create` fails, that error is returned and no element is
     * added.
     */
    public open fun getOrTry(create: () -> Result<T>): Result<T> {
        val thread =
            io.github.kotlinmania.threadlocal
                .get()
        val entry = buckets[thread.bucket].load()?.get(thread.index.toInt())
        if (entry != null && entry.present.load(Ordering.Relaxed)) return Result.success(entry.read())
        return Result.success(this.insert(thread, create().getOrElse { return Result.failure(it) }))
    }

    internal fun getInner(thread: Thread): T? {
        val bucketPtr = this.buckets[thread.bucket].load()
        if ((bucketPtr == null)) {
            return null
        }
        return run {
            val entry = bucketPtr[thread.index.toInt()]
            if (entry.present.load(Ordering.Relaxed)) {
                entry.read()
            } else {
                null
            }
        }
    }

    internal fun insert(thread: Thread, data: T): T {
        val bucketAtomicPtr = buckets[thread.bucket]
        var bucket = bucketAtomicPtr.load()
        if (bucket == null) {
            val allocated = allocateBucket<T>(thread.bucketSize)
            val previous = bucketAtomicPtr.compareAndExchange(null, allocated)
            bucket = previous ?: allocated
            if (previous != null) deallocateBucket(allocated)
        }
        val entry = bucket[thread.index.toInt()]
        entry.write(data)
        entry.present.store(true, Ordering.Release)
        values.fetchAdd(1uL, Ordering.Release)
        return data
    }

    /**
     * Returns an iterator over the local values of all threads in unspecified
     * order.
     *
     * Values shared across threads must be safe for concurrent access.
     */
    public open fun iter(): Iter<T> = Iter(threadLocal = this, raw = RawIter.new())

    /**
     * Returns a mutable iterator over the local values of all threads in
     * unspecified order.
     *
     * Callers must ensure no other thread accesses associated values during
     * this operation.
     */
    public open fun iterMut(): IterMut<T> = IterMut(threadLocal = this, raw = RawIter.new())

    /**
     * Removes all thread-specific values from the `ThreadLocal`, effectively
     * reseting it to its original state.
     *
     * Callers must ensure no other thread accesses associated values during
     * this operation.
     */
    public open fun clear() {
        val replacement = ThreadLocal.new<T>()
        // Rust replacement constructs the new value before dropping the old one.
        this.drop()
        this.buckets = replacement.buckets
        this.values = replacement.values
    }

    public open fun intoIter(): IntoIter<T> = IntoIter(this)

    /**
     * Returns the element for the current thread, or creates a default one if
     * it doesn't exist.
     */
    public open fun getOrDefault(defaultTFn: () -> T): T = this.getOr(defaultTFn)

    override fun toString(): String = "ThreadLocal { local_data: ${this.get()} }"

    public open fun fmt(f: StringBuilder) {
        f.append("ThreadLocal { local_data: ${this.get()} }")
    }

    public companion object {
        public fun <T> default(): ThreadLocal<T> = ThreadLocal.new()

        /**
         * Creates a new empty `ThreadLocal`.
         */
        public fun <T> new(): ThreadLocal<T> = ThreadLocal()

        /**
         * Creates a new `ThreadLocal` with an initial capacity. If less than the capacity threads
         * access the thread local it will never reallocate. The capacity may be rounded up to the
         * nearest power of two.
         */
        public fun <T> withCapacity(capacity: Int): ThreadLocal<T> {
            require(capacity >= 0)
            val allocatedBuckets = Int.SIZE_BITS - capacity.countLeadingZeroBits()
            val buckets =
                List(BUCKETS) { i ->
                    AtomicReference(if (i < allocatedBuckets) allocateBucket<T>(1uL shl i) else null)
                }
            return ThreadLocal(buckets, AtomicUsize.new(0uL))
        }
    }
}
