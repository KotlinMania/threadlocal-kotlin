// port-lint: source tmp/rust_core/sync/atomic.rs
package io.github.kotlinmania.threadlocal.atomics

internal actual val atomicPointerBitWidth: Int get() = if (atomicNativeAddonAvailable) 64 else 32
