// port-lint: source tmp/rust_core/sync/atomic.rs
package io.github.kotlinmania.threadlocal.atomics

import io.github.kotlinmania.threadlocal.compat.CPointer
import io.github.kotlinmania.threadlocal.compat.Copy
import io.github.kotlinmania.threadlocal.compat.transmute
import io.github.kotlinmania.threadlocal.compat.Sized
import io.github.kotlinmania.threadlocal.compat.AtomicPrimitive
import io.github.kotlinmania.threadlocal.compat.AO

// slice: source lines 398-408
//
// This list should only contain architectures which have word-sized atomic-or/
// atomic-and instructions but don't natively support byte-sized atomics.
val EMULATE_ATOMIC_BOOL: Boolean = false)


// slice: source lines 409-427
/**
 * A boolean type which can be safely shared between threads.
 * 
 * This type has the same size, alignment, and bit validity as a [`Boolean`].
 * 
 * **Note**: This type is only available on platforms that support atomic
 * loads and stores of `UByte`.
 */
typealias AtomicBool = Atomic<Boolean>

/**
 * Creates an `AtomicBool` initialized to `false`.
 */
    fun default(): AtomicBool {
        AtomicBool(false)
    }

// slice: source lines 528-539

/**
 * An [`AtomicBool`] initialized to `false`.
 */
val ATOMIC_BOOL_INIT: AtomicBool = AtomicBool(false)


// slice: source lines 540-1497
/**
 * Creates a new `AtomicBool`.
 * 
 * # Examples
 * 
 * ```
 * import std.sync.atomic.AtomicBool
 * 
 * val atomicTrue = AtomicBool(true)
 * val atomicFalse = AtomicBool(false)
 * ```
 */
    fun new(v: Boolean): AtomicBool {
        // SAFETY:
        // `Atomic<T>` is essentially a transparent wrapper around `T`.
        transmute(v)
    }

/**
 * Creates a new `AtomicBool` from a pointer.
 * 
 * # Examples
 * 
 * ```
 * import std.sync.atomic.{this, AtomicBool}
 * 
 * // Get a pointer to an allocated value
 * val ptr: CPointer<Boolean> = Box.intoRaw(Box(false))
 * 
 * assert(ptr.cast.<AtomicBool>().isAligned())
 * 
 * {
 *     // Create an atomic view of the allocated value
 *     val atomic = run { AtomicBool.fromPtr(ptr) }
 * 
 *     // Use `atomic` for atomic operations, possibly share it with other threads
 *     atomic.store(true, atomic.Ordering.Relaxed)
 * }
 * 
 * // It's ok to non-atomically access the value behind `ptr`,
 * // since the reference to the atomic ended its lifetime in the block above
 * assert(ptr ==  true)
 * 
 * // Deallocate the value
 * run { drop(Box.fromRaw(ptr)) }
 * ```
 * 
 * # Safety
 * 
 * * `ptr` must be aligned to `alignOf.<AtomicBool>()` (note that this is always true, since
 *   `alignOf.<AtomicBool>() == 1`).
 * * `ptr` must be [valid] for both reads and writes for the whole lifetime .
 * * You must adhere to the [Memory model for atomic accesses]. In particular, it is not
 *   allowed to mix conflicting atomic and non-atomic accesses, or atomic accesses of different
 *   sizes, without synchronization.
 * 
 * [valid]: crate.ptr#safety
 * [Memory model for atomic accesses]: this#memory-model-for-atomic-accesses
 */
    fun fromPtr(ptr: CPointer<Boolean>):  AtomicBool {
        // SAFETY: guaranteed by the caller
        ptr.cast<kotlin.Any>()
    }

/**
 * Returns a mutable reference to the underlying [`Boolean`].
 * 
 * This is safe because the mutable reference guarantees that no other threads are
 * concurrently accessing the atomic data.
 * 
 * # Examples
 * 
 * ```
 * import std.sync.atomic.{AtomicBool, Ordering}
 * 
 * var someBool = AtomicBool(true)
 * assert(*someBool.getMut() ==  true)
 * *someBool.getMut() = false
 * assert(someBool.load(Ordering.SeqCst) ==  false)
 * ```
 */
    fun getMut(this): Boolean {
        // SAFETY: the mutable reference guarantees unique ownership.
        this
    }

