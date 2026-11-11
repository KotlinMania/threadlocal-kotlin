# TLS Primitive Mapping — CommonThreadLocal get/set/remove

**Card:** t_cf695bcd  
**Session:** local-1b298a7722d0ffff0bd0cd8e98b669c858a175f2eb758143ac4111955e972d41  
**Date:** 2026-11-05  
**Scope:** Trace ONE thread-local storage primitive from original Rust through compat layer; identify faithful replacement for JVM/Android `CommonThreadLocal.kt`'s JDK `ThreadLocal` inheritance.  
**Constraints:** No production edits, builds, commits, dependency changes. Evidence documentation only.

---

## 1. Rust Source Provenance

**Crate:** `thread_local` version 1.1.9  
**Source path:** `threadlocal-kotlin/tmp/thread_local-1.1.9/src/`  
**Files:**
- `lib.rs` (683 lines) — `ThreadLocal<T>` public type, bucket array, `get`/`get_or`/`insert`
- `thread_id.rs` (210 lines) — `ThreadIdManager`, `Thread` struct, `thread_local!` usage
- `cached.rs` (161 lines) — `CachedThreadLocal<T>` variant
- `unreachable.rs` (57 lines) — `UncheckedResultExt` helper

**Cargo.toml dependencies:**
```toml
[dependencies.cfg-if]
version = "1.0.0"
```
Only `cfg-if`. No `libc`, no `std`-external crates. The crate is `#![no_std]`-compatible (uses `std` for `thread_local!`, `Mutex`, `BinaryHeap`).

---

## 2. OS TLS Primitive Trace

### 2.1 Rust thread_local crate data flow

```
ThreadLocal<T>::get()                           [lib.rs:184-186]
  → thread_id::get()                            [lib.rs:185]
    → THREAD.with(|thread| ...)                 [thread_id.rs:97-105]  (stable path)
      → thread_local! { static THREAD: ... }    [thread_id.rs:70]
        → Rust std::thread_local! macro
          → OS TLS: pthread_key_create +         [POSIX: std/sys/pal/unix/thread_local.rs]
                    pthread_getspecific +        [POSIX]
                    pthread_setspecific +        [POSIX]
                    pthread_key_delete           [POSIX]
          → OR OS TLS: TlsAlloc +               [Windows: std/sys/pal/windows/thread_local.rs]
                       TlsGetValue +             [Windows]
                       TlsSetValue +             [Windows]
                       TlsFree                   [Windows]
```

### 2.2 What CommonThreadLocal maps to

`CommonThreadLocal` in the Kotlin port is the **`thread_local!` macro equivalent** — the OS TLS slot that stores the current thread's `Thread` record (an ID allocated by `ThreadIdManager`). It does NOT store user values; user values live in the `ThreadLocal<T>` bucket array indexed by thread ID.

**Rust `thread_id.rs` stable path (lines 70-105):**
```rust
thread_local! { static THREAD: Cell<Option<Thread>> = const { Cell::new(None) }; }
thread_local! { static THREAD_GUARD: ThreadGuard = const { ThreadGuard { id: Cell::new(0) } }; }
```

`THREAD` stores the current thread's `Thread` struct (or `None` if not yet allocated). `THREAD_GUARD` holds a copy of the thread ID and frees it via `Drop` on thread exit.

### 2.3 Contract from Rust source

| Requirement | Rust source | Line(s) |
|---|---|---|
| Per-thread isolation | `thread_local!` ensures each OS thread sees its own `THREAD` value | thread_id.rs:70 |
| Unset state | `Cell::new(None)` — `get()` returns `None` before first allocation | thread_id.rs:70 |
| get() | `THREAD.with(\|t\| t.get())` — returns `Option<Thread>` | thread_id.rs:97 |
| set() | `thread.set(Some(new))` — stores `Thread` in the cell | thread_id.rs:103 |
| remove/unset | `thread.set(None)` in `ThreadGuard::drop` | thread_id.rs:53 |
| Thread exit cleanup | `ThreadGuard::drop` calls `THREAD_ID_MANAGER.lock().free(self.id.get())` | thread_id.rs:54-55 |
| ID reuse | `ThreadIdManager::free()` pushes freed IDs to a `BinaryHeap<Reverse<usize>>` for reuse | thread_id.rs:27-33 |
| Value lifetime | "Per-thread objects are not destroyed when a thread exits" — `ThreadLocal<T>` owns values, not the TLS slot | lib.rs:15-16 |
| OS threads, not coroutines | `thread_local!` is keyed to OS threads, not async contexts | Rust std semantics |
| Destructor | `ThreadGuard::drop` is the TLS destructor; runs on thread exit via `thread_local!` destructor mechanism | thread_id.rs:47-55 |

