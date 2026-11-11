// Copyright 2017 Amanieu d'Antras
//
// Licensed under the Apache License, Version 2.0, <LICENSE-APACHE or
// http://apache.org/licenses/LICENSE-2.0> or the MIT license <LICENSE-MIT or
// http://opensource.org/licenses/MIT>, at your option. This file may not be
// copied, modified, or distributed except according to those terms.


package io.github.kotlinmania.threadlocal

internal val POINTER_WIDTH: UByte
    get() = io.github.kotlinmania.threadlocal.atomics.atomicPointerBitWidth.toUByte()

/**
 * The total number of buckets stored in each thread local.
 * All buckets combined can hold up to `Int.MAX - 1` entries.
 */
internal val BUCKETS: Int = (POINTER_WIDTH - 1u).toInt()
