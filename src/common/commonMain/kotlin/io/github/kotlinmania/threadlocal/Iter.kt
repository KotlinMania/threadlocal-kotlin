// Copyright 2017 Amanieu d'Antras
//
// Licensed under the Apache License, Version 2.0, <LICENSE-APACHE or
// http://apache.org/licenses/LICENSE-2.0> or the MIT license <LICENSE-MIT or
// http://opensource.org/licenses/MIT>, at your option. This file may not be
// copied, modified, or distributed except according to those terms.


package io.github.kotlinmania.threadlocal

/**
 * Iterator over the contents of a `ThreadLocal`.
 */
public open class Iter<T> internal constructor(
    internal var threadLocal: ThreadLocal<T>,
    internal var raw: RawIter,
) : Iterable<T> {
    override fun iterator(): kotlin.collections.Iterator<T> = object : AbstractIterator<T>() {
        override fun computeNext() {
            when (val v = this@Iter.next()) {
                null -> done()
                else -> setNext(v)
            }
        }
    }

    public open fun next(): T? = this.raw.next(this.threadLocal)

    public open fun sizeHint(): Pair<ULong, ULong?> = this.raw.sizeHint(this.threadLocal)
}
