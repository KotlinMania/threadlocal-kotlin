# Atomic Node bindings

`dist` is the source package used by `buildNodeAtomic`. The C N-API adapter
links the same `atomic_wrapper.c` as Native and JNI. It does not implement
atomics using JavaScript values or a separate memory store.

The package exports names such as `u64Alloc`, `u64Load`, `u64CompareExchange`,
`ptrFetchPtrAdd`, `threadFence`, and `signalFence`. All integer arguments,
values, and addresses use BigInt; orders use Number with the C ABI values
0 (relaxed), 2 (acquire), 3 (release), 4 (acquire-release), and 5 (sequentially
consistent). Boolean cells use 0n/1n. Integer results are unsigned carrier
bits; decode signed/narrow values with BigInt.asIntN/asUintN at their width.
128-bit entry points exist only when the C backend has native 16-byte CAS.
They carry the full 128 bits using N-API BigInt word APIs.

CompareExchange takes address, expected, desired, success order, failure
order, and a Boolean weak flag. Its result is [previousBits, stored]. Element
pointer operations also take the Rust pointee size as BigInt, including zero
for zero-sized pointees. Addresses are real C addresses. Init accepts borrowed
storage that the caller has already allocated at the reported size/alignment.
Only the owner may call Free, exclusively, on an Alloc-created cell after all
borrowers and concurrent accesses end. Null Free is allowed. Arbitrary, freed,
or insufficiently sized addresses are unsafe, just as for the raw C API.

Windows uses ClangCL for C11 atomics. The Node addon is for Node runtimes;
browsers and WASI cannot load it. Kotlin consumers and their target-specific
memory adapters remain separate from this package.

Selected binding-level translations of named upstream core atomic tests live
in `verification/atomic-napi/upstream-atomic.cjs`. Run them against the actual
Gradle-built addon with:

    node verification/atomic-napi/upstream-atomic.cjs src/js/node-atomic/dist/build/Release/atomic_native.node

They establish only their named assertions on that host. They do not establish
full Rust test parity, canonical Kotlin integration, or all-target validation.

The JNI C surface also exposes hardware-supported i128/u128 operations under
`AtomicMemoryJni`. Inputs are separate low/high jlong words. Load, Swap, and
Fetch return a two-word jlong array; CompareExchange returns previous low,
previous high, and a 0/1 success word. Alloc/Init/Store take low then high.
Free/Size/Align follow the scalar JNI contract. These symbols require matching
Kotlin external declarations before Kotlin callers can consume them.
