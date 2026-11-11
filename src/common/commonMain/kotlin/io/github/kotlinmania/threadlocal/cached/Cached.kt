// port-lint: source src/cached.rs
package io.github.kotlinmania.threadlocal.cached

import io.github.kotlinmania.threadlocal.IntoIter
import io.github.kotlinmania.threadlocal.IterMut
import io.github.kotlinmania.threadlocal.SizeHint
import io.github.kotlinmania.threadlocal.ThreadLocal
import org.rustlang.core.option.Option
import org.rustlang.core.result.Result
import org.rustlang.runtime.RustDrop
import org.rustlang.runtime.RustMutReference
import org.rustlang.runtime.RustReference

/**
 * Wrapper around [ThreadLocal].
 *
 * This used to add a fast path for a single thread, however that has been
 * obsoleted by performance improvements to [ThreadLocal] itself.
 */
public class CachedThreadLocal<T> private constructor(
    private val inner: ThreadLocal<T>,
) : Iterable<RustMutReference<T>>,
    RustDrop {
    override fun rustDrop() = inner.rustDrop()
    public constructor() : this(ThreadLocal.new())
    override fun iterator(): CachedIterMut<T> = this.iterMut()

    /**
     * Returns the element for the current thread, if it exists.
     */
    public fun get(): Option<RustReference<T>> = this.inner.get()

    /**
     * Returns the element for the current thread, or creates it if it doesn't
     * exist.
     */
    public fun getOr(create: () -> T): RustReference<T> = this.inner.getOr(create)

    /**
     * Returns the element for the current thread, or creates it if it doesn't
     * exist. If `create` fails, that error is returned and no element is
     * added.
     */
    public fun <E> getOrTry(create: () -> Result<T, E>): Result<RustReference<T>, E> = this.inner.getOrTry(create)

    /**
     * Returns a mutable iterator over the local values of all threads.
     *
     * Callers must ensure no other thread accesses associated values during
     * this operation.
     */
    public fun iterMut(): CachedIterMut<T> = CachedIterMut(inner = this.inner.iterMut())

    /**
     * Removes all thread-specific values from the `ThreadLocal`, effectively
     * reseting it to its original state.
     *
     * Callers must ensure no other thread accesses associated values during
     * this operation.
     */
    public fun clear() {
        this.inner.clear()
    }

    public fun intoIter(): CachedIntoIter<T> = CachedIntoIter(inner = this.inner.intoIter())

    /**
     * Returns the element for the current thread, or creates a default one if
     * it doesn't exist.
     */
    public fun getOrDefault(defaultTFn: () -> T): RustReference<T> = this.getOr { defaultTFn() }

    override fun toString(): String = inner.toString()

    public fun fmt(f: StringBuilder) {
        f.append("ThreadLocal { local_data: ${this.get()} }")
    }

    public companion object {
        public fun <T> default(): CachedThreadLocal<T> = CachedThreadLocal.new()

        /**
         * Creates a new empty `CachedThreadLocal`.
         */
        public fun <T> new(): CachedThreadLocal<T> = CachedThreadLocal(inner = ThreadLocal.new())
    }
}

/**
 * Mutable iterator over the contents of a `CachedThreadLocal`.
 */
public class CachedIterMut<T> internal constructor(
    private val inner: IterMut<T>,
) : Iterator<RustMutReference<T>> {
    public operator fun iterator(): Iterator<RustMutReference<T>> = this
    override fun hasNext(): Boolean = inner.hasNext()
    override fun next(): RustMutReference<T> {
        if (!inner.hasNext()) throw NoSuchElementException()
        return inner.next()
    }
    public fun sizeHint(): SizeHint = inner.sizeHint()
    public fun len(): ULong = inner.len()
}

/** An iterator that moves out of a cached thread local. */
public class CachedIntoIter<T> internal constructor(
    private val inner: IntoIter<T>,
) : Iterator<T>,
    RustDrop {
    override fun rustDrop() = inner.rustDrop()
    public operator fun iterator(): Iterator<T> = this
    override fun hasNext(): Boolean = inner.hasNext()
    override fun next(): T {
        if (!inner.hasNext()) throw NoSuchElementException()
        return inner.next()
    }
    public fun sizeHint(): SizeHint = inner.sizeHint()
    public fun len(): ULong = inner.len()
}
