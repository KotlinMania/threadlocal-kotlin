@file:OptIn(kotlin.wasm.ExperimentalWasmInterop::class)

package io.github.kotlinmania.threadlocal.atomics

import org.rustlang.core.result.Result
import kotlin.wasm.WasmImport

@WasmImport("kotlinmania_atomic", "km_raw16_alloc")
private external fun wideAllocate(low: Long, high: Long): Int

@WasmImport("kotlinmania_atomic", "km_raw16_free")
private external fun wideFree(address: Int)

@WasmImport("kotlinmania_atomic", "km_wasm_wide_action")
private external fun wideAction(address: Int, operation: Int, signed: Int, low: Long, high: Long, expectedLow: Long, expectedHigh: Long): Int

@WasmImport("kotlinmania_atomic", "km_wasm_result_word")
private external fun resultWord(address: Int, index: Int): Long

@WasmImport("kotlinmania_atomic", "km_wasm_result_free")
private external fun resultFree(address: Int)

internal actual fun atomicWideStorage(signed: Boolean, initial: Atomic128Bits): AtomicWideStorage =
    WasiAtomicWideStorage(signed, wideAllocate(initial.low.toLong(), initial.high.toLong()), true)
internal actual fun atomicWideView(signed: Boolean, address: Long): AtomicWideStorage {
    require(address > 0L && address <= UInt.MAX_VALUE.toLong() && address % 16L == 0L)
    return WasiAtomicWideStorage(signed, address.toInt(), false)
}

/** Real C11 lock-backed storage in the atomic module's shared memory. */
private class WasiAtomicWideStorage(
    private val signed: Boolean,
    private var pointer: Int,
    private val owned: Boolean,
) : AtomicWideStorage {
    init {
        check(pointer != 0) { "Atomic allocation failed" }
    }
    override val address: Long get() = pointer.toUInt().toLong().also { check(it != 0L) { "Atomic storage is closed" } }
    override fun close() {
        if (owned && pointer != 0) {
            wideFree(pointer)
            pointer = 0
        }
    }
    private fun action(operation: Int, value: Atomic128Bits, expected: Atomic128Bits = Atomic128Bits.unsigned(0uL)): Result<Atomic128Bits, Atomic128Bits> {
        val result = wideAction(address.toInt(), operation, if (signed) 1 else 0, value.low.toLong(), value.high.toLong(), expected.low.toLong(), expected.high.toLong())
        check(result != 0) { "Atomic result allocation failed" }
        try {
            return atomicResult(Atomic128Bits(resultWord(result, 0).toULong(), resultWord(result, 1).toULong()), resultWord(result, 2) != 0L)
        } finally {
            resultFree(result)
        }
    }
    override fun load(): Atomic128Bits = action(0, Atomic128Bits.unsigned(0uL)).unwrapOrElse { it }
    override fun store(value: Atomic128Bits) {
        action(1, value)
    }
    override fun compare(expected: Atomic128Bits, desired: Atomic128Bits): Result<Atomic128Bits, Atomic128Bits> = action(2, desired, expected)
    override fun fetch(operation: Int, value: Atomic128Bits): Atomic128Bits = action(operation + 3, value).unwrapOrElse { it }
}
