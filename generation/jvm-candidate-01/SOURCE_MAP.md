# Source file map

All four Rust source inputs remain inventoried. These are symbol/file correspondences, not complete generic or behavioral coverage. The old common sources combined types that the JVM route splits into wrappers and specialized function bodies.

| Rust input | Symbol | Preserved old file | Active generated file | Plain diff |
|---|---|---|---|---|
| thread_id.rs | Thread | [Thread.kt](previous-port/src/common/commonMain/kotlin/io/github/kotlinmania/threadlocal/Thread.kt) | [Thread.kt](../../src/jvm/jvmMain/kotlin/thread_local/thread_id/Thread.kt) | [Thread](diffs/Thread.diff) |
| lib.rs | RawIter | [RawIter.kt](previous-port/src/common/commonMain/kotlin/io/github/kotlinmania/threadlocal/RawIter.kt) | [RawIter.kt](../../src/jvm/jvmMain/kotlin/thread_local/RawIter.kt) | [RawIter](diffs/RawIter.diff) |
| lib.rs | ThreadLocal | [ThreadLocal.kt](previous-port/src/common/commonMain/kotlin/io/github/kotlinmania/threadlocal/ThreadLocal.kt) | [ThreadLocal_i32.kt](../../src/jvm/jvmMain/kotlin/thread_local/ThreadLocal_i32.kt) | [ThreadLocal](diffs/ThreadLocal.diff) |
| lib.rs | Iter | [ThreadLocal.kt](previous-port/src/common/commonMain/kotlin/io/github/kotlinmania/threadlocal/ThreadLocal.kt) | [Iter_i32.kt](../../src/jvm/jvmMain/kotlin/thread_local/Iter_i32.kt) | [Iter](diffs/Iter.diff) |
| lib.rs | IterMut | [ThreadLocal.kt](previous-port/src/common/commonMain/kotlin/io/github/kotlinmania/threadlocal/ThreadLocal.kt) | [IterMut_i32.kt](../../src/jvm/jvmMain/kotlin/thread_local/IterMut_i32.kt) | [IterMut](diffs/IterMut.diff) |
| lib.rs | IntoIter | [ThreadLocal.kt](previous-port/src/common/commonMain/kotlin/io/github/kotlinmania/threadlocal/ThreadLocal.kt) | [IntoIter_i32.kt](../../src/jvm/jvmMain/kotlin/thread_local/IntoIter_i32.kt) | [IntoIter](diffs/IntoIter.diff) |
| lib.rs | Entry | [ThreadLocal.kt](previous-port/src/common/commonMain/kotlin/io/github/kotlinmania/threadlocal/ThreadLocal.kt) | [Entry_i32.kt](../../src/jvm/jvmMain/kotlin/thread_local/Entry_i32.kt) | [Entry](diffs/Entry.diff) |
| cached.rs | CachedThreadLocal | [Cached.kt](previous-port/src/common/commonMain/kotlin/io/github/kotlinmania/threadlocal/Cached.kt) | [CachedThreadLocal_i32.kt](../../src/jvm/jvmMain/kotlin/thread_local/cached/CachedThreadLocal_i32.kt) | [CachedThreadLocal](diffs/CachedThreadLocal.diff) |
| cached.rs | CachedIterMut | [Cached.kt](previous-port/src/common/commonMain/kotlin/io/github/kotlinmania/threadlocal/Cached.kt) | [CachedIterMut_i32.kt](../../src/jvm/jvmMain/kotlin/thread_local/cached/CachedIterMut_i32.kt) | [CachedIterMut](diffs/CachedIterMut.diff) |
| cached.rs | CachedIntoIter | [Cached.kt](previous-port/src/common/commonMain/kotlin/io/github/kotlinmania/threadlocal/Cached.kt) | [CachedIntoIter_i32.kt](../../src/jvm/jvmMain/kotlin/thread_local/cached/CachedIntoIter_i32.kt) | [CachedIntoIter](diffs/CachedIntoIter.diff) |
| thread_id.rs | ThreadIdManager | [ThreadId.kt](previous-port/src/common/commonMain/kotlin/io/github/kotlinmania/threadlocal/internal/ThreadId.kt) | [ThreadIdManager.kt](../../src/jvm/jvmMain/kotlin/thread_local/thread_id/ThreadIdManager.kt) | [ThreadIdManager](diffs/ThreadIdManager.diff) |
| thread_id.rs | ThreadIdFunctions | [ThreadId.kt](previous-port/src/common/commonMain/kotlin/io/github/kotlinmania/threadlocal/internal/ThreadId.kt) | [_rj_c_7468726561645f6964.kt](../../src/jvm/jvmMain/kotlin/thread_local/_rj_c_7468726561645f6964.kt) | [ThreadIdFunctions](diffs/ThreadIdFunctions.diff) |
| unreachable.rs | UncheckedResultExt | [Unreachable.kt](previous-port/src/common/commonMain/kotlin/io/github/kotlinmania/threadlocal/Unreachable.kt) | [UncheckedResultExt.kt](../../src/jvm/jvmMain/kotlin/thread_local/unreachable/UncheckedResultExt.kt) | [UncheckedResultExt](diffs/UncheckedResultExt.diff) |

Additional source-to-body anchors:

- `lib.rs:489–509` IntoIter: active `IntoIter_i32.kt` → `mono/Mono_660.kt` → `mono/Mono_0b7.kt:43–92`. The latter clears presence, gets the UnsafeCell storage, creates uninitialized storage, replaces the old storage and assumes the old value initialized.
- `lib.rs:118–126` Entry destructor: `Entry_i32.kt` → `mono/Mono_397.kt`. The i32 specialization has no nontrivial payload destructor.
- `lib.rs:393–419` mutable traversal: `RawIter.kt` → `mono/Mono_7c6.kt`; visible type inconsistencies are recorded in FINDINGS.md.
- `thread_id.rs:147–158` stable ThreadGuard destructor: `thread_id/ThreadGuard.kt` → `_rj_c_7468726561645f6964.kt:601–688`. TLS clear and manager free calls survive structurally; execution is unverified.
- `thread_id.rs:68–81` bucket arithmetic: `thread_id/Thread.kt` → `_rj_c_7468726561645f6964.kt:363–442`.
- `cached.rs` wrapper bodies delegate through separate mono helpers. `unreachable.rs` contributes only an empty general interface plus selected specialized call paths; the four generic helper bodies are not reconstructed.

Retained old helpers/platform glue/tests: Pointer.kt, internal/MinHeap.kt, internal/CommonThreadLocal.kt, internal/Symbol.kt, platform CommonThreadLocal actuals, all tests, atomics and FFI. No mapped replacement for that whole surface was established, so those files were not deleted. Call sites that still import the removed common API remain unresolved. No caller rewrite, build configuration change or compile was attempted.
