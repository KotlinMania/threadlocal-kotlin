@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

// port-lint: source tmp/rust_core/sync/atomic.rs

package io.github.kotlinmania.threadlocal.atomics

private fun nativeFence(order: Int, compilerOnly: Boolean): Unit = js("{ var a = globalThis.__kotlinmaniaAtomic; if (compilerOnly) a.signalFence(order); else a.threadFence(order); }")
private fun nativeSpin(): Unit = js("{ globalThis.__kotlinmaniaAtomic.spinLoop(); }")

internal actual fun platformAtomicFence(order: Ordering, compilerOnly: Boolean) {
    check(order != Ordering.Relaxed) { "there is no such thing as a relaxed fence" }
    if (!nativeAvailable()) return
    val cOrder =
        when (order) {
            Ordering.Relaxed -> 0
            Ordering.Acquire -> 2
            Ordering.Release -> 3
            Ordering.AcqRel -> 4
            Ordering.SeqCst -> 5
        }
    nativeFence(cOrder, compilerOnly)
}
internal actual fun platformAtomicSpinLoop() {
    if (nativeAvailable()) nativeSpin()
}
