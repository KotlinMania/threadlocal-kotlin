@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package io.github.kotlinmania.threadlocal.atomics

import org.rustlang.core.result.Result
import kotlin.js.toJsReference

private fun wideAvailable(): Boolean = js("{ return typeof globalThis.__kotlinmaniaAtomic.u128Alloc === 'function'; }")
private fun wideAllocate(kind: String, low: String, high: String): String = js("{ return globalThis.__kotlinmaniaAtomic[kind + 'Alloc']((BigInt(high) << BigInt(64)) | BigInt(low)).toString(); }")
private fun wideLoad(kind: String, address: String): String = js("{ var value = globalThis.__kotlinmaniaAtomic[kind + 'Load'](BigInt(address), 5); return BigInt.asUintN(64, value).toString() + ':' + BigInt.asUintN(64, value >> BigInt(64)).toString(); }")
private fun wideStore(kind: String, address: String, low: String, high: String): Unit = js("{ globalThis.__kotlinmaniaAtomic[kind + 'Store'](BigInt(address), (BigInt(high) << BigInt(64)) | BigInt(low), 5); }")
private fun wideCompare(kind: String, address: String, low: String, high: String, newLow: String, newHigh: String): String = js("{ var result = globalThis.__kotlinmaniaAtomic[kind + 'CompareExchange'](BigInt(address), (BigInt(high) << BigInt(64)) | BigInt(low), (BigInt(newHigh) << BigInt(64)) | BigInt(newLow), 5, 5, false); return BigInt.asUintN(64, result[0]).toString() + ':' + BigInt.asUintN(64, result[0] >> BigInt(64)).toString() + ':' + (result[1] ? '1' : '0'); }")
private fun wideFetch(kind: String, address: String, operation: Int, low: String, high: String): String = js("{ var name = ['Add', 'Sub', 'And', 'Or', 'Xor', 'Nand', 'Max', 'Min'][operation]; var value = globalThis.__kotlinmaniaAtomic[kind + 'Fetch' + name](BigInt(address), (BigInt(high) << BigInt(64)) | BigInt(low), 5); return BigInt.asUintN(64, value).toString() + ':' + BigInt.asUintN(64, value >> BigInt(64)).toString(); }")
private fun wideFree(kind: String, address: String): Unit = js("{ globalThis.__kotlinmaniaAtomic[kind + 'Free'](BigInt(address)); }")
private fun List<String>.bits(): Atomic128Bits = Atomic128Bits(this[0].toULong(), this[1].toULong())

internal actual fun atomicWideStorage(signed: Boolean, initial: Atomic128Bits): AtomicWideStorage {
    if (!nativeAvailable() || !wideAvailable()) return ManagedAtomicWideStorage(signed, initial)
    val suffix = if (signed) "i128" else "u128"
    val address = wideAllocate(suffix, initial.low.toString(), initial.high.toString())
    return WasmNapiAtomicWideStorage(suffix, address, true)
}
internal actual fun atomicWideView(signed: Boolean, address: Long): AtomicWideStorage {
    check(nativeAvailable() && wideAvailable()) { "This target has no native 128-bit CAS" }
    require(address != 0L && address.toULong() % 16uL == 0uL)
    return WasmNapiAtomicWideStorage(if (signed) "i128" else "u128", address.toULong().toString(), false)
}
private class WasmNapiAtomicWideStorage(
    private val suffix: String,
    private val pointer: String,
    private val owned: Boolean,
) : AtomicWideStorage {
    private var closed = false
    private val ownerReference = this.toJsReference()
    init {
        if (owned) nativeRegister(ownerReference, suffix, pointer)
    }
    override val address: Long get() {
        check(!closed)
        return pointer.toULong().toLong()
    }
    override fun close() {
        if (owned && !closed) {
            closed = true
            nativeUnregister(ownerReference)
            wideFree(suffix, pointer)
        }
    }
    override fun load(): Atomic128Bits {
        check(!closed)
        return wideLoad(suffix, pointer).split(':').bits()
    }
    override fun store(value: Atomic128Bits) {
        check(!closed)
        wideStore(suffix, pointer, value.low.toString(), value.high.toString())
    }
    override fun compare(expected: Atomic128Bits, desired: Atomic128Bits): Result<Atomic128Bits, Atomic128Bits> {
        check(!closed)
        val result = wideCompare(suffix, pointer, expected.low.toString(), expected.high.toString(), desired.low.toString(), desired.high.toString()).split(':')
        return atomicResult(result.bits(), result[2] == "1")
    }
    override fun fetch(operation: Int, value: Atomic128Bits): Atomic128Bits {
        check(!closed)
        return wideFetch(suffix, pointer, operation, value.low.toString(), value.high.toString()).split(':').bits()
    }
}
