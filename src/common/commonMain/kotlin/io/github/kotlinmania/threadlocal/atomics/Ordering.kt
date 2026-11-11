// port-lint: source tmp/rust_core/sync/atomic.rs
package io.github.kotlinmania.threadlocal.atomics

/**
 * Atomic memory orderings.
 *
 * Memory orderings specify the way atomic operations synchronize memory.
 * In its weakest form, [Ordering.Relaxed], only the memory directly
 * touched by the operation is synchronized. On the other hand, a
 * store-load pair of [Ordering.SeqCst] operations synchronize other
 * memory while additionally preserving a total order of such operations
 * across all threads.
 *
 * These orderings are the same as those of C++20 and C11
 * (`memory_order_relaxed`, `memory_order_consume`, `memory_order_acquire`,
 * `memory_order_release`, `memory_order_acq_rel`, `memory_order_seq_cst`),
 * which the C11 `<stdatomic.h>` operations used by this port implement.
 * Upstream marks the enumeration as extendable; a Kotlin enumeration is
 * closed, so new orderings can only arrive in a future source revision of
 * this port.
 */
public enum class Ordering {
    /**
     * No ordering constraints, only atomic operations.
     *
     * Corresponds to `memory_order_relaxed` in C++20.
     */
    Relaxed,

    /**
     * When coupled with a store, all previous operations become ordered
     * before any load of this value with [Acquire] (or stronger) ordering.
     * In particular, all previous writes become visible to all threads
     * that perform an [Acquire] (or stronger) load of this value.
     *
     * Notice that using this ordering for an operation that combines loads
     * and stores leads to a [Relaxed] load operation.
     *
     * This ordering is only applicable for operations that can perform a
     * store.
     *
     * Corresponds to `memory_order_release` in C++20.
     */
    Release,

    /**
     * When coupled with a load, if the loaded value was written by a store
     * operation with [Release] (or stronger) ordering, then all subsequent
     * operations become ordered after that store. In particular, all
     * subsequent loads will see data written before the store.
     *
     * Notice that using this ordering for an operation that combines loads
     * and stores leads to a [Relaxed] store operation.
     *
     * This ordering is only applicable for operations that can perform a
     * load.
     *
     * Corresponds to `memory_order_acquire` in C++20.
     */
    Acquire,

    /**
     * Has the effects of both [Acquire] and [Release] together: for loads
     * it uses [Acquire] ordering, for stores it uses [Release] ordering.
     *
     * Notice that in the case of a compare-and-swap, it is possible that
     * the operation ends up not performing any store and hence it has just
     * [Acquire] ordering. However, [AcqRel] will never perform [Relaxed]
     * accesses.
     *
     * This ordering is only applicable for operations that combine both
     * loads and stores.
     *
     * Corresponds to `memory_order_acq_rel` in C++20.
     */
    AcqRel,

    /**
     * Like [Acquire]/[Release]/[AcqRel] (for load, store, and
     * load-with-store operations, respectively) with the additional
     * guarantee that all threads see all sequentially consistent
     * operations in the same order.
     *
     * Corresponds to `memory_order_seq_cst` in C++20.
     */
    SeqCst,
}

/**
 * The failure ordering for a compare-and-swap is not allowed to be
 * [Ordering.Release] or [Ordering.AcqRel], so this picks the strongest
 * ordering that a failed comparison may use.
 */
internal fun strongestFailureOrdering(order: Ordering): Ordering =
    when (order) {
        Ordering.Release -> Ordering.Relaxed
        Ordering.Relaxed -> Ordering.Relaxed
        Ordering.SeqCst -> Ordering.SeqCst
        Ordering.Acquire -> Ordering.Acquire
        Ordering.AcqRel -> Ordering.Acquire
    }

// Rust core's atomic_load/atomic_store/compare_exchange validation remains
// observable even when the Kotlin backend uses stronger SeqCst operations.
internal fun checkAtomicLoadOrdering(order: Ordering) {
    when (order) {
        Ordering.Release -> error("there is no such thing as a release load")
        Ordering.AcqRel -> error("there is no such thing as an acquire-release load")
        else -> Unit
    }
}

internal fun checkAtomicStoreOrdering(order: Ordering) {
    when (order) {
        Ordering.Acquire -> error("there is no such thing as an acquire store")
        Ordering.AcqRel -> error("there is no such thing as an acquire-release store")
        else -> Unit
    }
}

internal fun checkAtomicFailureOrdering(order: Ordering) {
    when (order) {
        Ordering.Release -> error("there is no such thing as a release failure ordering")
        Ordering.AcqRel -> error("there is no such thing as an acquire-release failure ordering")
        else -> Unit
    }
}
