// Copyright 2017 Amanieu d'Antras
//
// Licensed under the Apache License, Version 2.0, <LICENSE-APACHE or
// http://apache.org/licenses/LICENSE-2.0> or the MIT license <LICENSE-MIT or
// http://opensource.org/licenses/MIT>, at your option. This file may not be
// copied, modified, or distributed except according to those terms.


package io.github.kotlinmania.threadlocal

/**
 * Thread-local variable wrapper
 *
 * See the [module-level documentation](index.html) for more.
 */
public open class ThreadLocal<T>(
    /**
     * The buckets in the thread local. The nth bucket contains `2 ^ n`
     * elements. Each bucket is lazily allocated.
     */
    public var buckets: List<AtomicPtr<Entry<T>>>,
    /**
     * The number of values in the thread local. This can be less than the real number of values,
     * but is never more.
     */
    public var values: AtomicUsize,
) : Iterable<T> {
    override fun iterator(): kotlin.collections.Iterator<T> = this.intoIter().iterator()

    // ThreadLocal is always Sync, even if T isn't

    public open fun drop() {
        // Free each non-null bucket
        for ((i, bucket) in this.buckets.enumerate()) {
            val bucketPtr = bucket.getMut()
            val thisBucketSize = 1 shl i.toInt()
            if ((bucketPtr == null)) {
                continue
            }
            deallocateBucket(bucketPtr, thisBucketSize)
        }
    }

    /**
     * Returns the element for the current thread, if it exists.
     */
    public open fun get(): T? = this.getInner(get())

    /**
     * Returns the element for the current thread, or creates it if it doesn't
     * exist.
     */
    public open fun getOr(create: () -> T): T = this.getOrTry({ Result.success(create()) }).uncheckedUnwrapOk()

    /**
     * Returns the element for the current thread, or creates it if it doesn't
     * exist. If `create` fails, that error is returned and no element is
     * added.
     */
    public open fun <E> getOrTry(create: () -> Result<T>): Result<T> {
        val thread = get()
        when (val matchVal = this.getInner(thread)) {
            null -> {}
            else -> {
                val value = matchVal
                return Result.success(value)
            }
        }
        return Result.success(this.insert(thread, create().getOrElse { return Result.failure(it) }))
    }

    public open fun getInner(thread: Thread): T? {
        val bucketPtr = this.buckets.getUnchecked(thread.bucket).load(Ordering.Acquire)
        if ((bucketPtr == null)) {
            return null
        }
        return run {
            val entry = bucketPtr.add(thread.index)
            if (entry.present.load(Ordering.Relaxed)) {
                (entry.value.get())
            } else {
                null
            }
        }
    }

    public open fun insert(thread: Thread, data: T): T {
        val bucketAtomicPtr = this.buckets.getUnchecked(thread.bucket)
        val bucketPtr: COpaquePointer? = bucketAtomicPtr.load(Ordering.Acquire)
        // If the bucket doesn't already exist, we need to allocate it
        val bucketPtr2 =
            if ((bucketPtr == null)) {
                val newBucket = allocateBucket(thread.bucketSize)
                run {
                    val matchVal = bucketAtomicPtr.compareExchange(null, newBucket, Ordering.AcqRel, Ordering.Acquire)
                    if (matchVal.isSuccess) {
                        newBucket
                    } else {
                        val bucketPtr1 = matchVal.exceptionOrNull()!!
                        deallocateBucket(newBucket, thread.bucketSize)
                        bucketPtr1
                    }
                }
            } else {
                bucketPtr
            }
        // Insert the new element into the bucket
        val entry = bucketPtr2.add(thread.index)
        val valuePtr = entry.value.get()
        valuePtr.write(MaybeUninit.new(data))
        entry.present.store(true, Ordering.Release)
        this.values.fetchAdd(1, Ordering.Release)
        return (valuePtr)
    }

    /**
     * Returns an iterator over the local values of all threads in unspecified
     * order.
     *
     * This call can be done safely, as `T` is required to implement [Sync].
     */
    public open fun iter(): Iter<T> = Iter(threadLocal = this, raw = RawIter.new())

    /**
     * Returns a mutable iterator over the local values of all threads in
     * unspecified order.
     *
     * Since this call borrows the `ThreadLocal` mutably, this operation can
     * be done safely---the mutable borrow statically guarantees no other
     * threads are currently accessing their associated values.
     */
    public open fun iterMut(): IterMut<T> = IterMut(threadLocal = this, raw = RawIter.new())

    /**
     * Removes all thread-specific values from the `ThreadLocal`, effectively
     * reseting it to its original state.
     *
     * Since this call borrows the `ThreadLocal` mutably, this operation can
     * be done safely---the mutable borrow statically guarantees no other
     * threads are currently accessing their associated values.
     */
    public open fun clear() {
        this = ThreadLocal.new()
    }

    public open fun intoIter(): IntoIter<T> = IntoIter(threadLocal = this, raw = RawIter.new())

    /**
     * Returns the element for the current thread, or creates a default one if
     * it doesn't exist.
     */
    public open fun getOrDefault(defaultTFn: () -> T): T = this.getOr(defaultTFn)

    public open fun fmt(f: StringBuilder) {
        f.append("ThreadLocal { local_data: ${this.get()} }")
    }

    public companion object {
        public fun <T> default(): ThreadLocal<T> = ThreadLocal.new()

        /**
         * Creates a new empty `ThreadLocal`.
         */
        public fun <T> new(): ThreadLocal<T> {
            val buckets = List(BUCKETS) { null }
            return ThreadLocal(buckets = transmute(buckets), values = AtomicUsize.new(0))
        }

        /**
         * Creates a new `ThreadLocal` with an initial capacity. If less than the capacity threads
         * access the thread local it will never reallocate. The capacity may be rounded up to the
         * nearest power of two.
         */
        public fun <T> withCapacity(capacity: Int): ThreadLocal<T> {
            val allocatedBuckets = Int.from(POINTER_WIDTH) - (capacity.leadingZeros().toInt())
            var buckets = List(BUCKETS) { null }
            for ((i, bucket) in buckets[0 until allocatedBuckets].enumerate()) {
                bucket = allocateBucket<T>(1 shl i.toInt())
            }
            return ThreadLocal(buckets = transmute(buckets), values = AtomicUsize.new(0))
        }
    }
}
