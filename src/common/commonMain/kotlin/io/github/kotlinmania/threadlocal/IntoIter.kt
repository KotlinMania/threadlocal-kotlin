package io.github.kotlinmania.threadlocal

import io.github.kotlinmania.threadlocal.atomics.Ordering

/**
 * An iterator that moves out of a `ThreadLocal`.
 */
public class IntoIter<T> internal constructor(
    source: ThreadLocal<T>,
    internal val raw: RawIter = RawIter.new(),
) : Iterator<T> {
    internal val threadLocal = ThreadLocal(source.buckets, source.values)

    init {
        source.buckets = List(BUCKETS) { kotlin.concurrent.atomics.AtomicReference(null) }
        source.values =
            io.github.kotlinmania.threadlocal.atomics.AtomicUsize
                .new(0uL)
    }

    private var pending: Entry<T>? = null
    private var exhausted = false

    public operator fun iterator(): Iterator<T> = this

    override fun hasNext(): Boolean {
        if (pending != null) return true
        if (exhausted) return false
        pending = raw.nextMut(threadLocal)
        if (pending == null) exhausted = true
        return !exhausted
    }

    override fun next(): T {
        if (!hasNext()) throw NoSuchElementException()
        val entry = checkNotNull(pending)
        pending = null
        entry.present.store(false, Ordering.Relaxed)
        return entry.take()
    }

    public fun sizeHint(): Pair<ULong, ULong?> {
        val hint = raw.sizeHintFrozen(threadLocal)
        val buffered = if (pending == null) 0uL else 1uL
        return Pair(hint.first + buffered, hint.second?.plus(buffered))
    }

    public fun len(): ULong = sizeHint().first
}
