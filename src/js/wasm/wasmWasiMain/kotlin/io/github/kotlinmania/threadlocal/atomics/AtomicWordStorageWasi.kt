@file:OptIn(kotlin.wasm.ExperimentalWasmInterop::class)

package io.github.kotlinmania.threadlocal.atomics

import kotlin.wasm.WasmImport

@WasmImport("kotlinmania_atomic", "km_wasm_allocate")
private external fun wasmAllocate(kind: Int, initial: Long): Int

@WasmImport("kotlinmania_atomic", "km_wasm_release")
private external fun wasmRelease(kind: Int, address: Int)

@WasmImport("kotlinmania_atomic", "km_wasm_load")
private external fun wasmLoad(kind: Int, address: Int): Long

@WasmImport("kotlinmania_atomic", "km_wasm_store")
private external fun wasmStore(kind: Int, address: Int, value: Long)

@WasmImport("kotlinmania_atomic", "km_wasm_compare")
private external fun wasmCompare(kind: Int, address: Int, expected: Long, desired: Long): Long

internal actual fun atomicWordStorage(kind: AtomicWordKind, initial: Long): AtomicWordStorage =
    WasiAtomicWordStorage(kind, wasmAllocate(kind.ordinal, initial).toUInt().toLong(), true)

internal actual fun atomicWordView(kind: AtomicWordKind, address: Long): AtomicWordStorage {
    require(address > 0L && address <= UInt.MAX_VALUE.toLong())
    val alignment =
        when (kind) {
            AtomicWordKind.I8, AtomicWordKind.U8, AtomicWordKind.BOOL -> 1
            AtomicWordKind.I16, AtomicWordKind.U16 -> 2
            AtomicWordKind.I64, AtomicWordKind.U64 -> 8
            else -> 4
        }
    require(address % alignment == 0L) { "Misaligned atomic address" }
    return WasiAtomicWordStorage(kind, address, false)
}

private class WasiAtomicWordStorage(
    private val kind: AtomicWordKind,
    private var pointer: Long,
    private val owned: Boolean,
) : AtomicWordStorage {
    init {
        check(pointer != 0L) { "C11 Wasm atomic allocation failed" }
    }
    override val address: Long get() = pointer.also { check(it != 0L) { "Atomic storage is closed" } }
    override fun close() {
        if (owned && pointer != 0L) {
            wasmRelease(kind.ordinal, pointer.toInt())
            pointer = 0L
        }
    }
    override fun load(): Long = wasmLoad(kind.ordinal, address.toInt())
    override fun store(value: Long) = wasmStore(kind.ordinal, address.toInt(), value)
    override fun compareAndExchange(expected: Long, desired: Long): Long = wasmCompare(kind.ordinal, address.toInt(), expected, desired)
}
