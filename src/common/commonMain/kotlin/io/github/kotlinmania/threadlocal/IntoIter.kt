// Copyright 2017 Amanieu d'Antras
//
// Licensed under the Apache License, Version 2.0, <LICENSE-APACHE or
// http://apache.org/licenses/LICENSE-2.0> or the MIT license <LICENSE-MIT or
// http://opensource.org/licenses/MIT>, at your option. This file may not be
// copied, modified, or distributed except according to those terms.


package io.github.kotlinmania.threadlocal

import io.github.kotlinmania.threadlocal.atomics.Ordering

/**
 * An iterator that moves out of a `ThreadLocal`.
 */
public open class IntoIter<T> internal constructor(
    internal var threadLocal: ThreadLocal<T>,
    internal var raw: RawIter,
) : Iterable<T> {
    override fun iterator(): kotlin.collections.Iterator<T> = object : AbstractIterator<T>() {
        override fun computeNext() {
            when (val v = this@IntoIter.next()) {
                null -> done()
                else -> setNext(v)
            }
        }
    }

    public open fun next(): T? =
        this.raw.nextMut(this.threadLocal)?.let { entry ->
            // Exclusive ownership permits a stronger atomic access in place
            // of Rust's unique mutable view, without creating a copied alias.
            entry.present.store(false, Ordering.Relaxed)
            entry.value.exchange(null)
        }

    public open fun sizeHint(): Pair<ULong, ULong?> = this.raw.sizeHintFrozen(this.threadLocal)
}