/**
 * Gets atomic access to a `Boolean`.
 * 
 * # Examples
 * 
 * ```
 * import std.sync.atomic.{AtomicBool, Ordering}
 * 
 * var someBool = true
 * val a = AtomicBool.fromMut(someBool)
 * a.store(false, Ordering.Relaxed)
 * assert(someBool ==  false)
 * ```
 */
    fun fromMut(v: Boolean): AtomicBool {
        // SAFETY: the mutable reference guarantees unique ownership, and
        // alignment of both `Boolean` and `AtomicBool` is 1.
        transmute(v)
    }

/**
 * Gets non-atomic access to a `[AtomicBool]` slice.
 * 
 * This is safe because the mutable reference guarantees that no other threads are
 * concurrently accessing the atomic data.
 * 
 * # Examples
 * 
 * ```ignore-wasm
 * import std.sync.atomic.{AtomicBool, Ordering}
 * 
 * var someBools = Array<const { AtomicBool(false) }>
 * 
 * val view: Array<Boolean> = AtomicBool.getMutSlice(someBools)
 * assert(view ==  Array<false>)
 * view[..5].copyFromSlice(Array<true>)
 * 
 * std.thread.scope(|s| {
 *     for t in someBools[..5] {
 *         s.spawn(move || assert(t.load(Ordering.Relaxed) ==  true))
 *     }
 * 
 *     for f in someBools[5..] {
 *         s.spawn(move || assert(f.load(Ordering.Relaxed) ==  false))
 *     }
 * })
 * ```
 */
    fun getMutSlice(this: Array<AtomicBool>): Array<Boolean> {
        // SAFETY: the mutable reference guarantees unique ownership.
        run { *(this as CPointer<Array<AtomicBool>> as CPointer<Array<Boolean>>) }
    }

/**
 * Gets atomic access to a `[Boolean]` slice.
 * 
 * # Examples
 * 
 * ```rust,ignore-wasm
 * import std.sync.atomic.{AtomicBool, Ordering}
 * 
 * var someBools = Array<false>
 * val a = *AtomicBool.fromMutSlice(someBools)
 * std.thread.scope(|s| {
 *     for i in 0..a.len() {
 *         s.spawn(move || a[i].store(true, Ordering.Relaxed))
 *     }
 * })
 * assert(someBools ==  Array<true>)
 * ```
 */
    fun fromMutSlice(v: Array<Boolean>): Array<AtomicBool> {
        // SAFETY: the mutable reference guarantees unique ownership, and
        // alignment of both `Boolean` and `AtomicBool` is 1.
        run { *(v as CPointer<Array<Boolean>> as CPointer<Array<AtomicBool>>) }
    }

/**
 * Consumes the atomic and returns the contained value.
 * 
 * This is safe because passing `this` by value guarantees that no other threads are
 * concurrently accessing the atomic data.
 * 
 * # Examples
 * 
 * ```
 * import std.sync.atomic.AtomicBool
 * 
 * val someBool = AtomicBool(true)
 * assert(someBool.intoInner() ==  true)
 * ```
 */
    fun intoInner(this): Boolean {
        // SAFETY:
        // * `Atomic<T>` is essentially a transparent wrapper around `T`.
        // * all operations on `Atomic<Boolean>` ensure that `T.Storage` remains
        //   a valid `Boolean`.
        transmute(this)
    }

/**
 * Loads a value from the Boolean.
 * 
 * `load` takes an [`Ordering`] argument which describes the memory ordering
 * of this operation. Possible values are [`SeqCst`], [`Acquire`] and [`Relaxed`].
 * 
 * # Panics
 * 
 * Panics if `order` is [`Release`] or [`AcqRel`].
 * 
 * # Examples
 * 
 * ```
 * import std.sync.atomic.{AtomicBool, Ordering}
 * 
 * val someBool = AtomicBool(true)
 * 
 * assert(someBool.load(Ordering.Relaxed) ==  true)
 * ```
 */
    // // even without panics, this helps for Miri backtraces
    fun load(order: Ordering): Boolean {
        // SAFETY: any data races are prevented by atomic intrinsics and the raw
        // pointer passed in is valid because we got it from a reference.
        run { atomicLoad(this.v.get().cast.<UByte>(), order) != 0 }
    }

