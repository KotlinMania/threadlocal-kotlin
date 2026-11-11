package io.github.kotlinmania.threadlocal.atomics

import io.github.kotlinmania.threadlocal.compat.CPointer

public class AtomicLayout<T> internal constructor(
    internal val kind: AtomicWordKind,
    internal val encode: (T) -> Long,
    internal val decode: (Long) -> T,
)

public object AtomicLayouts {
    public val i8: AtomicLayout<Byte> = AtomicLayout(AtomicWordKind.I8, { value -> value.toLong() }, { bits -> bits.toByte() })
    public val u8: AtomicLayout<UByte> = AtomicLayout(AtomicWordKind.U8, { value -> value.toLong() }, { bits -> bits.toUByte() })
    public val i16: AtomicLayout<Short> = AtomicLayout(AtomicWordKind.I16, { value -> value.toLong() }, { bits -> bits.toShort() })
    public val u16: AtomicLayout<UShort> = AtomicLayout(AtomicWordKind.U16, { value -> value.toLong() }, { bits -> bits.toUShort() })
    public val i32: AtomicLayout<Int> = AtomicLayout(AtomicWordKind.I32, { value -> value.toLong() }, { bits -> bits.toInt() })
    public val u32: AtomicLayout<UInt> = AtomicLayout(AtomicWordKind.U32, { value -> value.toLong() }, { bits -> bits.toUInt() })
    public val i64: AtomicLayout<Long> = AtomicLayout(AtomicWordKind.I64, { value -> value }, { bits -> bits })
    public val u64: AtomicLayout<ULong> = AtomicLayout(AtomicWordKind.U64, { value -> value.toLong() }, { bits -> bits.toULong() })
    public val isize: AtomicLayout<Long> = AtomicLayout(AtomicWordKind.ISIZE, { value -> normalizeAtomicIsize(value) }, { bits -> normalizeAtomicIsize(bits) })
    public val usize: AtomicLayout<ULong> = AtomicLayout(AtomicWordKind.USIZE, { value -> normalizeAtomicUsize(value).toLong() }, { bits -> normalizeAtomicUsize(bits.toULong()) })
    public val bool: AtomicLayout<Boolean> = AtomicLayout(AtomicWordKind.BOOL, { value -> if (value) 1L else 0L }, { bits -> (bits and 1L) != 0L })
    public fun <T> pointer(): AtomicLayout<CPointer<T>?> =
        AtomicLayout(
            AtomicWordKind.PTR,
            { normalizeAtomicUsize((it?.address ?: 0L).toULong()).toLong() },
            { normalizeAtomicUsize(it.toULong()).toLong().let { bits -> if (bits == 0L) null else CPointer(bits) } },
        )
}
