// port-lint: source tmp/rust_core/sync/atomic.rs
package io.github.kotlinmania.threadlocal.atomics

// Simple result wrapper for compare-exchange (Rust Result<T, T>)
public data class AtomicResult<T>(
    val value: T,
    val success: Boolean,
) {
    public fun ok(): T? = if (success) value else null
    public fun err(): T? = if (!success) value else null
}
