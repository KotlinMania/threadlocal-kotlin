package io.github.kotlinmania.threadlocal.atomics

import io.github.kotlinmania.threadlocal.compat.CPointer
import org.rustlang.runtime.RustDrop

/** Ordinary 16-byte-aligned value storage, without requiring atomic CAS16. */
public class AlignedValue16<T>(
    value: T,
    private val layout: AtomicWideLayout<T>,
) : AutoCloseable,
    RustDrop {
    override fun rustDrop() = close()

    private val storage = allocateAligned16(layout.encode(value))
    public fun asPtr(): CPointer<T> = CPointer(storage.address, wideLayout = layout)
    override fun close() = storage.close()
}
internal interface Aligned16Storage : AutoCloseable {
    val address: Long
}
internal expect fun allocateAligned16(value: Atomic128Bits): Aligned16Storage
