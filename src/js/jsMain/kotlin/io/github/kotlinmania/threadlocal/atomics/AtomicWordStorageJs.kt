package io.github.kotlinmania.threadlocal.atomics

internal val nativeAtomicAddon: dynamic =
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
    if (nativeAtomicAddon == null) return ManagedAtomicWordStorage(initial)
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
