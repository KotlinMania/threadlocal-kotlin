// port-lint: source tmp/rust_core/sync/atomic.rs
package io.github.kotlinmania.threadlocal.atomics

// slice: source lines 3970-4339

    // // even without panics, this helps for Miri backtraces
fun atomicStore<T: Copy>(dst: CPointer<T>, val: T, order: Ordering) {
    // SAFETY: the caller must uphold the safety contract for `atomicStore`.
    run {
        when order {
            Relaxed -> intrinsics.atomicStore.<T, { AO.Relaxed }>(dst, val),
            Release -> intrinsics.atomicStore.<T, { AO.Release }>(dst, val),
            SeqCst -> intrinsics.atomicStore.<T, { AO.SeqCst }>(dst, val),
            Acquire -> throw IllegalStateException("there is no such thing as an acquire store")
            AcqRel -> throw IllegalStateException("there is no such thing as an acquire-release store")
        }
    }
}

    // // even without panics, this helps for Miri backtraces
fun atomicLoad<T: Copy>(dst: CPointer<T>, order: Ordering): T {
    // SAFETY: the caller must uphold the safety contract for `atomicLoad`.
    run {
        when order {
            Relaxed -> intrinsics.atomicLoad.<T, { AO.Relaxed }>(dst),
            Acquire -> intrinsics.atomicLoad.<T, { AO.Acquire }>(dst),
            SeqCst -> intrinsics.atomicLoad.<T, { AO.SeqCst }>(dst),
            Release -> throw IllegalStateException("there is no such thing as a release load")
            AcqRel -> throw IllegalStateException("there is no such thing as an acquire-release load")
        }
    }
}

    // // even without panics, this helps for Miri backtraces
fun atomicSwap<T: Copy>(dst: CPointer<T>, val: T, order: Ordering): T {
    // SAFETY: the caller must uphold the safety contract for `atomicSwap`.
    run {
        when order {
            Relaxed -> intrinsics.atomicXchg.<T, { AO.Relaxed }>(dst, val),
            Acquire -> intrinsics.atomicXchg.<T, { AO.Acquire }>(dst, val),
            Release -> intrinsics.atomicXchg.<T, { AO.Release }>(dst, val),
            AcqRel -> intrinsics.atomicXchg.<T, { AO.AcqRel }>(dst, val),
            SeqCst -> intrinsics.atomicXchg.<T, { AO.SeqCst }>(dst, val),
        }
    }
}

/**
 * Returns the previous value (like __syncFetchAndAdd).
 */
    // // even without panics, this helps for Miri backtraces
fun atomicAdd<T: Copy, U: Copy>(dst: CPointer<T>, val: U, order: Ordering): T {
    // SAFETY: the caller must uphold the safety contract for `atomicAdd`.
    run {
        when order {
            Relaxed -> intrinsics.atomicXadd.<T, U, { AO.Relaxed }>(dst, val),
            Acquire -> intrinsics.atomicXadd.<T, U, { AO.Acquire }>(dst, val),
            Release -> intrinsics.atomicXadd.<T, U, { AO.Release }>(dst, val),
            AcqRel -> intrinsics.atomicXadd.<T, U, { AO.AcqRel }>(dst, val),
            SeqCst -> intrinsics.atomicXadd.<T, U, { AO.SeqCst }>(dst, val),
        }
    }
}

/**
 * Returns the previous value (like __syncFetchAndSub).
 */
    // // even without panics, this helps for Miri backtraces
fun atomicSub<T: Copy, U: Copy>(dst: CPointer<T>, val: U, order: Ordering): T {
    // SAFETY: the caller must uphold the safety contract for `atomicSub`.
    run {
        when order {
            Relaxed -> intrinsics.atomicXsub.<T, U, { AO.Relaxed }>(dst, val),
            Acquire -> intrinsics.atomicXsub.<T, U, { AO.Acquire }>(dst, val),
            Release -> intrinsics.atomicXsub.<T, U, { AO.Release }>(dst, val),
            AcqRel -> intrinsics.atomicXsub.<T, U, { AO.AcqRel }>(dst, val),
            SeqCst -> intrinsics.atomicXsub.<T, U, { AO.SeqCst }>(dst, val),
        }
    }
}

/**
 * Publicly exposed for stdarch; nobody else should import this.
 */
    // // even without panics, this helps for Miri backtraces