/**
 * Stores a value into the Boolean.
 * 
 * `store` takes an [`Ordering`] argument which describes the memory ordering
 * of this operation. Possible values are [`SeqCst`], [`Release`] and [`Relaxed`].
 * 
 * # Panics
 * 
 * Panics if `order` is [`Acquire`] or [`AcqRel`].
 * 
 * # Examples
 * 
 * ```
 * import std.sync.atomic.{AtomicBool, Ordering}
 * 
 * val someBool = AtomicBool(true)
 * 
 * someBool.store(false, Ordering.Relaxed)
 * assert(someBool.load(Ordering.Relaxed) ==  false)
 * ```
 */
    // // even without panics, this helps for Miri backtraces
    fun store(val: Boolean, order: Ordering) {
        // SAFETY: any data races are prevented by atomic intrinsics and the raw
        // pointer passed in is valid because we got it from a reference.
        run {
            atomicStore(this.v.get().cast.<UByte>(), val as UByte, order)
        }
    }

/**
 * Stores a value into the Boolean, returning the previous value.
 * 
 * `swap` takes an [`Ordering`] argument which describes the memory ordering
 * of this operation. All ordering modes are possible. Note that using
 * [`Acquire`] makes the store part of this operation [`Relaxed`], and
 * using [`Release`] makes the load part [`Relaxed`].
 * 
 * **Note:** This method is only available on platforms that support atomic
 * operations on `UByte`.
 * 
 * # Examples
 * 
 * ```
 * import std.sync.atomic.{AtomicBool, Ordering}
 * 
 * val someBool = AtomicBool(true)
 * 
 * assert(someBool.swap(false, Ordering.Relaxed) ==  true)
 * assert(someBool.load(Ordering.Relaxed) ==  false)
 * ```
 */
    // // even without panics, this helps for Miri backtraces
    fun swap(val: Boolean, order: Ordering): Boolean {
        if EMULATE_ATOMIC_BOOL {
            if val { this.fetchOr(true, order) } else { this.fetchAnd(false, order) }
        } else {
            // SAFETY: data races are prevented by atomic intrinsics.
            run { atomicSwap(this.v.get().cast.<UByte>(), val as UByte, order) != 0 }
        }
    }

/**
 * Stores a value into the [`Boolean`] if the current value is the same as the `current` value.
 * 
 * The return value is always the previous value. If it is equal to `current`, then the value
 * was updated.
 * 
 * `compareAndSwap` also takes an [`Ordering`] argument which describes the memory
 * ordering of this operation. Notice that even when using [`AcqRel`], the operation
 * might fail and hence just perform an `Acquire` load, but not have `Release` semantics.
 * Using [`Acquire`] makes the store part of this operation [`Relaxed`] if it
 * happens, and using [`Release`] makes the load part [`Relaxed`].
 * 
 * **Note:** This method is only available on platforms that support atomic
 * operations on `UByte`.
 * 
 * # Migrating to `compareExchange` and `compareExchangeWeak`
 * 
 * `compareAndSwap` is equivalent to `compareExchange` with the following mapping for
 * memory orderings:
 * 
 * Original | Success | Failure
 * -------- | ------- | -------
 * Relaxed  | Relaxed | Relaxed
 * Acquire  | Acquire | Acquire
 * Release  | Release | Relaxed
 * AcqRel   | AcqRel  | Acquire
 * SeqCst   | SeqCst  | SeqCst
 * 
 * `compareAndSwap` and `compareExchange` also differ in their return type. You can use
 * `compareExchange(...).unwrapOrElse({ x -> x })` to recover the behavior of `compareAndSwap`,
 * but in most cases it is more idiomatic to check whether the return value is `Ok` or `Err`
 * rather than to infer success vs failure based on the value that was read.
 * 
 * During migration, consider whether it makes sense to import `compareExchangeWeak` instead.
 * `compareExchangeWeak` is allowed to fail spuriously even when the comparison succeeds,
 * which allows the compiler to generate better assembly code when the compare and swap
 * is used in a loop.
 * 
 * # Examples
 * 
 * ```
 * import std.sync.atomic.{AtomicBool, Ordering}
 * 
 * val someBool = AtomicBool(true)
 * 
 * assert(someBool.compareAndSwap(true, false, Ordering.Relaxed) ==  true)
 * assert(someBool.load(Ordering.Relaxed) ==  false)
 * 
 * assert(someBool.compareAndSwap(true, true, Ordering.Relaxed) ==  false)
 * assert(someBool.load(Ordering.Relaxed) ==  false)
 * ```
 */
    // // even without panics, this helps for Miri backtraces
    fun compareAndSwap(current: Boolean, new: Boolean, order: Ordering): Boolean {
        when this.compareExchange(current, new, order, strongestFailureOrdering(order)) {
            is Ok(x) -> x
            is Err(x) -> x
        }
    }

