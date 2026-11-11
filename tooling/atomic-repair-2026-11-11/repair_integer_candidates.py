"""Repair expanded rust-kotlin atomic_int output; retain generated API documentation.
Raw-pointer and Rust unique-borrow views remain in the generated candidate, not
pretended to be references to copied managed Kotlin integer values.
"""
from pathlib import Path
import re
root = Path(__file__).resolve().parents[2]
src = (Path(__file__).parent / 'AtomicGenerated.kt').read_text()
out = root / 'src/common/commonMain/kotlin/io/github/kotlinmania/threadlocal/atomics/AtomicInt.kt'
header = '''// port-lint: source tmp/rust_core/sync/atomic.rs
package io.github.kotlinmania.threadlocal.atomics

import kotlin.concurrent.atomics.AtomicLong as KotlinAtomicLong

// Repaired from tooling/atomic-repair-2026-11-11/AtomicGenerated.kt.
// Kotlin's atomic primitives provide sequential consistency. Using that stronger
// ordering for Rust Relaxed/Acquire/Release/AcqRel is valid, though less efficient.
// Rust ordering restrictions are still checked, including failed comparisons.
// Managed objects do not have Rust's size/alignment or raw-pointer aliasing ABI.
// fromPtr/asPtr/fromMut/getMut and mutable slice views need real FFI-backed views;
// their generated documentation and candidates are preserved in tooling, not
// implemented by copying values and falsely claiming shared storage.
// AtomicIsize/AtomicUsize use Long/ULong carriers with target-width normalization.

'''
parts=[header]
for suffix,typ in [('I8','Byte'),('U8','UByte'),('I16','Short'),('U16','UShort'),('I32','Int'),('U32','UInt'),('I64','Long'),('U64','ULong'),('Isize','Long'),('Usize','ULong')]:
    name='Atomic'+suffix
    a=src.index('public typealias '+name+' =')
    b=src.find('public typealias Atomic',a+1)
    section=src[a:b if b!=-1 else len(src)]
    def doc(method):
        m=re.search(r'/\*\*(?:(?!/\*\*).)*?\*/\s*public fun '+name+r'(?:\.Companion)?\.'+method+r'\(',section,re.S)
        return m.group(0)[:m.group(0).rfind('public fun')].strip()+'\n' if m else ''
    def normalize(x):
        return f'normalizeAtomicIsize({x})' if suffix=='Isize' else f'normalizeAtomicUsize({x})' if suffix=='Usize' else x
    def convert(x):
        # The cell stores Long bits; only decode conversions that change type.
        return normalize(x if typ=='Long' else f'({x}).to{typ}()')
    def encoded(x):
        x=normalize(x)
        return x if typ=='Long' else f'{x}.toLong()'
    def arithmetic(x):
        # Kotlin promotes small integer arithmetic, but not full-width arithmetic.
        if typ in ('Byte','Short','UByte','UShort'): x=f'({x}).to{typ}()'
        return normalize(x)
    def bits(x):
        return x if typ=='Long' else f'{x}.toLong()'
    parts.append(f'public class {name}(value: {typ}) {{\n    private val cell = KotlinAtomicLong({encoded("value")})\n\n')
    def method(n,sig,body):
        d=doc(n)
        parts.append('\n'.join('    '+x if x else '' for x in (d+'public fun '+sig+' {\n'+body+'\n}').splitlines())+'\n\n')
    method('load',f'load(order: Ordering = Ordering.SeqCst): {typ}',f'    checkAtomicLoadOrdering(order)\n    return {convert("cell.load()") }')
    method('store',f'store(value: {typ}, order: Ordering = Ordering.SeqCst)', f'    checkAtomicStoreOrdering(order)\n    cell.store({encoded("value")})')
    method('swap',f'swap(value: {typ}, order: Ordering = Ordering.SeqCst): {typ}',f'    return update(order, Ordering.Relaxed) {{ value }}')
    method('intoInner',f'intoInner(): {typ}',f'    return {convert("cell.load()")}')
    method('compareExchange',f'compareExchange(current: {typ}, new: {typ}, success: Ordering, failure: Ordering): AtomicResult<{typ}>',f'''    checkAtomicFailureOrdering(failure)
    // Every success ordering is valid for an RMW; Kotlin performs SeqCst.
    strongestFailureOrdering(success)
    val previous = cell.compareAndExchange({encoded("current")}, {encoded("new")})
    return AtomicResult({convert('previous')}, previous == {encoded("current")})''')
    method('compareExchangeWeak',f'compareExchangeWeak(current: {typ}, new: {typ}, success: Ordering, failure: Ordering): AtomicResult<{typ}>','    return compareExchange(current, new, success, failure)')
    method('compareAndSwap',f'compareAndSwap(current: {typ}, new: {typ}, order: Ordering): {typ}','    return compareExchange(current, new, order, strongestFailureOrdering(order)).value')
    method('tryUpdate',f'tryUpdate(setOrder: Ordering, fetchOrder: Ordering, f: ({typ}) -> {typ}?): AtomicResult<{typ}>',f'''    checkAtomicFailureOrdering(fetchOrder)
    var previous = load(fetchOrder)
    while (true) {{
        val next = f(previous) ?: return AtomicResult(previous, false)
        val result = compareExchangeWeak(previous, next, setOrder, fetchOrder)
        if (result.success) return result
        previous = result.value
    }}''')
    method('fetchUpdate',f'fetchUpdate(setOrder: Ordering, fetchOrder: Ordering, f: ({typ}) -> {typ}?): AtomicResult<{typ}>','    return tryUpdate(setOrder, fetchOrder, f)')
    method('update',f'update(setOrder: Ordering, fetchOrder: Ordering, f: ({typ}) -> {typ}): {typ}','    return tryUpdate(setOrder, fetchOrder, f).value')
    for op in ['Add','Sub','And','Or','Xor','Nand','Min','Max']:
        if op in ('Add','Sub'):
            expr=arithmetic('previous '+('+' if op=='Add' else '-')+' value')
        elif op in ('Min','Max'):
            expr=f'{op.lower()}Of(previous, {normalize("value")})'
        else:
            token={'And':'and','Or':'or','Xor':'xor','Nand':'and'}[op]
            expr=f'{bits("previous")} {token} {bits("value")}'
            if op=='Nand': expr=f'({expr}).inv()'
            expr=convert(expr)
        method('fetch'+op,f'fetch{op}(value: {typ}, order: Ordering): {typ}',f'    return update(order, Ordering.Relaxed) {{ previous -> {expr} }}')
    parts.append(f'    public companion object {{\n        public fun new(value: {typ}): {name} = {name}(value)\n    }}\n}}\n\npublic fun default{name}(): {name} = {name}({"0u" if typ.startswith("U") else "0"}{"L" if typ in ("Long","ULong") else ""})\npublic fun from{name}(value: {typ}): {name} = {name}(value)\n\n')
out.write_text(''.join(parts).rstrip()+'\n')
