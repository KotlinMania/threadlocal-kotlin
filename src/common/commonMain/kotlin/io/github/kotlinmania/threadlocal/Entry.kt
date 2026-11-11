// Copyright 2017 Amanieu d'Antras
//
// Licensed under the Apache License, Version 2.0, <LICENSE-APACHE or
// http://apache.org/licenses/LICENSE-2.0> or the MIT license <LICENSE-MIT or
// http://opensource.org/licenses/MIT>, at your option. This file may not be
// copied, modified, or distributed except according to those terms.

package io.github.kotlinmania.threadlocal

import io.github.kotlinmania.threadlocal.atomics.AtomicBool
import io.github.kotlinmania.threadlocal.atomics.Ordering
import kotlin.concurrent.atomics.AtomicReference
import org.rustlang.runtime.RustDrop

internal class Entry<T>(
    public var present: AtomicBool = AtomicBool.new(false),
    public var value: AtomicReference<Value<T>?> = AtomicReference(null),
) {
    data class Value<T>(
        val value: T,
    )

    fun read(): T = checkNotNull(value.load()).value

    fun take(): T = checkNotNull(value.exchange(null)).value

    fun write(data: T) {
        val previous = value.exchange(Value(data))
        (previous?.value as? RustDrop)?.rustDrop()
    }

    public fun drop() {
        try {
            if (this.present.swap(false, Ordering.Relaxed)) {
                (this.value.exchange(null)?.value as? RustDrop)?.rustDrop()
            }
        } finally {
            present.close()
        }
    }
}
