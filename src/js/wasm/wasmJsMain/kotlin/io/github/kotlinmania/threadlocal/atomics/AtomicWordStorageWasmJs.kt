@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package io.github.kotlinmania.threadlocal.atomics

import kotlin.js.JsAny
import kotlin.js.toJsReference

private fun initializeWasmAtomic(encoded: String): Unit =
    js(
        """{ globalThis.__kotlinmaniaAtomic = /* Browser adapter over real C11 operations and allocation in Wasm linear memory. */
(function(moduleBase64) {
    const bytes = Uint8Array.from(atob(moduleBase64), c => c.charCodeAt(0));
    const instance = new WebAssembly.Instance(new WebAssembly.Module(bytes), {});
    const e = instance.exports;
    const api = { memory: e.memory, ptrSize: () => BigInt(4) };
    const names = ['i8', 'u8', 'i16', 'u16', 'i32', 'u32', 'i64', 'u64', 'isize', 'usize', 'bool', 'ptr'];
    names.forEach((name, kind) => {
        const bits = x => BigInt.asUintN(64, x);
        api[name + 'Size'] = () => BigInt(e.km_wasm_size(kind));
        api[name + 'Align'] = () => BigInt(e.km_wasm_align(kind));
        api[name + 'Alloc'] = value => BigInt(e.km_wasm_allocate(kind, BigInt.asIntN(64, value)));
        api[name + 'Free'] = address => e.km_wasm_release(kind, Number(address));
        api[name + 'Load'] = address => bits(e.km_wasm_load(kind, Number(address)));
        api[name + 'Store'] = (address, value) => e.km_wasm_store(kind, Number(address), BigInt.asIntN(64, value));
        api[name + 'CompareExchange'] = (address, expected, desired) => {
            const previous = bits(e.km_wasm_compare(kind, Number(address), BigInt.asIntN(64, expected), BigInt.asIntN(64, desired)));
            return [previous, previous === bits(expected)];
        };
    });
    api.raw16Alloc = (low, high) => BigInt(e.km_raw16_alloc(BigInt.asIntN(64, low), BigInt.asIntN(64, high)));
    api.raw16Free = address => e.km_raw16_free(Number(address));
    for (const name of ['i128', 'u128']) {
        const mask = (BigInt(1) << BigInt(64)) - BigInt(1);
        const low = value => BigInt.asIntN(64, value);
        const high = value => BigInt.asIntN(64, value >> BigInt(64));
        const act = (address, operation, value, expected) => {
            const result = e.km_wasm_wide_action(Number(address), operation, name === 'i128' ? 1 : 0, low(value), high(value), low(expected), high(expected));
            if (!result) throw new Error('C Wasm atomic result allocation failed');
            try {
                const previous = BigInt.asUintN(64, e.km_wasm_result_word(result, 0)) | (BigInt.asUintN(64, e.km_wasm_result_word(result, 1)) << BigInt(64));
                return [previous, e.km_wasm_result_word(result, 2) !== BigInt(0)];
            } finally { e.km_wasm_result_free(result); }
        };
        api[name + 'Alloc'] = value => api.raw16Alloc(value & mask, value >> BigInt(64));
        api[name + 'Free'] = api.raw16Free;
        api[name + 'Load'] = address => act(address, 0, BigInt(0), BigInt(0))[0];
        api[name + 'Store'] = (address, value) => { act(address, 1, value, BigInt(0)); };
        api[name + 'CompareExchange'] = (address, expected, desired) => act(address, 2, desired, expected);
        ['Add', 'Sub', 'And', 'Or', 'Xor', 'Nand', 'Max', 'Min'].forEach((operation, index) => {
            api[name + 'Fetch' + operation] = (address, value) => act(address, index + 3, value, BigInt(0))[0];
        });
    }
    api.native128LockFree = () => e.km_atomic_has_128() !== 0;
    api.threadFence = order => e.km_atomic_thread_fence(order);
    api.signalFence = order => e.km_atomic_signal_fence(order);
    api.spinLoop = () => e.km_atomic_spin_loop();
    return api;
})(encoded)
; }""",
    )

private fun nodeAvailable(): Boolean =
    js(
        """{
    if (globalThis.__kotlinmaniaAtomic) return true;
    if (typeof process === 'undefined' || !process.versions || !process.versions.node) return false;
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

internal fun nativeAvailable(): Boolean {
    if (!nodeAvailable()) initializeWasmAtomic(atomicWasmBinary)
    return true
}

private fun nativeAllocate(kind: String, initial: String): String = js("{ return globalThis.__kotlinmaniaAtomic[kind + 'Alloc'](BigInt(initial)).toString(); }")
private fun nativeLoad(kind: String, address: String): String = js("{ return globalThis.__kotlinmaniaAtomic[kind + 'Load'](BigInt(address), 5).toString(); }")
private fun nativeStore(kind: String, address: String, value: String): Unit = js("{ globalThis.__kotlinmaniaAtomic[kind + 'Store'](BigInt(address), BigInt(value), 5); }")
private fun nativeCompare(kind: String, address: String, expected: String, desired: String): String = js("{ return globalThis.__kotlinmaniaAtomic[kind + 'CompareExchange'](BigInt(address), BigInt(expected), BigInt(desired), 5, 5, false)[0].toString(); }")
private fun nativeFree(kind: String, address: String): Unit = js("{ globalThis.__kotlinmaniaAtomic[kind + 'Free'](BigInt(address)); }")

internal fun nativeRegister(owner: JsAny, kind: String, address: String): Unit = js("{ if (!globalThis.__kotlinmaniaAtomicFinalizers) globalThis.__kotlinmaniaAtomicFinalizers = new FinalizationRegistry(function(h) { globalThis.__kotlinmaniaAtomic[h.kind + 'Free'](BigInt(h.address)); }); globalThis.__kotlinmaniaAtomicFinalizers.register(owner, { kind: kind, address: address }, owner); }")
internal fun nativeUnregister(owner: JsAny): Unit = js("{ globalThis.__kotlinmaniaAtomicFinalizers.unregister(owner); }")

internal val atomicNativeAddonAvailable: Boolean get() = nativeAvailable()

internal actual fun atomicWordStorage(kind: AtomicWordKind, initial: Long): AtomicWordStorage {
    nativeAvailable()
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
