package io.github.kotlinmania.threadlocal.atomics

/** Raw shared-memory C11 operations. Addresses must be valid, aligned, live
 * atomic storage, and ordering arguments must be validated by the caller.
 * Unsigned values use the same-width signed JVM bit carrier. CAS returns
 * [previousBits, storedFlag], preserving weak-CAS spurious failures.
 * Alloc returns a real, initialized, aligned C atomic object (0 on failure).
 * Only its owner may call Free, after all borrowed views/concurrent accesses
 * have ended. Free must never receive an externally allocated address. */
internal object AtomicMemoryJni {
    init {
        AtomicNativeLibrary.load()
    }

    @JvmStatic external fun raw16Alloc(low: Long, high: Long): Long

    @JvmStatic external fun raw16Free(address: Long)

    @JvmStatic external fun i8Alloc(value: Byte): Long

    @JvmStatic external fun i8Free(address: Long)

    @JvmStatic external fun i8Size(): Long

    @JvmStatic external fun i8Align(): Long

    @JvmStatic external fun i8Init(address: Long, value: Byte)

    @JvmStatic external fun i8Load(address: Long, order: Int, owner: Any? = null): Byte

    @JvmStatic external fun i8Store(address: Long, value: Byte, order: Int, owner: Any? = null)

    @JvmStatic external fun i8Swap(address: Long, value: Byte, order: Int): Byte

    @JvmStatic external fun i8CompareExchange(address: Long, expected: Byte, desired: Byte, success: Int, failure: Int, weak: Boolean, owner: Any? = null): LongArray

    @JvmStatic external fun i8FetchAdd(address: Long, value: Byte, order: Int): Byte

    @JvmStatic external fun i8FetchSub(address: Long, value: Byte, order: Int): Byte

    @JvmStatic external fun i8FetchAnd(address: Long, value: Byte, order: Int): Byte

    @JvmStatic external fun i8FetchOr(address: Long, value: Byte, order: Int): Byte

    @JvmStatic external fun i8FetchXor(address: Long, value: Byte, order: Int): Byte

    @JvmStatic external fun i8FetchNand(address: Long, value: Byte, order: Int): Byte

    @JvmStatic external fun i8FetchMax(address: Long, value: Byte, order: Int): Byte

    @JvmStatic external fun i8FetchMin(address: Long, value: Byte, order: Int): Byte

    @JvmStatic external fun u8Alloc(value: Byte): Long

    @JvmStatic external fun u8Free(address: Long)

    @JvmStatic external fun u8Size(): Long

    @JvmStatic external fun u8Align(): Long

    @JvmStatic external fun u8Init(address: Long, value: Byte)

    @JvmStatic external fun u8Load(address: Long, order: Int, owner: Any? = null): Byte

    @JvmStatic external fun u8Store(address: Long, value: Byte, order: Int, owner: Any? = null)

    @JvmStatic external fun u8Swap(address: Long, value: Byte, order: Int): Byte

    @JvmStatic external fun u8CompareExchange(address: Long, expected: Byte, desired: Byte, success: Int, failure: Int, weak: Boolean, owner: Any? = null): LongArray

    @JvmStatic external fun u8FetchAdd(address: Long, value: Byte, order: Int): Byte

    @JvmStatic external fun u8FetchSub(address: Long, value: Byte, order: Int): Byte

    @JvmStatic external fun u8FetchAnd(address: Long, value: Byte, order: Int): Byte

    @JvmStatic external fun u8FetchOr(address: Long, value: Byte, order: Int): Byte

    @JvmStatic external fun u8FetchXor(address: Long, value: Byte, order: Int): Byte

    @JvmStatic external fun u8FetchNand(address: Long, value: Byte, order: Int): Byte

    @JvmStatic external fun u8FetchMax(address: Long, value: Byte, order: Int): Byte

    @JvmStatic external fun u8FetchMin(address: Long, value: Byte, order: Int): Byte

    @JvmStatic external fun i16Alloc(value: Short): Long

    @JvmStatic external fun i16Free(address: Long)

    @JvmStatic external fun i16Size(): Long

    @JvmStatic external fun i16Align(): Long

    @JvmStatic external fun i16Init(address: Long, value: Short)

    @JvmStatic external fun i16Load(address: Long, order: Int, owner: Any? = null): Short

    @JvmStatic external fun i16Store(address: Long, value: Short, order: Int, owner: Any? = null)

    @JvmStatic external fun i16Swap(address: Long, value: Short, order: Int): Short

    @JvmStatic external fun i16CompareExchange(address: Long, expected: Short, desired: Short, success: Int, failure: Int, weak: Boolean, owner: Any? = null): LongArray