/**
 * Stores a value into the [`Boolean`] if the current value is the same as the `current` value.
 * 
 * The return value is a result indicating whether the new value was written and containing
 * the previous value. On success this value is guaranteed to be equal to `current`.
 * 
 * `compareExchange` takes two [`Ordering`] arguments to describe the memory
 * ordering of this operation. `success` describes the required ordering for the
 * read-modify-write operation that takes place if the comparison with `current` succeeds.
 * `failure` describes the required ordering for the load operation that takes place when
 * the comparison fails. Using [`Acquire`] as success ordering makes the store part
 * of this operation [`Relaxed`], and using [`Release`] makes the successful load
 * [`Relaxed`]. The failure ordering can only be [`SeqCst`], [`Acquire`] or [`Relaxed`].
 * 
 * **Note:** This method is only available on platforms that support atomic
 * operations on `UByte`.
 * 
 * # Examples
 * 
 * ```
 * import std.sync.atomic.{AtomicBool, Ordering}
 * 
 * val someBool = AtomicBool(true)
 * 
 * assertEq!(someBool.compareExchange(true,
 *                                       false,
 *                                       Ordering.Acquire,
 *                                       Ordering.Relaxed),
 *            Ok(true))
 * assert(someBool.load(Ordering.Relaxed) ==  false)
 * 
 * assertEq!(someBool.compareExchange(true, true,
 *                                       Ordering.SeqCst,
 *                                       Ordering.Acquire),
 *            Err(false))
 * assert(someBool.load(Ordering.Relaxed) ==  false)
 * ```
 * 
 * # Considerations
 * 
 * `compareExchange` is a [compare-and-swap operation] and thus exhibits the usual downsides
 * of CAS operations. In particular, a load of the value followed by a successful
 * `compareExchange` with the previous load *does not ensure* that other threads have not
 * changed the value in the interim. This is usually important when the *equality* check in
 * the `compareExchange` is being used to check the *identity* of a value, but equality
 * does not necessarily imply identity. In this case, `compareExchange` can lead to the
 * [ABA problem].
 * 
 * [ABA Problem]: https://en.wikipedia.org/wiki/ABA_problem
 * [compare-and-swap operation]: https://en.wikipedia.org/wiki/Compare-and-swap
 */
    // // even without panics, this helps for Miri backtraces
    fun compareExchange(
        this,
        current: Boolean,
        new: Boolean,
        success: Ordering,
        failure: Ordering,
    ): Result<Boolean, Boolean> {
        if EMULATE_ATOMIC_BOOL {
            // Pick the strongest ordering from success and failure.
            val order = when (success, failure) {
                (SeqCst, _) -> SeqCst
                (_, SeqCst) -> SeqCst
                (AcqRel, _) -> AcqRel
                (_, AcqRel) -> {
                    throw IllegalStateException("there is no such thing as an acquire-release failure ordering")
                }
                (Release, Acquire) -> AcqRel
                (Acquire, _) -> Acquire
                (_, Acquire) -> Acquire
                (Release, Relaxed) -> Release
                (_, Release) -> throw IllegalStateException("there is no such thing as a release failure ordering")
                (Relaxed, Relaxed) -> Relaxed
            }
            val old = if current == new {
                // This is a no-op, but we still need to perform the operation
                // for memory ordering reasons.
                this.fetchOr(false, order)
            } else {
                // This sets the value to the new one and returns the old one.
                this.swap(new, order)
            }
            if old == current { Ok(old) } else { Err(old) }
        } else {
            // SAFETY: data races are prevented by atomic intrinsics.
            when run {
                atomicCompareExchange(
                    this.v.get().cast.<UByte>(),
                    current as UByte,
                    new as UByte,
                    success,
                    failure,
                )
            } {
                is Ok(x) -> Ok(x != 0)
                is Err(x) -> Err(x != 0)
            }
        }
    }

