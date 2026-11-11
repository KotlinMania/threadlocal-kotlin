@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

// port-lint: source tmp/rust_core/sync/atomic.rs

package io.github.kotlinmania.threadlocal.atomics

private fun nativePointerBits(): Int = js("{ return Number(globalThis.__kotlinmaniaAtomic.ptrSize()) * 8; }")
internal actual val atomicPointerBitWidth: Int get() {
    nativeAvailable()
    return nativePointerBits()
}