---

## 3. Existing Kotlin Actuals — Current State

### 3.1 Structural bugs introduced in d7cb28f

**BUG 1: `expect` declaration deleted from commonMain.**

The `expect` was at `src/common/commonMain/kotlin/io/github/kotlinmania/threadlocal/internal/CommonThreadLocal.kt` and was deleted in commit `d7cb28f`. Original content (recovered from `d7cb28f~1`):

```kotlin
internal expect class CommonThreadLocal(
    name: Symbol,
) {
    fun get(): Thread?
    fun set(value: Thread?)
}
internal expect fun commonThreadLocal(name: Symbol): CommonThreadLocal
```

All six `actual` declarations are now dangling — they have no `expect` to actualize. This must be restored before any compilation can succeed.

**BUG 2: Duplicate actual for JVM/Android targets.**

Two `actual` files exist for the same `expect`:
- `src/common/jvmAndAndroidMain/kotlin/.../CommonThreadLocal.kt` — created in `d7cb28f` (my commit)
- `src/android/jvm/androidMain/kotlin/.../CommonThreadLocal.kt` — created in `e8e821c` (pre-existing)

Since `jvmAndAndroidMain` is a parent source set of `androidMain`, the `android` target sees both actuals, creating a duplicate actual declaration conflict.

### 3.2 Current actuals by platform

| Platform | Source set | File | Mechanism | Java-free? |
|---|---|---|---|---|
| Native (POSIX) | `nativeMain` | `internal/CommonThreadLocal.kt` | `@kotlin.native.concurrent.ThreadLocal` on private object | ✅ (compiler-managed) |
| JS | `jsMain` | `internal/CommonThreadLocal.kt` | Global `MutableMap` (single-threaded) | ✅ |
| WasmJs | `wasmJsMain` | `internal/CommonThreadLocal.kt` | Global `MutableMap` (single-threaded) | ✅ |
| WasmWasi | `wasmWasiMain` | `internal/CommonThreadLocal.kt` | Global `MutableMap` (single-threaded) | ✅ |
| JVM/Android | `jvmAndAndroidMain` | `internal/CommonThreadLocal.kt` | `java.lang.ThreadLocal<Thread?>` via Kotlin default import | ❌ **Java** |
| Android (dup) | `androidMain` | `internal/CommonThreadLocal.kt` | `java.lang.ThreadLocal<Thread>` via Kotlin default import | ❌ **Java** |

### 3.3 Why moving to jvmAndAndroidMain does NOT eliminate Java

The current `jvmAndAndroidMain` actual contains:
```kotlin
private val backing = object : ThreadLocal<Thread?>() {
    override fun initialValue(): Thread? = null
}
```

`ThreadLocal` here resolves to `java.lang.ThreadLocal` through Kotlin/JVM's default imports. No `import java.lang.ThreadLocal` statement appears, but the compiled bytecode references `java/lang/ThreadLocal` directly. **Removing the import statement or moving the file to a different source set does not change the bytecode dependency.** This is Java, not Kotlin.

---

## 4. Existing Ported Crate APIs (Concrete Signatures)

### 4.1 libc-kotlin (0.1.13, local Maven)

**C wrapper (`libc_wrapper.c`) — POSIX path:**
```c
// line 1875
int libc_pthread_setspecific(uint64_t key, const void* value) {
    return pthread_setspecific((pthread_key_t)key, value);
}
// line 1876
void* libc_pthread_getspecific(uint64_t key) {
    return (void*)pthread_getspecific((pthread_key_t)key);
}
```

