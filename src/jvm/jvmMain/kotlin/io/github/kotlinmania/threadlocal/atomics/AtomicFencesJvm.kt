// port-lint: source tmp/rust_core/sync/atomic.rs
package io.github.kotlinmania.threadlocal.atomics

internal actual fun platformAtomicFence(order: Ordering, compilerOnly: Boolean) {
    val effectiveOrder = if (compilerOnly) Ordering.SeqCst else order
    val cOrder =
        when (effectiveOrder) {
            Ordering.Relaxed -> 0
            Ordering.Acquire -> 2
            Ordering.Release -> 3
            Ordering.AcqRel -> 4
            Ordering.SeqCst -> 5
        }
    // A JNI transition is a compiler boundary; use the stronger thread fence
    // for compilerFence too, rather than only fencing the C compiler's code.
    AtomicFenceJni.fence(cOrder)
}

internal object AtomicFenceJni {
    init {
        AtomicNativeLibrary.load()
    }

    @JvmStatic external fun fence(order: Int)

    @JvmStatic external fun spinLoop()
}

internal actual fun platformAtomicSpinLoop() = AtomicFenceJni.spinLoop()
