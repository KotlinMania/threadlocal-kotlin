package io.github.kotlinmania.threadlocal

import io.github.kotlinmania.threadlocal.atomics.Ordering

/**
 * Mutable iterator over the contents of a `ThreadLocal`.
 */
public class IterMut<T> internal constructor(
    internal val threadLocal: ThreadLocal<T>,
    internal val raw: RawIter = RawIter.new(),
) : Iterator<T> {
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
        return entry.read()
    }

    public fun sizeHint(): Pair<ULong, ULong?> {
        val hint = raw.sizeHintFrozen(threadLocal)
        val buffered = if (pending == null) 0uL else 1uL
        return Pair(hint.first + buffered, hint.second?.plus(buffered))
    }

    public fun len(): ULong = sizeHint().first

    override fun toString(): String = "IterMut { raw: $raw }"

    public fun fmt(f: StringBuilder) {
        f.append(toString())
    }
}
