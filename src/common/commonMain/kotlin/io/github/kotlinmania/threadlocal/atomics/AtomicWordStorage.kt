package io.github.kotlinmania.threadlocal.atomics

internal enum class AtomicWordKind { I8, U8, I16, U16, I32, U32, I64, U64, ISIZE, USIZE, BOOL, PTR }

internal interface AtomicWordStorage : AutoCloseable {
    val address: Long
    fun load(): Long
    fun store(value: Long)
    fun compareAndExchange(expected: Long, desired: Long): Long
}

internal expect fun atomicWordStorage(kind: AtomicWordKind, initial: Long): AtomicWordStorage
internal expect fun atomicWordView(kind: AtomicWordKind, address: Long): AtomicWordStorage
