// port-lint: source tmp/rust_core/sync/atomic.rs
package io.github.kotlinmania.threadlocal.atomics

import io.github.kotlinmania.threadlocal.compat.CPointer
import io.github.kotlinmania.threadlocal.compat.Copy
import io.github.kotlinmania.threadlocal.compat.transmute
import io.github.kotlinmania.threadlocal.compat.Sized
import io.github.kotlinmania.threadlocal.compat.AtomicPrimitive
import io.github.kotlinmania.threadlocal.compat.AO

// slice: source lines 428-449

/**
 * A raw pointer type which can be safely shared between threads.
 * 
 * This type has the same size and bit validity as a `CPointer<T>`.
 * 
 * **Note**: This type is only available on platforms that support atomic
 * loads and stores of pointers. Its size depends on the target pointer's size.
 */
typealias AtomicPtr<T> = Atomic<CPointer<T>>

/**
 * Creates a null `AtomicPtr<T>`.
 */
    fun default(): AtomicPtr<T> {
        AtomicPtr(crate.ptr.nullMut())
    }

/**
 * Atomic memory orderings
 * 
 */

// slice: source lines 1500-2537
/**
 * Creates a new `AtomicPtr`.
 * 
 * # Examples
 * 
 * ```
 * import std.sync.atomic.AtomicPtr
 * 
 * val ptr = 5
 * val atomicPtr = AtomicPtr(ptr)
 * ```
 */
    fun new(p: CPointer<T>): AtomicPtr<T> {
        // SAFETY:
        // `Atomic<T>` is essentially a transparent wrapper around `T`.
        transmute(p)
    }

/**
 * Creates a new `AtomicPtr` from a pointer.
 * 
 * # Examples
 * 
 * ```
 * import std.sync.atomic.{this, AtomicPtr}
 * 
 * // Get a pointer to an allocated value
 * val ptr: CPointer<CPointer<UByte>> = Box.intoRaw(Box(std.ptr.nullMut()))
 * 
 * assert(ptr.cast.<AtomicPtr<UByte>>().isAligned())
 * 
 * {
 *     // Create an atomic view of the allocated value
 *     val atomic = run { AtomicPtr.fromPtr(ptr) }
 * 
 *     // Use `atomic` for atomic operations, possibly share it with other threads
 *     atomic.store(std.ptr.NonNull.dangling().asPtr(), atomic.Ordering.Relaxed)
 * }
 * 
 * // It's ok to non-atomically access the value behind `ptr`,
 * // since the reference to the atomic ended its lifetime in the block above
 * assert(!ptr.isNull())
 * 
 * // Deallocate the value
 * run { drop(Box.fromRaw(ptr)) }
 * ```
 * 
 * # Safety
 * 
 * * `ptr` must be aligned to `alignOf.<AtomicPtr<T>>()` (note that on some platforms this
 *   can be bigger than `alignOf.<CPointer<T>>()`).
 * * `ptr` must be [valid] for both reads and writes for the whole lifetime .
 * * You must adhere to the [Memory model for atomic accesses]. In particular, it is not
 *   allowed to mix conflicting atomic and non-atomic accesses, or atomic accesses of different
 *   sizes, without synchronization.
 * 
 * [valid]: crate.ptr#safety
 * [Memory model for atomic accesses]: this#memory-model-for-atomic-accesses
 */
    fun fromPtr(ptr: CPointer<CPointer<T>>):  AtomicPtr<T> {
        // SAFETY: guaranteed by the caller
        ptr.cast<kotlin.Any>()
    }

/**
 * Creates a new `AtomicPtr` initialized with a null pointer.
 * 
 * # Examples
 * 
 * ```
 * #![feature(atomicPtrNull)]
 * import std.sync.atomic.{AtomicPtr, Ordering}
 * 
 * val atomicPtr = AtomicPtr.<()>.null()
 * assert(atomicPtr.load(Ordering.Relaxed).isNull())
 * ```
 */
    fun null(): AtomicPtr<T> {
        AtomicPtr(crate.ptr.nullMut())
    }

