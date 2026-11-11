package io.github.kotlinmania.threadlocal.compat

import io.github.kotlinmania.threadlocal.atomics.AtomicLayout
import io.github.kotlinmania.threadlocal.atomics.AtomicWideLayout

/** An address-bearing pointer whose allocation must remain live while borrowed. */
public class CPointer<T>(
    public val address: Long,
    public val layout: AtomicLayout<T>? = null,
    public val wideLayout: AtomicWideLayout<T>? = null,
) {
    public override fun equals(other: Any?): Boolean = other is CPointer<*> && address == other.address
    public override fun hashCode(): Int = address.hashCode()
    public fun <R> cast(): CPointer<R> = CPointer(address)
    public fun <R> cast(layout: AtomicLayout<R>): CPointer<R> = CPointer(address, layout)
    public fun <R> cast(layout: AtomicWideLayout<R>): CPointer<R> = CPointer(address, wideLayout = layout)

    public companion object {
        public fun <T> nullPointer(): CPointer<T>? = null
    }
}
