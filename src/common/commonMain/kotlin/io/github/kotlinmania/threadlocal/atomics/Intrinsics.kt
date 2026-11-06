// port-lint: source tmp/rust_core/sync/atomic.rs
package io.github.kotlinmania.threadlocal.atomics

// slice: source lines 3970-4339
import io.github.kotlinmania.threadlocal.compat.CPointer
import io.github.kotlinmania.threadlocal.compat.Copy
import io.github.kotlinmania.threadlocal.atomics.Ordering

// Simple result wrapper for compare-exchange (Rust Result<T, T>)
public data class AtomicResult<T>(val value: T, val success: Boolean) {
    public fun ok(): T? = if (success) value else null
    public fun err(): T? = if (!success) value else null
}

fun <T : Copy> atomicStore(dst: CPointer<T>, value: T, order: Ordering) {
    // Platform-specific implementation needed (JVM: VarHandle/Unsafe, Native: C atomics)
    throw UnsupportedOperationException("atomicStore: platform implementation required")
}

fun <T : Copy> atomicLoad(dst: CPointer<T>, order: Ordering): T {
    throw UnsupportedOperationException("atomicLoad: platform implementation required")
}

fun <T : Copy> atomicSwap(dst: CPointer<T>, value: T, order: Ordering): T {
    throw UnsupportedOperationException("atomicSwap: platform implementation required")
}

/**
 * Returns the previous value (like __syncFetchAndAdd).
 */
fun <T : Copy, U : Copy> atomicAdd(dst: CPointer<T>, value: U, order: Ordering): T {
    throw UnsupportedOperationException("atomicAdd: platform implementation required")
}

/**
 * Returns the previous value (like __syncFetchAndSub).
 */
fun <T : Copy, U : Copy> atomicSub(dst: CPointer<T>, value: U, order: Ordering): T {
    throw UnsupportedOperationException("atomicSub: platform implementation required")
}

/**
 * Publicly exposed for stdarch; nobody else should import this.
 */
fun <T : Copy> atomicCompareExchange(
    dst: CPointer<T>,
    old: T,
    new: T,
    success: Ordering,
    failure: Ordering,
): AtomicResult<T> {
    if (failure == Ordering.AcqRel) {
        throw IllegalStateException("there is no such thing as an acquire-release failure ordering")
    }
    if (failure == Ordering.Release) {
        throw IllegalStateException("there is no such thing as a release failure ordering")
    }
    throw UnsupportedOperationException("atomicCompareExchange: platform implementation required")
}

fun <T : Copy> atomicCompareExchangeWeak(
    dst: CPointer<T>,
    old: T,
    new: T,
    success: Ordering,
    failure: Ordering,
): AtomicResult<T> = atomicCompareExchange(dst, old, new, success, failure)

fun <T : Copy, U : Copy> atomicAnd(dst: CPointer<T>, value: U, order: Ordering): T {
    throw UnsupportedOperationException("atomicAnd: platform implementation required")
}

fun <T : Copy, U : Copy> atomicNand(dst: CPointer<T>, value: U, order: Ordering): T {
    throw UnsupportedOperationException("atomicNand: platform implementation required")
}

fun <T : Copy, U : Copy> atomicOr(dst: CPointer<T>, value: U, order: Ordering): T {
    throw UnsupportedOperationException("atomicOr: platform implementation required")
}

fun <T : Copy, U : Copy> atomicXor(dst: CPointer<T>, value: U, order: Ordering): T {
    throw UnsupportedOperationException("atomicXor: platform implementation required")
}

/**
 * Updates `*dst` to the max value of `val` and the old value (signed comparison)
 */
fun <T : Copy> atomicMax(dst: CPointer<T>, value: T, order: Ordering): T {
    throw UnsupportedOperationException("atomicMax: platform implementation required")
}

/**
 * Updates `*dst` to the min value of `val` and the old value (signed comparison)
 */
fun <T : Copy> atomicMin(dst: CPointer<T>, value: T, order: Ordering): T {
    throw UnsupportedOperationException("atomicMin: platform implementation required")
}

/**
 * Updates `*dst` to the max value of `val` and the old value (unsigned comparison)
 */
fun <T : Copy> atomicUmax(dst: CPointer<T>, value: T, order: Ordering): T {
    throw UnsupportedOperationException("atomicUmax: platform implementation required")
}

/**
 * Updates `*dst` to the min value of `val` and the old value (unsigned comparison)
 */
fun <T : Copy> atomicUmin(dst: CPointer<T>, value: T, order: Ordering): T {
    throw UnsupportedOperationException("atomicUmin: platform implementation required")
}

/**
 * An atomic fence.
 *
 * Fences create synchronization between themselves and atomic operations or fences in other
 * threads. It can be helpful to think of a fence as preventing the compiler and CPU from
 * reordering certain types of memory operations around it, but that is a simplified model which
 * fails to capture some of the nuances.
 *
 * There are 3 different ways to import an atomic fence:
 */
fun atomicFence(order: Ordering = Ordering.SeqCst) {
    throw UnsupportedOperationException("atomicFence: platform implementation required")
}
