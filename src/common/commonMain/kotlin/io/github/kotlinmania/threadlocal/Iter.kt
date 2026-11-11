package io.github.kotlinmania.threadlocal

import io.github.kotlinmania.threadlocal.atomics.Ordering

/**
 * Iterator over the contents of a `ThreadLocal`.
 */
public class Iter<T> internal constructor(
    internal val threadLocal: ThreadLocal<T>,
    internal val raw: RawIter = RawIter.new(),
) : Iterator<T> {
    private var pending: Entry<T>? = null
    private var exhausted = false

    public operator fun iterator(): Iterator<T> = this

    override fun hasNext(): Boolean {
        if (pending != null) return true
        if (exhausted) return false
        pending = raw.nextEntry(threadLocal)
        if (pending == null) exhausted = true
        return !exhausted
    }

    override fun next(): T {
        if (!hasNext()) throw NoSuchElementException()
        val entry = checkNotNull(pending)
        pending = null
        return entry.read()
    }

    public fun sizeHint(): Pair<ULong, ULong?> {
        val hint = raw.sizeHint(threadLocal)
        val buffered = if (pending == null) 0uL else 1uL
        return Pair(hint.first + buffered, hint.second?.plus(buffered))
    }
}
