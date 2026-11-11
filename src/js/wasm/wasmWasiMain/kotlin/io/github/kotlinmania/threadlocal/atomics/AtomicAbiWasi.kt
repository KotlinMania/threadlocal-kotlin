@file:OptIn(kotlin.wasm.ExperimentalWasmInterop::class)

package io.github.kotlinmania.threadlocal.atomics

import kotlin.wasm.WasmImport

@WasmImport("kotlinmania_atomic", "km_wasm_size")
private external fun wasmSize(kind: Int): Int

@WasmImport("kotlinmania_atomic", "km_wasm_align")
private external fun wasmAlign(kind: Int): Int
internal actual fun atomicAlignmentPairs(): List<Pair<Long, Long>> = AtomicWordKind.entries.map { wasmAlign(it.ordinal).toLong() to wasmSize(it.ordinal).toLong() }
