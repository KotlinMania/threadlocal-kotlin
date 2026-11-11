# C11 atomic linear-memory runtime

The browser and WASI adapters use the existing `atomic_wrapper.c` backend,
compiled as a freestanding WebAssembly module with shared linear memory.
Its allocator has C11 synchronization, preserves real aligned addresses,
reuses freed blocks and coalesces neighboring free blocks. It does not borrow
or escape Kotlin's scoped-memory allocator.

Scalar operations and fences compile to actual WebAssembly atomic instructions.
WebAssembly has no 128-bit CAS instruction. The canonical wide ABI uses
a shared C11 lock to provide atomic 128-bit operations over the same real memory;
it does not claim native lock-freedom. The same ABI supplies this fallback
on Native, JVM and Node when CAS16 is unavailable, while its separate native
capability query remains false. Ordinary aligned values have a separate
allocator and do not depend on 128-bit atomic support.

Browser origins need COOP `same-origin` and COEP `require-corp` to use shared
memory. Node continues to use the native N-API addon. Browser adapters embed the
actual compiled module. WASI distributions include `atomic-runtime.wasm` and
`atomic-runtime-loader.mjs`: instantiate the Kotlin module with the helper's
`instantiateWithAtomics(kotlinModule, wasiImports, atomicBytes)` or supply the
C module's exports as the `kotlinmania_atomic` import module. Raw C pointers refer
to this C module's linear memory, not Kotlin's separate temporary memory.
