// port-lint: source tmp/rust_core/sync/atomic.rs
package io.github.kotlinmania.threadlocal.atomics

// slice: source lines 4612-4621
/**
 * 
 * This function is deprecated in favor of [`hint.spinLoop`].
 * 
 * [`hint.spinLoop`]: crate.hint.spinLoop
 */
public fun spinLoopHint() {
    platformAtomicSpinLoop()
}

internal expect fun platformAtomicSpinLoop()
