from pathlib import Path
import re
root=Path(__file__).resolve().parents[2]
src=(Path(__file__).parent/'AtomicGenerated.kt').read_text()
parts=['''// port-lint: source tmp/rust_core/sync/atomic.rs
package io.github.kotlinmania.threadlocal.atomics

import kotlin.concurrent.atomics.AtomicInt as KotlinAtomicInt

// Repaired rust-kotlin output. Operations use real SeqCst Kotlin atomics,
// strengthening weaker Rust orderings while retaining ordering validation.
// Raw-pointer and unique-borrow views require an FFI-backed representation;
// their generated candidates and documentation remain in tooling.
public class AtomicBool(value: Boolean) {
    private val cell = KotlinAtomicInt(if (value) 1 else 0)

''']
def method(n,sig,body):
    m=re.search(r'/\*\*(?:(?!/\*\*).)*?\*/\s*public fun AtomicBool(?:\.Companion)?\.'+n+r'\(',src,re.S)
    d=m.group(0)[:m.group(0).rfind('public fun')].strip()+'\n' if m else ''
    parts.append('\n'.join('    '+x if x else '' for x in (d+'public fun '+sig+' {\n'+body+'\n}').splitlines())+'\n\n')
method('load','load(order: Ordering = Ordering.SeqCst): Boolean','    checkAtomicLoadOrdering(order)\n    return cell.load() != 0')
method('store','store(value: Boolean, order: Ordering = Ordering.SeqCst)','    checkAtomicStoreOrdering(order)\n    cell.store(if (value) 1 else 0)')
method('swap','swap(value: Boolean, order: Ordering = Ordering.SeqCst): Boolean','    return update(order, Ordering.Relaxed) { value }')
method('intoInner','intoInner(): Boolean','    return cell.load() != 0')
method('compareExchange','compareExchange(current: Boolean, new: Boolean, success: Ordering, failure: Ordering): AtomicResult<Boolean>','''    checkAtomicFailureOrdering(failure)
    strongestFailureOrdering(success)
    val previous = cell.compareAndExchange(if (current) 1 else 0, if (new) 1 else 0) != 0
    return AtomicResult(previous, previous == current)''')
method('compareExchangeWeak','compareExchangeWeak(current: Boolean, new: Boolean, success: Ordering, failure: Ordering): AtomicResult<Boolean>','    return compareExchange(current, new, success, failure)')
method('compareAndSwap','compareAndSwap(current: Boolean, new: Boolean, order: Ordering): Boolean','    return compareExchange(current, new, order, strongestFailureOrdering(order)).value')
method('tryUpdate','tryUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (Boolean) -> Boolean?): AtomicResult<Boolean>','''    checkAtomicFailureOrdering(fetchOrder)
    var previous = load(fetchOrder)
    while (true) {
        val next = f(previous) ?: return AtomicResult(previous, false)
        val result = compareExchangeWeak(previous, next, setOrder, fetchOrder)
        if (result.success) return result
        previous = result.value
    }''')
method('fetchUpdate','fetchUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (Boolean) -> Boolean?): AtomicResult<Boolean>','    return tryUpdate(setOrder, fetchOrder, f)')
method('update','update(setOrder: Ordering, fetchOrder: Ordering, f: (Boolean) -> Boolean): Boolean','    return tryUpdate(setOrder, fetchOrder, f).value')
for op,expr in [('And','previous and value'),('Or','previous or value'),('Xor','previous xor value'),('Nand','!(previous and value)')]:
    method('fetch'+op,f'fetch{op}(value: Boolean, order: Ordering): Boolean',f'    return update(order, Ordering.Relaxed) {{ previous -> {expr} }}')
method('fetchNot','fetchNot(order: Ordering): Boolean','    return update(order, Ordering.Relaxed) { !it }')
parts.append('''    public companion object {
        public fun new(value: Boolean): AtomicBool = AtomicBool(value)
    }
}

public fun defaultAtomicBool(): AtomicBool = AtomicBool(false)
public val ATOMIC_BOOL_INIT: AtomicBool\n    get() = AtomicBool(false)
''')
(root/'src/common/commonMain/kotlin/io/github/kotlinmania/threadlocal/atomics/AtomicBool.kt').write_text(''.join(parts))