/**
 * Stores a value into the [`Boolean`] if the current value is the same as the `current` value.
 * 
 * Unlike [`AtomicBool.compareExchange`], this function is allowed to spuriously fail even when the
 * comparison succeeds, which can result in more efficient code on some platforms. The
 * return value is a result indicating whether the new value was written and containing the
 * previous value.
 * 
 * `compareExchangeWeak` takes two [`Ordering`] arguments to describe the memory
 * ordering of this operation. `success` describes the required ordering for the
 * read-modify-write operation that takes place if the comparison with `current` succeeds.
 * `failure` describes the required ordering for the load operation that takes place when
 * the comparison fails. Using [`Acquire`] as success ordering makes the store part
 * of this operation [`Relaxed`], and using [`Release`] makes the successful load
 * [`Relaxed`]. The failure ordering can only be [`SeqCst`], [`Acquire`] or [`Relaxed`].
 * 
 * **Note:** This method is only available on platforms that support atomic
 * operations on `UByte`.
 * 
 * # Examples
 * 
 * ```
 * import std.sync.atomic.{AtomicBool, Ordering}
 * 
 * val val = AtomicBool(false)
 * 
 * val new = true
 * var old = val.load(Ordering.Relaxed)
 * while (true) {
 *     when val.compareExchangeWeak(old, new, Ordering.SeqCst, Ordering.Relaxed) {
 *         is Ok(_) -> break
 *         is Err(x) -> old = x
 *     }
 * }
 * ```
 * 
 * # Considerations
 * 
 * `compareExchange` is a [compare-and-swap operation] and thus exhibits the usual downsides
 * of CAS operations. In particular, a load of the value followed by a successful
 * `compareExchange` with the previous load *does not ensure* that other threads have not
 * changed the value in the interim. This is usually important when the *equality* check in
 * the `compareExchange` is being used to check the *identity* of a value, but equality
 * does not necessarily imply identity. In this case, `compareExchange` can lead to the
 * [ABA problem].
 * 
 * [ABA Problem]: https://en.wikipedia.org/wiki/ABA_problem
 * [compare-and-swap operation]: https://en.wikipedia.org/wiki/Compare-and-swap
 */
    // // even without panics, this helps for Miri backtraces
    fun compareExchangeWeak(
        this,
        current: Boolean,
        new: Boolean,
        success: Ordering,
        failure: Ordering,
    ): Result<Boolean, Boolean> {
        if EMULATE_ATOMIC_BOOL {
            return this.compareExchange(current, new, success, failure)
        }

        // SAFETY: data races are prevented by atomic intrinsics.
        when run {
            atomicCompareExchangeWeak(
                this.v.get().cast.<UByte>(),
                current as UByte,
                new as UByte,
                success,
                failure,
            )
        } {
            is Ok(x) -> Ok(x != 0)
            is Err(x) -> Err(x != 0)
        }
    }

/**
 * Logical "and" with a boolean value.
 * 
 * Performs a logical "and" operation on the current value and the argument `val`, and sets
 * the new value to the result.
 * 
 * Returns the previous value.
 * 
 * `fetchAnd` takes an [`Ordering`] argument which describes the memory ordering
 * of this operation. All ordering modes are possible. Note that using
 * [`Acquire`] makes the store part of this operation [`Relaxed`], and
 * using [`Release`] makes the load part [`Relaxed`].
 * 
 * **Note:** This method is only available on platforms that support atomic
 * operations on `UByte`.
 * 
 * # Examples
 * 
 * ```
 * import std.sync.atomic.{AtomicBool, Ordering}
 * 
 * val foo = AtomicBool(true)
 * assert(foo.fetchAnd(false, Ordering.SeqCst) ==  true)
 * assert(foo.load(Ordering.SeqCst) ==  false)
 * 
 * val foo = AtomicBool(true)
 * assert(foo.fetchAnd(true, Ordering.SeqCst) ==  true)
 * assert(foo.load(Ordering.SeqCst) ==  true)
 * 
 * val foo = AtomicBool(false)
 * assert(foo.fetchAnd(false, Ordering.SeqCst) ==  false)
 * assert(foo.load(Ordering.SeqCst) ==  false)
 * ```
 */
    // // even without panics, this helps for Miri backtraces
    fun fetchAnd(val: Boolean, order: Ordering): Boolean {
        // SAFETY: data races are prevented by atomic intrinsics.
        run { atomicAnd(this.v.get().cast.<UByte>(), val as UByte, order) != 0 }
    }

