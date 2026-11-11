@file:OptIn(kotlin.wasm.ExperimentalWasmInterop::class)

package io.github.kotlinmania.threadlocal.atomics

import kotlin.wasm.WasmImport

@WasmImport("kotlinmania_atomic", "km_raw16_alloc")
private external fun raw16Allocate(low: Long, high: Long): Int

@WasmImport("kotlinmania_atomic", "km_raw16_free")
private external fun raw16Free(address: Int)
internal actual fun allocateAligned16(value: Atomic128Bits): Aligned16Storage = WasiAligned16Storage(value)
private class WasiAligned16Storage(
    value: Atomic128Bits,
) : Aligned16Storage {
    private var pointer = raw16Allocate(value.low.toLong(), value.high.toLong())
    init {
        check(pointer != 0) { "Aligned allocation failed" }
    }
    override val address: Long get() = pointer.toUInt().toLong().also { check(it != 0L) { "Aligned storage is closed" } }
    override fun close() {
        if (pointer != 0) {
            raw16Free(pointer)
            pointer = 0
        }
    }
}
