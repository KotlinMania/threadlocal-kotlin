package io.github.kotlinmania.threadlocal.atomics

private class Aligned16Allocation(
    pointer: Long,
) : Runnable {
    val pointer = kotlin.concurrent.atomics.AtomicLong(pointer)
    override fun run() {
        val address = pointer.exchange(0L)
        if (address != 0L) AtomicMemoryJni.raw16Free(address)
    }
}
internal actual fun allocateAligned16(value: Atomic128Bits): Aligned16Storage = JniAligned16Storage(value)
private class JniAligned16Storage(
    value: Atomic128Bits,
) : Aligned16Storage {
    private val allocation = Aligned16Allocation(AtomicMemoryJni.raw16Alloc(value.low.toLong(), value.high.toLong()))
    private val cleanup = AtomicResourceCleaner.register(this, allocation)
    init {
        check(allocation.pointer.load() != 0L) { "Aligned allocation failed" }
    }
    override val address: Long get() = allocation.pointer.load().also { check(it != 0L) { "Aligned storage is closed" } }
    override fun close() = cleanup.clean()
}