/**
 * Logical "nand" with a boolean value.
 * 
 * Performs a logical "nand" operation on the current value and the argument `val`, and sets
 * the new value to the result.
 * 
 * Returns the previous value.
 * 
 * `fetchNand` takes an [`Ordering`] argument which describes the memory ordering
 * of this operation. All ordering modes are possible. Note that using
 * [`Acquire`] makes the store part of this operation [`Relaxed`], and
 * using [`Release`] makes the load part [`Relaxed`].
 * 
 * **Note:** This method is only available on platforms that support atomic
 * operations on `UByte`.
 * 
 * # Examples
 * 
 * ```
 * import std.sync.atomic.{AtomicBool, Ordering}
 * 
 * val foo = AtomicBool(true)
 * assert(foo.fetchNand(false, Ordering.SeqCst) ==  true)
 * assert(foo.load(Ordering.SeqCst) ==  true)
 * 
 * val foo = AtomicBool(true)
 * assert(foo.fetchNand(true, Ordering.SeqCst) ==  true)
 * assert(foo.load(Ordering.SeqCst) as ULong ==  0)
 * assert(foo.load(Ordering.SeqCst) ==  false)
 * 
 * val foo = AtomicBool(false)
 * assert(foo.fetchNand(false, Ordering.SeqCst) ==  false)
 * assert(foo.load(Ordering.SeqCst) ==  true)
 * ```
 */
    // // even without panics, this helps for Miri backtraces
    fun fetchNand(val: Boolean, order: Ordering): Boolean {
        // We can't import atomicNand here because it can result in a Boolean with
        // an invalid value. This happens because the atomic operation is done
        // with an 8-bit integer internally, which would set the upper 7 bits.
        // So we just import fetchXor or swap instead.
        if val {
            // !(x  true) == !x
            // We must invert the Boolean.
            this.fetchXor(true, order)
        } else {
            // !(x  false) == true
            // We must set the Boolean to true.
            this.swap(true, order)
        }
    }

/**
 * Logical "or" with a boolean value.
 * 
 * Performs a logical "or" operation on the current value and the argument `val`, and sets the
 * new value to the result.
 * 
 * Returns the previous value.
 * 
 * `fetchOr` takes an [`Ordering`] argument which describes the memory ordering
 * of this operation. All ordering modes are possible. Note that using
 * [`Acquire`] makes the store part of this operation [`Relaxed`], and
 * using [`Release`] makes the load part [`Relaxed`].
 * 
 * **Note:** This method is only available on platforms that support atomic
 * operations on `UByte`.
 * 
 * # Examples
 * 
 * ```
 * import std.sync.atomic.{AtomicBool, Ordering}
 * 
 * val foo = AtomicBool(true)
 * assert(foo.fetchOr(false, Ordering.SeqCst) ==  true)
 * assert(foo.load(Ordering.SeqCst) ==  true)
 * 
 * val foo = AtomicBool(false)
 * assert(foo.fetchOr(true, Ordering.SeqCst) ==  false)
 * assert(foo.load(Ordering.SeqCst) ==  true)
 * 
 * val foo = AtomicBool(false)
 * assert(foo.fetchOr(false, Ordering.SeqCst) ==  false)
 * assert(foo.load(Ordering.SeqCst) ==  false)
 * ```
 */
    // // even without panics, this helps for Miri backtraces
    fun fetchOr(val: Boolean, order: Ordering): Boolean {
        // SAFETY: data races are prevented by atomic intrinsics.
        run { atomicOr(this.v.get().cast.<UByte>(), val as UByte, order) != 0 }
    }

/**
 * Logical "xor" with a boolean value.
 * 
 * Performs a logical "xor" operation on the current value and the argument `val`, and sets
 * the new value to the result.
 * 
 * Returns the previous value.
 * 
 * `fetchXor` takes an [`Ordering`] argument which describes the memory ordering
 * of this operation. All ordering modes are possible. Note that using
 * [`Acquire`] makes the store part of this operation [`Relaxed`], and
 * using [`Release`] makes the load part [`Relaxed`].
 * 
 * **Note:** This method is only available on platforms that support atomic
 * operations on `UByte`.
 * 
 * # Examples
 * 
 * ```
 * import std.sync.atomic.{AtomicBool, Ordering}
 * 
 * val foo = AtomicBool(true)
 * assert(foo.fetchXor(false, Ordering.SeqCst) ==  true)
 * assert(foo.load(Ordering.SeqCst) ==  true)
 * 
 * val foo = AtomicBool(true)
 * assert(foo.fetchXor(true, Ordering.SeqCst) ==  true)
 * assert(foo.load(Ordering.SeqCst) ==  false)
 * 
 * val foo = AtomicBool(false)
 * assert(foo.fetchXor(false, Ordering.SeqCst) ==  false)
 * assert(foo.load(Ordering.SeqCst) ==  false)
 * ```
 */
    // // even without panics, this helps for Miri backtraces
    fun fetchXor(val: Boolean, order: Ordering): Boolean {
        // SAFETY: data races are prevented by atomic intrinsics.
        run { atomicXor(this.v.get().cast.<UByte>(), val as UByte, order) != 0 }
    }

