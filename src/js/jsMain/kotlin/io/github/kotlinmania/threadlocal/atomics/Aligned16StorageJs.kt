package io.github.kotlinmania.threadlocal.atomics

internal actual fun allocateAligned16(value: Atomic128Bits): Aligned16Storage = JsAligned16Storage(value)
private class JsAligned16Storage(
    value: Atomic128Bits,
) : Aligned16Storage {
    private val pointer = nativeAtomicAddon.raw16Alloc(bigint(value.low.toString()), bigint(value.high.toString()))
    private var closed = false
    init {
        check(signedBits(pointer) != 0L) { "Aligned allocation failed" }
        val held: dynamic = js("({})")
        held.kind = "raw16"
        held.address = pointer
        nativeFinalizers.register(this, held, this)
    }
    override val address: Long get() {
        check(!closed)
        return signedBits(pointer)
    }
    override fun close() {
        if (!closed) {
            closed = true
            nativeFinalizers.unregister(this)
            nativeAtomicAddon.raw16Free(pointer)
        }
    }
}
