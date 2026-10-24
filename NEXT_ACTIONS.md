# Immediate Actions - High-Value Files

Based on AST analysis, here are the concrete next steps.

## Summary

- **Files Present:** 1/1 (100.0%)
- **Function parity:** 8/49 matched (target 10) — 16.3%
- **Class/type parity:** 2/10 matched (target 2) — 20.0%
- **Combined symbol parity:** 10/59 matched (target 12) — 16.9%
- **Average inline-code cosine:** 0.00 (function body across 1 matched files)
- **Average documentation cosine:** 0.13 (doc text across 1 matched files)
- **Cheat-zeroed Files:** 1
- **Critical Issues:** 1 files with <0.60 function similarity

## Priority 1: Fix Incomplete High-Dependency Files

No incomplete high-dependency files detected.

## Priority 2: Port Missing High-Value Files

Critical missing files (>10 dependencies):

No missing high-value files detected.

## Detailed Work Items

Every matched file is listed below with function and type symbol parity.

### 1. atomic

- **Target:** `Atomic [ZERO] [PROVENANCE-FALLBACK]`
- **Similarity:** 0.00
- **Dependents:** 0
- **Priority Score:** 495910.0
- **Functions:** 8/49 matched (target 10)
- **Missing functions:** `from_ptr`, `get_mut`, `get_mut_slice`, `from_mut_slice`, `compare_exchange`, `compare_exchange_weak`, `fetch_and`, `fetch_nand`, `fetch_or`, `fetch_xor`, `fetch_not`, `as_ptr`, `fetch_update`, `try_update`, `update`, `null`, `fetch_ptr_add`, `fetch_ptr_sub`, `fetch_byte_add`, `fetch_byte_sub`, `from`, `strongest_failure_ordering`, `atomic_store`, `atomic_load`, `atomic_swap`, `atomic_add`, `atomic_sub`, `atomic_compare_exchange`, `atomic_compare_exchange_weak`, `atomic_and`, `atomic_nand`, `atomic_or`, `atomic_xor`, `atomic_max`, `atomic_min`, `atomic_umax`, `atomic_umin`, `fence`, `compiler_fence`, `fmt`, `spin_loop_hint`
- **Types:** 2/10 matched (target 2)
- **Missing types:** `Align1`, `Align2`, `Align4`, `Align8`, `Align16`, `AtomicPrimitive`, `Atomic`, `Ordering`
- **Provenance warning:** port-lint provenance header matched only by basename: `tmp/rust_core/sync/atomic.rs` vs expected `atomic.rs`
- **Provenance warning:** port-lint provenance header matched only by basename: `tmp/rust_core/sync/atomic.rs` vs expected `atomic.rs`
- **Provenance warning:** port-lint provenance header matched only by basename: `tmp/rust_core/sync/atomic.rs` vs expected `atomic.rs`
- **Provenance warning:** port-lint provenance header matched only by basename: `tmp/rust_core/sync/atomic.rs` vs expected `atomic.rs`
- **Provenance warning:** port-lint provenance header matched only by basename: `tmp/rust_core/sync/atomic.rs` vs expected `atomic.rs`
- **Provenance warning:** port-lint provenance header matched only by basename: `tmp/rust_core/sync/atomic.rs` vs expected `atomic.rs`
- **Provenance warning:** port-lint provenance header matched only by basename: `tmp/rust_core/sync/atomic.rs` vs expected `atomic.rs`
- **Provenance warning:** port-lint provenance header matched only by basename: `tmp/rust_core/sync/atomic.rs` vs expected `atomic.rs`
- **Provenance warning:** port-lint provenance header matched only by basename: `tmp/rust_core/sync/atomic.rs` vs expected `atomic.rs`
- **Proposed provenance header:** `// port-lint: source atomic.rs` (current: `// port-lint: source tmp/rust_core/sync/atomic.rs`)
- **Proposed provenance header:** `// port-lint: source atomic.rs` (current: `// port-lint: source tmp/rust_core/sync/atomic.rs`)
- **Proposed provenance header:** `// port-lint: source atomic.rs` (current: `// port-lint: source tmp/rust_core/sync/atomic.rs`)
- **Proposed provenance header:** `// port-lint: source atomic.rs` (current: `// port-lint: source tmp/rust_core/sync/atomic.rs`)
- **Proposed provenance header:** `// port-lint: source atomic.rs` (current: `// port-lint: source tmp/rust_core/sync/atomic.rs`)
- **Proposed provenance header:** `// port-lint: source atomic.rs` (current: `// port-lint: source tmp/rust_core/sync/atomic.rs`)
- **Proposed provenance header:** `// port-lint: source atomic.rs` (current: `// port-lint: source tmp/rust_core/sync/atomic.rs`)
- **Proposed provenance header:** `// port-lint: source atomic.rs` (current: `// port-lint: source tmp/rust_core/sync/atomic.rs`)
- **Proposed provenance header:** `// port-lint: source atomic.rs` (current: `// port-lint: source tmp/rust_core/sync/atomic.rs`)
- **Lint issues:** 9

## Success Criteria

For each file to be considered "complete":
- **Similarity ≥ 0.85** (Excellent threshold)
- All public APIs ported
- All tests ported
- Documentation ported
- port-lint header present

