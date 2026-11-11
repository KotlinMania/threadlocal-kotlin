package io.github.kotlinmania.threadlocal

/** A writable reference to a value retained in its owner's storage. */
public class MutableReference<T> internal constructor(
    private val read: () -> T,
    private val write: (T) -> Unit,
) {
    public var value: T
        get() = read()
        set(value) {
            write(value)
        }
}
