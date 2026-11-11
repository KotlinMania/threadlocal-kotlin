// Copyright 2017 Amanieu d'Antras
//
// Licensed under the Apache License, Version 2.0, <LICENSE-APACHE or
// http://apache.org/licenses/LICENSE-2.0> or the MIT license <LICENSE-MIT or
// http://opensource.org/licenses/MIT>, at your option. This file may not be
// copied, modified, or distributed except according to those terms.


package io.github.kotlinmania.threadlocal

import io.github.kotlinmania.threadlocal.atomics.AtomicBool
import io.github.kotlinmania.threadlocal.atomics.Ordering
import io.github.kotlinmania.threadlocal.compat.UnsafeCell

internal class Entry<T>(
    public var present: AtomicBool,
    public var value: UnsafeCell<T?>,
) {
    public open fun drop() {
        if (this.present.load(Ordering.Relaxed)) {
            dropInPlace(this.value.get())
        }
    }
}
