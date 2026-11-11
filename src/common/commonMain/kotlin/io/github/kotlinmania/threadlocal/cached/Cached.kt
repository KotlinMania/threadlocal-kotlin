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
public open class CachedThreadLocal<T>(public var inner: ThreadLocal<T>) : Iterable<T> {
    override fun iterator(): kotlin.collections.Iterator<T> = this.intoIter().iterator()

    /**
     * Returns the element for the current thread, if it exists.
     */
    public open fun get(): T? {
        return this.inner.get()
    }

    /**
     * Returns the element for the current thread, or creates it if it doesn't
     * exist.
     */
    public open fun getOr(create: () -> T): T {
        return this.inner.getOr(create)
    }

    /**
     * Returns the element for the current thread, or creates it if it doesn't
     * exist. If `create` fails, that error is returned and no element is
     * added.
     */
    public open fun <E> getOrTry(create: () -> Result<T>): Result<T> {
        return this.inner.getOrTry(create)
    }

    /**
     * Returns a mutable iterator over the local values of all threads.
     *
     * Since this call borrows the `ThreadLocal` mutably, this operation can
     * be done safely---the mutable borrow statically guarantees no other
     * threads are currently accessing their associated values.
     */
    public open fun iterMut(): CachedIterMut<T> {
        return CachedIterMut(inner = this.inner.iterMut())
    }

    /**
     * Removes all thread-specific values from the `ThreadLocal`, effectively
     * reseting it to its original state.
     *
     * Since this call borrows the `ThreadLocal` mutably, this operation can
     * be done safely---the mutable borrow statically guarantees no other
     * threads are currently accessing their associated values.
     */
    public open fun clear() {
        this.inner.clear()
    }

    public open fun intoIter(): CachedIntoIter<T> {
        return CachedIntoIter(inner = this.inner.intoIter())
    }

    /**
     * Returns the element for the current thread, or creates a default one if
     * it doesn't exist.
     */
    public open fun getOrDefault(defaultTFn: () -> T): T {
        return this.getOr(defaultTFn)
    }

    public open fun fmt(f: StringBuilder) {
        f.append("ThreadLocal { local_data: ${this.get()} }")
    }

    public companion object {
        public fun <T> default(): CachedThreadLocal<T> {
            return CachedThreadLocal.new()
        }

        /**
         * Creates a new empty `CachedThreadLocal`.
         */
        public fun <T> new(): CachedThreadLocal<T> {
            return CachedThreadLocal(inner = ThreadLocal.new())
        }
    }
}

/**
 * Mutable iterator over the contents of a `CachedThreadLocal`.
 */
public open class CachedIterMut<T>(public var inner: IterMut<T>) : Iterable<T> {
    override fun iterator(): kotlin.collections.Iterator<T> = object : AbstractIterator<T>() {
        override fun computeNext() {
            when (val v = this@CachedIterMut.next()) {
                null -> done()
                else -> setNext(v)
            }
        }
    }

    public open fun next(): T? {
        return this.inner.next()
    }

    public open fun sizeHint(): Pair<ULong, ULong?> {
        return this.inner.sizeHint()
    }
}

/**
 * An iterator that moves out of a `CachedThreadLocal`.
 */
public open class CachedIntoIter<T>(public var inner: IntoIter<T>) : Iterable<T> {
    override fun iterator(): kotlin.collections.Iterator<T> = object : AbstractIterator<T>() {
        override fun computeNext() {
            when (val v = this@CachedIntoIter.next()) {
                null -> done()
                else -> setNext(v)
            }
        }
    }

    public open fun next(): T? {
        return this.inner.next()
    }

    public open fun sizeHint(): Pair<ULong, ULong?> {
        return this.inner.sizeHint()
    }
}