    @JvmStatic external fun i16FetchAdd(address: Long, value: Short, order: Int): Short

    @JvmStatic external fun i16FetchSub(address: Long, value: Short, order: Int): Short

    @JvmStatic external fun i16FetchAnd(address: Long, value: Short, order: Int): Short

    @JvmStatic external fun i16FetchOr(address: Long, value: Short, order: Int): Short

    @JvmStatic external fun i16FetchXor(address: Long, value: Short, order: Int): Short

    @JvmStatic external fun i16FetchNand(address: Long, value: Short, order: Int): Short

    @JvmStatic external fun i16FetchMax(address: Long, value: Short, order: Int): Short

    @JvmStatic external fun i16FetchMin(address: Long, value: Short, order: Int): Short

    @JvmStatic external fun u16Alloc(value: Short): Long

    @JvmStatic external fun u16Free(address: Long)

    @JvmStatic external fun u16Size(): Long

    @JvmStatic external fun u16Align(): Long

    @JvmStatic external fun u16Init(address: Long, value: Short)

    @JvmStatic external fun u16Load(address: Long, order: Int, owner: Any? = null): Short

    @JvmStatic external fun u16Store(address: Long, value: Short, order: Int, owner: Any? = null)

    @JvmStatic external fun u16Swap(address: Long, value: Short, order: Int): Short

    @JvmStatic external fun u16CompareExchange(address: Long, expected: Short, desired: Short, success: Int, failure: Int, weak: Boolean, owner: Any? = null): LongArray

    @JvmStatic external fun u16FetchAdd(address: Long, value: Short, order: Int): Short

    @JvmStatic external fun u16FetchSub(address: Long, value: Short, order: Int): Short

    @JvmStatic external fun u16FetchAnd(address: Long, value: Short, order: Int): Short

    @JvmStatic external fun u16FetchOr(address: Long, value: Short, order: Int): Short

    @JvmStatic external fun u16FetchXor(address: Long, value: Short, order: Int): Short

    @JvmStatic external fun u16FetchNand(address: Long, value: Short, order: Int): Short

    @JvmStatic external fun u16FetchMax(address: Long, value: Short, order: Int): Short

    @JvmStatic external fun u16FetchMin(address: Long, value: Short, order: Int): Short

    @JvmStatic external fun i32Alloc(value: Int): Long

    @JvmStatic external fun i32Free(address: Long)

    @JvmStatic external fun i32Size(): Long

    @JvmStatic external fun i32Align(): Long

    @JvmStatic external fun i32Init(address: Long, value: Int)

    @JvmStatic external fun i32Load(address: Long, order: Int, owner: Any? = null): Int

    @JvmStatic external fun i32Store(address: Long, value: Int, order: Int, owner: Any? = null)

    @JvmStatic external fun i32Swap(address: Long, value: Int, order: Int): Int

    @JvmStatic external fun i32CompareExchange(address: Long, expected: Int, desired: Int, success: Int, failure: Int, weak: Boolean, owner: Any? = null): LongArray

    @JvmStatic external fun i32FetchAdd(address: Long, value: Int, order: Int): Int

    @JvmStatic external fun i32FetchSub(address: Long, value: Int, order: Int): Int

    @JvmStatic external fun i32FetchAnd(address: Long, value: Int, order: Int): Int

    @JvmStatic external fun i32FetchOr(address: Long, value: Int, order: Int): Int

    @JvmStatic external fun i32FetchXor(address: Long, value: Int, order: Int): Int

    @JvmStatic external fun i32FetchNand(address: Long, value: Int, order: Int): Int

    @JvmStatic external fun i32FetchMax(address: Long, value: Int, order: Int): Int

    @JvmStatic external fun i32FetchMin(address: Long, value: Int, order: Int): Int

    @JvmStatic external fun u32Alloc(value: Int): Long

    @JvmStatic external fun u32Free(address: Long)

    @JvmStatic external fun u32Size(): Long

    @JvmStatic external fun u32Align(): Long

    @JvmStatic external fun u32Init(address: Long, value: Int)

    @JvmStatic external fun u32Load(address: Long, order: Int, owner: Any? = null): Int

    @JvmStatic external fun u32Store(address: Long, value: Int, order: Int, owner: Any? = null)

    @JvmStatic external fun u32Swap(address: Long, value: Int, order: Int): Int

    @JvmStatic external fun u32CompareExchange(address: Long, expected: Int, desired: Int, success: Int, failure: Int, weak: Boolean, owner: Any? = null): LongArray

    @JvmStatic external fun u32FetchAdd(address: Long, value: Int, order: Int): Int

    @JvmStatic external fun u32FetchSub(address: Long, value: Int, order: Int): Int

