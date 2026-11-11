@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package io.github.kotlinmania.threadlocal.atomics

import kotlin.js.toJsReference

private fun raw16Allocate(low: String, high: String): String = js("{ return globalThis.__kotlinmaniaAtomic.raw16Alloc(BigInt(low), BigInt(high)).toString(); }")
private fun raw16Free(address: String): Unit = js("{ globalThis.__kotlinmaniaAtomic.raw16Free(BigInt(address)); }")
internal actual fun allocateAligned16(value: Atomic128Bits): Aligned16Storage {
    nativeAvailable()
    return WasmJsAligned16Storage(value)
}
private class WasmJsAligned16Storage(
    value: Atomic128Bits,
) : Aligned16Storage {
    private val pointer = raw16Allocate(value.low.toString(), value.high.toString())
    private val reference = this.toJsReference()
    private var closed = false
    init {
        check(pointer != "0")
        nativeRegister(reference, "raw16", pointer)
    }
    override val address: Long get() {
        check(!closed)
        return pointer.toULong().toLong()
    }
    override fun close() {
        if (!closed) {
            closed = true
            nativeUnregister(reference)
            raw16Free(pointer)
        }
    }
}
