package io.github.kotlinmania.threadlocal.atomics

import org.rustlang.core.result.Result

internal object AtomicWideJni {
    init {
        AtomicNativeLibrary.load()
    }

    @JvmStatic external fun supported(): Boolean

    @JvmStatic external fun size(): Long

    @JvmStatic external fun align(): Long

    @JvmStatic external fun alloc(signed: Boolean, low: Long, high: Long): Long

    @JvmStatic external fun free(signed: Boolean, address: Long)

    @JvmStatic external fun load(signed: Boolean, address: Long, owner: Any): LongArray

    @JvmStatic external fun store(signed: Boolean, address: Long, low: Long, high: Long, owner: Any)

    @JvmStatic external fun compare(signed: Boolean, address: Long, low: Long, high: Long, newLow: Long, newHigh: Long, owner: Any): LongArray

    @JvmStatic external fun fetch(signed: Boolean, address: Long, operation: Int, low: Long, high: Long, owner: Any): LongArray
}

internal actual fun atomicWideStorage(signed: Boolean, initial: Atomic128Bits): AtomicWideStorage {
    if (!AtomicWideJni.supported()) return ManagedAtomicWideStorage(signed, initial)
    val address = AtomicWideJni.alloc(signed, initial.low.toLong(), initial.high.toLong())
    check(address != 0L) { "Atomic allocation failed" }
    return JniAtomicWideStorage(signed, address, true)
}
internal actual fun atomicWideView(signed: Boolean, address: Long): AtomicWideStorage {
    check(AtomicWideJni.supported()) { "This target has no native 128-bit CAS" }
    require(address != 0L && address.toULong() % 16uL == 0uL)
    return JniAtomicWideStorage(signed, address, false)
}

private class WideAllocation(
    val signed: Boolean,
    address: Long,
) : Runnable {
    val address = kotlin.concurrent.atomics.AtomicLong(address)
    override fun run() {
        val pointer = address.exchange(0L)
        if (pointer != 0L) AtomicWideJni.free(signed, pointer)
    }
}
private fun LongArray.bits(): Atomic128Bits = Atomic128Bits(this[0].toULong(), this[1].toULong())
private class JniAtomicWideStorage(
    private val signed: Boolean,
    address: Long,
    owned: Boolean,
) : AtomicWideStorage {
    private val allocation = WideAllocation(signed, address)
    private val cleanup = if (owned) AtomicResourceCleaner.register(this, allocation) else null
    override val address: Long get() = allocation.address.load().also { check(it != 0L) { "Atomic storage is closed" } }
    override fun close() {
        cleanup?.clean()
    }
    override fun load(): Atomic128Bits = AtomicWideJni.load(signed, address, this).bits()
    override fun store(value: Atomic128Bits) {
        AtomicWideJni.store(signed, address, value.low.toLong(), value.high.toLong(), this)
    }
    override fun compare(expected: Atomic128Bits, desired: Atomic128Bits): Result<Atomic128Bits, Atomic128Bits> {
        val result = AtomicWideJni.compare(signed, address, expected.low.toLong(), expected.high.toLong(), desired.low.toLong(), desired.high.toLong(), this)
        return atomicResult(result.bits(), result[2] != 0L)
    }
    override fun fetch(operation: Int, value: Atomic128Bits): Atomic128Bits = AtomicWideJni.fetch(signed, address, operation, value.low.toLong(), value.high.toLong(), this).bits()
}