    @JvmStatic external fun u32FetchAnd(address: Long, value: Int, order: Int): Int

    @JvmStatic external fun u32FetchOr(address: Long, value: Int, order: Int): Int

    @JvmStatic external fun u32FetchXor(address: Long, value: Int, order: Int): Int

    @JvmStatic external fun u32FetchNand(address: Long, value: Int, order: Int): Int

    @JvmStatic external fun u32FetchMax(address: Long, value: Int, order: Int): Int

    @JvmStatic external fun u32FetchMin(address: Long, value: Int, order: Int): Int

    @JvmStatic external fun i64Alloc(value: Long): Long

    @JvmStatic external fun i64Free(address: Long)

    @JvmStatic external fun i64Size(): Long

    @JvmStatic external fun i64Align(): Long

    @JvmStatic external fun i64Init(address: Long, value: Long)

    @JvmStatic external fun i64Load(address: Long, order: Int, owner: Any? = null): Long

    @JvmStatic external fun i64Store(address: Long, value: Long, order: Int, owner: Any? = null)

    @JvmStatic external fun i64Swap(address: Long, value: Long, order: Int): Long

    @JvmStatic external fun i64CompareExchange(address: Long, expected: Long, desired: Long, success: Int, failure: Int, weak: Boolean, owner: Any? = null): LongArray

    @JvmStatic external fun i64FetchAdd(address: Long, value: Long, order: Int): Long

    @JvmStatic external fun i64FetchSub(address: Long, value: Long, order: Int): Long

    @JvmStatic external fun i64FetchAnd(address: Long, value: Long, order: Int): Long

    @JvmStatic external fun i64FetchOr(address: Long, value: Long, order: Int): Long

    @JvmStatic external fun i64FetchXor(address: Long, value: Long, order: Int): Long

    @JvmStatic external fun i64FetchNand(address: Long, value: Long, order: Int): Long

    @JvmStatic external fun i64FetchMax(address: Long, value: Long, order: Int): Long

    @JvmStatic external fun i64FetchMin(address: Long, value: Long, order: Int): Long

    @JvmStatic external fun u64Alloc(value: Long): Long

    @JvmStatic external fun u64Free(address: Long)

    @JvmStatic external fun u64Size(): Long

    @JvmStatic external fun u64Align(): Long

    @JvmStatic external fun u64Init(address: Long, value: Long)

    @JvmStatic external fun u64Load(address: Long, order: Int, owner: Any? = null): Long

    @JvmStatic external fun u64Store(address: Long, value: Long, order: Int, owner: Any? = null)

    @JvmStatic external fun u64Swap(address: Long, value: Long, order: Int): Long

    @JvmStatic external fun u64CompareExchange(address: Long, expected: Long, desired: Long, success: Int, failure: Int, weak: Boolean, owner: Any? = null): LongArray

    @JvmStatic external fun u64FetchAdd(address: Long, value: Long, order: Int): Long

    @JvmStatic external fun u64FetchSub(address: Long, value: Long, order: Int): Long

    @JvmStatic external fun u64FetchAnd(address: Long, value: Long, order: Int): Long

    @JvmStatic external fun u64FetchOr(address: Long, value: Long, order: Int): Long

    @JvmStatic external fun u64FetchXor(address: Long, value: Long, order: Int): Long

    @JvmStatic external fun u64FetchNand(address: Long, value: Long, order: Int): Long

    @JvmStatic external fun u64FetchMax(address: Long, value: Long, order: Int): Long

    @JvmStatic external fun u64FetchMin(address: Long, value: Long, order: Int): Long

    @JvmStatic external fun isizeAlloc(value: Long): Long

    @JvmStatic external fun isizeFree(address: Long)

    @JvmStatic external fun isizeSize(): Long

    @JvmStatic external fun isizeAlign(): Long

    @JvmStatic external fun isizeInit(address: Long, value: Long)

    @JvmStatic external fun isizeLoad(address: Long, order: Int, owner: Any? = null): Long

    @JvmStatic external fun isizeStore(address: Long, value: Long, order: Int, owner: Any? = null)

    @JvmStatic external fun isizeSwap(address: Long, value: Long, order: Int): Long

    @JvmStatic external fun isizeCompareExchange(address: Long, expected: Long, desired: Long, success: Int, failure: Int, weak: Boolean, owner: Any? = null): LongArray

    @JvmStatic external fun isizeFetchAdd(address: Long, value: Long, order: Int): Long

    @JvmStatic external fun isizeFetchSub(address: Long, value: Long, order: Int): Long

    @JvmStatic external fun isizeFetchAnd(address: Long, value: Long, order: Int): Long

    @JvmStatic external fun isizeFetchOr(address: Long, value: Long, order: Int): Long

