@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package io.github.kotlinmania.threadlocal.atomics

import kotlin.js.JsAny
import kotlin.js.toJsReference

internal fun nativeAvailable(): Boolean =
    js(
        """{
    if (typeof process === 'undefined' || !process.versions || !process.versions.node) return false;
    if (globalThis.__kotlinmaniaAtomic) return true;
    var rq = (new Function('return typeof require === "function" ? require : null'))();
    if (!rq && process.getBuiltinModule) rq = process.getBuiltinModule('module').createRequire(process.cwd() + '/package.json');
    if (!rq) throw new Error('Node atomic bindings require a module loader');
    var failure;
    for (var name of ['@kotlinmania/atomic-native-bindings', process.cwd() + '/build/wasm/node_modules/@kotlinmania/atomic-native-bindings', process.cwd() + '/build/js/node_modules/@kotlinmania/atomic-native-bindings']) {
        try { globalThis.__kotlinmaniaAtomic = rq(name); return true; } catch (e) { failure = e; }
    }
    throw failure;
}""",
    )

private fun nativeAllocate(kind: String, initial: String): String = js("{ return globalThis.__kotlinmaniaAtomic[kind + 'Alloc'](BigInt(initial)).toString(); }")
private fun nativeLoad(kind: String, address: String): String = js("{ return globalThis.__kotlinmaniaAtomic[kind + 'Load'](BigInt(address), 5).toString(); }")
private fun nativeStore(kind: String, address: String, value: String): Unit = js("{ globalThis.__kotlinmaniaAtomic[kind + 'Store'](BigInt(address), BigInt(value), 5); }")
private fun nativeCompare(kind: String, address: String, expected: String, desired: String): String = js("{ return globalThis.__kotlinmaniaAtomic[kind + 'CompareExchange'](BigInt(address), BigInt(expected), BigInt(desired), 5, 5, false)[0].toString(); }")
private fun nativeFree(kind: String, address: String): Unit = js("{ globalThis.__kotlinmaniaAtomic[kind + 'Free'](BigInt(address)); }")

internal fun nativeRegister(owner: JsAny, kind: String, address: String): Unit = js("{ if (!globalThis.__kotlinmaniaAtomicFinalizers) globalThis.__kotlinmaniaAtomicFinalizers = new FinalizationRegistry(function(h) { globalThis.__kotlinmaniaAtomic[h.kind + 'Free'](BigInt(h.address)); }); globalThis.__kotlinmaniaAtomicFinalizers.register(owner, { kind: kind, address: address }, owner); }")
internal fun nativeUnregister(owner: JsAny): Unit = js("{ globalThis.__kotlinmaniaAtomicFinalizers.unregister(owner); }")

internal val atomicNativeAddonAvailable: Boolean get() = nativeAvailable()

internal actual fun atomicWordStorage(kind: AtomicWordKind, initial: Long): AtomicWordStorage {
    if (!nativeAvailable()) return ManagedAtomicWordStorage(initial)
    val address = nativeAllocate(kind.name.lowercase(), initial.toULong().toString()).toULong().toLong()
    return WasmNapiAtomicWordStorage(kind, address, true)
}
internal actual fun atomicWordView(kind: AtomicWordKind, address: Long): AtomicWordStorage {
    check(nativeAvailable()) { "Address-bearing atomic views require the native Node addon" }
    require(address != 0L)
    return WasmNapiAtomicWordStorage(kind, address, false)
}

private class WasmNapiAtomicWordStorage(
    kind: AtomicWordKind,
    private val nativeAddress: Long,
    private val owned: Boolean,
) : AtomicWordStorage {
    private val suffix = kind.name.lowercase()
    private var closed = false
    private val pointer = nativeAddress.toULong().toString()
    private val ownerReference = this.toJsReference()
    init {
        if (owned) nativeRegister(ownerReference, suffix, pointer)
    }
    override val address: Long get() {
        check(!closed)
        return nativeAddress
    }
    override fun load(): Long {
        check(!closed)
        return nativeLoad(suffix, pointer).toULong().toLong()
    }
    override fun store(value: Long) {
        check(!closed)
        nativeStore(suffix, pointer, value.toULong().toString())
    }
    override fun compareAndExchange(expected: Long, desired: Long): Long {
        check(!closed)
        return nativeCompare(suffix, pointer, expected.toULong().toString(), desired.toULong().toString()).toULong().toLong()
    }
    override fun close() {
        if (owned && !closed) {
            closed = true
            nativeUnregister(ownerReference)
            nativeFree(suffix, pointer)
        }
    }
}
