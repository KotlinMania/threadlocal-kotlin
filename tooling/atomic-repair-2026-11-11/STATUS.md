# Atomic regeneration and repair, 2026-11-11

Work stays local on `repair/reported-ci-20261011`. No CI, pushes, PRs,
merges, releases, or publication. No Gradle build was run: active source
still has exact unresolved runtime contracts, described below.

## Provenance

Current translator: `../rust-kotlin/build/bin/macosArm64/releaseExecutable/rust-kotlin.kexe`,
version 0.1.0 (proc-macro2-kotlin 0.1.8, syn-kotlin 0.5.0).
The complete generated candidate and generated test candidate are retained here.
Source: `tmp/rust_core/sync/atomic.rs`, SHA-256
`cec944d1305f81be719caf639e8dce2f8aaba9a3d7751cb48f2bbf22096e4d2e`.
Tests read from `../rust_lang/library/coretests/tests/atomic.rs`, SHA-256
`f75866407e255ff72179d851218e41c9948eb8e8f87af3a66f4b140a1a731cfe`.
These local Rust snapshots differ in age: the test snapshot includes newer
volatile raw-pointer APIs absent from the older atomic.rs snapshot.

Commands used:

```
../rust-kotlin/build/bin/macosArm64/releaseExecutable/rust-kotlin.kexe translate --package io.github.kotlinmania.threadlocal.atomics --source-root . --test-output tooling/atomic-repair-2026-11-11/tests tmp/rust_core/sync/atomic.rs tooling/atomic-repair-2026-11-11/AtomicGenerated.kt
../rust-kotlin/build/bin/macosArm64/releaseExecutable/rust-kotlin.kexe translate --package io.github.kotlinmania.threadlocal.atomics --port-lint tests --source-root . --test-output tooling/atomic-repair-2026-11-11/tests ../rust_lang/library/coretests/tests/atomic.rs tooling/atomic-repair-2026-11-11/AtomicTestsGenerated.kt
```

Generated declarations/comments were extracted and repaired into the owning
atomic files. The repair scripts retain generated API documentation. They
are repair helpers, not a substitute Rust translator. The original candidate
retains documentation for raw aliasing APIs that cannot honestly be mapped
to copied Kotlin values.

## Source repaired by inspection

- AtomicBool, fixed-width signed/unsigned integer atomics, and machine-word
  atomics now use genuine Kotlin atomic primitives with explicit SeqCst
  strengthening. Compare-exchange returns value plus success, not Kotlin's
  exception-only `Result<T>`. Strong CAS is a valid weak-CAS implementation.
- Load/store/failure ordering validation preserves Rust's observable panics.
- Machine-word carriers normalize to 64-bit native/JVM/Android/JS-host words
  and 32-bit Wasm words. This preserves wrapping arithmetic and unsigned min/max;
  it does not promise that Kotlin object layout equals Rust atomic layout.
- Generic Atomic/UnsafeCell managed storage uses AtomicReference, and swap is
  one exchange rather than separate non-atomic load/store operations. Existing
  public UnsafeCell get/set and internal value access remain available.
- AtomicPtr's value operations retain numeric address identity, use atomic
  machine-word storage, and distinguish a callback refusing an update from a
  callback updating the pointer to null. Byte arithmetic and tagging do not
  invent an element size. No raw address is dereferenced by this value API.
- Generated fences repaired, native C11 bindings added, JNI C11 backend wired
  through the existing FFI gate for JVM/Android. Compiler fence is strengthened
  on JVM to a full SeqCst fence. Existing JS/Wasm targets remain single-threaded;
  their fence actuals do not claim shared-heap or signal-handler support.
- Spin hints use real CPU hints on supported native/JVM architectures and an
  allowed no-op hint on single-thread JS/Wasm targets.
- Existing C11 CAS-loop helper incorrectly loaded using an RMW's Release or
  AcqRel order. It now uses the strongest legal failure/load order.
- The legacy compat raw store no longer silently succeeds without writing;
  it fails explicitly like the other unimplemented raw intrinsics.

## Tests: 35 ported, not executed

35 of the 42 active original Rust tests have generated/repaired equivalents
in commonTest: bool operations and ordering panic tests, all uint/int word
operations, static initialization, all compare-exchange order combinations
and illegal failures, and the original per-order swap/add/sub/nand/xor/min/max
cases. A 43rd function in the source, atomic_const_from, is inside an upstream
FIXME block comment and is not an active test.

The seven remaining original tests have specific unmet semantics:

- ptr_add_null: needs size_of<T> even when the pointer is null.
- ptr_add_data: needs actual array allocation, provenance and pointee layout.
- ptr_bitops: needs an actual typed pointer/address constructor and dereferenceable memory.
- ptr_bitops_tagging: needs provenance-preserving raw views over allocated data.
- atomic_access_bool: needs a uniquely borrowed mutable view, not a Boolean copy.
- atomic_alignment: checks raw Rust atomic ABI, including conditional 128-bit
  support; Kotlin object alignment cannot serve as that ABI.
- atomic_volatile: needs aliased raw storage visible to both non-atomic values
  and volatile atomic access, including the newer from_ptr_raw APIs.

Their complete generated candidates and original Rust assertions are retained.
They are not reported as passing, replaced with simulations, or silently ignored.

## Exact remaining blockers

1. Raw atomic views (`fromPtr`, `asPtr`, unique-borrow and slice views) need
   one genuinely shared addressable storage backend. Current compat CPointer
   contains an address, but has no read/write codec, lifetime/provenance, or
   pointee layout. A managed value wrapper cannot expose an FFI cell address.
   The existing C11 wrapper is usable as a native storage primitive, but its
   memory is not yet bridged to the common pointer runtime on every target.
2. `fetchPtrAdd/Sub` require size_of<T>. Generic T is erased in the existing
   Kotlin runtime; the generated T? pointer translation loses this information.
   Guessing an element size would silently corrupt pointer arithmetic.
3. Active commonMain also contains 128 bytecode-derived `thread_local/*`
   runtime sources importing JVM-oriented `org.rustlang.runtime.Pointer`,
   RustCopy, Atomic_bool, etc. For example Entry_i32 has Object/@Override
   bytecode forms and references org.rustlang runtime pointer codecs. These
   must be regenerated as genuine KMP source or depend on an actual repaired
   KMP runtime before threadlocal is consumable as a complete dependency.
   No source-set or target exclusions were added to hide these files.
4. All target compile/link/test gates, JNI packaging, Android JNI, Cinterop,
   Swift Export, and test execution remain unrun. `git diff --check` passes.
   The repaired value surface is source advance, not a full dependency pass.

## Source-copy correction

The temporary test-source copy was byte-verified against the actual Rust
upstream and removed. The pre-existing `tmp/rust_core/sync/atomic.rs` source
was untracked again without deleting or modifying it. No extra Rust source
snapshots are part of this repair. Generated translation products and repaired
active source remain; there are no additional source-copy directories.
