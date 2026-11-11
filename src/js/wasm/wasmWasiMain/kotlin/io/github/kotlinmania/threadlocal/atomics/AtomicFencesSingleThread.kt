@file:OptIn(kotlin.wasm.ExperimentalWasmInterop::class)

package io.github.kotlinmania.threadlocal.atomics

import kotlin.wasm.WasmImport

@WasmImport("kotlinmania_atomic", "km_atomic_thread_fence")
private external fun wasmThreadFence(order: Int)

@WasmImport("kotlinmania_atomic", "km_atomic_signal_fence")
private external fun wasmSignalFence(order: Int)

@WasmImport("kotlinmania_atomic", "km_atomic_spin_loop")
private external fun wasmSpinLoop()

internal actual fun platformAtomicFence(order: Ordering, compilerOnly: Boolean) {
    check(order != Ordering.Relaxed) { "there is no such thing as a relaxed fence" }
    val cOrder =
        when (order) {
            Ordering.Relaxed -> 0
            Ordering.Acquire -> 2
            Ordering.Release -> 3
            Ordering.AcqRel -> 4
            Ordering.SeqCst -> 5
        }
    if (compilerOnly) wasmSignalFence(cOrder) else wasmThreadFence(cOrder)
}
internal actual fun platformAtomicSpinLoop() = wasmSpinLoop()
