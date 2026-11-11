package io.github.kotlinmania.threadlocal

import io.github.kotlinmania.threadlocal.atomics.Ordering
import org.rustlang.runtime.RustFieldReference
import org.rustlang.runtime.RustMutReference

/**
 * Mutable iterator over the contents of a `ThreadLocal`.
 */
public class IterMut<T> internal constructor(
    internal val threadLocal: ThreadLocal<T>,
    internal val raw: RawIter = RawIter.new(),
) : Iterator<RustMutReference<T>> {
    private var pending: Entry<T>? = null
    private var exhausted = false

    public operator fun iterator(): Iterator<RustMutReference<T>> = this

    override fun hasNext(): Boolean {
        threadLocal.requireLive()
        if (pending != null) return true
        if (exhausted) return false
        pending = raw.nextMut(threadLocal)
        if (pending == null) exhausted = true
        return !exhausted
    }

    override fun next(): RustMutReference<T> {
        if (!hasNext()) throw NoSuchElementException()
        val entry = checkNotNull(pending)
        pending = null
        return RustFieldReference(
            {
                threadLocal.requireLive()
                check(entry.present.load(Ordering.Relaxed))
                entry.read()
            },
            { data ->
                threadLocal.requireLive()
                check(entry.present.load(Ordering.Relaxed))
                entry.value.store(Entry.Value(data))
            },
            threadLocal,
        )
    }

    public fun sizeHint(): SizeHint {
        threadLocal.requireLive()
        val hint = raw.sizeHintFrozen(threadLocal)
        val buffered = if (pending == null) 0uL else 1uL
        return SizeHint(hint.lower + buffered, hint.upper?.plus(buffered))
    }

    public fun len(): ULong = sizeHint().lower

    override fun toString(): String = "IterMut { raw: $raw }"

    public fun fmt(f: StringBuilder) {
        f.append(toString())
    }
}