/**
 * Logical "not" with a boolean value.
 * 
 * Performs a logical "not" operation on the current value, and sets
 * the new value to the result.
 * 
 * Returns the previous value.
 * 
 * `fetchNot` takes an [`Ordering`] argument which describes the memory ordering
 * of this operation. All ordering modes are possible. Note that using
 * [`Acquire`] makes the store part of this operation [`Relaxed`], and
 * using [`Release`] makes the load part [`Relaxed`].
 * 
 * **Note:** This method is only available on platforms that support atomic
 * operations on `UByte`.
 * 
 * # Examples
 * 
 * ```
 * import std.sync.atomic.{AtomicBool, Ordering}
 * 
 * val foo = AtomicBool(true)
 * assert(foo.fetchNot(Ordering.SeqCst) ==  true)
 * assert(foo.load(Ordering.SeqCst) ==  false)
 * 
 * val foo = AtomicBool(false)
 * assert(foo.fetchNot(Ordering.SeqCst) ==  false)
 * assert(foo.load(Ordering.SeqCst) ==  true)
 * ```
 */
    // // even without panics, this helps for Miri backtraces
    fun fetchNot(order: Ordering): Boolean {
        this.fetchXor(true, order)
    }

/**
 * Returns a mutable pointer to the underlying [`Boolean`].
 * 
 * Doing non-atomic reads and writes on the resulting boolean can be a data race.
 * This method is mostly useful for FFI, where the function signature may use
 * `CPointer<Boolean>` instead of `AtomicBool`.
 * 
 * Returning an `*mut` pointer from a shared reference to this atomic is safe because the
 * atomic types work with interior mutability. All modifications of an atomic change the value
 * through a shared reference, and can do so safely as long as they import atomic operations. Any
 * import of the returned raw pointer requires an `unsafe` block and still has to uphold the
 * requirements of the [memory model].
 * 
 * # Examples
 * 
 * ```ignore (extern-declaration)
 * # fun main() {
 * import std.sync.atomic.AtomicBool
 * 
 * extern "C" {
 *     fun myAtomicOp(arg: CPointer<Boolean>)
 * }
 * 
 * var atomic = AtomicBool(true)
 * run {
 *     myAtomicOp(atomic.asPtr())
 * }
 * # }
 * ```
 * 
 * [memory model]: this#memory-model-for-atomic-accesses
 */
    fun asPtr(): CPointer<Boolean> {
        this.v.get().cast()
    }

/**
 * An alias for [`AtomicBool.tryUpdate`].
 */
    // // even without panics, this helps for Miri backtraces
    fun fetchUpdate<F>(
        this,
        setOrder: Ordering,
        fetchOrder: Ordering,
        f: F,
    ): Result<Boolean, Boolean>
    where
        F: FnMut(Boolean): Boolean?,
    {
        this.tryUpdate(setOrder, fetchOrder, f)
    }

