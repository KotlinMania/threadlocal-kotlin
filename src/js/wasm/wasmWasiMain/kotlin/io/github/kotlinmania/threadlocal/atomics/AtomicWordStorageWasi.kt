@file:OptIn(kotlin.wasm.unsafe.UnsafeWasmMemoryApi::class)

package io.github.kotlinmania.threadlocal.atomics

import kotlin.wasm.unsafe.Pointer

internal actual fun atomicWordStorage(kind: AtomicWordKind, initial: Long): AtomicWordStorage = ManagedAtomicWordStorage(initial)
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
    return WasiAtomicWordStorage(kind, address)
}

private class WasiAtomicWordStorage(
    private val kind: AtomicWordKind,
    override val address: Long,
) : AtomicWordStorage {
    private val pointer get() = Pointer(address.toUInt())
    override fun close() = Unit
    override fun load(): Long =
        when (kind) {
            AtomicWordKind.I8 -> pointer.loadByte().toLong()
            AtomicWordKind.U8, AtomicWordKind.BOOL -> pointer.loadByte().toUByte().toLong()
            AtomicWordKind.I16 -> pointer.loadShort().toLong()
            AtomicWordKind.U16 -> pointer.loadShort().toUShort().toLong()
            AtomicWordKind.I32, AtomicWordKind.ISIZE -> pointer.loadInt().toLong()
            AtomicWordKind.U32, AtomicWordKind.USIZE, AtomicWordKind.PTR -> pointer.loadInt().toUInt().toLong()
            AtomicWordKind.I64, AtomicWordKind.U64 -> pointer.loadLong()
        }
    override fun store(value: Long) {
        when (kind) {
            AtomicWordKind.I8, AtomicWordKind.U8, AtomicWordKind.BOOL -> pointer.storeByte(value.toByte())
            AtomicWordKind.I16, AtomicWordKind.U16 -> pointer.storeShort(value.toShort())
            AtomicWordKind.I32, AtomicWordKind.U32, AtomicWordKind.ISIZE, AtomicWordKind.USIZE, AtomicWordKind.PTR -> pointer.storeInt(value.toInt())
            AtomicWordKind.I64, AtomicWordKind.U64 -> pointer.storeLong(value)
        }
    }
    override fun compareAndExchange(expected: Long, desired: Long): Long {
        val previous = load()
        if (previous == expected) store(desired)
        return previous
    }
}