**C wrapper — Windows path:**
```c
// line 1919-1920
void* libc_pthread_getspecific(uint64_t key) {
    return TlsGetValue((DWORD)key);
}
// line 1923-1924
int libc_pthread_setspecific(uint64_t key, const void* value) {
    return TlsSetValue((DWORD)key, (LPVOID)value) ? 0 : -1;
}
```

**Kotlin commonMain expect declarations:**
```kotlin
// POSIX (unix):
expect fun pthreadKeyCreate(key: Int?, dtor: ((COpaquePointer?) -> Unit)?): Int
expect fun pthreadKeyDelete(key: Int): Int

// Fuchsia/teeos/wasi (UInt key):
expect fun pthreadKeyCreate(key: UInt?, dtor: ((COpaquePointer?) -> Unit)?): Int
expect fun pthreadKeyDelete(key: UInt): Int

// VxWorks (ULong key):
expect fun pthreadKeyCreate(key: ULong?, dtor: ((COpaquePointer?) -> Unit)?): Int
expect fun pthreadKeyDelete(key: ULong): Int
```

**ALL native actuals throw `UnsupportedOperationException`.** The C wrapper does NOT include `pthread_key_create` or `pthread_key_delete` — only `pthread_getspecific` and `pthread_setspecific`.

**libc-kotlin has NO JVM source set** (only `jvmTest` for testing). There is no JVM actual for any libc function.

### 4.2 windows-sys-kotlin

Exists as a sibling project. TLS API search timed out — evidence gap: need separately scoped check for `TlsAlloc`/`TlsFree`/`FlsAlloc`/`FlsFree` declarations in windows-sys-kotlin.

### 4.3 threadlocal-kotlin C wrapper (atomic_wrapper.h)

Designed for three channels (comment in header):
> "One surface consumed by three channels: the Kotlin/Native cinterop definition, the JVM JNI shared library, and the Node N-API addon."

Currently provides C11 atomic operations only (`km_atomic_*`). No TLS functions.

**`jvmFfiEnabled` flag** in `build.gradle.kts:133`:
```kotlin
val jvmFfiEnabled = boolProperty("project.ffi.jvm")
```

When enabled, builds a JNI shared library from the C wrapper. This is the existing FFI channel for JVM/Android.

### 4.4 chrono-kotlin (0.2.0), rand-kotlin (0.2.0), envie-kotlin (0.1.1)

Not relevant to TLS primitive. Listed for completeness — these are already integrated into rust-lang-kotlin runtime, not threadlocal-kotlin.

---

## 5. Platform Gap Analysis

| Platform | OS TLS primitive | Ported crate coverage | Gap |
|---|---|---|---|
| **POSIX Native** (Apple, Linux, Android Native) | `pthread_key_create` / `pthread_getspecific` / `pthread_setspecific` / `pthread_key_delete` | libc-kotlin has `pthreadKeyCreate`/`pthreadKeyDelete` as expect/actual but ALL actuals throw. C wrapper has `libc_pthread_getspecific`/`libc_pthread_setspecific` but NOT `pthread_key_create`/`pthread_key_delete`. | **C wrapper gap**: add `pthread_key_create` + `pthread_key_delete` to `libc_wrapper.c`/`.h`. Then fill native actuals. |
| **Windows Native** (Mingw) | `TlsAlloc` / `TlsGetValue` / `TlsSetValue` / `TlsFree` | libc-kotlin C wrapper has `TlsGetValue`/`TlsSetValue` (via `libc_pthread_getspecific`/`libc_pthread_setspecific` Windows path) but NOT `TlsAlloc`/`TlsFree`. | **C wrapper gap**: add `TlsAlloc` + `TlsFree` to `libc_wrapper.c` Windows path. |
| **JVM/Android** | `pthread_key_create` etc. via JNI, OR `java.lang.ThreadLocal` | libc-kotlin has NO JVM source set. threadlocal-kotlin has `jvmFfiEnabled` + `atomic_wrapper.h` JNI channel. | **JNI channel gap**: extend `atomic_wrapper.h`/`.c` with TLS functions (`km_tls_create`/`km_tls_get`/`km_tls_set`/`km_tls_delete`), build as JNI shared library, call from `jvmAndAndroidMain` actual. No libc-kotlin dependency needed — threadlocal-kotlin vendors its own C wrapper. |
| **JS** | N/A (single-threaded) | Global map (already implemented) | **No gap** |
| **WasmJs** | N/A (single-threaded) | Global map (already implemented) | **No gap** |
| **WasmWasi** | N/A (single-threaded) | Global map (already implemented) | **No gap** |

