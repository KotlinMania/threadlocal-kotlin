@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class, kotlin.experimental.ExperimentalNativeApi::class)

package io.github.kotlinmania.threadlocal.atomics

import atomic.cinterop.*
import kotlinx.cinterop.*
import org.rustlang.core.result.Result
import kotlin.native.ref.createCleaner

private fun Atomic128Bits.cBits(): CValue<km_atomic_128_bits_t> =
    cValue {
        low = this@cBits.low
        high = this@cBits.high
    }
private fun CValue<km_atomic_128_bits_t>.bits(): Atomic128Bits = useContents { Atomic128Bits(low, high) }
internal actual fun atomicWideStorage(signed: Boolean, initial: Atomic128Bits): AtomicWideStorage {
    if (km_atomic_has_128() == 0) return ManagedAtomicWideStorage(signed, initial)
    val pointer = checkNotNull(km_atomic_wide_alloc(if (signed) 1 else 0, initial.cBits())) { "Atomic allocation failed" }
    return NativeAtomicWideStorage(signed, pointer.rawValue.toLong(), true)
}
internal actual fun atomicWideView(signed: Boolean, address: Long): AtomicWideStorage {
    check(km_atomic_has_128() != 0) { "This target has no native 128-bit CAS" }
    require(address != 0L && address.toULong() % 16uL == 0uL)
    return NativeAtomicWideStorage(signed, address, false)
}
private class WideAllocation(
    val signed: Boolean,
    address: Long,
) {
    val address = kotlin.concurrent.atomics.AtomicLong(address)
    fun close() {
        val pointer = address.exchange(0L)
        if (pointer != 0L) km_atomic_wide_free(if (signed) 1 else 0, pointer.toCPointer<ByteVar>())
    }
}
private class NativeAtomicWideStorage(
    signed: Boolean,
    address: Long,
    owned: Boolean,
) : AtomicWideStorage {
    private val sign = if (signed) 1 else 0
    private val allocation = WideAllocation(signed, address)
    private val cleanup = if (owned) createCleaner(allocation) { it.close() } else null
    override val address: Long get() = allocation.address.load().also { check(it != 0L) { "Atomic storage is closed" } }
    private val pointer get() = address.toCPointer<ByteVar>()
    override fun close() {
        if (cleanup != null) allocation.close()
    }
    private inline fun <T> withOwner(block: () -> T): T {
        val owner = StableRef.create(this)
        try {
            return block()
        } finally {
            owner.dispose()
        }
    }
    override fun load(): Atomic128Bits = withOwner { km_atomic_wide_load(sign, pointer).bits() }
    override fun store(value: Atomic128Bits) = withOwner { km_atomic_wide_store(sign, pointer, value.cBits()) }
    override fun compare(expected: Atomic128Bits, desired: Atomic128Bits): Result<Atomic128Bits, Atomic128Bits> =
        withOwner {
            memScoped {
                val previous = alloc<km_atomic_128_bits_t>()
                val stored = km_atomic_wide_compare_exchange(sign, pointer, expected.cBits(), desired.cBits(), previous.ptr)
                atomicResult(Atomic128Bits(previous.low, previous.high), stored)
            }
        }
    override fun fetch(operation: Int, value: Atomic128Bits): Atomic128Bits = withOwner { km_atomic_wide_fetch(sign, pointer, operation, value.cBits()).bits() }
}