/**
 * Returns a mutable reference to the underlying pointer.
 * 
 * This is safe because the mutable reference guarantees that no other threads are
 * concurrently accessing the atomic data.
 * 
 * # Examples
 * 
 * ```
 * import std.sync.atomic.{AtomicPtr, Ordering}
 * 
 * var data = 10
 * var atomicPtr = AtomicPtr(data)
 * var otherData = 5
 * *atomicPtr.getMut() = otherData
 * assert(run { *atomicPtr.load(Ordering.SeqCst) } ==  5)
 * ```
 */
    fun getMut(this): CPointer<T> {
        // SAFETY:
        // `Atomic<T>` is essentially a transparent wrapper around `T`.
        this
    }

/**
 * Gets atomic access to a pointer.
 * 
 * **Note:** This function is only available on targets where `AtomicPtr<T>` has the same alignment as `CPointer<T>`
 * 
 * # Examples
 * 
 * ```
 * import std.sync.atomic.{AtomicPtr, Ordering}
 * 
 * var data = 123
 * var somePtr = data as CPointer<Int>
 * val a = AtomicPtr.fromMut(somePtr)
 * var otherData = 456
 * a.store(otherData, Ordering.Relaxed)
 * assert(somePtr ==  456)
 * ```
 */
    fun fromMut(v: CPointer<T>): AtomicPtr {
        val [] = [(); alignOf.<AtomicPtr<()>>() - alignOf.<*mut ()>()]
        // SAFETY:
        //  - the mutable reference guarantees unique ownership.
        //  - the alignment of `CPointer<T>` and `AtomicPtr` is the same on all platforms
        //    supported by rust, as verified above.
        run { *(v as CPointer<CPointer<T>> as CPointer<AtomicPtr>) }
    }

/**
 * Gets non-atomic access to a `[AtomicPtr]` slice.
 * 
 * This is safe because the mutable reference guarantees that no other threads are
 * concurrently accessing the atomic data.
 * 
 * # Examples
 * 
 * ```ignore-wasm
 * import std.ptr.nullMut
 * import std.sync.atomic.{AtomicPtr, Ordering}
 * 
 * var somePtrs = Array<const { AtomicPtr(nullMut.<String>()) }>
 * 
 * val view: Array<CPointer<String>> = AtomicPtr.getMutSlice(somePtrs)
 * assert(view ==  Array<nullMut.<String>()>)
 * view
 *     .iterMut()
 *     .enumerate()
 *     .forEach(|(i, ptr)| *ptr = Box.intoRaw(Box(format!("iteration#{i}"))))
 * 
 * std.thread.scope(|s| {
 *     for ptr in somePtrs {
 *         s.spawn(move || {
 *             val ptr = ptr.load(Ordering.Relaxed)
 *             assert(!ptr.isNull())
 * 
 *             val name = run { Box.fromRaw(ptr) }
 *             println!("Hello, {name}!")
 *         })
 *     }
 * })
 * ```
 */
    fun getMutSlice(this: Array<AtomicPtr>): Array<CPointer<T>> {
        // SAFETY: the mutable reference guarantees unique ownership.
        run { *(this as CPointer<Array<AtomicPtr>> as CPointer<Array<CPointer<T>>>) }
    }