fun atomicCompareExchange<T: Copy>(
    val dst: CPointer<T>,
    val old: T,
    val new: T,
    val success: Ordering,
    val failure: Ordering,
): Result<T, T> {
    // SAFETY: the caller must uphold the safety contract for `atomicCompareExchange`.
    val (val, ok) = run {
        when (success, failure) {
            (Relaxed, Relaxed) -> {
                intrinsics.atomicCxchg.<T, { AO.Relaxed }, { AO.Relaxed }>(dst, old, new)
            }
            (Relaxed, Acquire) -> {
                intrinsics.atomicCxchg.<T, { AO.Relaxed }, { AO.Acquire }>(dst, old, new)
            }
            (Relaxed, SeqCst) -> {
                intrinsics.atomicCxchg.<T, { AO.Relaxed }, { AO.SeqCst }>(dst, old, new)
            }
            (Acquire, Relaxed) -> {
                intrinsics.atomicCxchg.<T, { AO.Acquire }, { AO.Relaxed }>(dst, old, new)
            }
            (Acquire, Acquire) -> {
                intrinsics.atomicCxchg.<T, { AO.Acquire }, { AO.Acquire }>(dst, old, new)
            }
            (Acquire, SeqCst) -> {
                intrinsics.atomicCxchg.<T, { AO.Acquire }, { AO.SeqCst }>(dst, old, new)
            }
            (Release, Relaxed) -> {
                intrinsics.atomicCxchg.<T, { AO.Release }, { AO.Relaxed }>(dst, old, new)
            }
            (Release, Acquire) -> {
                intrinsics.atomicCxchg.<T, { AO.Release }, { AO.Acquire }>(dst, old, new)
            }
            (Release, SeqCst) -> {
                intrinsics.atomicCxchg.<T, { AO.Release }, { AO.SeqCst }>(dst, old, new)
            }
            (AcqRel, Relaxed) -> {
                intrinsics.atomicCxchg.<T, { AO.AcqRel }, { AO.Relaxed }>(dst, old, new)
            }
            (AcqRel, Acquire) -> {
                intrinsics.atomicCxchg.<T, { AO.AcqRel }, { AO.Acquire }>(dst, old, new)
            }
            (AcqRel, SeqCst) -> {
                intrinsics.atomicCxchg.<T, { AO.AcqRel }, { AO.SeqCst }>(dst, old, new)
            }
            (SeqCst, Relaxed) -> {
                intrinsics.atomicCxchg.<T, { AO.SeqCst }, { AO.Relaxed }>(dst, old, new)
            }
            (SeqCst, Acquire) -> {
                intrinsics.atomicCxchg.<T, { AO.SeqCst }, { AO.Acquire }>(dst, old, new)
            }
            (SeqCst, SeqCst) -> {
                intrinsics.atomicCxchg.<T, { AO.SeqCst }, { AO.SeqCst }>(dst, old, new)
            }
            (_, AcqRel) -> throw IllegalStateException("there is no such thing as an acquire-release failure ordering")
            (_, Release) -> throw IllegalStateException("there is no such thing as a release failure ordering")
        }
    };
    if ok { Ok(val) } else { Err(val) }
}

    // // even without panics, this helps for Miri backtraces
