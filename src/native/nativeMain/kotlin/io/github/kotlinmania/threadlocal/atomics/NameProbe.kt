@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package io.github.kotlinmania.threadlocal.atomics

import atomic.cinterop.km_atomic_bool_init
import atomic.cinterop.km_atomic_bool_size
import atomic.cinterop.km_atomic_bool_t
import kotlinx.cinterop.CPointer
import kotlinx.cinterop.interpretCPointer

internal fun probeSize(): ULong = km_atomic_bool_size()

internal fun probeInit(cell: CPointer<km_atomic_bool_t>, initial: Boolean) {
    km_atomic_bool_init(cell, initial)
}