---

## 6. Minimal Faithful Replacement Design (Proposal Only)

### 6.1 Backend boundary

The `CommonThreadLocal` `expect`/`actual` mechanism IS the backend boundary. The commonMain `expect` declares the contract; each platform `actual` provides the OS-specific implementation. No pure common Kotlin can supply OS TLS without a concrete backend.

### 6.2 JVM/Android replacement path (without java.lang.ThreadLocal)

**Step 1: Extend `atomic_wrapper.h` with TLS functions**

```c
// POSIX:
int  km_tls_create(int* key, void (*dtor)(void*));
void* km_tls_get(int key);
int  km_tls_set(int key, void* value);
int  km_tls_delete(int key);

// Windows:
int  km_tls_create(int* key, void (*dtor)(void*));
void* km_tls_get(int key);
int  km_tls_set(int key, void* value);
int  km_tls_delete(int key);
```

POSIX implementation: wraps `pthread_key_create`/`pthread_getspecific`/`pthread_setspecific`/`pthread_key_delete`.  
Windows implementation: wraps `TlsAlloc`/`TlsGetValue`/`TlsSetValue`/`TlsFree`.

**Step 2: Build JNI shared library** (existing `jvmFfiEnabled` channel)

The threadlocal-kotlin build already has the JNI build pipeline for `atomic_wrapper.h`. Extending it with TLS functions follows the same pattern.

**Step 3: JVM/Android actual calls JNI**

```kotlin
// jvmAndAndroidMain — CommonThreadLocal.kt (PROPOSED, not implemented)
internal actual class CommonThreadLocal actual constructor(
    name: Symbol,
) {
    private val key: Int = kmTlsCreate(null)  // no destructor — ThreadLocal<T> owns values

    actual fun get(): Thread? = kmTlsGet(key)?.let { 
        @Suppress("UNCHECKED_CAST")
        it as? Thread 
    }

    actual fun set(value: Thread?) {
        if (value == null) kmTlsSet(key, null)
        else kmTlsSet(key, value)
    }

    protected void finalize() { kmTlsDelete(key) }
}
```

**Key design decisions:**
- **No destructor**: The Rust `thread_local!` crate uses `ThreadGuard::drop` to free thread IDs, but the TLS slot itself does not carry a destructor for the `Thread` value. `ThreadLocal<T>` owns user values; the TLS slot only stores the thread ID. (lib.rs:15-16)
- **Value lifetime**: Values persist in `ThreadLocal<T>` buckets until the `ThreadLocal<T>` is dropped. Thread exit does NOT destroy values.
- **ID reuse**: Thread IDs are recycled by `ThreadIdManager.free()` (thread_id.rs:27-33). The TLS slot is set to `None` on thread exit by `ThreadGuard::drop` (thread_id.rs:53).

**Step 4: Restore `expect` declaration in commonMain** (fix structural bug from d7cb28f)

**Step 5: Remove duplicate actual** from either `jvmAndAndroidMain` or `androidMain`

### 6.3 No dependency changes required

This design uses only:
- The threadlocal-kotlin project's own C wrapper (`atomic_wrapper.h`) — already present
- The existing `jvmFfiEnabled` JNI build pipeline — already present
- The existing `expect`/`actual` mechanism — already present (minus the deleted `expect`)

No `rust-lang-kotlin` dependency. No `libc-kotlin` dependency. No circular dependency. No new external dependencies.

---

