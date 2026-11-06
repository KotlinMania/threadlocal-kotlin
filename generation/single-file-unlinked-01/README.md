# Single-file, unlinked JVM generation probe

**The unlinked single-file step works. Generic source recovery does not.** The unchanged `thread_local` 1.1.9 `src/unreachable.rs` was compiled as its own library crate with the existing JVM backend and cached dependency metadata. The compiler dependency file lists exactly that one Rust source file. No application harness, dependency rebuild, generated-program execution, or Java/Kotlin validation compilation was used.

The source SHA-256 is `f0c65f1b0516cc92fbd7df2c8c8edfdac5362377d27ae5b91a12204673e2fd73`. All original declarations and implementations are retained in [the input snapshot](original_unreachable_rmeta/unreachable.rs).

## Result

| Stage | Observed result |
|---|---|
| Rust emission | Exit 0; `--crate-type=rlib --emit=obj,metadata,dep-info` |
| Link guard | `-C linker=/usr/bin/false`; Rust compilation succeeds without an executable link |
| Before linking | 80 emitted class variants; 102,170-byte raw class bundle |
| Bundle-only assembly | 79 distinct class definitions after merging one duplicate class-name group |
| Source-owned output | 2 classes in `threadlocal_unreachable/` |
| Other generated definitions | 77 classes in core/runtime namespaces, including alignment and allocator support |
| Vineflower / NewJ2K | 2 Java files → 2 Kotlin files; no conversion failures or Java PSI syntax errors |
| Source completeness | Four Rust implementation bodies → zero recovered implementation bodies |

The resulting [UncheckedOptionExt.kt](candidate-kotlin/threadlocal_unreachable/UncheckedOptionExt.kt) has only an abstract `unchecked_unwrap_none` declaration. [UncheckedResultExt.kt](candidate-kotlin/threadlocal_unreachable/UncheckedResultExt.kt) is empty. Generic return types and all concrete implementation bodies are missing. These are diagnostic outputs, not replacements for a complete port.

## Inspectable comparisons

- [Previous generic Kotlin port versus UncheckedOptionExt](diffs/previous-port-vs-UncheckedOptionExt.diff).
- [Previous generic Kotlin port versus UncheckedResultExt](diffs/previous-port-vs-UncheckedResultExt.diff).
- [Current full-project JVM candidate versus this UncheckedResultExt](diffs/current-jvm-vs-UncheckedResultExt.diff).
- [Class signatures inspected with javap](javap-signatures.txt).
- [Every included and excluded class name](bundle-inventory.json).
- [Raw converter output](raw-converter/) and [import metadata](import-metadata/). Both import lists are empty, so the candidate is exactly the converter text.
- [Summary](summary.json), [compiler receipt](original_unreachable_rmeta/receipt.json), [compiler metrics](original_unreachable_rmeta/metrics/), [Vineflower receipt](vineflower-receipt.json), [successful J2K receipt](j2k-permitted-receipt.json), and [plain-diff commands](diff-manifest.json).

The complete-file diffs deliberately retain package differences and the mismatch between the old combined file and the two emitted interfaces. No code was reformatted, normalized, manually repaired, or silently treated as equivalent.

## What unlinked output changes

The raw class bundle is produced before the backend's link phase. The probe never passes cached dependency archives or a runtime JAR to an application linker. It therefore avoids packaging a whole executable and its linked payload.

To inspect the raw bundle using existing machinery, a separate call to the existing `java-linker` accepted **only that one bundle** and merged its class fragments into `bundle-only.jar`. This was a post-emission assembly step, not a claim that no linker executable was ever called. It supplied no dependency archives, runtime JAR, or entry point. The raw unlinked bundle is unchanged. Its exact hash and assembly command are in bundle-inventory.json.

The 77 core/runtime class definitions are already present before this assembly step. They are not payload introduced by linking the full project. For this probe, only the exact source namespace was sent to Vineflower/J2K; the other names remain explicitly inventoried. That selection controls which files become proposed Kotlin source, but is not proof that those references or helpers are unnecessary at runtime.

The earlier full-project JAR contained 15,166 classes, with 126 in the thread_local namespace. That used a different input scope and instantiated harness, so its size is not a controlled measurement of the benefit of unlinking this one file.

## Why the generic code disappears

The existing backend collects monomorphized functions in `src/lib.rs` (`collect_and_partition_mono_items`). Its `src/java_exports.rs` public-function selection rejects functions requiring monomorphization. Trait-interface selection also skips methods whose parameters or result retain an open JVM ABI type. These decisions happen before bytecode output, decompilation, and J2K.

Without concrete instantiations, the four generic method bodies in this file never become JVM methods. Forcing concrete instantiations would recover specializations, not the original generic source. Skipping the link phase cannot recover code that was not emitted.

This establishes a useful boundary for a file-scoped pipeline: keep one source input and explicit dependency context; emit an unlinked bundle; inventory source-owned and helper output separately; reject missing source bodies as incomplete translation. Complete generic transliteration needs access to a representation before monomorphization, or a source/AST route. No backend or direct-generator changes were made here.

## Repeating the Rust emission

From the repository root, choose a fresh run name:

```sh
python3 generation/single-file-unlinked-01/run_probe.py \
  tmp/thread_local-1.1.9/src/unreachable.rs \
  --name threadlocal_unreachable --run another_unreachable
```

The runner refuses to overwrite an existing run. Source snapshots, command lines, hashes, metrics and diagnostics go under this visible generation directory. Reproducible binary output and isolated IDE caches go under `build/translation-probes/single-file-unlinked-01/`. It reuses the existing backend/toolchain; it does not install or rebuild either. This proves the self-contained-file case. Arbitrary modules still require their real module context and dependency metadata.

The initial invocation used a cached `.rlib` containing only a metadata stub and failed. The successful invocation supplied the existing full `.rmeta`; the failure is preserved in original_unreachable/. Headless J2K initially failed before conversion because the sandbox blocked its private Unix-domain lock socket. The permitted rerun used the same isolated settings and existing converter host and completed. Process listing was denied, but no prior probe directories existed and the disconnected attempt had never started a probe.

The full 126-file candidate, its baselines, existing staged changes, atomics/FFI, build configuration and production source are unchanged. No generated Java or Kotlin was compiled, no behavior tests ran, and no commits, pushes, PRs, CI or publication occurred.
