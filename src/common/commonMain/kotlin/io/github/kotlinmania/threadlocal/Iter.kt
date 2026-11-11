package io.github.kotlinmania.threadlocal

import org.rustlang.runtime.RustFieldReadReference
import org.rustlang.runtime.RustReference

/**
 * Iterator over the contents of a `ThreadLocal`.
 */
public class Iter<T> internal constructor(
    internal val threadLocal: ThreadLocal<T>,
    internal val raw: RawIter = RawIter.new(),
) : Iterator<RustReference<T>> {
    private var pending: Entry<T>? = null
    private var exhausted = false

    public operator fun iterator(): Iterator<RustReference<T>> = this

    override fun hasNext(): Boolean {
        threadLocal.requireLive()
        if (pending != null) return true
        if (exhausted) return false
        pending = raw.nextEntry(threadLocal)
        if (pending == null) exhausted = true
        return !exhausted
    }

    override fun next(): RustReference<T> {
        if (!hasNext()) throw NoSuchElementException()
        val entry = checkNotNull(pending)
        pending = null
        return RustFieldReadReference({
            threadLocal.requireLive()
            entry.read()
        }, threadLocal)
    }

    public fun sizeHint(): SizeHint {
        threadLocal.requireLive()
        val hint = raw.sizeHint(threadLocal)
        val buffered = if (pending == null) 0uL else 1uL
        return SizeHint(hint.lower + buffered, hint.upper?.plus(buffered))
    }
}
