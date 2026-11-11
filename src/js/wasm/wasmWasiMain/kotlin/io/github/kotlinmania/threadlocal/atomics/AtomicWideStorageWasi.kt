@file:OptIn(kotlin.wasm.unsafe.UnsafeWasmMemoryApi::class)

package io.github.kotlinmania.threadlocal.atomics

import kotlin.wasm.unsafe.Pointer

internal actual fun atomicWideStorage(signed: Boolean, initial: Atomic128Bits): AtomicWideStorage = ManagedAtomicWideStorage(signed, initial)
internal actual fun atomicWideView(signed: Boolean, address: Long): AtomicWideStorage {
    require(address > 0L && address <= UInt.MAX_VALUE.toLong() && address % 16L == 0L)
    return WasiAtomicWideStorage(signed, address)
}
private class WasiAtomicWideStorage(
    private val signed: Boolean,
    override val address: Long,
) : AtomicWideStorage {
    private val pointer get() = Pointer(address.toUInt())
    override fun close() = Unit
    override fun load(): Atomic128Bits = Atomic128Bits(pointer.loadLong().toULong(), (pointer + 8).loadLong().toULong())
    override fun store(value: Atomic128Bits) {
        pointer.storeLong(value.low.toLong())
        (pointer + 8).storeLong(value.high.toLong())
    }
    override fun compare(expected: Atomic128Bits, desired: Atomic128Bits): AtomicResult<Atomic128Bits> {
        val previous = load()
        val stored = previous == expected
        if (stored) store(desired)
        return AtomicResult(previous, stored)
    }
    override fun fetch(operation: Int, value: Atomic128Bits): Atomic128Bits {
        val previous = load()
        store(wideTransform(previous, value, operation, signed))
        return previous
    }
}