/**
 * Fetches the value, and applies a function to it that returns an optional
 * new value. Returns a `Result` of `Ok(previousValue)` if the function
 * returned `_`, else `Err(previousValue)`.
 * 
 * See also: [`update`](`AtomicBool.update`).
 * 
 * Note: This may call the function multiple times if the value has been
 * changed from other threads in the meantime, as long as the function
 * returns `_`, but the function will have been applied only once to
 * the stored value.
 * 
 * `tryUpdate` takes two [`Ordering`] arguments to describe the memory
 * ordering of this operation. The first describes the required ordering for
 * when the operation finally succeeds while the second describes the
 * required ordering for loads. These correspond to the success and failure
 * orderings of [`AtomicBool.compareExchange`] respectively.
 * 
 * Using [`Acquire`] as success ordering makes the store part of this
 * operation [`Relaxed`], and using [`Release`] makes the final successful
 * load [`Relaxed`]. The (failed) load ordering can only be [`SeqCst`],
 * [`Acquire`] or [`Relaxed`].
 * 
 * **Note:** This method is only available on platforms that support atomic
 * operations on `UByte`.
 * 
 * # Considerations
 * 
 * This method is not magic; it is not provided by the hardware, and does not act like a
 * critical section or mutex.
 * 
 * It is implemented on top of an atomic [compare-and-swap operation], and thus is subject to
 * the usual drawbacks of CAS operations. In particular, be careful of the [ABA problem].
 * 
 * [ABA Problem]: https://en.wikipedia.org/wiki/ABA_problem
 * [compare-and-swap operation]: https://en.wikipedia.org/wiki/Compare-and-swap
 * 
 * # Examples
 * 
 * ```rust
 * import std.sync.atomic.{AtomicBool, Ordering}
 * 
 * val x = AtomicBool(false)
 * assert(x.tryUpdate({ _ -> null }) ==  Err(false))
 * assert(x.tryUpdate({ x -> !x }) ==  Ok(false))
 * assert(x.tryUpdate({ x -> !x }) ==  Ok(true))
 * assert(x.load(Ordering.SeqCst) ==  false)
 * ```
 */
    // // even without panics, this helps for Miri backtraces
    fun tryUpdate(
        this,
        setOrder: Ordering,
        fetchOrder: Ordering,
        f: (Boolean) -> Boolean?
    ): Result<Boolean, Boolean> {
        var prev = this.load(fetchOrder)
        while val next = f(prev) {
            when this.compareExchangeWeak(prev, next, setOrder, fetchOrder) {
                x @ is Ok(_) -> return x
                is Err(nextPrev) -> prev = nextPrev
            }
        }
        Err(prev)
    }

/**
 * Fetches the value, applies a function to it that it return a new value.
 * The new value is stored and the old value is returned.
 * 
 * See also: [`tryUpdate`](`AtomicBool.tryUpdate`).
 * 
 * Note: This may call the function multiple times if the value has been changed from other threads in
 * the meantime, but the function will have been applied only once to the stored value.
 * 
 * `update` takes two [`Ordering`] arguments to describe the memory
 * ordering of this operation. The first describes the required ordering for
 * when the operation finally succeeds while the second describes the
 * required ordering for loads. These correspond to the success and failure
 * orderings of [`AtomicBool.compareExchange`] respectively.
 * 
 * Using [`Acquire`] as success ordering makes the store part
 * of this operation [`Relaxed`], and using [`Release`] makes the final successful load
 * [`Relaxed`]. The (failed) load ordering can only be [`SeqCst`], [`Acquire`] or [`Relaxed`].
 * 
 * **Note:** This method is only available on platforms that support atomic operations on `UByte`.
 * 
 * # Considerations
 * 
 * This method is not magic; it is not provided by the hardware, and does not act like a
 * critical section or mutex.
 * 
 * It is implemented on top of an atomic [compare-and-swap operation], and thus is subject to
 * the usual drawbacks of CAS operations. In particular, be careful of the [ABA problem].
 * 
 * [ABA Problem]: https://en.wikipedia.org/wiki/ABA_problem
 * [compare-and-swap operation]: https://en.wikipedia.org/wiki/Compare-and-swap
 * 
 * # Examples
 * 
 * ```rust
 * 
 * import std.sync.atomic.{AtomicBool, Ordering}
 * 
 * val x = AtomicBool(false)
 * assert(x.update({ x -> !x }) ==  false)
 * assert(x.update({ x -> !x }) ==  true)
 * assert(x.load(Ordering.SeqCst) ==  false)
 * ```
 */
    // // even without panics, this helps for Miri backtraces
    fun update(
        this,
        setOrder: Ordering,
        fetchOrder: Ordering,
        f: (Boolean) -> Boolean
    ): Boolean {
        var prev = this.load(fetchOrder)
        while (true) {
            when this.compareExchangeWeak(prev, f(prev), setOrder, fetchOrder) {
                is Ok(x) -> break x
                is Err(nextPrev) -> prev = nextPrev
            }
        }
    }

// slice: source lines 2539-2559
/**
 * Converts a `Boolean` into an `AtomicBool`.
 * 
 * # Examples
 * 
 * ```
 * import std.sync.atomic.AtomicBool
 * val atomicBool = AtomicBool.from(true)
 * assert(format!("{atomicBool:?}") ==  "true")
 * ```
 */
    fun from(b: Boolean): AtomicBool {
        AtomicBool(b)
    }


// slice: source lines 4586-4602

    fun fmt(f: fmt.Formatter): fmt.Result {
        fmt.Debug.fmt(this.load(Ordering.Relaxed), f)
    }

    fun fmt(f: fmt.Formatter): fmt.Result {
        fmt.Debug.fmt(this.load(Ordering.Relaxed), f)
    }

