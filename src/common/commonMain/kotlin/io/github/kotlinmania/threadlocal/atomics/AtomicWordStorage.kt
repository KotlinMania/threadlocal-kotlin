package io.github.kotlinmania.threadlocal.atomics

internal enum class AtomicWordKind { I8, U8, I16, U16, I32, U32, I64, U64, ISIZE, USIZE, BOOL, PTR }

internal interface AtomicWordStorage : AutoCloseable {
    val address: Long?
    fun load(): Long
    fun store(value: Long)
    fun compareAndExchange(expected: Long, desired: Long): Long
}

internal class ManagedAtomicWordStorage(
    initial: Long,
) : AtomicWordStorage {
    private val value = kotlin.concurrent.atomics.AtomicLong(initial)
    override val address: Long? get() = null
    override fun load(): Long = value.load()
    override fun store(value: Long) {
        this.value.store(value)
    }
    override fun compareAndExchange(expected: Long, desired: Long): Long = value.compareAndExchange(expected, desired)
    override fun close() = Unit
}

internal expect fun atomicWordStorage(kind: AtomicWordKind, initial: Long): AtomicWordStorage
internal expect fun atomicWordView(kind: AtomicWordKind, address: Long): AtomicWordStorage
