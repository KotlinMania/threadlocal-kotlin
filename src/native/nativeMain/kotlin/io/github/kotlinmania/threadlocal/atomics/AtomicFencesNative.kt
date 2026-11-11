// port-lint: source tmp/rust_core/sync/atomic.rs
@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package io.github.kotlinmania.threadlocal.atomics

import atomic.cinterop.km_atomic_signal_fence
import atomic.cinterop.km_atomic_thread_fence

internal actual fun platformAtomicFence(order: Ordering, compilerOnly: Boolean) {
    val cOrder =
        when (order) {
            Ordering.Relaxed -> 0
            Ordering.Acquire -> 2
            Ordering.Release -> 3
            Ordering.AcqRel -> 4
            Ordering.SeqCst -> 5
        }
    if (compilerOnly) km_atomic_signal_fence(cOrder) else km_atomic_thread_fence(cOrder)
}

internal actual fun platformAtomicSpinLoop() = atomic.cinterop.km_atomic_spin_loop()
