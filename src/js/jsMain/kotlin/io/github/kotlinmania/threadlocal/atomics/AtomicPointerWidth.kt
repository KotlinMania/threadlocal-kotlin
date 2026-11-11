// port-lint: source tmp/rust_core/sync/atomic.rs
package io.github.kotlinmania.threadlocal.atomics

internal actual val atomicPointerBitWidth: Int =
    nativeAtomicAddon
        .ptrSize()
        .toString()
        .unsafeCast<String>()
        .toInt() * 8
