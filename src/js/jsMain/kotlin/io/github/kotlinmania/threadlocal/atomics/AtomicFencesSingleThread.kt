// port-lint: source tmp/rust_core/sync/atomic.rs
package io.github.kotlinmania.threadlocal.atomics

internal actual fun platformAtomicFence(order: Ordering, compilerOnly: Boolean) {
    check(order != Ordering.Relaxed) { "there is no such thing as a relaxed fence" }
    if (!atomicNativeAddonAvailable) return
    val cOrder =
        when (order) {
            Ordering.Relaxed -> 0
            Ordering.Acquire -> 2
            Ordering.Release -> 3
            Ordering.AcqRel -> 4
            Ordering.SeqCst -> 5
        }
    if (compilerOnly) nativeAtomicAddon.signalFence(cOrder) else nativeAtomicAddon.threadFence(cOrder)
}
internal actual fun platformAtomicSpinLoop() {
    if (atomicNativeAddonAvailable) nativeAtomicAddon.spinLoop()
}
