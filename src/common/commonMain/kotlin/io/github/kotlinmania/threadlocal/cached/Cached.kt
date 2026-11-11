// port-lint: source src/cached.rs
package io.github.kotlinmania.threadlocal.cached

import io.github.kotlinmania.threadlocal.IntoIter
import io.github.kotlinmania.threadlocal.IterMut
import io.github.kotlinmania.threadlocal.ThreadLocal

/**
 * Wrapper around [ThreadLocal].
 *
 * This used to add a fast path for a single thread, however that has been
 * obsoleted by performance improvements to [ThreadLocal] itself.
 */
public open class CachedThreadLocal<T>(
    public var inner: ThreadLocal<T> = ThreadLocal.new(),
) : Iterable<T> {
    override fun iterator(): CachedIterMut<T> = this.iterMut()

    /**
     * Returns the element for the current thread, if it exists.
     */
    public open fun get(): T? = this.inner.get()

    /**
     * Returns the element for the current thread, or creates it if it doesn't
     * exist.
     */
    public open fun getOr(create: () -> T): T = this.inner.getOr(create)

    /**
     * Returns the element for the current thread, or creates it if it doesn't
     * exist. If `create` fails, that error is returned and no element is
     * added.
     */
    public open fun getOrTry(create: () -> Result<T>): Result<T> = this.inner.getOrTry(create)

    /**
     * Returns a mutable iterator over the local values of all threads.
     *
     * Callers must ensure no other thread accesses associated values during
     * this operation.
     */
    public open fun iterMut(): CachedIterMut<T> = CachedIterMut(inner = this.inner.iterMut())

    /**
     * Removes all thread-specific values from the `ThreadLocal`, effectively
     * reseting it to its original state.
     *
     * Callers must ensure no other thread accesses associated values during
     * this operation.
     */
    public open fun clear() {
        this.inner.clear()
    }

    public open fun intoIter(): CachedIntoIter<T> = CachedIntoIter(inner = this.inner.intoIter())

    /**
     * Returns the element for the current thread, or creates a default one if
     * it doesn't exist.
     */
    public open fun getOrDefault(defaultTFn: () -> T): T = this.getOr(defaultTFn)

    override fun toString(): String = inner.toString()

    public open fun fmt(f: StringBuilder) {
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
public class CachedIterMut<T>(
    public val inner: IterMut<T>,
) : Iterator<T> {
    public operator fun iterator(): Iterator<T> = this
    override fun hasNext(): Boolean = inner.hasNext()
    override fun next(): T = inner.next()
    public fun sizeHint(): Pair<ULong, ULong?> = inner.sizeHint()
    public fun len(): ULong = inner.len()
}

/** An iterator that moves out of a cached thread local. */
public class CachedIntoIter<T>(
    public val inner: IntoIter<T>,
) : Iterator<T> {
    public operator fun iterator(): Iterator<T> = this
    override fun hasNext(): Boolean = inner.hasNext()
    override fun next(): T = inner.next()
    public fun sizeHint(): Pair<ULong, ULong?> = inner.sizeHint()
    public fun len(): ULong = inner.len()
}
