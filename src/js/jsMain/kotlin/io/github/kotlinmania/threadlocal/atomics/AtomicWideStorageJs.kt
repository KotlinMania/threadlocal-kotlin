package io.github.kotlinmania.threadlocal.atomics

import org.rustlang.core.result.Result

private fun wideBigint(low: String, high: String): dynamic = js("(BigInt(high) << BigInt(64)) | BigInt(low)")
private fun wideLow(value: dynamic): String = js("BigInt.asUintN(64, value).toString()")
private fun wideHigh(value: dynamic): String = js("BigInt.asUintN(64, value >> BigInt(64)).toString()")
private fun wideBits(value: dynamic): Atomic128Bits = Atomic128Bits(wideLow(value).toULong(), wideHigh(value).toULong())
private fun Atomic128Bits.bigint(): dynamic = wideBigint(low.toString(), high.toString())

internal actual fun atomicWideStorage(signed: Boolean, initial: Atomic128Bits): AtomicWideStorage {
    if (nativeAtomicAddon == null || nativeAtomicAddon.u128Alloc == null) return ManagedAtomicWideStorage(signed, initial)
    val suffix = if (signed) "i128" else "u128"
    return NapiAtomicWideStorage(suffix, nativeAtomicAddon[suffix + "Alloc"](initial.bigint()), true)
}
internal actual fun atomicWideView(signed: Boolean, address: Long): AtomicWideStorage {
    check(nativeAtomicAddon != null && nativeAtomicAddon.u128Alloc != null) { "This target has no native 128-bit CAS" }
    require(address != 0L && address.toULong() % 16uL == 0uL)
    return NapiAtomicWideStorage(if (signed) "i128" else "u128", bigint(address.toULong().toString()), false)
}
private class NapiAtomicWideStorage(
    private val suffix: String,
    private val pointer: dynamic,
    private val owned: Boolean,
) : AtomicWideStorage {
    private var closed = false
    init {
        if (owned) {
            val held: dynamic = js("({})")
            held.kind = suffix
            held.address = pointer
            nativeFinalizers.register(this, held, this)
        }
    }
    override val address: Long get() {
        check(!closed)
        return signedBits(pointer)
    }
    override fun close() {
        if (owned && !closed) {
            closed = true
            nativeFinalizers.unregister(this)
            nativeAtomicAddon[suffix + "Free"](pointer)
        }
    }
    override fun load(): Atomic128Bits {
        check(!closed)
        return wideBits(nativeAtomicAddon[suffix + "Load"](pointer, 5))
    }
    override fun store(value: Atomic128Bits) {
        check(!closed)
        nativeAtomicAddon[suffix + "Store"](pointer, value.bigint(), 5)
    }
    override fun compare(expected: Atomic128Bits, desired: Atomic128Bits): Result<Atomic128Bits, Atomic128Bits> {
        check(!closed)
        val result = nativeAtomicAddon[suffix + "CompareExchange"](pointer, expected.bigint(), desired.bigint(), 5, 5, false)
        return atomicResult(wideBits(result[0]), result[1].unsafeCast<Boolean>())
    }
    override fun fetch(operation: Int, value: Atomic128Bits): Atomic128Bits {
        check(!closed)
        val name = arrayOf("Add", "Sub", "And", "Or", "Xor", "Nand", "Max", "Min")[operation]
        return wideBits(nativeAtomicAddon[suffix + "Fetch" + name](pointer, value.bigint(), 5))
    }
}