fun atomicCompareExchangeWeak<T: Copy>(
    val dst: CPointer<T>,
    val old: T,
    val new: T,
    val success: Ordering,
    val failure: Ordering,
): Result<T, T> {
    // SAFETY: the caller must uphold the safety contract for `atomicCompareExchangeWeak`.
    val (val, ok) = run {
        when (success, failure) {
            (Relaxed, Relaxed) -> {
                intrinsics.atomicCxchgweak.<T, { AO.Relaxed }, { AO.Relaxed }>(dst, old, new)
            }
            (Relaxed, Acquire) -> {
                intrinsics.atomicCxchgweak.<T, { AO.Relaxed }, { AO.Acquire }>(dst, old, new)
            }
            (Relaxed, SeqCst) -> {
                intrinsics.atomicCxchgweak.<T, { AO.Relaxed }, { AO.SeqCst }>(dst, old, new)
            }
            (Acquire, Relaxed) -> {
                intrinsics.atomicCxchgweak.<T, { AO.Acquire }, { AO.Relaxed }>(dst, old, new)
            }
            (Acquire, Acquire) -> {
                intrinsics.atomicCxchgweak.<T, { AO.Acquire }, { AO.Acquire }>(dst, old, new)
            }
            (Acquire, SeqCst) -> {
                intrinsics.atomicCxchgweak.<T, { AO.Acquire }, { AO.SeqCst }>(dst, old, new)
            }
            (Release, Relaxed) -> {
                intrinsics.atomicCxchgweak.<T, { AO.Release }, { AO.Relaxed }>(dst, old, new)
            }
            (Release, Acquire) -> {
                intrinsics.atomicCxchgweak.<T, { AO.Release }, { AO.Acquire }>(dst, old, new)
            }
            (Release, SeqCst) -> {
                intrinsics.atomicCxchgweak.<T, { AO.Release }, { AO.SeqCst }>(dst, old, new)
            }
            (AcqRel, Relaxed) -> {
                intrinsics.atomicCxchgweak.<T, { AO.AcqRel }, { AO.Relaxed }>(dst, old, new)
            }
            (AcqRel, Acquire) -> {
                intrinsics.atomicCxchgweak.<T, { AO.AcqRel }, { AO.Acquire }>(dst, old, new)
            }
            (AcqRel, SeqCst) -> {
                intrinsics.atomicCxchgweak.<T, { AO.AcqRel }, { AO.SeqCst }>(dst, old, new)
            }
            (SeqCst, Relaxed) -> {
                intrinsics.atomicCxchgweak.<T, { AO.SeqCst }, { AO.Relaxed }>(dst, old, new)
            }
            (SeqCst, Acquire) -> {
                intrinsics.atomicCxchgweak.<T, { AO.SeqCst }, { AO.Acquire }>(dst, old, new)
            }
            (SeqCst, SeqCst) -> {
                intrinsics.atomicCxchgweak.<T, { AO.SeqCst }, { AO.SeqCst }>(dst, old, new)
            }
            (_, AcqRel) -> throw IllegalStateException("there is no such thing as an acquire-release failure ordering")
            (_, Release) -> throw IllegalStateException("there is no such thing as a release failure ordering")
        }
    };
    if ok { Ok(val) } else { Err(val) }
}

    // // even without panics, this helps for Miri backtraces
fun atomicAnd<T: Copy, U: Copy>(dst: CPointer<T>, val: U, order: Ordering): T {
    // SAFETY: the caller must uphold the safety contract for `atomicAnd`
    run {
        when order {
            Relaxed -> intrinsics.atomicAnd.<T, U, { AO.Relaxed }>(dst, val),
            Acquire -> intrinsics.atomicAnd.<T, U, { AO.Acquire }>(dst, val),
            Release -> intrinsics.atomicAnd.<T, U, { AO.Release }>(dst, val),
            AcqRel -> intrinsics.atomicAnd.<T, U, { AO.AcqRel }>(dst, val),
            SeqCst -> intrinsics.atomicAnd.<T, U, { AO.SeqCst }>(dst, val),
        }
    }
}

    // // even without panics, this helps for Miri backtraces
fun atomicNand<T: Copy, U: Copy>(dst: CPointer<T>, val: U, order: Ordering): T {
    // SAFETY: the caller must uphold the safety contract for `atomicNand`
    run {
        when order {
            Relaxed -> intrinsics.atomicNand.<T, U, { AO.Relaxed }>(dst, val),
            Acquire -> intrinsics.atomicNand.<T, U, { AO.Acquire }>(dst, val),
            Release -> intrinsics.atomicNand.<T, U, { AO.Release }>(dst, val),
            AcqRel -> intrinsics.atomicNand.<T, U, { AO.AcqRel }>(dst, val),
            SeqCst -> intrinsics.atomicNand.<T, U, { AO.SeqCst }>(dst, val),
        }
    }
}

    // // even without panics, this helps for Miri backtraces
fun atomicOr<T: Copy, U: Copy>(dst: CPointer<T>, val: U, order: Ordering): T {
    // SAFETY: the caller must uphold the safety contract for `atomicOr`
    run {
        when order {
            SeqCst -> intrinsics.atomicOr.<T, U, { AO.SeqCst }>(dst, val),
            Acquire -> intrinsics.atomicOr.<T, U, { AO.Acquire }>(dst, val),
            Release -> intrinsics.atomicOr.<T, U, { AO.Release }>(dst, val),
            AcqRel -> intrinsics.atomicOr.<T, U, { AO.AcqRel }>(dst, val),
            Relaxed -> intrinsics.atomicOr.<T, U, { AO.Relaxed }>(dst, val),
        }
    }
}

    // // even without panics, this helps for Miri backtraces
