package io.github.kotlinmania.threadlocal.atomics

internal actual fun atomicWordStorage(kind: AtomicWordKind, initial: Long): AtomicWordStorage = JniAtomicWordStorage(kind, allocateWord(kind, initial), true)
internal actual fun atomicWordView(kind: AtomicWordKind, address: Long): AtomicWordStorage {
    require(address != 0L)
    val alignment =
        when (kind) {
            AtomicWordKind.I8 -> AtomicMemoryJni.i8Align()
            AtomicWordKind.U8 -> AtomicMemoryJni.u8Align()
            AtomicWordKind.I16 -> AtomicMemoryJni.i16Align()
            AtomicWordKind.U16 -> AtomicMemoryJni.u16Align()
            AtomicWordKind.I32 -> AtomicMemoryJni.i32Align()
            AtomicWordKind.U32 -> AtomicMemoryJni.u32Align()
            AtomicWordKind.I64 -> AtomicMemoryJni.i64Align()
            AtomicWordKind.U64 -> AtomicMemoryJni.u64Align()
            AtomicWordKind.ISIZE -> AtomicMemoryJni.isizeAlign()
            AtomicWordKind.USIZE -> AtomicMemoryJni.usizeAlign()
            AtomicWordKind.BOOL -> AtomicMemoryJni.boolAlign()
            AtomicWordKind.PTR -> AtomicMemoryJni.ptrAlign()
        }
    require(address.toULong() % alignment.toULong() == 0uL) { "Misaligned atomic address" }
    return JniAtomicWordStorage(kind, address, false)
}

private fun allocateWord(kind: AtomicWordKind, initial: Long): Long {
    val address =
        when (kind) {
            AtomicWordKind.I8 -> AtomicMemoryJni.i8Alloc(initial.toByte())
            AtomicWordKind.U8 -> AtomicMemoryJni.u8Alloc(initial.toByte())
            AtomicWordKind.I16 -> AtomicMemoryJni.i16Alloc(initial.toShort())
            AtomicWordKind.U16 -> AtomicMemoryJni.u16Alloc(initial.toShort())
            AtomicWordKind.I32 -> AtomicMemoryJni.i32Alloc(initial.toInt())
            AtomicWordKind.U32 -> AtomicMemoryJni.u32Alloc(initial.toInt())
            AtomicWordKind.I64 -> AtomicMemoryJni.i64Alloc(initial)
            AtomicWordKind.U64 -> AtomicMemoryJni.u64Alloc(initial)
            AtomicWordKind.ISIZE -> AtomicMemoryJni.isizeAlloc(initial)
            AtomicWordKind.USIZE -> AtomicMemoryJni.usizeAlloc(initial)
            AtomicWordKind.BOOL -> AtomicMemoryJni.boolAlloc(initial != 0L)
            AtomicWordKind.PTR -> AtomicMemoryJni.ptrAlloc(initial)
        }
    check(address != 0L) { "Atomic allocation failed" }
    return address
}

private class WordAllocation(
    val kind: AtomicWordKind,
    address: Long,
) : Runnable {
    val address = kotlin.concurrent.atomics.AtomicLong(address)
    override fun run() {
        val pointer = address.exchange(0L)
        if (pointer == 0L) return
        when (kind) {
            AtomicWordKind.I8 -> AtomicMemoryJni.i8Free(pointer)
            AtomicWordKind.U8 -> AtomicMemoryJni.u8Free(pointer)
            AtomicWordKind.I16 -> AtomicMemoryJni.i16Free(pointer)
            AtomicWordKind.U16 -> AtomicMemoryJni.u16Free(pointer)
            AtomicWordKind.I32 -> AtomicMemoryJni.i32Free(pointer)
            AtomicWordKind.U32 -> AtomicMemoryJni.u32Free(pointer)
            AtomicWordKind.I64 -> AtomicMemoryJni.i64Free(pointer)
            AtomicWordKind.U64 -> AtomicMemoryJni.u64Free(pointer)
            AtomicWordKind.ISIZE -> AtomicMemoryJni.isizeFree(pointer)
            AtomicWordKind.USIZE -> AtomicMemoryJni.usizeFree(pointer)
            AtomicWordKind.BOOL -> AtomicMemoryJni.boolFree(pointer)
            AtomicWordKind.PTR -> AtomicMemoryJni.ptrFree(pointer)
        }
    }
}

