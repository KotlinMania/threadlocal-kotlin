@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class, kotlin.experimental.ExperimentalNativeApi::class)

package io.github.kotlinmania.threadlocal.atomics

import atomic.cinterop.*
import kotlinx.cinterop.*
import kotlin.native.ref.createCleaner

internal actual fun atomicWordStorage(kind: AtomicWordKind, initial: Long): AtomicWordStorage = NativeAtomicWordStorage(kind, allocateWord(kind, initial), true)
internal actual fun atomicWordView(kind: AtomicWordKind, address: Long): AtomicWordStorage {
    require(address != 0L)
    val alignment =
        when (kind) {
            AtomicWordKind.I8 -> km_atomic_i8_align()
            AtomicWordKind.U8 -> km_atomic_u8_align()
            AtomicWordKind.I16 -> km_atomic_i16_align()
            AtomicWordKind.U16 -> km_atomic_u16_align()
            AtomicWordKind.I32 -> km_atomic_i32_align()
            AtomicWordKind.U32 -> km_atomic_u32_align()
            AtomicWordKind.I64 -> km_atomic_i64_align()
            AtomicWordKind.U64 -> km_atomic_u64_align()
            AtomicWordKind.ISIZE -> km_atomic_isize_align()
            AtomicWordKind.USIZE -> km_atomic_usize_align()
            AtomicWordKind.BOOL -> km_atomic_bool_align()
            AtomicWordKind.PTR -> km_atomic_ptr_align()
        }
    require(address.toULong() % alignment == 0uL) { "Misaligned atomic address" }
    return NativeAtomicWordStorage(kind, address, false)
}

private fun allocateWord(kind: AtomicWordKind, initial: Long): Long {
    val pointer =
        when (kind) {
            AtomicWordKind.I8 -> km_atomic_i8_alloc(initial.toByte())?.rawValue?.toLong()
            AtomicWordKind.U8 -> km_atomic_u8_alloc(initial.toUByte())?.rawValue?.toLong()
            AtomicWordKind.I16 -> km_atomic_i16_alloc(initial.toShort())?.rawValue?.toLong()
            AtomicWordKind.U16 -> km_atomic_u16_alloc(initial.toUShort())?.rawValue?.toLong()
            AtomicWordKind.I32 -> km_atomic_i32_alloc(initial.toInt())?.rawValue?.toLong()
            AtomicWordKind.U32 -> km_atomic_u32_alloc(initial.toUInt())?.rawValue?.toLong()
            AtomicWordKind.I64 -> km_atomic_i64_alloc(initial)?.rawValue?.toLong()
            AtomicWordKind.U64 -> km_atomic_u64_alloc(initial.toULong())?.rawValue?.toLong()
            AtomicWordKind.ISIZE -> km_atomic_isize_alloc(initial)?.rawValue?.toLong()
            AtomicWordKind.USIZE -> km_atomic_usize_alloc(initial.toULong())?.rawValue?.toLong()
            AtomicWordKind.BOOL -> km_atomic_bool_alloc(initial != 0L)?.rawValue?.toLong()
            AtomicWordKind.PTR -> km_atomic_ptr_alloc(initial.toCPointer<ByteVar>())?.rawValue?.toLong()
        }
    return checkNotNull(pointer) { "Atomic allocation failed" }
}

private class WordAllocation(
    val kind: AtomicWordKind,
    address: Long,
) {
    val address = kotlin.concurrent.atomics.AtomicLong(address)
    fun close() {
        val pointer = address.exchange(0L)
        if (pointer == 0L) return
        when (kind) {
            AtomicWordKind.I8 -> km_atomic_i8_free(pointer.toCPointer<km_atomic_i8_t>())
            AtomicWordKind.U8 -> km_atomic_u8_free(pointer.toCPointer<km_atomic_u8_t>())
            AtomicWordKind.I16 -> km_atomic_i16_free(pointer.toCPointer<km_atomic_i16_t>())
            AtomicWordKind.U16 -> km_atomic_u16_free(pointer.toCPointer<km_atomic_u16_t>())
            AtomicWordKind.I32 -> km_atomic_i32_free(pointer.toCPointer<km_atomic_i32_t>())
            AtomicWordKind.U32 -> km_atomic_u32_free(pointer.toCPointer<km_atomic_u32_t>())
            AtomicWordKind.I64 -> km_atomic_i64_free(pointer.toCPointer<km_atomic_i64_t>())
            AtomicWordKind.U64 -> km_atomic_u64_free(pointer.toCPointer<km_atomic_u64_t>())
            AtomicWordKind.ISIZE -> km_atomic_isize_free(pointer.toCPointer<km_atomic_isize_t>())
            AtomicWordKind.USIZE -> km_atomic_usize_free(pointer.toCPointer<km_atomic_usize_t>())
            AtomicWordKind.BOOL -> km_atomic_bool_free(pointer.toCPointer<km_atomic_bool_t>())
            AtomicWordKind.PTR -> km_atomic_ptr_free(pointer.toCPointer<km_atomic_ptr_t>())
        }
    }
}