## 7. Focused Regression Proposal (Proposal Only)

### 7.1 Two-thread isolation test

```
Given: CommonThreadLocal with key K
When: Thread A calls set(Thread(id=0))
And:  Thread B calls set(Thread(id=1))
Then: Thread A's get() returns Thread(id=0)
And:  Thread B's get() returns Thread(id=1)
And:  Neither thread observes the other's value
```

### 7.2 Set/remove behavior test

```
Given: CommonThreadLocal with key K, initially unset
When: get() is called
Then: returns null (unset state)

When: set(Thread(id=42)) is called
And:  get() is called
Then: returns Thread(id=42)

When: set(null) is called (remove)
And:  get() is called
Then: returns null
```

### 7.3 Lifetime expectations

```
Given: ThreadLocal<RefCell<u32>> with values in Thread A and Thread B
When: Thread A exits
Then: Thread A's TLS slot is cleared (ThreadGuard::drop runs)
And:  Thread A's thread ID is freed to ThreadIdManager for reuse
But:  Thread A's value in ThreadLocal<T> is NOT destroyed
And:  iter_mut() on ThreadLocal<T> still yields Thread A's value
     (until ThreadLocal<T> itself is dropped)
```

### 7.4 Platform-specific test constraints

- **JVM/Android**: Spawn two real OS threads via `Thread { }.start()` / `thread { }`. Use `CountDownLatch` for synchronization. Verify per-thread isolation.
- **Native**: Use `kotlin.native.concurrent.Worker` or `NewWorker`. Verify per-worker isolation (Kotlin/Native workers are OS threads).
- **JS/Wasm**: Single-threaded — isolation test collapses to sequential set/get on the same thread. Verify the global map stores and retrieves correctly.

---

## 8. Evidence Gaps

1. **windows-sys-kotlin TLS API**: Search timed out. Need separately scoped check for `TlsAlloc`/`TlsFree`/`FlsAlloc`/`FlsFree` declarations.
2. **kexe retained output for thread_local**: kexe successfully translated `cached.rs` (134 lines, 18 items) and `thread_id.rs` (98 lines, 12 items) earlier in this session. Output retained at `/tmp/cached.rs.kt` and `/tmp/thread_id.rs.kt`. These outputs reference `org.rustlang.core.*` types (Rust core types), not Java types. However, `lib.rs` could not be translated (kexe rejects module root files).
3. **Structural bugs**: The deleted `expect` and duplicate `androidMain` actual are documented above but NOT fixed (no production edits authorized by this task).
4. **libc-kotlin C wrapper `pthread_key_create`**: Confirmed absent from `libc_wrapper.c`. The `pthreadKeyCreate` expect/actual declarations exist but all actuals throw `UnsupportedOperationException`. This is a known gap in libc-kotlin, not a threadlocal-kotlin issue.

---

## 9. Summary

The faithful replacement for `java.lang.ThreadLocal` in the JVM/Android `CommonThreadLocal` actual is **JNI to C `pthread_key_create`/`pthread_getspecific`/`pthread_setspecific`/`pthread_key_delete`** (or `TlsAlloc`/`TlsGetValue`/`TlsSetValue`/`TlsFree` on Windows). This maps directly to the OS TLS primitives that Rust's `thread_local!` macro uses internally.

The existing `atomic_wrapper.h` C wrapper and `jvmFfiEnabled` JNI build pipeline in threadlocal-kotlin provide the infrastructure. The gap is: (a) adding TLS functions to the C wrapper, (b) restoring the deleted `expect` declaration, (c) removing the duplicate `androidMain` actual, and (d) rewriting the `jvmAndAndroidMain` actual to call JNI instead of extending `java.lang.ThreadLocal`.

No `rust-lang-kotlin` dependency, no `libc-kotlin` dependency, no circular dependency, no new external dependencies required. The threadlocal-kotlin project vendors its own C wrapper and JNI bridge.

**Counts 1,247 (rust-lang-kotlin runtime) and 5,092 (threadlocal-kotlin) are filtered claims from prior builds, not passing receipts. No builds were run in this task.**
