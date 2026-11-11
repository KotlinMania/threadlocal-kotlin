@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class, kotlin.experimental.ExperimentalNativeApi::class)

package io.github.kotlinmania.threadlocal.atomics

import atomic.cinterop.km_raw16_alloc
import atomic.cinterop.km_raw16_free
import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.rawValue
import kotlinx.cinterop.toCPointer
import kotlin.native.ref.createCleaner

private class Aligned16Allocation(
    pointer: Long,
) {
    val pointer = kotlin.concurrent.atomics.AtomicLong(pointer)
    fun release() {
        val address = pointer.exchange(0L)
        if (address != 0L) km_raw16_free(address.toCPointer<ByteVar>())
    }
}
internal actual fun allocateAligned16(value: Atomic128Bits): Aligned16Storage = NativeAligned16Storage(value)
private class NativeAligned16Storage(
    value: Atomic128Bits,
) : Aligned16Storage {
    private val allocation = Aligned16Allocation(checkNotNull(km_raw16_alloc(value.low, value.high)).rawValue.toLong())

    @Suppress("unused")
    private val cleanup = createCleaner(allocation) { it.release() }
    override val address: Long get() = allocation.pointer.load().also { check(it != 0L) { "Aligned storage is closed" } }
    override fun close() = allocation.release()
}