private class NativeAtomicWordStorage(
    private val kind: AtomicWordKind,
    address: Long,
    owned: Boolean,
) : AtomicWordStorage {
    private val allocation = WordAllocation(kind, address)
    private val cleanup = if (owned) createCleaner(allocation) { it.close() } else null
    override val address: Long get() = allocation.address.load().also { check(it != 0L) { "Atomic storage is closed" } }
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
    override fun load(): Long =
        withOwner {
            when (kind) {
                AtomicWordKind.I8 -> (km_atomic_i8_load(address.toCPointer<km_atomic_i8_t>(), 5)).toLong()
                AtomicWordKind.U8 -> (km_atomic_u8_load(address.toCPointer<km_atomic_u8_t>(), 5)).toLong()
                AtomicWordKind.I16 -> (km_atomic_i16_load(address.toCPointer<km_atomic_i16_t>(), 5)).toLong()
                AtomicWordKind.U16 -> (km_atomic_u16_load(address.toCPointer<km_atomic_u16_t>(), 5)).toLong()
                AtomicWordKind.I32 -> (km_atomic_i32_load(address.toCPointer<km_atomic_i32_t>(), 5)).toLong()
                AtomicWordKind.U32 -> (km_atomic_u32_load(address.toCPointer<km_atomic_u32_t>(), 5)).toLong()
                AtomicWordKind.I64 -> km_atomic_i64_load(address.toCPointer<km_atomic_i64_t>(), 5)
                AtomicWordKind.U64 -> (km_atomic_u64_load(address.toCPointer<km_atomic_u64_t>(), 5)).toLong()
                AtomicWordKind.ISIZE -> km_atomic_isize_load(address.toCPointer<km_atomic_isize_t>(), 5)
                AtomicWordKind.USIZE -> (km_atomic_usize_load(address.toCPointer<km_atomic_usize_t>(), 5)).toLong()
                AtomicWordKind.BOOL -> if (km_atomic_bool_load(address.toCPointer<km_atomic_bool_t>(), 5)) 1L else 0L
                AtomicWordKind.PTR -> (km_atomic_ptr_load(address.toCPointer<km_atomic_ptr_t>(), 5))?.rawValue?.toLong() ?: 0L
            }
        }
    override fun store(value: Long) =
        withOwner {
            when (kind) {
                AtomicWordKind.I8 -> km_atomic_i8_store(address.toCPointer<km_atomic_i8_t>(), value.toByte(), 5)
                AtomicWordKind.U8 -> km_atomic_u8_store(address.toCPointer<km_atomic_u8_t>(), value.toUByte(), 5)
                AtomicWordKind.I16 -> km_atomic_i16_store(address.toCPointer<km_atomic_i16_t>(), value.toShort(), 5)
                AtomicWordKind.U16 -> km_atomic_u16_store(address.toCPointer<km_atomic_u16_t>(), value.toUShort(), 5)
                AtomicWordKind.I32 -> km_atomic_i32_store(address.toCPointer<km_atomic_i32_t>(), value.toInt(), 5)
                AtomicWordKind.U32 -> km_atomic_u32_store(address.toCPointer<km_atomic_u32_t>(), value.toUInt(), 5)
                AtomicWordKind.I64 -> km_atomic_i64_store(address.toCPointer<km_atomic_i64_t>(), value, 5)
                AtomicWordKind.U64 -> km_atomic_u64_store(address.toCPointer<km_atomic_u64_t>(), value.toULong(), 5)
                AtomicWordKind.ISIZE -> km_atomic_isize_store(address.toCPointer<km_atomic_isize_t>(), value, 5)
                AtomicWordKind.USIZE -> km_atomic_usize_store(address.toCPointer<km_atomic_usize_t>(), value.toULong(), 5)
                AtomicWordKind.BOOL -> km_atomic_bool_store(address.toCPointer<km_atomic_bool_t>(), value != 0L, 5)
                AtomicWordKind.PTR -> km_atomic_ptr_store(address.toCPointer<km_atomic_ptr_t>(), value.toCPointer<ByteVar>(), 5)
            }
        }
    override fun compareAndExchange(expected: Long, desired: Long): Long =
        withOwner {
            memScoped {
                when (kind) {
                    AtomicWordKind.I8 -> {
                        val previous = alloc<ByteVar>()
                        km_atomic_i8_compare_exchange(address.toCPointer<km_atomic_i8_t>(), expected.toByte(), desired.toByte(), 5, 5, previous.ptr)
                        (previous.value).toLong()
                    }
                    AtomicWordKind.U8 -> {
                        val previous = alloc<UByteVar>()
                        km_atomic_u8_compare_exchange(address.toCPointer<km_atomic_u8_t>(), expected.toUByte(), desired.toUByte(), 5, 5, previous.ptr)
                        (previous.value).toLong()
                    }
                    AtomicWordKind.I16 -> {
                        val previous = alloc<ShortVar>()
                        km_atomic_i16_compare_exchange(address.toCPointer<km_atomic_i16_t>(), expected.toShort(), desired.toShort(), 5, 5, previous.ptr)
                        (previous.value).toLong()
                    }
                    AtomicWordKind.U16 -> {
                        val previous = alloc<UShortVar>()
                        km_atomic_u16_compare_exchange(address.toCPointer<km_atomic_u16_t>(), expected.toUShort(), desired.toUShort(), 5, 5, previous.ptr)
                        (previous.value).toLong()
                    }
                    AtomicWordKind.I32 -> {
                        val previous = alloc<IntVar>()
                        km_atomic_i32_compare_exchange(address.toCPointer<km_atomic_i32_t>(), expected.toInt(), desired.toInt(), 5, 5, previous.ptr)
                        (previous.value).toLong()
                    }
                    AtomicWordKind.U32 -> {
                        val previous = alloc<UIntVar>()
                        km_atomic_u32_compare_exchange(address.toCPointer<km_atomic_u32_t>(), expected.toUInt(), desired.toUInt(), 5, 5, previous.ptr)
                        (previous.value).toLong()
                    }
                    AtomicWordKind.I64 -> {
                        val previous = alloc<LongVar>()
                        km_atomic_i64_compare_exchange(address.toCPointer<km_atomic_i64_t>(), expected, desired, 5, 5, previous.ptr)
                        previous.value
                    }
                    AtomicWordKind.U64 -> {
                        val previous = alloc<ULongVar>()
                        km_atomic_u64_compare_exchange(address.toCPointer<km_atomic_u64_t>(), expected.toULong(), desired.toULong(), 5, 5, previous.ptr)
                        (previous.value).toLong()
                    }
                    AtomicWordKind.ISIZE -> {
                        val previous = alloc<LongVar>()
                        km_atomic_isize_compare_exchange(address.toCPointer<km_atomic_isize_t>(), expected, desired, 5, 5, previous.ptr)
                        previous.value
                    }
                    AtomicWordKind.USIZE -> {
                        val previous = alloc<ULongVar>()
                        km_atomic_usize_compare_exchange(address.toCPointer<km_atomic_usize_t>(), expected.toULong(), desired.toULong(), 5, 5, previous.ptr)
                        (previous.value).toLong()
                    }
                    AtomicWordKind.BOOL -> {
                        val previous = alloc<BooleanVar>()
                        km_atomic_bool_compare_exchange(address.toCPointer<km_atomic_bool_t>(), expected != 0L, desired != 0L, 5, 5, previous.ptr)
                        if (previous.value) 1L else 0L
                    }
                    AtomicWordKind.PTR -> {
                        val previous = alloc<COpaquePointerVar>()
                        km_atomic_ptr_compare_exchange(address.toCPointer<km_atomic_ptr_t>(), expected.toCPointer<ByteVar>(), desired.toCPointer<ByteVar>(), 5, 5, previous.ptr)
                        (previous.value)?.rawValue?.toLong() ?: 0L
                    }
                }
            }
        }
}
