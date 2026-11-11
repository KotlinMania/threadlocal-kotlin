package io.github.kotlinmania.threadlocal.atomics

public class AtomicMutableValue<T> internal constructor(
    private val read: () -> T,
    private val write: (T) -> Unit,
    internal val cell: AtomicWordStorage,
) {
    public var value: T
        get() = read()
        set(value) {
            write(value)
        }
}

internal fun AtomicWordStorage.borrow(): AtomicWordStorage =
    object : AtomicWordStorage by this {
        override fun close() = Unit
    }
