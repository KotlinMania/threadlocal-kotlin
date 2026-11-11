// Copyright 2017 Amanieu d'Antras
//
// Licensed under the Apache License, Version 2.0, <LICENSE-APACHE or
// http://apache.org/licenses/LICENSE-2.0> or the MIT license <LICENSE-MIT or
// http://opensource.org/licenses/MIT>, at your option. This file may not be
// copied, modified, or distributed except according to those terms.


package io.github.kotlinmania.threadlocal

public fun <T> allocateBucket(size: ULong): COpaquePointer? = ((Box.intoRaw((0 until size).map({ Entry(present = AtomicBool.new(false), value = UnsafeCell.new(null)) }).collect()) as Any?) as COpaquePointer?)

public fun <T> deallocateBucket(bucket: Entry<T>?, size: Int) {
    Box.fromRaw(fromRawPartsMut(bucket, size))
}
