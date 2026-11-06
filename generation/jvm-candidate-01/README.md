# JVM-generated source placement

The actual Rust → JVM → Vineflower → IntelliJ NewJ2K output is now in [src/jvm/jvmMain/kotlin/thread_local](../../src/jvm/jvmMain/kotlin/thread_local/). All **126 files** are byte-for-byte identical to the candidate with its converter-returned imports. No package, class descriptor or body was hand edited.

The user authorized replacing mapped implementation files in the visible repository source layout. The six removed common implementation files are **ThreadLocal.kt, RawIter.kt, Thread.kt, Cached.kt, Unreachable.kt, and internal/ThreadId.kt**. Their exact pre-placement contents are preserved in [previous-port](previous-port/); each was clean against both HEAD and the index before removal. The unrelated atomics/FFI work and the other 169 tracked files are unchanged.

This is requested source placement, not a working generic replacement. The candidate exposes i32/closure specializations, depends on an external Rust/JVM runtime, and contains visible decompiler/type-recovery problems. It does not reproduce the old generic commonMain API. Old callers, platform glue and tests have not been migrated. No compilation, testing, commits, pushes, CI or publication were performed.

The generated packages were retained because class names and string descriptors are used by the runtime. JVM-specific output therefore lives in jvmMain. No commonMain compatibility, other-target support or runtime completeness is claimed.

## Inspectable evidence

- [Source map and remaining surface](SOURCE_MAP.md), [machine-readable map](source-file-map.json).
- [Prioritized source-backed findings](FINDINGS.md), including cell/mem semantics.
- [Plain full-tree diff](diffs/full-tree.diff) and the 13 paired diffs linked in the source map.
- [Raw converter text](raw-converter/), [unchanged candidate with imports](candidate-baseline/), [converter import metadata](import-metadata/), and [input Java](source-java/).
- [Original thread_local 1.1.9 Rust](original-rust/thread_local-1.1.9/src/) with its four complete source files, benchmark and manifest. No source branch was removed from these snapshots.
- [Original conversion manifest](candidate-manifest.json), [conversion records](conversion.tsv), [placement receipt](placement-receipt.json), and [pre-placement hashes/index state](pre-placement-state.json).

The provenance manifests and original diffs retain their historical command paths. Current source/diff paths are in source-file-map.json. The separate temporary review bundle remains recoverable in tmp/jvm-transpiled-candidate-01; it is no longer the only location of the converted code or provenance.

## Rust dependency reference

The official Rust repository was cloned to `kotlinmania/rust_lang` at **34228cf7f5bdd08d320dedf008b8995dd3e743e2**, source version **1.101.0**. The [reference receipt](rust-source-reference.json) pins hashes. It is a source reference, not asserted to match the compiler used for the JVM output. std::cell and std::mem re-export core::cell and core::mem at library/std/src/lib.rs lines 518 and 560. Exact cell.rs, mem/mod.rs and mem/maybe_uninit.rs snapshots are under [rust-core-reference](rust-core-reference/).

All four original crate files were compiler inputs to the earlier worker's default-feature, 64-bit harness. The emitted code represents the instantiated i32 and closure paths. Full generic APIs, unused instantiations, nightly-only branches, unit/doc tests, benchmarks and original in-place comments are not recovered by this candidate. No percentage or whole-crate completion claim is made.

## Git state

The active source, raw baselines, source references, before-content, provenance, and plain diffs are staged in Git; the six mapped old source paths are removed from the index. No commit was created. The pre-existing KMAtomicPtr.kt staged/working-tree state is preserved exactly. See [staging-receipt.json](staging-receipt.json).
