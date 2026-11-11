from pathlib import Path
import re
root=Path(__file__).resolve().parents[2]
src=(Path(__file__).parent/'AtomicGenerated.kt').read_text()
parts=['''// port-lint: source tmp/rust_core/sync/atomic.rs
package io.github.kotlinmania.threadlocal.atomics

import io.github.kotlinmania.threadlocal.compat.CPointer

/** A present Rust Option<*mut T>, whose pointer value may itself be null. */
public data class AtomicPointerValue<T>(public val value: CPointer<T>?)

// rust-kotlin's T? pointer output is repaired to an address-bearing CPointer<T>?.
// This is an atomic pointer VALUE, not a raw view into another memory location.
// fromPtr/asPtr/fromMut/getMut require shared FFI storage and are not replaced
// with copies. Their candidates and source comments are retained in tooling.
// fetchPtrAdd/fetchPtrSub additionally need size_of<T> layout metadata, missing
// from the current CPointer runtime. Byte arithmetic and bit tags need no guess.
public class AtomicPtr<T>(pointer: CPointer<T>?) {
    private val cell = AtomicUsize(pointer?.address?.toULong() ?: 0uL)

    private fun pointer(bits: ULong): CPointer<T>? =
        if (bits == 0uL) null else CPointer(bits.toLong())

''']
def method(n,sig,body):
    m=re.search(r'/\*\*(?:(?!/\*\*).)*?\*/\s*public fun <T> AtomicPtr(?:<T>)?(?:\.Companion)?\.'+n+r'\(',src,re.S)
    d=m.group(0)[:m.group(0).rfind('public fun')].strip()+'\n' if m else ''
    parts.append('\n'.join('    '+x if x else '' for x in (d+'public fun '+sig+' {\n'+body+'\n}').splitlines())+'\n\n')
method('load','load(order: Ordering = Ordering.SeqCst): CPointer<T>?','    return pointer(cell.load(order))')
method('store','store(pointer: CPointer<T>?, order: Ordering = Ordering.SeqCst)','    cell.store(pointer?.address?.toULong() ?: 0uL, order)')
method('swap','swap(newPointer: CPointer<T>?, order: Ordering = Ordering.SeqCst): CPointer<T>?','    return pointer(cell.swap(newPointer?.address?.toULong() ?: 0uL, order))')
method('intoInner','intoInner(): CPointer<T>?','    return pointer(cell.intoInner())')
method('compareExchange','compareExchange(current: CPointer<T>?, new: CPointer<T>?, success: Ordering, failure: Ordering): AtomicResult<CPointer<T>?>','''    val result = cell.compareExchange(current?.address?.toULong() ?: 0uL, new?.address?.toULong() ?: 0uL, success, failure)
    return AtomicResult(pointer(result.value), result.success)''')
method('compareExchangeWeak','compareExchangeWeak(current: CPointer<T>?, new: CPointer<T>?, success: Ordering, failure: Ordering): AtomicResult<CPointer<T>?>','    return compareExchange(current, new, success, failure)')
method('compareAndSwap','compareAndSwap(current: CPointer<T>?, new: CPointer<T>?, order: Ordering): CPointer<T>?','    return compareExchange(current, new, order, strongestFailureOrdering(order)).value')
method('tryUpdate','tryUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (CPointer<T>?) -> AtomicPointerValue<T>?): AtomicResult<CPointer<T>?>','''    checkAtomicFailureOrdering(fetchOrder)
    var previous = load(fetchOrder)
    while (true) {
        val next = f(previous) ?: return AtomicResult(previous, false)
        val result = compareExchangeWeak(previous, next.value, setOrder, fetchOrder)
        if (result.success) return result
        previous = result.value
    }''')
method('fetchUpdate','fetchUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (CPointer<T>?) -> AtomicPointerValue<T>?): AtomicResult<CPointer<T>?>','    return tryUpdate(setOrder, fetchOrder, f)')
method('update','update(setOrder: Ordering, fetchOrder: Ordering, f: (CPointer<T>?) -> CPointer<T>?): CPointer<T>?','    return tryUpdate(setOrder, fetchOrder) { AtomicPointerValue(f(it)) }.value')
for n,op in [('fetchByteAdd','fetchAdd'),('fetchByteSub','fetchSub'),('fetchOr','fetchOr'),('fetchAnd','fetchAnd'),('fetchXor','fetchXor')]:
    method(n,f'{n}(value: ULong, order: Ordering): CPointer<T>?',f'    return pointer(cell.{op}(value, order))')
parts.append('''    public companion object {
        public fun <T> new(pointer: CPointer<T>?): AtomicPtr<T> = AtomicPtr(pointer)
        public fun <T> nullVal(): AtomicPtr<T> = AtomicPtr(null)
    }
}

public fun <T> defaultAtomicPtrT(): AtomicPtr<T> = AtomicPtr(null)
public fun <T> fromAtomicPtrT(pointer: CPointer<T>?): AtomicPtr<T> = AtomicPtr(pointer)
''')
(root/'src/common/commonMain/kotlin/io/github/kotlinmania/threadlocal/atomics/AtomicPtr.kt').write_text(''.join(parts))
