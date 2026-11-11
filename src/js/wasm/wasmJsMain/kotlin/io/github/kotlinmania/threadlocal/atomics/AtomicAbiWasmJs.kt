@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package io.github.kotlinmania.threadlocal.atomics

private fun abiPairs(): String = js("{ var a = globalThis.__kotlinmaniaAtomic; var names = ['i8','u8','i16','u16','i32','u32','i64','u64','isize','usize','bool','ptr']; if (a.native128LockFree()) names.push('u128','i128'); return names.map(n => a[n + 'Align']().toString() + ':' + a[n + 'Size']().toString()).join(','); }")
internal actual fun atomicAlignmentPairs(): List<Pair<Long, Long>> {
    nativeAvailable()
    return abiPairs().split(',').map {
        val values = it.split(':')
        values[0].toLong() to values[1].toLong()
    }
}
