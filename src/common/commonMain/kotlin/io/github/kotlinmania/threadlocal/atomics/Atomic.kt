// port-lint: source tmp/rust_core/sync/atomic.rs
package io.github.kotlinmania.threadlocal.atomics

import io.github.kotlinmania.threadlocal.compat.CPointer
import org.rustlang.runtime.RustDrop

/** A memory location which can be safely modified from multiple threads. */
public class Atomic<T> private constructor(
    private val layout: AtomicLayout<T>?,
    private val storage: AtomicWordStorage?,
    private val wideLayout: AtomicWideLayout<T>?,
    private val wideStorage: AtomicWideStorage?,
) : AutoCloseable,
    RustDrop {
    override fun rustDrop() = close()

    public constructor(value: T, layout: AtomicLayout<T>) : this(layout, atomicWordStorage(layout.kind, layout.encode(value)), null, null)
    public constructor(value: T, layout: AtomicWideLayout<T>) : this(null, null, layout, atomicWideStorage(layout.signed, layout.encode(value)))

    public fun load(order: Ordering = Ordering.SeqCst): T {
        checkAtomicLoadOrdering(order)
        if (layout != null) return layout.decode(checkNotNull(storage).load())
        return checkNotNull(wideLayout).decode(checkNotNull(wideStorage).load())
    }

    public fun store(value: T, order: Ordering = Ordering.SeqCst) {
        checkAtomicStoreOrdering(order)
        if (layout != null) {
            checkNotNull(storage).store(layout.encode(value))
        } else {
            checkNotNull(wideStorage).store(checkNotNull(wideLayout).encode(value))
        }
    }

    public fun swap(value: T, order: Ordering = Ordering.SeqCst): T {
        strongestFailureOrdering(order)
        if (layout != null) {
            val cell = checkNotNull(storage)
            var previous = layout.encode(layout.decode(cell.load()))
            while (true) {
                val observed = layout.encode(layout.decode(cell.compareAndExchange(previous, layout.encode(value))))
                if (previous == observed) return layout.decode(previous)
                previous = observed
            }
        }
        val wide = checkNotNull(wideLayout)
        val cell = checkNotNull(wideStorage)
        var previous = cell.load()
        while (true) {
            val result = cell.compare(previous, wide.encode(value))
            if (result.isOk()) return wide.decode(previous)
            previous = result.unwrapOrElse { it }
        }
    }

    public fun asPtr(): CPointer<T> {
        if (layout != null) return CPointer(checkNotNull(checkNotNull(storage).address) { "This backend has no address-bearing atomic storage" }, layout)
        return CPointer(checkNotNull(checkNotNull(wideStorage).address) { "This backend has no address-bearing 128-bit atomic storage" }, wideLayout = wideLayout)
    }

    public override fun close() {
        storage?.close()
        wideStorage?.close()
    }

    public companion object {
        public fun <T> fromPtr(pointer: CPointer<T>): Atomic<T> {
            val wide = pointer.wideLayout
            if (wide != null) return Atomic(null, null, wide, atomicWideView(wide.signed, pointer.address))
            val layout = checkNotNull(pointer.layout) { "A typed atomic layout is required" }
            return Atomic(layout, atomicWordView(layout.kind, pointer.address), null, null)
        }
    }
}
