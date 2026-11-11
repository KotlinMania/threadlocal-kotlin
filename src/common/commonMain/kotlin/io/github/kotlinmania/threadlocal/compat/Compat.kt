// Compat layer: minimal Rust primitives vendored into threadlocal-kotlin
// to avoid a circular dependency on rust-lang-kotlin.
// These are deliberately small — just enough to compile the atomics port.
package io.github.kotlinmania.threadlocal.compat

import kotlin.concurrent.atomics.AtomicReference

// ── Marker traits ──────────────────────────────────────────────

// Rust's `Sized` marker trait — all Kotlin types are sized at compile time.
public interface Sized

// Rust's `Copy` trait — marker for bitwise-copyable types.
// On JVM, value types (Int, Long, Float, Double, etc.) are implicitly copyable.
public interface Copy

// Rust's `AtomicPrimitive` — marker for types that can be modified atomically.
// Extends Sized + Copy as in the Rust source.
public interface AtomicPrimitive : Sized, Copy

// ── UnsafeCell ─────────────────────────────────────────────────

// Rust's std::cell::UnsafeCell permits interior mutability. This managed
// representation uses real sequentially consistent atomic storage because it
// also backs Atomic<T>. It provides stronger synchronization than Rust's plain
// UnsafeCell, and does not claim to expose a raw, layout-compatible address.
public class UnsafeCell<T>(value: T) {
    private val cell = AtomicReference(value)
    @PublishedApi
    internal var value: T
        get() = cell.load()
        set(newValue) { cell.store(newValue) }
    public fun get(): T = cell.load()
    public fun set(newValue: T) { cell.store(newValue) }
    public fun exchange(newValue: T): T = cell.exchange(newValue)
}

// ── CPointer ───────────────────────────────────────────────────

// C pointer type. On JVM, pointers are represented as Long (address).
// On Native, this would be kotlinx.cinterop.CPointer<T>.
// The compat layer uses a simple typealias so atomics code compiles.
public class CPointer<T>(public val address: Long) {
    public override fun equals(other: Any?): Boolean = other is CPointer<*> && address == other.address
    public override fun hashCode(): Int = address.hashCode()
    @Suppress("UNCHECKED_CAST")
    public fun <R> cast(): CPointer<R> = CPointer(address)

    public companion object {
        public fun <T> nullPointer(): CPointer<T>? = null
    }
}

// ── transmute ──────────────────────────────────────────────────

// Rust's std::mem::transmute — reinterpret the bits of one type as another.
// In Kotlin, this is an unchecked cast. The safety contract is the caller's
// responsibility (same as Rust's `unsafe`).
@Suppress("UNCHECKED_CAST")
public fun <T> transmute(value: Any?): T = value as T

// ── Atomic intrinsics ──────────────────────────────────────────

// Rust compiler intrinsics for atomic operations.
// Legacy raw-address entry points are not the managed atomic value APIs.
// A typed shared-memory bridge is still required before these can execute.
// Never silently accept a store to memory that this runtime cannot access.
public object intrinsics {
    public object atomicStore {
        public operator fun <T, O> invoke(dst: CPointer<T>, value: T): Unit =
            throw UnsupportedOperationException("raw atomicStore needs a typed shared-memory backend")
    }
    public object atomicLoad {
        public operator fun <T, O> invoke(dst: CPointer<T>): T = throw UnsupportedOperationException("atomicLoad intrinsic not directly callable")
    }
    public object atomicXchg {
        public operator fun <T, O> invoke(dst: CPointer<T>, value: T): T = throw UnsupportedOperationException("atomicXchg intrinsic not directly callable")
    }
    public object atomicAdd {
        public operator fun <T, O> invoke(dst: CPointer<T>, value: T): T = throw UnsupportedOperationException("atomicAdd intrinsic not directly callable")
    }
    public object atomicSub {
        public operator fun <T, O> invoke(dst: CPointer<T>, value: T): T = throw UnsupportedOperationException("atomicSub intrinsic not directly callable")
    }
    public object atomicCompareExchange {
        public operator fun <T, O> invoke(dst: CPointer<T>, expected: T, newValue: T): T = throw UnsupportedOperationException("atomicCompareExchange intrinsic not directly callable")
    }
    public object atomicCompareExchangeWeak {
        public operator fun <T, O> invoke(dst: CPointer<T>, expected: T, newValue: T): T = throw UnsupportedOperationException("atomicCompareExchangeWeak intrinsic not directly callable")
    }
}

// AtomicOrdering constants (Rust's `AtomicOrdering` intrinsic parameter)
public object AO {
    public const val Relaxed: Int = 0
    public const val Acquire: Int = 1
    public const val Release: Int = 2
    public const val AcqRel: Int = 3
    public const val SeqCst: Int = 4
}