    @JvmStatic external fun isizeFetchXor(address: Long, value: Long, order: Int): Long

    @JvmStatic external fun isizeFetchNand(address: Long, value: Long, order: Int): Long

    @JvmStatic external fun isizeFetchMax(address: Long, value: Long, order: Int): Long

    @JvmStatic external fun isizeFetchMin(address: Long, value: Long, order: Int): Long

    @JvmStatic external fun usizeAlloc(value: Long): Long

    @JvmStatic external fun usizeFree(address: Long)

    @JvmStatic external fun usizeSize(): Long

    @JvmStatic external fun usizeAlign(): Long

    @JvmStatic external fun usizeInit(address: Long, value: Long)

    @JvmStatic external fun usizeLoad(address: Long, order: Int, owner: Any? = null): Long

    @JvmStatic external fun usizeStore(address: Long, value: Long, order: Int, owner: Any? = null)

    @JvmStatic external fun usizeSwap(address: Long, value: Long, order: Int): Long

    @JvmStatic external fun usizeCompareExchange(address: Long, expected: Long, desired: Long, success: Int, failure: Int, weak: Boolean, owner: Any? = null): LongArray

    @JvmStatic external fun usizeFetchAdd(address: Long, value: Long, order: Int): Long

    @JvmStatic external fun usizeFetchSub(address: Long, value: Long, order: Int): Long

    @JvmStatic external fun usizeFetchAnd(address: Long, value: Long, order: Int): Long

    @JvmStatic external fun usizeFetchOr(address: Long, value: Long, order: Int): Long

    @JvmStatic external fun usizeFetchXor(address: Long, value: Long, order: Int): Long

    @JvmStatic external fun usizeFetchNand(address: Long, value: Long, order: Int): Long

    @JvmStatic external fun usizeFetchMax(address: Long, value: Long, order: Int): Long

    @JvmStatic external fun usizeFetchMin(address: Long, value: Long, order: Int): Long

    @JvmStatic external fun boolAlloc(value: Boolean): Long

    @JvmStatic external fun boolFree(address: Long)

    @JvmStatic external fun boolSize(): Long

    @JvmStatic external fun boolAlign(): Long

    @JvmStatic external fun boolInit(address: Long, value: Boolean)

    @JvmStatic external fun boolLoad(address: Long, order: Int, owner: Any? = null): Boolean

    @JvmStatic external fun boolStore(address: Long, value: Boolean, order: Int, owner: Any? = null)

    @JvmStatic external fun boolSwap(address: Long, value: Boolean, order: Int): Boolean

    @JvmStatic external fun boolCompareExchange(address: Long, expected: Boolean, desired: Boolean, success: Int, failure: Int, weak: Boolean, owner: Any? = null): LongArray

    @JvmStatic external fun boolFetchAnd(address: Long, value: Boolean, order: Int): Boolean

    @JvmStatic external fun boolFetchOr(address: Long, value: Boolean, order: Int): Boolean

    @JvmStatic external fun boolFetchXor(address: Long, value: Boolean, order: Int): Boolean

    @JvmStatic external fun boolFetchNand(address: Long, value: Boolean, order: Int): Boolean

    @JvmStatic external fun ptrAlloc(value: Long): Long

    @JvmStatic external fun ptrFree(address: Long)

    @JvmStatic external fun ptrSize(): Long

    @JvmStatic external fun ptrAlign(): Long

    @JvmStatic external fun ptrInit(address: Long, value: Long)

    @JvmStatic external fun ptrLoad(address: Long, order: Int, owner: Any? = null): Long

    @JvmStatic external fun ptrStore(address: Long, value: Long, order: Int, owner: Any? = null)

    @JvmStatic external fun ptrSwap(address: Long, value: Long, order: Int): Long

    @JvmStatic external fun ptrCompareExchange(address: Long, expected: Long, desired: Long, success: Int, failure: Int, weak: Boolean, owner: Any? = null): LongArray

    @JvmStatic external fun ptrFetchByteAdd(address: Long, value: Long, order: Int): Long

    @JvmStatic external fun ptrFetchByteSub(address: Long, value: Long, order: Int): Long

    @JvmStatic external fun ptrFetchAnd(address: Long, value: Long, order: Int): Long

    @JvmStatic external fun ptrFetchOr(address: Long, value: Long, order: Int): Long

    @JvmStatic external fun ptrFetchXor(address: Long, value: Long, order: Int): Long

    @JvmStatic external fun ptrFetchPtrAdd(address: Long, value: Long, elementSize: Long, order: Int): Long

    @JvmStatic external fun ptrFetchPtrSub(address: Long, value: Long, elementSize: Long, order: Int): Long
}
