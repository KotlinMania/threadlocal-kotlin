package io.github.kotlinmania.threadlocal.atomics

import io.github.kotlinmania.threadlocal.compat.CPointer

public class AtomicMutableBool internal constructor(
    private val read: () -> Boolean,
    private val write: (Boolean) -> Unit,
    internal val cell: AtomicWordStorage,
) {
    public var value: Boolean
        get() = read()
        set(value) {
            write(value)
        }
}

public class AtomicMutableI8 internal constructor(
    private val read: () -> Byte,
    private val write: (Byte) -> Unit,
    internal val cell: AtomicWordStorage,
) {
    public var value: Byte
        get() = read()
        set(value) {
            write(value)
        }
}

public class AtomicMutableU8 internal constructor(
    private val read: () -> UByte,
    private val write: (UByte) -> Unit,
    internal val cell: AtomicWordStorage,
) {
    public var value: UByte
        get() = read()
        set(value) {
            write(value)
        }
}

public class AtomicMutableI16 internal constructor(
    private val read: () -> Short,
    private val write: (Short) -> Unit,
    internal val cell: AtomicWordStorage,
) {
    public var value: Short
        get() = read()
        set(value) {
            write(value)
        }
}

public class AtomicMutableU16 internal constructor(
    private val read: () -> UShort,
    private val write: (UShort) -> Unit,
    internal val cell: AtomicWordStorage,
) {
    public var value: UShort
        get() = read()
        set(value) {
            write(value)
        }
}

public class AtomicMutableI32 internal constructor(
    private val read: () -> Int,
    private val write: (Int) -> Unit,
    internal val cell: AtomicWordStorage,
) {
    public var value: Int
        get() = read()
        set(value) {
            write(value)
        }
}

public class AtomicMutableU32 internal constructor(
    private val read: () -> UInt,
    private val write: (UInt) -> Unit,
    internal val cell: AtomicWordStorage,
) {
    public var value: UInt
        get() = read()
        set(value) {
            write(value)
        }
}

public class AtomicMutableI64 internal constructor(
    private val read: () -> Long,
    private val write: (Long) -> Unit,
    internal val cell: AtomicWordStorage,
) {
    public var value: Long
        get() = read()
        set(value) {
            write(value)
        }
}

public class AtomicMutableU64 internal constructor(
    private val read: () -> ULong,
    private val write: (ULong) -> Unit,
    internal val cell: AtomicWordStorage,
) {
    public var value: ULong
        get() = read()
        set(value) {
            write(value)
        }
}

public class AtomicMutableIsize internal constructor(
    private val read: () -> Long,
    private val write: (Long) -> Unit,
    internal val cell: AtomicWordStorage,
) {
    public var value: Long
        get() = read()
        set(value) {
            write(value)
        }
}

public class AtomicMutableUsize internal constructor(
    private val read: () -> ULong,
    private val write: (ULong) -> Unit,
    internal val cell: AtomicWordStorage,
) {
    public var value: ULong
        get() = read()
        set(value) {
            write(value)
        }
}

public class AtomicMutablePointer<T> internal constructor(
    private val read: () -> CPointer<T>?,
    private val write: (CPointer<T>?) -> Unit,
    internal val cell: AtomicWordStorage,
) {
    public var value: CPointer<T>?
        get() = read()
        set(value) {
            write(value)
        }
}

internal fun AtomicWordStorage.borrow(): AtomicWordStorage =
    object : AtomicWordStorage by this {
        override fun close() = Unit
    }