private class JniAtomicWordStorage(
    private val kind: AtomicWordKind,
    address: Long,
    owned: Boolean,
) : AtomicWordStorage {
    private val allocation = WordAllocation(kind, address)
    private val cleanup = if (owned) AtomicResourceCleaner.register(this, allocation) else null
    override val address: Long get() = allocation.address.load().also { check(it != 0L) { "Atomic storage is closed" } }
    override fun close() {
        cleanup?.clean()
    }
    override fun load(): Long =
        when (kind) {
            AtomicWordKind.I8 -> AtomicMemoryJni.i8Load(address, 5, this).toLong()
            AtomicWordKind.U8 -> AtomicMemoryJni.u8Load(address, 5, this).toLong()
            AtomicWordKind.I16 -> AtomicMemoryJni.i16Load(address, 5, this).toLong()
            AtomicWordKind.U16 -> AtomicMemoryJni.u16Load(address, 5, this).toLong()
            AtomicWordKind.I32 -> AtomicMemoryJni.i32Load(address, 5, this).toLong()
            AtomicWordKind.U32 -> AtomicMemoryJni.u32Load(address, 5, this).toLong()
            AtomicWordKind.I64 -> AtomicMemoryJni.i64Load(address, 5, this)
            AtomicWordKind.U64 -> AtomicMemoryJni.u64Load(address, 5, this)
            AtomicWordKind.ISIZE -> AtomicMemoryJni.isizeLoad(address, 5, this)
            AtomicWordKind.USIZE -> AtomicMemoryJni.usizeLoad(address, 5, this)
            AtomicWordKind.BOOL -> if (AtomicMemoryJni.boolLoad(address, 5, this)) 1L else 0L
            AtomicWordKind.PTR -> AtomicMemoryJni.ptrLoad(address, 5, this)
        }
    override fun store(value: Long) {
        when (kind) {
            AtomicWordKind.I8 -> AtomicMemoryJni.i8Store(address, value.toByte(), 5, this)
            AtomicWordKind.U8 -> AtomicMemoryJni.u8Store(address, value.toByte(), 5, this)
            AtomicWordKind.I16 -> AtomicMemoryJni.i16Store(address, value.toShort(), 5, this)
            AtomicWordKind.U16 -> AtomicMemoryJni.u16Store(address, value.toShort(), 5, this)
            AtomicWordKind.I32 -> AtomicMemoryJni.i32Store(address, value.toInt(), 5, this)
            AtomicWordKind.U32 -> AtomicMemoryJni.u32Store(address, value.toInt(), 5, this)
            AtomicWordKind.I64 -> AtomicMemoryJni.i64Store(address, value, 5, this)
            AtomicWordKind.U64 -> AtomicMemoryJni.u64Store(address, value, 5, this)
            AtomicWordKind.ISIZE -> AtomicMemoryJni.isizeStore(address, value, 5, this)
            AtomicWordKind.USIZE -> AtomicMemoryJni.usizeStore(address, value, 5, this)
            AtomicWordKind.BOOL -> AtomicMemoryJni.boolStore(address, value != 0L, 5, this)
            AtomicWordKind.PTR -> AtomicMemoryJni.ptrStore(address, value, 5, this)
        }
    }
    override fun compareAndExchange(expected: Long, desired: Long): Long =
        when (kind) {
            AtomicWordKind.I8 -> AtomicMemoryJni.i8CompareExchange(address, expected.toByte(), desired.toByte(), 5, 5, false, this)[0]
            AtomicWordKind.U8 -> AtomicMemoryJni.u8CompareExchange(address, expected.toByte(), desired.toByte(), 5, 5, false, this)[0]
            AtomicWordKind.I16 -> AtomicMemoryJni.i16CompareExchange(address, expected.toShort(), desired.toShort(), 5, 5, false, this)[0]
            AtomicWordKind.U16 -> AtomicMemoryJni.u16CompareExchange(address, expected.toShort(), desired.toShort(), 5, 5, false, this)[0]
            AtomicWordKind.I32 -> AtomicMemoryJni.i32CompareExchange(address, expected.toInt(), desired.toInt(), 5, 5, false, this)[0]
            AtomicWordKind.U32 -> AtomicMemoryJni.u32CompareExchange(address, expected.toInt(), desired.toInt(), 5, 5, false, this)[0]
            AtomicWordKind.I64 -> AtomicMemoryJni.i64CompareExchange(address, expected, desired, 5, 5, false, this)[0]
            AtomicWordKind.U64 -> AtomicMemoryJni.u64CompareExchange(address, expected, desired, 5, 5, false, this)[0]
            AtomicWordKind.ISIZE -> AtomicMemoryJni.isizeCompareExchange(address, expected, desired, 5, 5, false, this)[0]
            AtomicWordKind.USIZE -> AtomicMemoryJni.usizeCompareExchange(address, expected, desired, 5, 5, false, this)[0]
            AtomicWordKind.BOOL -> AtomicMemoryJni.boolCompareExchange(address, expected != 0L, desired != 0L, 5, 5, false, this)[0]
            AtomicWordKind.PTR -> AtomicMemoryJni.ptrCompareExchange(address, expected, desired, 5, 5, false, this)[0]
        }
}
