# Separate thread_local JVM-route Kotlin candidate

Created 2026-10-24. This is the requested **separate candidate and plain diff**, with no generated-code compilation or integration under the latest direction.

- **Candidate:** [candidate-kotlin/thread_local/](candidate-kotlin/thread_local/) — 126 Kotlin files.
- **Plain full-tree diff:** [diffs/full-tree.diff](relocated-diffs/full-tree.diff).
- **Readable comparisons:** [Thread](relocated-diffs/Thread.diff), [ThreadLocal](relocated-diffs/ThreadLocal.diff), [RawIter](relocated-diffs/RawIter.diff), [CachedThreadLocal](relocated-diffs/CachedThreadLocal.diff), [ThreadIdManager](relocated-diffs/ThreadIdManager.diff), [UncheckedResultExt](relocated-diffs/UncheckedResultExt.diff).
- **All 13 paired comparisons:** [diff-manifest.json](relocation-diff-manifest.json).
- **Existing-port snapshot:** [existing-port/](existing-port/), with commit/status/hashes in [baseline.json](baseline.json).

## Generation and provenance

Unchanged thread_local1.1.9 Rust snapshot → existing pinned rustc_codegen_jvm → previously recorded consistent classfile symbol map → pinned Vineflower → installed deterministic IntelliJ NewJ2K.

All 126 input Java files converted; zero conversion failures and zero Java PSI syntax errors. This reports parser/conversion output, not semantic correctness or successful compilation. [conversion.tsv](conversion.tsv) records every input/output. [candidate-manifest.json](candidate-manifest.json) records hashes and preservation checks. Exact commands and timings are in logs/.

The actual converter is NewJavaToKotlinConverter.elementsToKotlin. Its raw ElementResult.text is preserved in [generated-kotlin/](generated-kotlin/). The displayed candidate also contains the converter's separately returned importsToAdd, inserted through existing Kotlin PSI APIs; import lists are preserved in [import-metadata/](import-metadata/). No candidate body was hand edited. An earlier import-spacing assembly attempt remains preserved in generated-kotlin-with-imports/; use candidate-kotlin/ as the deliverable.

The small local batch host was compiled to invoke the installed converter. Generated Java and Kotlin were not compiled or tested after the user changed the scope. Prior compilation findings are historical evidence in ../threadlocal-vineflower-config-01/, not a gate on viewing this candidate.

## How to read the diffs

Diffs are ordinary /usr/bin/diff -u complete-file comparisons and diff -ruN for the full tree. No package renaming, formatting normalization, semantic filtering, or selective hunk editing was used. Some existing Kotlin files combine several classes that bytecode/J2K emits separately; the manifest identifies those comparisons. The full-tree diff includes helper classes and filename/package differences.

For a compact starting point, compare Thread.kt: the candidate preserves 64-bit JVM long fields as Kotlin Long, while the existing port has Int fields. The corresponding original Rust Thread fields are usize. This is a concrete difference to inspect against the Rust source, not a verdict that the existing or generated file is automatically correct.

## Scope and remaining limitations

All four original Rust source files were compiler inputs under default features and a 64-bit target. This output contains the i32 and closure specializations exercised by the earlier harness. It does not reconstruct the fully generic source API; unused instantiations, nightly-only code, unit/doc tests and benchmarks are excluded. In particular, the emitted UncheckedResultExt interface is empty; generic helper bodies are not recovered as a general-purpose Kotlin interface.

The candidate retains JVM/Rust runtime calls, monomorphized helper names and known upstream decompilation issues (including some unresolved local/type/interface constructs). It depends on surrounding compiled runtime classes and is not a ready replacement for the Kotlin Multiplatform port. These limitations are retained for review rather than hidden by manual source changes.

The checkout was never modified. The snapshot is used so concurrent edits cannot change an already-recorded diff. No installation into threadlocal-kotlin, Gradle restart, CI, commits or publication occurred.

## Location correction

The candidate and cohesive review bundle now live at `threadlocal-kotlin/tmp/jvm-transpiled-candidate-01/`. All original files were SHA-256 checked before and after an in-volume rename. Code bodies, raw converter text, import metadata and original diffs are unchanged. `README.original-location.md` preserves the original README. `relocated-diffs/` repeats the same ordinary diff commands using the new paths; `diffs/` and `diff-manifest.json` retain the original comparison evidence and historical command paths. The source clone is `kotlinmania/rust_lang`, recorded in the source review. No builds, tests or integration were performed during relocation.
