package io.github.kotlinmania.threadlocal.atomics

private fun wasmAtomicAdapter(encoded: String): dynamic =
    js(
        """/* Browser adapter over real C11 operations and allocation in Wasm linear memory. */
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
""",
    )

private val nodeAtomicAddon: dynamic =
    js(
        """
(function() {
    if (typeof process === 'undefined' || !process.versions || !process.versions.node) return null;
    var rq = (new Function('return typeof require === "function" ? require : null'))();
    if (!rq && process.getBuiltinModule) rq = process.getBuiltinModule('module').createRequire(process.cwd() + '/package.json');
    if (!rq) throw new Error('Node atomic bindings require a module loader');
    var names = ['@kotlinmania/atomic-native-bindings', process.cwd() + '/build/js/node_modules/@kotlinmania/atomic-native-bindings', process.cwd() + '/build/wasm/node_modules/@kotlinmania/atomic-native-bindings'];
    var failure;
    for (var name of names) { try { return rq(name); } catch (e) { failure = e; } }
    throw failure;
})()
""",
    )

internal val nativeAtomicAddon: dynamic = nodeAtomicAddon ?: wasmAtomicAdapter(atomicWasmBinary)

internal val atomicNativeAddonAvailable: Boolean get() = nativeAtomicAddon != null

internal fun bigint(value: String): dynamic = js("BigInt(value)")
internal fun signedBits(value: dynamic): Long =
    value
        .toString()
        .unsafeCast<String>()
        .toULong()
        .toLong()
private fun registry(addon: dynamic): dynamic = js("new FinalizationRegistry(function(h) { addon[h.kind + 'Free'](h.address); })")
internal val nativeFinalizers: dynamic = if (nativeAtomicAddon != null) registry(nativeAtomicAddon) else null

internal actual fun atomicWordStorage(kind: AtomicWordKind, initial: Long): AtomicWordStorage {
    val suffix = kind.name.lowercase()
    val address = nativeAtomicAddon[suffix + "Alloc"](bigint(initial.toULong().toString()))
    return NapiAtomicWordStorage(kind, address, true)
}

internal actual fun atomicWordView(kind: AtomicWordKind, address: Long): AtomicWordStorage {
    check(nativeAtomicAddon != null) { "Address-bearing atomic views require the native Node addon" }
    require(address != 0L)
    return NapiAtomicWordStorage(kind, bigint(address.toULong().toString()), false)
}

private class NapiAtomicWordStorage(
    private val kind: AtomicWordKind,
    private val nativeAddress: dynamic,
    private val owned: Boolean,
) : AtomicWordStorage {
    private var closed = false
    private val suffix = kind.name.lowercase()
    init {
        if (owned) {
            val held: dynamic = js("({})")
            held.kind = suffix
            held.address = nativeAddress
            nativeFinalizers.register(this, held, this)
        }
    }
    override val address: Long get() {
        check(!closed)
        return signedBits(nativeAddress)
    }
    override fun load(): Long {
        check(!closed)
        return signedBits(nativeAtomicAddon[suffix + "Load"](nativeAddress, 5))
    }
    override fun store(value: Long) {
        check(!closed)
        nativeAtomicAddon[suffix + "Store"](nativeAddress, bigint(value.toULong().toString()), 5)
    }
    override fun compareAndExchange(expected: Long, desired: Long): Long {
        check(!closed)
        val result = nativeAtomicAddon[suffix + "CompareExchange"](nativeAddress, bigint(expected.toULong().toString()), bigint(desired.toULong().toString()), 5, 5, false)
        return signedBits(result[0])
    }
    override fun close() {
        if (owned && !closed) {
            closed = true
            nativeFinalizers.unregister(this)
            nativeAtomicAddon[suffix + "Free"](nativeAddress)
        }
    }
}