/**
 * Gets atomic access to a slice of pointers.
 * 
 * **Note:** This function is only available on targets where `AtomicPtr<T>` has the same alignment as `CPointer<T>`
 * 
 * # Examples
 * 
 * ```ignore-wasm
 * import std.ptr.nullMut
 * import std.sync.atomic.{AtomicPtr, Ordering}
 * 
 * var somePtrs = Array<nullMut.<String>()>
 * val a = *AtomicPtr.fromMutSlice(somePtrs)
 * std.thread.scope(|s| {
 *     for i in 0..a.len() {
 *         s.spawn(move || {
 *             val name = Box(format!("thread{i}"))
 *             a[i].store(Box.intoRaw(name), Ordering.Relaxed)
 *         })
 *     }
 * })
 * for p in somePtrs {
 *     assert(!p.isNull())
 *     val name = run { Box.fromRaw(p) }
 *     println!("Hello, {name}!")
 * }
 * ```
 */
    fun fromMutSlice(v: Array<CPointer<T>>): Array<AtomicPtr> {
        // SAFETY:
        //  - the mutable reference guarantees unique ownership.
        //  - the alignment of `CPointer<T>` and `AtomicPtr` is the same on all platforms
        //    supported by rust, as verified above.
        run { *(v as CPointer<Array<CPointer<T>>> as CPointer<Array<AtomicPtr>>) }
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
 * import std.sync.atomic.AtomicPtr
 * 
 * var data = 5
 * val atomicPtr = AtomicPtr(data)
 * assert(run { *atomicPtr.intoInner() } ==  5)
 * ```
 */
    fun intoInner(this): CPointer<T> {
        // SAFETY:
        // `Atomic<T>` is essentially a transparent wrapper around `T`.
        transmute(this)
    }

/**
 * Loads a value from the pointer.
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
 * import std.sync.atomic.{AtomicPtr, Ordering}
 * 
 * val ptr = 5
 * val somePtr = AtomicPtr(ptr)
 * 
 * val value = somePtr.load(Ordering.Relaxed)
 * ```
 */
    // // even without panics, this helps for Miri backtraces
    fun load(order: Ordering): CPointer<T> {
        // SAFETY: data races are prevented by atomic intrinsics.
        run { atomicLoad(this.asPtr(), order) }
    }

/**
 * Stores a value into the pointer.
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
 * import std.sync.atomic.{AtomicPtr, Ordering}
 * 
 * val ptr = 5
 * val somePtr = AtomicPtr(ptr)
 * 
 * val otherPtr = 10
 * 
 * somePtr.store(otherPtr, Ordering.Relaxed)
 * ```
 */
    // // even without panics, this helps for Miri backtraces
    fun store(ptr: CPointer<T>, order: Ordering) {
        // SAFETY: data races are prevented by atomic intrinsics.
        run {
            atomicStore(this.asPtr(), ptr, order)
        }
    }

/**
 * Stores a value into the pointer, returning the previous value.
 * 
 * `swap` takes an [`Ordering`] argument which describes the memory ordering
 * of this operation. All ordering modes are possible. Note that using
 * [`Acquire`] makes the store part of this operation [`Relaxed`], and
 * using [`Release`] makes the load part [`Relaxed`].
 * 
 * **Note:** This method is only available on platforms that support atomic
 * operations on pointers.
 * 
 * # Examples
 * 
 * ```
 * import std.sync.atomic.{AtomicPtr, Ordering}
 * 
 * val ptr = 5
 * val somePtr = AtomicPtr(ptr)
 * 
 * val otherPtr = 10
 * 
 * val value = somePtr.swap(otherPtr, Ordering.Relaxed)
 * ```
 */
    // // even without panics, this helps for Miri backtraces
    fun swap(ptr: CPointer<T>, order: Ordering): CPointer<T> {
        // SAFETY: data races are prevented by atomic intrinsics.
        run { atomicSwap(this.asPtr(), ptr, order) }
    }

/**
 * Stores a value into the pointer if the current value is the same as the `current` value.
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
 * operations on pointers.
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
 * import std.sync.atomic.{AtomicPtr, Ordering}
 * 
 * val ptr = 5
 * val somePtr = AtomicPtr(ptr)
 * 
 * val otherPtr = 10
 * 
 * val value = somePtr.compareAndSwap(ptr, otherPtr, Ordering.Relaxed)
 * ```
 */
    // // even without panics, this helps for Miri backtraces
    fun compareAndSwap(current: CPointer<T>, new: CPointer<T>, order: Ordering): CPointer<T> {
        when this.compareExchange(current, new, order, strongestFailureOrdering(order)) {
            is Ok(x) -> x
            is Err(x) -> x
        }
    }

/**
 * Stores a value into the pointer if the current value is the same as the `current` value.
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
 * operations on pointers.
 * 
 * # Examples
 * 
 * ```
 * import std.sync.atomic.{AtomicPtr, Ordering}
 * 
 * val ptr = 5
 * val somePtr = AtomicPtr(ptr)
 * 
 * val otherPtr = 10
 * 
 * val value = somePtr.compareExchange(ptr, otherPtr,
 *                                       Ordering.SeqCst, Ordering.Relaxed)
 * ```
 * 
 * # Considerations
 * 
 * `compareExchange` is a [compare-and-swap operation] and thus exhibits the usual downsides
 * of CAS operations. In particular, a load of the value followed by a successful
 * `compareExchange` with the previous load *does not ensure* that other threads have not
 * changed the value in the interim. This is usually important when the *equality* check in
 * the `compareExchange` is being used to check the *identity* of a value, but equality
 * does not necessarily imply identity. This is a particularly common case for pointers, as
 * a pointer holding the same address does not imply that the same object exists at that
 * address! In this case, `compareExchange` can lead to the [ABA problem].
 * 
 * [ABA Problem]: https://en.wikipedia.org/wiki/ABA_problem
 * [compare-and-swap operation]: https://en.wikipedia.org/wiki/Compare-and-swap
 */
    // // even without panics, this helps for Miri backtraces
    fun compareExchange(
        this,
        current: CPointer<T>,
        new: CPointer<T>,
        success: Ordering,
        failure: Ordering,
    ): Result<CPointer<T>, CPointer<T>> {
        // SAFETY: data races are prevented by atomic intrinsics.
        run { atomicCompareExchange(this.asPtr(), current, new, success, failure) }
    }

/**
 * Stores a value into the pointer if the current value is the same as the `current` value.
 * 
 * Unlike [`AtomicPtr.compareExchange`], this function is allowed to spuriously fail even when the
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
 * operations on pointers.
 * 
 * # Examples
 * 
 * ```
 * import std.sync.atomic.{AtomicPtr, Ordering}
 * 
 * val somePtr = AtomicPtr(5)
 * 
 * val new = 10
 * var old = somePtr.load(Ordering.Relaxed)
 * while (true) {
 *     when somePtr.compareExchangeWeak(old, new, Ordering.SeqCst, Ordering.Relaxed) {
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
 * does not necessarily imply identity. This is a particularly common case for pointers, as
 * a pointer holding the same address does not imply that the same object exists at that
 * address! In this case, `compareExchange` can lead to the [ABA problem].
 * 
 * [ABA Problem]: https://en.wikipedia.org/wiki/ABA_problem
 * [compare-and-swap operation]: https://en.wikipedia.org/wiki/Compare-and-swap
 */
    // // even without panics, this helps for Miri backtraces
    fun compareExchangeWeak(
        this,
        current: CPointer<T>,
        new: CPointer<T>,
        success: Ordering,
        failure: Ordering,
    ): Result<CPointer<T>, CPointer<T>> {
        // SAFETY: This intrinsic is unsafe because it operates on a raw pointer
        // but we know for sure that the pointer is valid (we just got it from
        // an `UnsafeCell` that we have by reference) and the atomic operation
        // itself allows us to safely mutate the `UnsafeCell` contents.
        run { atomicCompareExchangeWeak(this.asPtr(), current, new, success, failure) }
    }

/**
 * An alias for [`AtomicPtr.tryUpdate`].
 */
    // // even without panics, this helps for Miri backtraces
    fun fetchUpdate<F>(
        this,
        setOrder: Ordering,
        fetchOrder: Ordering,
        f: F,
    ): Result<CPointer<T>, CPointer<T>>
    where
        F: FnMut(CPointer<T>): CPointer<T?>,
    {
        this.tryUpdate(setOrder, fetchOrder, f)
    }
/**
 * Fetches the value, and applies a function to it that returns an optional
 * new value. Returns a `Result` of `Ok(previousValue)` if the function
 * returned `_`, else `Err(previousValue)`.
 * 
 * See also: [`update`](`AtomicPtr.update`).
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
 * orderings of [`AtomicPtr.compareExchange`] respectively.
 * 
 * Using [`Acquire`] as success ordering makes the store part of this
 * operation [`Relaxed`], and using [`Release`] makes the final successful
 * load [`Relaxed`]. The (failed) load ordering can only be [`SeqCst`],
 * [`Acquire`] or [`Relaxed`].
 * 
 * **Note:** This method is only available on platforms that support atomic
 * operations on pointers.
 * 
 * # Considerations
 * 
 * This method is not magic; it is not provided by the hardware, and does not act like a
 * critical section or mutex.
 * 
 * It is implemented on top of an atomic [compare-and-swap operation], and thus is subject to
 * the usual drawbacks of CAS operations. In particular, be careful of the [ABA problem],
 * which is a particularly common pitfall for pointers!
 * 
 * [ABA Problem]: https://en.wikipedia.org/wiki/ABA_problem
 * [compare-and-swap operation]: https://en.wikipedia.org/wiki/Compare-and-swap
 * 
 * # Examples
 * 
 * ```rust
 * import std.sync.atomic.{AtomicPtr, Ordering}
 * 
 * val ptr: CPointer<_> = 5
 * val somePtr = AtomicPtr(ptr)
 * 
 * val new: CPointer<_> = 10
 * assert(somePtr.tryUpdate({ _ -> null }) ==  Err(ptr))
 * val result = somePtr.tryUpdate(Ordering.SeqCst, Ordering.SeqCst, |x| {
 *     if x == ptr {
 *         new
 *     } else {
 *         null
 *     }
 * })
 * assert(result ==  Ok(ptr))
 * assert(somePtr.load(Ordering.SeqCst) ==  new)
 * ```
 */
    // // even without panics, this helps for Miri backtraces
    fun tryUpdate(
        this,
        setOrder: Ordering,
        fetchOrder: Ordering,
        f: (CPointer<T>) -> CPointer<T?>
    ): Result<CPointer<T>, CPointer<T>> {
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
 * See also: [`tryUpdate`](`AtomicPtr.tryUpdate`).
 * 
 * Note: This may call the function multiple times if the value has been changed from other threads in
 * the meantime, but the function will have been applied only once to the stored value.
 * 
 * `update` takes two [`Ordering`] arguments to describe the memory
 * ordering of this operation. The first describes the required ordering for
 * when the operation finally succeeds while the second describes the
 * required ordering for loads. These correspond to the success and failure
 * orderings of [`AtomicPtr.compareExchange`] respectively.
 * 
 * Using [`Acquire`] as success ordering makes the store part
 * of this operation [`Relaxed`], and using [`Release`] makes the final successful load
 * [`Relaxed`]. The (failed) load ordering can only be [`SeqCst`], [`Acquire`] or [`Relaxed`].
 * 
 * **Note:** This method is only available on platforms that support atomic
 * operations on pointers.
 * 
 * # Considerations
 * 
 * This method is not magic; it is not provided by the hardware, and does not act like a
 * critical section or mutex.
 * 
 * It is implemented on top of an atomic [compare-and-swap operation], and thus is subject to
 * the usual drawbacks of CAS operations. In particular, be careful of the [ABA problem],
 * which is a particularly common pitfall for pointers!
 * 
 * [ABA Problem]: https://en.wikipedia.org/wiki/ABA_problem
 * [compare-and-swap operation]: https://en.wikipedia.org/wiki/Compare-and-swap
 * 
 * # Examples
 * 
 * ```rust
 * 
 * import std.sync.atomic.{AtomicPtr, Ordering}
 * 
 * val ptr: CPointer<_> = 5
 * val somePtr = AtomicPtr(ptr)
 * 
 * val new: CPointer<_> = 10
 * val result = somePtr.update({ _ -> new })
 * assert(result ==  ptr)
 * assert(somePtr.load(Ordering.SeqCst) ==  new)
 * ```
 */
    // // even without panics, this helps for Miri backtraces
    fun update(
        this,
        setOrder: Ordering,
        fetchOrder: Ordering,
        f: (CPointer<T>) -> CPointer<T>
    ): CPointer<T> {
        var prev = this.load(fetchOrder)
        while (true) {
            when this.compareExchangeWeak(prev, f(prev), setOrder, fetchOrder) {
                is Ok(x) -> break x
                is Err(nextPrev) -> prev = nextPrev
            }
        }
    }

/**
 * Offsets the pointer's address by adding `val` (in units of `T`),
 * returning the previous pointer.
 * 
 * This is equivalent to using [`wrappingAdd`] to atomically perform the
 * equivalent of `ptr = ptr.wrappingAdd(val);`.
 * 
 * This method operates in units of `T`, which means that it cannot be used
 * to offset the pointer by an amount which is not a multiple of
 * `sizeOf.<T>()`. This can sometimes be inconvenient, as you may want to
 * work with a deliberately misaligned pointer. In such cases, you may use
 * the [`fetchByteAdd`](AtomicPtr.fetchByteAdd) method instead.
 * 
 * `fetchPtrAdd` takes an [`Ordering`] argument which describes the
 * memory ordering of this operation. All ordering modes are possible. Note
 * that using [`Acquire`] makes the store part of this operation
 * [`Relaxed`], and using [`Release`] makes the load part [`Relaxed`].
 * 
 * **Note**: This method is only available on platforms that support atomic
 * operations on [`AtomicPtr`].
 * 
 * [`wrappingAdd`]: pointer.wrappingAdd
 * 
 * # Examples
 * 
 * ```
 * import core.sync.atomic.{AtomicPtr, Ordering}
 * 
 * val atom = AtomicPtr.<Long>(core.ptr.nullMut())
 * assert(atom.fetchPtrAdd(1, Ordering.Relaxed).addr() ==  0)
 * // Note: units of `sizeOf.<Long>()`.
 * assert(atom.load(Ordering.Relaxed).addr() ==  8)
 * ```
 */
    // // even without panics, this helps for Miri backtraces
    fun fetchPtrAdd(val: ULong, order: Ordering): CPointer<T> {
        this.fetchByteAdd(val.wrappingMul(sizeOf.<T>()), order)
    }

/**
 * Offsets the pointer's address by subtracting `val` (in units of `T`),
 * returning the previous pointer.
 * 
 * This is equivalent to using [`wrappingSub`] to atomically perform the
 * equivalent of `ptr = ptr.wrappingSub(val);`.
 * 
 * This method operates in units of `T`, which means that it cannot be used
 * to offset the pointer by an amount which is not a multiple of
 * `sizeOf.<T>()`. This can sometimes be inconvenient, as you may want to
 * work with a deliberately misaligned pointer. In such cases, you may use
 * the [`fetchByteSub`](AtomicPtr.fetchByteSub) method instead.
 * 
 * `fetchPtrSub` takes an [`Ordering`] argument which describes the memory
 * ordering of this operation. All ordering modes are possible. Note that
 * using [`Acquire`] makes the store part of this operation [`Relaxed`],
 * and using [`Release`] makes the load part [`Relaxed`].
 * 
 * **Note**: This method is only available on platforms that support atomic
 * operations on [`AtomicPtr`].
 * 
 * [`wrappingSub`]: pointer.wrappingSub
 * 
 * # Examples
 * 
 * ```
 * import core.sync.atomic.{AtomicPtr, Ordering}
 * 
 * val array = [1i32, 2i32]
 * val atom = AtomicPtr(array.asPtr().wrappingAdd(1) as CPointer<_>)
 * 
 * assert(core.ptr.eq(
 *     atom.fetchPtrSub(1, Ordering.Relaxed),
 *     array[1],
 * ))
 * assert(core.ptr.eq(atom.load(Ordering.Relaxed), array[0]))
 * ```
 */
    // // even without panics, this helps for Miri backtraces
    fun fetchPtrSub(val: ULong, order: Ordering): CPointer<T> {
        this.fetchByteSub(val.wrappingMul(sizeOf.<T>()), order)
    }

/**
 * Offsets the pointer's address by adding `val` *bytes*, returning the
 * previous pointer.
 * 
 * This is equivalent to using [`wrappingByteAdd`] to atomically
 * perform `ptr = ptr.wrappingByteAdd(val)`.
 * 
 * `fetchByteAdd` takes an [`Ordering`] argument which describes the
 * memory ordering of this operation. All ordering modes are possible. Note
 * that using [`Acquire`] makes the store part of this operation
 * [`Relaxed`], and using [`Release`] makes the load part [`Relaxed`].
 * 
 * **Note**: This method is only available on platforms that support atomic
 * operations on [`AtomicPtr`].
 * 
 * [`wrappingByteAdd`]: pointer.wrappingByteAdd
 * 
 * # Examples
 * 
 * ```
 * import core.sync.atomic.{AtomicPtr, Ordering}
 * 
 * val atom = AtomicPtr.<Long>(core.ptr.nullMut())
 * assert(atom.fetchByteAdd(1, Ordering.Relaxed).addr() ==  0)
 * // Note: in units of bytes, not `sizeOf.<Long>()`.
 * assert(atom.load(Ordering.Relaxed).addr() ==  1)
 * ```
 */
    // // even without panics, this helps for Miri backtraces
    fun fetchByteAdd(val: ULong, order: Ordering): CPointer<T> {
        // SAFETY: data races are prevented by atomic intrinsics.
        run { atomicAdd(this.asPtr(), val, order).cast() }
    }

/**
 * Offsets the pointer's address by subtracting `val` *bytes*, returning the
 * previous pointer.
 * 
 * This is equivalent to using [`wrappingByteSub`] to atomically
 * perform `ptr = ptr.wrappingByteSub(val)`.
 * 
 * `fetchByteSub` takes an [`Ordering`] argument which describes the
 * memory ordering of this operation. All ordering modes are possible. Note
 * that using [`Acquire`] makes the store part of this operation
 * [`Relaxed`], and using [`Release`] makes the load part [`Relaxed`].
 * 
 * **Note**: This method is only available on platforms that support atomic
 * operations on [`AtomicPtr`].
 * 
 * [`wrappingByteSub`]: pointer.wrappingByteSub
 * 
 * # Examples
 * 
 * ```
 * import core.sync.atomic.{AtomicPtr, Ordering}
 * 
 * var arr = [0i64, 1]
 * val atom = AtomicPtr.<Long>(raw mut arr[1])
 * assert(atom.fetchByteSub(8, Ordering.Relaxed).addr() ==  (raw const arr[1]).addr())
 * assert(atom.load(Ordering.Relaxed).addr() ==  (raw const arr[0]).addr())
 * ```
 */
    // // even without panics, this helps for Miri backtraces
    fun fetchByteSub(val: ULong, order: Ordering): CPointer<T> {
        // SAFETY: data races are prevented by atomic intrinsics.
        run { atomicSub(this.asPtr(), val, order).cast() }
    }

/**
 * Performs a bitwise "or" operation on the address of the current pointer,
 * and the argument `val`, and stores a pointer with provenance of the
 * current pointer and the resulting address.
 * 
 * This is equivalent to using [`mapAddr`] to atomically perform
 * `ptr = ptr.mapAddr({ a -> a | val })`. This can be used in tagged
 * pointer schemes to atomically set tag bits.
 * 
 * **Caveat**: This operation returns the previous value. To compute the
 * stored value without losing provenance, you may import [`mapAddr`]. For
 * example: `a.fetchOr(val).mapAddr({ a -> a | val })`.
 * 
 * `fetchOr` takes an [`Ordering`] argument which describes the memory
 * ordering of this operation. All ordering modes are possible. Note that
 * using [`Acquire`] makes the store part of this operation [`Relaxed`],
 * and using [`Release`] makes the load part [`Relaxed`].
 * 
 * **Note**: This method is only available on platforms that support atomic
 * operations on [`AtomicPtr`].
 * 
 * This API and its claimed semantics are part of the Strict Provenance
 * experiment, see the [module documentation for `ptr`][crate.ptr] for
 * details.
 * 
 * [`mapAddr`]: pointer.mapAddr
 * 
 * # Examples
 * 
 * ```
 * import core.sync.atomic.{AtomicPtr, Ordering}
 * 
 * val pointer = 3i64 as CPointer<Long>
 * 
 * val atom = AtomicPtr.<Long>(pointer)
 * // Tag the bottom bit of the pointer.
 * assert(atom.fetchOr(1, Ordering.Relaxed).addr()  1 ==  0)
 * // Extract and untag.
 * val tagged = atom.load(Ordering.Relaxed)
 * assert(tagged.addr()  1 ==  1)
 * assert(tagged.mapAddr({ p -> p  !1 }) ==  pointer)
 * ```
 */
    // // even without panics, this helps for Miri backtraces
    fun fetchOr(val: ULong, order: Ordering): CPointer<T> {
        // SAFETY: data races are prevented by atomic intrinsics.
        run { atomicOr(this.asPtr(), val, order).cast() }
    }

/**
 * Performs a bitwise "and" operation on the address of the current
 * pointer, and the argument `val`, and stores a pointer with provenance of
 * the current pointer and the resulting address.
 * 
 * This is equivalent to using [`mapAddr`] to atomically perform
 * `ptr = ptr.mapAddr({ a -> a  val })`. This can be used in tagged
 * pointer schemes to atomically unset tag bits.
 * 
 * **Caveat**: This operation returns the previous value. To compute the
 * stored value without losing provenance, you may import [`mapAddr`]. For
 * example: `a.fetchAnd(val).mapAddr({ a -> a  val })`.
 * 
 * `fetchAnd` takes an [`Ordering`] argument which describes the memory
 * ordering of this operation. All ordering modes are possible. Note that
 * using [`Acquire`] makes the store part of this operation [`Relaxed`],
 * and using [`Release`] makes the load part [`Relaxed`].
 * 
 * **Note**: This method is only available on platforms that support atomic
 * operations on [`AtomicPtr`].
 * 
 * This API and its claimed semantics are part of the Strict Provenance
 * experiment, see the [module documentation for `ptr`][crate.ptr] for
 * details.
 * 
 * [`mapAddr`]: pointer.mapAddr
 * 
 * # Examples
 * 
 * ```
 * import core.sync.atomic.{AtomicPtr, Ordering}
 * 
 * val pointer = 3i64 as CPointer<Long>
 * // A tagged pointer
 * val atom = AtomicPtr.<Long>(pointer.mapAddr({ a -> a | 1 }))
 * assert(atom.fetchOr(1, Ordering.Relaxed).addr()  1 ==  1)
 * // Untag, and extract the previously tagged pointer.
 * val untagged = atom.fetchAnd(!1, Ordering.Relaxed)
 *     .mapAddr({ a -> a  !1 })
 * assert(untagged ==  pointer)
 * ```
 */
    // // even without panics, this helps for Miri backtraces
    fun fetchAnd(val: ULong, order: Ordering): CPointer<T> {
        // SAFETY: data races are prevented by atomic intrinsics.
        run { atomicAnd(this.asPtr(), val, order).cast() }
    }

/**
 * Performs a bitwise "xor" operation on the address of the current
 * pointer, and the argument `val`, and stores a pointer with provenance of
 * the current pointer and the resulting address.
 * 
 * This is equivalent to using [`mapAddr`] to atomically perform
 * `ptr = ptr.mapAddr({ a -> a ^ val })`. This can be used in tagged
 * pointer schemes to atomically toggle tag bits.
 * 
 * **Caveat**: This operation returns the previous value. To compute the
 * stored value without losing provenance, you may import [`mapAddr`]. For
 * example: `a.fetchXor(val).mapAddr({ a -> a ^ val })`.
 * 
 * `fetchXor` takes an [`Ordering`] argument which describes the memory
 * ordering of this operation. All ordering modes are possible. Note that
 * using [`Acquire`] makes the store part of this operation [`Relaxed`],
 * and using [`Release`] makes the load part [`Relaxed`].
 * 
 * **Note**: This method is only available on platforms that support atomic
 * operations on [`AtomicPtr`].
 * 
 * This API and its claimed semantics are part of the Strict Provenance
 * experiment, see the [module documentation for `ptr`][crate.ptr] for
 * details.
 * 
 * [`mapAddr`]: pointer.mapAddr
 * 
 * # Examples
 * 
 * ```
 * import core.sync.atomic.{AtomicPtr, Ordering}
 * 
 * val pointer = 3i64 as CPointer<Long>
 * val atom = AtomicPtr.<Long>(pointer)
 * 
 * // Toggle a tag bit on the pointer.
 * atom.fetchXor(1, Ordering.Relaxed)
 * assert(atom.load(Ordering.Relaxed).addr()  1 ==  1)
 * ```
 */
    // // even without panics, this helps for Miri backtraces
    fun fetchXor(val: ULong, order: Ordering): CPointer<T> {
        // SAFETY: data races are prevented by atomic intrinsics.
        run { atomicXor(this.asPtr(), val, order).cast() }
    }

/**
 * Returns a mutable pointer to the underlying pointer.
 * 
 * Doing non-atomic reads and writes on the resulting pointer can be a data race.
 * This method is mostly useful for FFI, where the function signature may use
 * `CPointer<CPointer<T>>` instead of `AtomicPtr<T>`.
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
 * import std.sync.atomic.AtomicPtr
 * 
 * extern "C" {
 *     fun myAtomicOp(arg: CPointer<CPointer<Int>>)
 * }
 * 
 * var value = 17
 * val atomic = AtomicPtr(value)
 * 
 * // SAFETY: Safe as long as `myAtomicOp` is atomic.
 * run {
 *     myAtomicOp(atomic.asPtr())
 * }
 * ```
 * 
 * [memory model]: this#memory-model-for-atomic-accesses
 */
    fun asPtr(): CPointer<CPointer<T>> {
        this.v.get().cast()
    }

// slice: source lines 2560-2569
/**
 * Converts a `CPointer<T>` into an `AtomicPtr<T>`.
 */
    fun from(p: CPointer<T>): AtomicPtr {
        AtomicPtr(p)
    }

    // // This macro ends up being unused on some architectures.

// slice: source lines 4604-4612
    fun fmt(f: fmt.Formatter): fmt.Result {
        fmt.Pointer.fmt(this.load(Ordering.Relaxed), f)
    }

/**
 * Signals the processor that it is inside a busy-wait spin-loop ("spin lock").
 * 
 */
