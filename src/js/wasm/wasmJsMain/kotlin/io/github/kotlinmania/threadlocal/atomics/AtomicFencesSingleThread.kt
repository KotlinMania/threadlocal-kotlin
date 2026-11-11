// port-lint: source tmp/rust_core/sync/atomic.rs
package io.github.kotlinmania.threadlocal.atomics

// Kotlin JS/Wasm currently exposes no shared Kotlin heap or signal-handler
// interruption. This backend is single-threaded, matching CommonThreadLocal.
// There are no cross-thread accesses to order; common code rejects Relaxed.
// This must be replaced when shared-heap threads become a supported target.
internal actual fun platformAtomicFence(order: Ordering, compilerOnly: Boolean) {
    check(order != Ordering.Relaxed) { "there is no such thing as a relaxed fence" }
    if (compilerOnly) return
}

// Rust permits spin_loop to be a no-op on architectures without a hint.
internal actual fun platformAtomicSpinLoop() = Unit
