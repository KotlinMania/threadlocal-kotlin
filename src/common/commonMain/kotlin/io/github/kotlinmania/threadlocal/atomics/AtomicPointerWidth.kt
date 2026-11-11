// port-lint: source tmp/rust_core/sync/atomic.rs
package io.github.kotlinmania.threadlocal.atomics

// A common Long/ULong carrier retains every target's machine-word values.
// Normalize on storage and after arithmetic, preserving Rust's modular width.
internal expect val atomicPointerBitWidth: Int

internal fun normalizeAtomicIsize(value: Long): Long =
    if (atomicPointerBitWidth == 32) value.toInt().toLong() else value

internal fun normalizeAtomicUsize(value: ULong): ULong =
    if (atomicPointerBitWidth == 32) value.toUInt().toULong() else value