fun atomicXor<T: Copy, U: Copy>(dst: CPointer<T>, val: U, order: Ordering): T {
    // SAFETY: the caller must uphold the safety contract for `atomicXor`
    run {
        when order {
            SeqCst -> intrinsics.atomicXor.<T, U, { AO.SeqCst }>(dst, val),
            Acquire -> intrinsics.atomicXor.<T, U, { AO.Acquire }>(dst, val),
            Release -> intrinsics.atomicXor.<T, U, { AO.Release }>(dst, val),
            AcqRel -> intrinsics.atomicXor.<T, U, { AO.AcqRel }>(dst, val),
            Relaxed -> intrinsics.atomicXor.<T, U, { AO.Relaxed }>(dst, val),
        }
    }
}

/**
 * Updates `*dst` to the max value of `val` and the old value (signed comparison)
 */
    // // even without panics, this helps for Miri backtraces
fun atomicMax<T: Copy>(dst: CPointer<T>, val: T, order: Ordering): T {
    // SAFETY: the caller must uphold the safety contract for `atomicMax`
    run {
        when order {
            Relaxed -> intrinsics.atomicMax.<T, { AO.Relaxed }>(dst, val),
            Acquire -> intrinsics.atomicMax.<T, { AO.Acquire }>(dst, val),
            Release -> intrinsics.atomicMax.<T, { AO.Release }>(dst, val),
            AcqRel -> intrinsics.atomicMax.<T, { AO.AcqRel }>(dst, val),
            SeqCst -> intrinsics.atomicMax.<T, { AO.SeqCst }>(dst, val),
        }
    }
}

/**
 * Updates `*dst` to the min value of `val` and the old value (signed comparison)
 */
    // // even without panics, this helps for Miri backtraces
fun atomicMin<T: Copy>(dst: CPointer<T>, val: T, order: Ordering): T {
    // SAFETY: the caller must uphold the safety contract for `atomicMin`
    run {
        when order {
            Relaxed -> intrinsics.atomicMin.<T, { AO.Relaxed }>(dst, val),
            Acquire -> intrinsics.atomicMin.<T, { AO.Acquire }>(dst, val),
            Release -> intrinsics.atomicMin.<T, { AO.Release }>(dst, val),
            AcqRel -> intrinsics.atomicMin.<T, { AO.AcqRel }>(dst, val),
            SeqCst -> intrinsics.atomicMin.<T, { AO.SeqCst }>(dst, val),
        }
    }
}

/**
 * Updates `*dst` to the max value of `val` and the old value (unsigned comparison)
 */
    // // even without panics, this helps for Miri backtraces
fun atomicUmax<T: Copy>(dst: CPointer<T>, val: T, order: Ordering): T {
    // SAFETY: the caller must uphold the safety contract for `atomicUmax`
    run {
        when order {
            Relaxed -> intrinsics.atomicUmax.<T, { AO.Relaxed }>(dst, val),
            Acquire -> intrinsics.atomicUmax.<T, { AO.Acquire }>(dst, val),
            Release -> intrinsics.atomicUmax.<T, { AO.Release }>(dst, val),
            AcqRel -> intrinsics.atomicUmax.<T, { AO.AcqRel }>(dst, val),
            SeqCst -> intrinsics.atomicUmax.<T, { AO.SeqCst }>(dst, val),
        }
    }
}

/**
 * Updates `*dst` to the min value of `val` and the old value (unsigned comparison)
 */
    // // even without panics, this helps for Miri backtraces
fun atomicUmin<T: Copy>(dst: CPointer<T>, val: T, order: Ordering): T {
    // SAFETY: the caller must uphold the safety contract for `atomicUmin`
    run {
        when order {
            Relaxed -> intrinsics.atomicUmin.<T, { AO.Relaxed }>(dst, val),
            Acquire -> intrinsics.atomicUmin.<T, { AO.Acquire }>(dst, val),
            Release -> intrinsics.atomicUmin.<T, { AO.Release }>(dst, val),
            AcqRel -> intrinsics.atomicUmin.<T, { AO.AcqRel }>(dst, val),
            SeqCst -> intrinsics.atomicUmin.<T, { AO.SeqCst }>(dst, val),
        }
    }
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
 * 
 */
