// port-lint: source tmp/rust_core/sync/atomic.rs
package io.github.kotlinmania.threadlocal.atomics

import kotlin.concurrent.atomics.AtomicLong as KotlinAtomicLong

// Repaired from tooling/atomic-repair-2026-11-11/AtomicGenerated.kt.
// Kotlin's atomic primitives provide sequential consistency. Using that stronger
// ordering for Rust Relaxed/Acquire/Release/AcqRel is valid, though less efficient.
// Rust ordering restrictions are still checked, including failed comparisons.
// Managed objects do not have Rust's size/alignment or raw-pointer aliasing ABI.
// fromPtr/asPtr/fromMut/getMut and mutable slice views need real FFI-backed views;
// their generated documentation and candidates are preserved in tooling, not
// implemented by copying values and falsely claiming shared storage.
// AtomicIsize/AtomicUsize use Long/ULong carriers with target-width normalization.

public class AtomicI8(value: Byte) {
    private val cell = KotlinAtomicLong((value).toByte().toLong())

    /**
     * Loads a value from the atomic integer.
     *
     * `load` takes an [Ordering] argument which describes the memory ordering of this operation.
     * Possible values are [SeqCst], [Acquire] and [Relaxed].
     *
     * # Panics
     *
     * Panics if `order` is [Release] or [AcqRel].
     *
     * # Examples
     *
     * assertEq(someVar.load(Ordering::Relaxed), 5);
     * ```kotlin
     */
    public fun load(order: Ordering = Ordering.SeqCst): Byte {
        checkAtomicLoadOrdering(order)
        return (cell.load()).toByte()
    }

    /**
     * Stores a value into the atomic integer.
     *
     * `store` takes an [Ordering] argument which describes the memory ordering of this operation.
     *  Possible values are [SeqCst], [Release] and [Relaxed].
     *
     * # Panics
     *
     * Panics if `order` is [Acquire] or [AcqRel].
     *
     * # Examples
     *
     * someVar.store(10, Ordering::Relaxed);
     * assertEq(someVar.load(Ordering::Relaxed), 10);
     * ```kotlin
     */
    public fun store(value: Byte, order: Ordering = Ordering.SeqCst) {
        checkAtomicStoreOrdering(order)
        cell.store((value).toByte().toLong())
    }

    /**
     * Stores a value into the atomic integer, returning the previous value.
     *
     * `swap` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(someVar.swap(10, Ordering::Relaxed), 5);
     * ```kotlin
     */
    public fun swap(value: Byte, order: Ordering = Ordering.SeqCst): Byte {
        return update(order, Ordering.Relaxed) { value }
    }

    /**
     * Consumes the atomic and returns the contained value.
     *
     * This is safe because passing `self` by value guarantees that no other threads are
     * concurrently accessing the atomic data.
     *
     * # Examples
     *
     * assertEq(someVar.intoInner(), 5);
     * ```kotlin
     */
    public fun intoInner(): Byte {
        return (cell.load()).toByte()
    }

    /**
     * Stores a value into the atomic integer if the current value is the same as
     * the `current` value.
     *
     * The return value is a result indicating whether the new value was written and
     * containing the previous value. On success this value is guaranteed to be equal to
     * `current`.
     *
     * `compareExchange` takes two [Ordering] arguments to describe the memory
     * ordering of this operation. `success` describes the required ordering for the
     * read-modify-write operation that takes place if the comparison with `current` succeeds.
     * `failure` describes the required ordering for the load operation that takes place when
     * the comparison fails. Using [Acquire] as success ordering makes the store part
     * of this operation [Relaxed], and using [Release] makes the successful load
     * [Relaxed]. The failure ordering can only be [SeqCst], [Acquire] or [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(someVar.compareExchange(5, 10,
     *                                      Ordering::Acquire,
     *                                      Ordering::Relaxed),
     *            Ok(5));
     * assertEq(someVar.load(Ordering::Relaxed), 10);
     *
     * assertEq(someVar.compareExchange(6, 12,
     *                                      Ordering::SeqCst,
     *                                      Ordering::Acquire),
     *            Err(10));
     * assertEq(someVar.load(Ordering::Relaxed), 10);
     * ```kotlin
     *
     * `compareExchange` is a [compare-and-swap operation] and thus exhibits the usual downsides
     * of CAS operations.In particular, a load of the value followed by a successful
     * `compareExchange` with the previous load *does not ensure* that other threads have not
     * changed the value in the interim !This is usually important when the * equality * check in
     * the `compareExchange` is being used to check the *identity* of a value, but equality
     * does not necessarily imply identity.This is a particularly common case for pointers, as
     * a pointer holding the same address does not imply that the same object exists at that
     * address! In this case, `compareExchange` can lead to the [ABA problem].
     *
     * [ABA Problem]: https:
     * [compare - and - swap operation]: https:
     * ```
     */
    public fun compareExchange(current: Byte, new: Byte, success: Ordering, failure: Ordering): AtomicResult<Byte> {
        checkAtomicFailureOrdering(failure)
        // Every success ordering is valid for an RMW; Kotlin performs SeqCst.
        strongestFailureOrdering(success)
        val previous = cell.compareAndExchange((current).toByte().toLong(), (new).toByte().toLong())
        return AtomicResult((previous).toByte(), previous == (current).toByte().toLong())
    }

    /**
     * Stores a value into the atomic integer if the current value is the same as
     * the `current` value.
     *
     * this function is allowed to spuriously fail even
     * when the comparison succeeds, which can result in more efficient code on some
     * platforms. The return value is a result indicating whether the new value was
     * written and containing the previous value.
     *
     * `compareExchangeWeak` takes two [Ordering] arguments to describe the memory
     * ordering of this operation. `success` describes the required ordering for the
     * read-modify-write operation that takes place if the comparison with `current` succeeds.
     * `failure` describes the required ordering for the load operation that takes place when
     * the comparison fails. Using [Acquire] as success ordering makes the store part
     * of this operation [Relaxed], and using [Release] makes the successful load
     * [Relaxed]. The failure ordering can only be [SeqCst], [Acquire] or [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * let mut old = val.load(Ordering::Relaxed);
     * loop {
     *     let new = old * 2;
     *     match val.compareExchangeWeak(old, new, Ordering::SeqCst, Ordering::Relaxed) {
     *         Ok(_) => break,
     *         Err(x) => old = x,
     *     }
     * }
     * ```kotlin
     *
     * `compareExchange` is a [compare-and-swap operation] and thus exhibits the usual downsides
     * of CAS operations.In particular, a load of the value followed by a successful
     * `compareExchange` with the previous load *does not ensure* that other threads have not
     * changed the value in the interim.This is usually important when the * equality * check in
     * the `compareExchange` is being used to check the *identity* of a value, but equality
     * does not necessarily imply identity.This is a particularly common case for pointers, as
     * a pointer holding the same address does not imply that the same object exists at that
     * address! In this case, `compareExchange` can lead to the [ABA problem].
     *
     * [ABA Problem]: https:
     * [compare - and - swap operation]: https:
     * ```
     */
    public fun compareExchangeWeak(current: Byte, new: Byte, success: Ordering, failure: Ordering): AtomicResult<Byte> {
        return compareExchange(current, new, success, failure)
    }

    /**
     * Stores a value into the atomic integer if the current value is the same as
     * the `current` value.
     *
     * The return value is always the previous value. If it is equal to `current`, then the
     * value was updated.
     *
     * `compareAndSwap` also takes an [Ordering] argument which describes the memory
     * ordering of this operation. Notice that even when using [AcqRel], the operation
     * might fail and hence just perform an `Acquire` load, but not have `Release` semantics.
     * Using [Acquire] makes the store part of this operation [Relaxed] if it
     * happens, and using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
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
     * `compareExchange(...).unwrapOrElse(| x | x)` to recover the behavior of `compareAndSwap`,
     * but in most cases it is more idiomatic to check whether the return value is `Ok` or `Err`
     * rather than to infer success vs failure based on the value that was read.
     *
     * During migration, consider whether it makes sense to use `compareExchangeWeak` instead.
     * `compareExchangeWeak` is allowed to fail spuriously even when the comparison succeeds,
     * which allows the compiler to generate better assembly code when the compare and swap
     * is used in a loop.
     *
     * # Examples
     *
     * assertEq(someVar.compareAndSwap(5, 10, Ordering::Relaxed), 5);
     * assertEq(someVar.load(Ordering::Relaxed), 10);
     *
     * assertEq(someVar.compareAndSwap(6, 12, Ordering::Relaxed), 10);
     * assertEq(someVar.load(Ordering::Relaxed), 10);
     * ```kotlin
     */
    public fun compareAndSwap(current: Byte, new: Byte, order: Ordering): Byte {
        return compareExchange(current, new, order, strongestFailureOrdering(order)).value
    }

    /**
     * Fetches the value, and applies a function to it that returns an optional
     * new value. Returns a `Result` of `Ok(previousValue)` if the function returned `Some(_)`, else
     * `Err(previousValue)`.
     *
     * Note: This may call the function multiple times if the value has been changed from other threads in
     * the meantime, as long as the function returns `Some(_)`, but the function will have been applied
     * only once to the stored value.
     *
     * `tryUpdate` takes two [Ordering] arguments to describe the memory ordering of this operation.
     * The first describes the required ordering for when the operation finally succeeds while the second
     * describes the required ordering for loads. These correspond to the success and failure orderings of
     * respectively.
     *
     * Using [Acquire] as success ordering makes the store part
     * of this operation [Relaxed], and using [Release] makes the final successful load
     * [Relaxed]. The (failed) load ordering can only be [SeqCst], [Acquire] or [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Considerations
     *
     * This method is not magic; it is not provided by the hardware, and does not act like a
     * critical section or mutex.
     *
     * It is implemented on top of an atomic [compare-and-swap operation], and thus is subject to
     * the usual drawbacks of CAS operations. In particular, be careful of the [ABA problem]
     * if this atomic integer is an index or more generally if knowledge of only the *bitwise value*
     * of the atomic is not in and of itself sufficient to ensure any required preconditions.
     *
     * [ABA Problem]: https://en.wikipedia.org/wiki/AbaProblem
     * [compare-and-swap operation]: https://en.wikipedia.org/wiki/Compare-and-swap
     *
     * # Examples
     *
     * assertEq(x.tryUpdate(Ordering::SeqCst, Ordering::SeqCst, |_| None), Err(7));
     * assertEq(x.tryUpdate(Ordering::SeqCst, Ordering::SeqCst, |x| Some(x + 1)), Ok(7));
     * assertEq(x.tryUpdate(Ordering::SeqCst, Ordering::SeqCst, |x| Some(x + 1)), Ok(8));
     * assertEq(x.load(Ordering::SeqCst), 9);
     * ```kotlin
     */
    public fun tryUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (Byte) -> Byte?): AtomicResult<Byte> {
        checkAtomicFailureOrdering(fetchOrder)
        var previous = load(fetchOrder)
        while (true) {
            val next = f(previous) ?: return AtomicResult(previous, false)
            val result = compareExchangeWeak(previous, next, setOrder, fetchOrder)
            if (result.success) return result
            previous = result.value
        }
    }

    /**
     * An alias for
     * .
     */
    public fun fetchUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (Byte) -> Byte?): AtomicResult<Byte> {
        return tryUpdate(setOrder, fetchOrder, f)
    }

    /**
     * Fetches the value, applies a function to it that it return a new value.
     * The new value is stored and the old value is returned.
     *
     * Note: This may call the function multiple times if the value has been changed from other threads in
     * the meantime, but the function will have been applied only once to the stored value.
     *
     * `update` takes two [Ordering] arguments to describe the memory ordering of this operation.
     * The first describes the required ordering for when the operation finally succeeds while the second
     * describes the required ordering for loads. These correspond to the success and failure orderings of
     * respectively.
     *
     * Using [Acquire] as success ordering makes the store part
     * of this operation [Relaxed], and using [Release] makes the final successful load
     * [Relaxed]. The (failed) load ordering can only be [SeqCst], [Acquire] or [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Considerations
     *
     * [CAS operation]: https://en.wikipedia.org/wiki/Compare-and-swap
     * This method is not magic; it is not provided by the hardware, and does not act like a
     * critical section or mutex.
     *
     * It is implemented on top of an atomic [compare-and-swap operation], and thus is subject to
     * the usual drawbacks of CAS operations. In particular, be careful of the [ABA problem]
     * if this atomic integer is an index or more generally if knowledge of only the *bitwise value*
     * of the atomic is not in and of itself sufficient to ensure any required preconditions.
     *
     * [ABA Problem]: https://en.wikipedia.org/wiki/AbaProblem
     * [compare-and-swap operation]: https://en.wikipedia.org/wiki/Compare-and-swap
     *
     * # Examples
     *
     * assertEq(x.update(Ordering::SeqCst, Ordering::SeqCst, |x| x + 1), 7);
     * assertEq(x.update(Ordering::SeqCst, Ordering::SeqCst, |x| x + 1), 8);
     * assertEq(x.load(Ordering::SeqCst), 9);
     * ```kotlin
     */
    public fun update(setOrder: Ordering, fetchOrder: Ordering, f: (Byte) -> Byte): Byte {
        return tryUpdate(setOrder, fetchOrder, f).value
    }

    /**
     * Adds to the current value, returning the previous value.
     *
     * This operation wraps around on overflow.
     *
     * `fetchAdd` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchAdd(10, Ordering::SeqCst), 0);
     * assertEq(foo.load(Ordering::SeqCst), 10);
     * ```kotlin
     */
    public fun fetchAdd(value: Byte, order: Ordering): Byte {
        return update(order, Ordering.Relaxed) { previous -> (previous + value).toByte() }
    }

    /**
     * Subtracts from the current value, returning the previous value.
     *
     * This operation wraps around on overflow.
     *
     * `fetchSub` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchSub(10, Ordering::SeqCst), 20);
     * assertEq(foo.load(Ordering::SeqCst), 10);
     * ```kotlin
     */
    public fun fetchSub(value: Byte, order: Ordering): Byte {
        return update(order, Ordering.Relaxed) { previous -> (previous - value).toByte() }
    }

    /**
     * Bitwise "and" with the current value.
     *
     * Performs a bitwise "and" operation on the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchAnd` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchAnd(0b110011, Ordering::SeqCst), 0b101101);
     * assertEq(foo.load(Ordering::SeqCst), 0b100001);
     * ```kotlin
     */
    public fun fetchAnd(value: Byte, order: Ordering): Byte {
        return update(order, Ordering.Relaxed) { previous -> (previous.toLong() and value.toLong()).toByte() }
    }

    /**
     * Bitwise "or" with the current value.
     *
     * Performs a bitwise "or" operation on the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchOr` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchOr(0b110011, Ordering::SeqCst), 0b101101);
     * assertEq(foo.load(Ordering::SeqCst), 0b111111);
     * ```kotlin
     */
    public fun fetchOr(value: Byte, order: Ordering): Byte {
        return update(order, Ordering.Relaxed) { previous -> (previous.toLong() or value.toLong()).toByte() }
    }

    /**
     * Bitwise "xor" with the current value.
     *
     * Performs a bitwise "xor" operation on the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchXor` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchXor(0b110011, Ordering::SeqCst), 0b101101);
     * assertEq(foo.load(Ordering::SeqCst), 0b011110);
     * ```kotlin
     */
    public fun fetchXor(value: Byte, order: Ordering): Byte {
        return update(order, Ordering.Relaxed) { previous -> (previous.toLong() xor value.toLong()).toByte() }
    }

    /**
     * Bitwise "nand" with the current value.
     *
     * Performs a bitwise "nand" operation on the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchNand` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchNand(0x31, Ordering::SeqCst), 0x13);
     * assertEq(foo.load(Ordering::SeqCst), !(0x13 & 0x31));
     * ```kotlin
     */
    public fun fetchNand(value: Byte, order: Ordering): Byte {
        return update(order, Ordering.Relaxed) { previous -> ((previous.toLong() and value.toLong()).inv()).toByte() }
    }

    /**
     * Minimum with the current value.
     *
     * Finds the minimum of the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchMin` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchMin(42, Ordering::Relaxed), 23);
     * assertEq(foo.load(Ordering::Relaxed), 23);
     * assertEq(foo.fetchMin(22, Ordering::Relaxed), 23);
     * assertEq(foo.load(Ordering::Relaxed), 22);
     * ```kotlin
     * If you want to obtain the minimum value in one step, you can import the following: val bar = 12; val minFoo = foo.fetchMin(bar, Ordering.SeqCst).min(bar); assertEq(minFoo, 12);
     * ```
     */
    public fun fetchMin(value: Byte, order: Ordering): Byte {
        return update(order, Ordering.Relaxed) { previous -> (minOf(previous, (value).toByte())).toByte() }
    }

    /**
     * Maximum with the current value.
     *
     * Finds the maximum of the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchMax` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchMax(42, Ordering::SeqCst), 23);
     * assertEq(foo.load(Ordering::SeqCst), 42);
     * ```kotlin
     * If you want to obtain the maximum value in one step, you can import the following: val bar = 42; val maxFoo = foo.fetchMax(bar, Ordering.SeqCst).max(bar); assert(maxFoo == 42);
     * ```
     */
    public fun fetchMax(value: Byte, order: Ordering): Byte {
        return update(order, Ordering.Relaxed) { previous -> (maxOf(previous, (value).toByte())).toByte() }
    }

    public companion object {
        public fun new(value: Byte): AtomicI8 = AtomicI8(value)
    }
}

public fun defaultAtomicI8(): AtomicI8 = AtomicI8(0)
public fun fromAtomicI8(value: Byte): AtomicI8 = AtomicI8(value)

public class AtomicU8(value: UByte) {
    private val cell = KotlinAtomicLong((value).toUByte().toLong())

    /**
     * Loads a value from the atomic integer.
     *
     * `load` takes an [Ordering] argument which describes the memory ordering of this operation.
     * Possible values are [SeqCst], [Acquire] and [Relaxed].
     *
     * # Panics
     *
     * Panics if `order` is [Release] or [AcqRel].
     *
     * # Examples
     *
     * assertEq(someVar.load(Ordering::Relaxed), 5);
     * ```kotlin
     */
    public fun load(order: Ordering = Ordering.SeqCst): UByte {
        checkAtomicLoadOrdering(order)
        return (cell.load()).toUByte()
    }

    /**
     * Stores a value into the atomic integer.
     *
     * `store` takes an [Ordering] argument which describes the memory ordering of this operation.
     *  Possible values are [SeqCst], [Release] and [Relaxed].
     *
     * # Panics
     *
     * Panics if `order` is [Acquire] or [AcqRel].
     *
     * # Examples
     *
     * someVar.store(10, Ordering::Relaxed);
     * assertEq(someVar.load(Ordering::Relaxed), 10);
     * ```kotlin
     */
    public fun store(value: UByte, order: Ordering = Ordering.SeqCst) {
        checkAtomicStoreOrdering(order)
        cell.store((value).toUByte().toLong())
    }

    /**
     * Stores a value into the atomic integer, returning the previous value.
     *
     * `swap` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(someVar.swap(10, Ordering::Relaxed), 5);
     * ```kotlin
     */
    public fun swap(value: UByte, order: Ordering = Ordering.SeqCst): UByte {
        return update(order, Ordering.Relaxed) { value }
    }

    /**
     * Consumes the atomic and returns the contained value.
     *
     * This is safe because passing `self` by value guarantees that no other threads are
     * concurrently accessing the atomic data.
     *
     * # Examples
     *
     * assertEq(someVar.intoInner(), 5);
     * ```kotlin
     */
    public fun intoInner(): UByte {
        return (cell.load()).toUByte()
    }

    /**
     * Stores a value into the atomic integer if the current value is the same as
     * the `current` value.
     *
     * The return value is a result indicating whether the new value was written and
     * containing the previous value. On success this value is guaranteed to be equal to
     * `current`.
     *
     * `compareExchange` takes two [Ordering] arguments to describe the memory
     * ordering of this operation. `success` describes the required ordering for the
     * read-modify-write operation that takes place if the comparison with `current` succeeds.
     * `failure` describes the required ordering for the load operation that takes place when
     * the comparison fails. Using [Acquire] as success ordering makes the store part
     * of this operation [Relaxed], and using [Release] makes the successful load
     * [Relaxed]. The failure ordering can only be [SeqCst], [Acquire] or [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(someVar.compareExchange(5, 10,
     *                                      Ordering::Acquire,
     *                                      Ordering::Relaxed),
     *            Ok(5));
     * assertEq(someVar.load(Ordering::Relaxed), 10);
     *
     * assertEq(someVar.compareExchange(6, 12,
     *                                      Ordering::SeqCst,
     *                                      Ordering::Acquire),
     *            Err(10));
     * assertEq(someVar.load(Ordering::Relaxed), 10);
     * ```kotlin
     *
     * `compareExchange` is a [compare-and-swap operation] and thus exhibits the usual downsides
     * of CAS operations.In particular, a load of the value followed by a successful
     * `compareExchange` with the previous load *does not ensure* that other threads have not
     * changed the value in the interim !This is usually important when the * equality * check in
     * the `compareExchange` is being used to check the *identity* of a value, but equality
     * does not necessarily imply identity.This is a particularly common case for pointers, as
     * a pointer holding the same address does not imply that the same object exists at that
     * address! In this case, `compareExchange` can lead to the [ABA problem].
     *
     * [ABA Problem]: https:
     * [compare - and - swap operation]: https:
     * ```
     */
    public fun compareExchange(current: UByte, new: UByte, success: Ordering, failure: Ordering): AtomicResult<UByte> {
        checkAtomicFailureOrdering(failure)
        // Every success ordering is valid for an RMW; Kotlin performs SeqCst.
        strongestFailureOrdering(success)
        val previous = cell.compareAndExchange((current).toUByte().toLong(), (new).toUByte().toLong())
        return AtomicResult((previous).toUByte(), previous == (current).toUByte().toLong())
    }

    /**
     * Stores a value into the atomic integer if the current value is the same as
     * the `current` value.
     *
     * this function is allowed to spuriously fail even
     * when the comparison succeeds, which can result in more efficient code on some
     * platforms. The return value is a result indicating whether the new value was
     * written and containing the previous value.
     *
     * `compareExchangeWeak` takes two [Ordering] arguments to describe the memory
     * ordering of this operation. `success` describes the required ordering for the
     * read-modify-write operation that takes place if the comparison with `current` succeeds.
     * `failure` describes the required ordering for the load operation that takes place when
     * the comparison fails. Using [Acquire] as success ordering makes the store part
     * of this operation [Relaxed], and using [Release] makes the successful load
     * [Relaxed]. The failure ordering can only be [SeqCst], [Acquire] or [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * let mut old = val.load(Ordering::Relaxed);
     * loop {
     *     let new = old * 2;
     *     match val.compareExchangeWeak(old, new, Ordering::SeqCst, Ordering::Relaxed) {
     *         Ok(_) => break,
     *         Err(x) => old = x,
     *     }
     * }
     * ```kotlin
     *
     * `compareExchange` is a [compare-and-swap operation] and thus exhibits the usual downsides
     * of CAS operations.In particular, a load of the value followed by a successful
     * `compareExchange` with the previous load *does not ensure* that other threads have not
     * changed the value in the interim.This is usually important when the * equality * check in
     * the `compareExchange` is being used to check the *identity* of a value, but equality
     * does not necessarily imply identity.This is a particularly common case for pointers, as
     * a pointer holding the same address does not imply that the same object exists at that
     * address! In this case, `compareExchange` can lead to the [ABA problem].
     *
     * [ABA Problem]: https:
     * [compare - and - swap operation]: https:
     * ```
     */
    public fun compareExchangeWeak(current: UByte, new: UByte, success: Ordering, failure: Ordering): AtomicResult<UByte> {
        return compareExchange(current, new, success, failure)
    }

    /**
     * Stores a value into the atomic integer if the current value is the same as
     * the `current` value.
     *
     * The return value is always the previous value. If it is equal to `current`, then the
     * value was updated.
     *
     * `compareAndSwap` also takes an [Ordering] argument which describes the memory
     * ordering of this operation. Notice that even when using [AcqRel], the operation
     * might fail and hence just perform an `Acquire` load, but not have `Release` semantics.
     * Using [Acquire] makes the store part of this operation [Relaxed] if it
     * happens, and using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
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
     * `compareExchange(...).unwrapOrElse(| x | x)` to recover the behavior of `compareAndSwap`,
     * but in most cases it is more idiomatic to check whether the return value is `Ok` or `Err`
     * rather than to infer success vs failure based on the value that was read.
     *
     * During migration, consider whether it makes sense to use `compareExchangeWeak` instead.
     * `compareExchangeWeak` is allowed to fail spuriously even when the comparison succeeds,
     * which allows the compiler to generate better assembly code when the compare and swap
     * is used in a loop.
     *
     * # Examples
     *
     * assertEq(someVar.compareAndSwap(5, 10, Ordering::Relaxed), 5);
     * assertEq(someVar.load(Ordering::Relaxed), 10);
     *
     * assertEq(someVar.compareAndSwap(6, 12, Ordering::Relaxed), 10);
     * assertEq(someVar.load(Ordering::Relaxed), 10);
     * ```kotlin
     */
    public fun compareAndSwap(current: UByte, new: UByte, order: Ordering): UByte {
        return compareExchange(current, new, order, strongestFailureOrdering(order)).value
    }

    /**
     * Fetches the value, and applies a function to it that returns an optional
     * new value. Returns a `Result` of `Ok(previousValue)` if the function returned `Some(_)`, else
     * `Err(previousValue)`.
     *
     * Note: This may call the function multiple times if the value has been changed from other threads in
     * the meantime, as long as the function returns `Some(_)`, but the function will have been applied
     * only once to the stored value.
     *
     * `tryUpdate` takes two [Ordering] arguments to describe the memory ordering of this operation.
     * The first describes the required ordering for when the operation finally succeeds while the second
     * describes the required ordering for loads. These correspond to the success and failure orderings of
     * respectively.
     *
     * Using [Acquire] as success ordering makes the store part
     * of this operation [Relaxed], and using [Release] makes the final successful load
     * [Relaxed]. The (failed) load ordering can only be [SeqCst], [Acquire] or [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Considerations
     *
     * This method is not magic; it is not provided by the hardware, and does not act like a
     * critical section or mutex.
     *
     * It is implemented on top of an atomic [compare-and-swap operation], and thus is subject to
     * the usual drawbacks of CAS operations. In particular, be careful of the [ABA problem]
     * if this atomic integer is an index or more generally if knowledge of only the *bitwise value*
     * of the atomic is not in and of itself sufficient to ensure any required preconditions.
     *
     * [ABA Problem]: https://en.wikipedia.org/wiki/AbaProblem
     * [compare-and-swap operation]: https://en.wikipedia.org/wiki/Compare-and-swap
     *
     * # Examples
     *
     * assertEq(x.tryUpdate(Ordering::SeqCst, Ordering::SeqCst, |_| None), Err(7));
     * assertEq(x.tryUpdate(Ordering::SeqCst, Ordering::SeqCst, |x| Some(x + 1)), Ok(7));
     * assertEq(x.tryUpdate(Ordering::SeqCst, Ordering::SeqCst, |x| Some(x + 1)), Ok(8));
     * assertEq(x.load(Ordering::SeqCst), 9);
     * ```kotlin
     */
    public fun tryUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (UByte) -> UByte?): AtomicResult<UByte> {
        checkAtomicFailureOrdering(fetchOrder)
        var previous = load(fetchOrder)
        while (true) {
            val next = f(previous) ?: return AtomicResult(previous, false)
            val result = compareExchangeWeak(previous, next, setOrder, fetchOrder)
            if (result.success) return result
            previous = result.value
        }
    }

    /**
     * An alias for
     * .
     */
    public fun fetchUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (UByte) -> UByte?): AtomicResult<UByte> {
        return tryUpdate(setOrder, fetchOrder, f)
    }

    /**
     * Fetches the value, applies a function to it that it return a new value.
     * The new value is stored and the old value is returned.
     *
     * Note: This may call the function multiple times if the value has been changed from other threads in
     * the meantime, but the function will have been applied only once to the stored value.
     *
     * `update` takes two [Ordering] arguments to describe the memory ordering of this operation.
     * The first describes the required ordering for when the operation finally succeeds while the second
     * describes the required ordering for loads. These correspond to the success and failure orderings of
     * respectively.
     *
     * Using [Acquire] as success ordering makes the store part
     * of this operation [Relaxed], and using [Release] makes the final successful load
     * [Relaxed]. The (failed) load ordering can only be [SeqCst], [Acquire] or [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Considerations
     *
     * [CAS operation]: https://en.wikipedia.org/wiki/Compare-and-swap
     * This method is not magic; it is not provided by the hardware, and does not act like a
     * critical section or mutex.
     *
     * It is implemented on top of an atomic [compare-and-swap operation], and thus is subject to
     * the usual drawbacks of CAS operations. In particular, be careful of the [ABA problem]
     * if this atomic integer is an index or more generally if knowledge of only the *bitwise value*
     * of the atomic is not in and of itself sufficient to ensure any required preconditions.
     *
     * [ABA Problem]: https://en.wikipedia.org/wiki/AbaProblem
     * [compare-and-swap operation]: https://en.wikipedia.org/wiki/Compare-and-swap
     *
     * # Examples
     *
     * assertEq(x.update(Ordering::SeqCst, Ordering::SeqCst, |x| x + 1), 7);
     * assertEq(x.update(Ordering::SeqCst, Ordering::SeqCst, |x| x + 1), 8);
     * assertEq(x.load(Ordering::SeqCst), 9);
     * ```kotlin
     */
    public fun update(setOrder: Ordering, fetchOrder: Ordering, f: (UByte) -> UByte): UByte {
        return tryUpdate(setOrder, fetchOrder, f).value
    }

    /**
     * Adds to the current value, returning the previous value.
     *
     * This operation wraps around on overflow.
     *
     * `fetchAdd` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchAdd(10, Ordering::SeqCst), 0);
     * assertEq(foo.load(Ordering::SeqCst), 10);
     * ```kotlin
     */
    public fun fetchAdd(value: UByte, order: Ordering): UByte {
        return update(order, Ordering.Relaxed) { previous -> (previous + value).toUByte() }
    }

    /**
     * Subtracts from the current value, returning the previous value.
     *
     * This operation wraps around on overflow.
     *
     * `fetchSub` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchSub(10, Ordering::SeqCst), 20);
     * assertEq(foo.load(Ordering::SeqCst), 10);
     * ```kotlin
     */
    public fun fetchSub(value: UByte, order: Ordering): UByte {
        return update(order, Ordering.Relaxed) { previous -> (previous - value).toUByte() }
    }

    /**
     * Bitwise "and" with the current value.
     *
     * Performs a bitwise "and" operation on the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchAnd` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchAnd(0b110011, Ordering::SeqCst), 0b101101);
     * assertEq(foo.load(Ordering::SeqCst), 0b100001);
     * ```kotlin
     */
    public fun fetchAnd(value: UByte, order: Ordering): UByte {
        return update(order, Ordering.Relaxed) { previous -> (previous.toLong() and value.toLong()).toUByte() }
    }

    /**
     * Bitwise "or" with the current value.
     *
     * Performs a bitwise "or" operation on the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchOr` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchOr(0b110011, Ordering::SeqCst), 0b101101);
     * assertEq(foo.load(Ordering::SeqCst), 0b111111);
     * ```kotlin
     */
    public fun fetchOr(value: UByte, order: Ordering): UByte {
        return update(order, Ordering.Relaxed) { previous -> (previous.toLong() or value.toLong()).toUByte() }
    }

    /**
     * Bitwise "xor" with the current value.
     *
     * Performs a bitwise "xor" operation on the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchXor` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchXor(0b110011, Ordering::SeqCst), 0b101101);
     * assertEq(foo.load(Ordering::SeqCst), 0b011110);
     * ```kotlin
     */
    public fun fetchXor(value: UByte, order: Ordering): UByte {
        return update(order, Ordering.Relaxed) { previous -> (previous.toLong() xor value.toLong()).toUByte() }
    }

    /**
     * Bitwise "nand" with the current value.
     *
     * Performs a bitwise "nand" operation on the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchNand` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchNand(0x31, Ordering::SeqCst), 0x13);
     * assertEq(foo.load(Ordering::SeqCst), !(0x13 & 0x31));
     * ```kotlin
     */
    public fun fetchNand(value: UByte, order: Ordering): UByte {
        return update(order, Ordering.Relaxed) { previous -> ((previous.toLong() and value.toLong()).inv()).toUByte() }
    }

    /**
     * Minimum with the current value.
     *
     * Finds the minimum of the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchMin` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchMin(42, Ordering::Relaxed), 23);
     * assertEq(foo.load(Ordering::Relaxed), 23);
     * assertEq(foo.fetchMin(22, Ordering::Relaxed), 23);
     * assertEq(foo.load(Ordering::Relaxed), 22);
     * ```kotlin
     * If you want to obtain the minimum value in one step, you can import the following: val bar = 12; val minFoo = foo.fetchMin(bar, Ordering.SeqCst).min(bar); assertEq(minFoo, 12);
     * ```
     */
    public fun fetchMin(value: UByte, order: Ordering): UByte {
        return update(order, Ordering.Relaxed) { previous -> (minOf(previous, (value).toUByte())).toUByte() }
    }

    /**
     * Maximum with the current value.
     *
     * Finds the maximum of the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchMax` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchMax(42, Ordering::SeqCst), 23);
     * assertEq(foo.load(Ordering::SeqCst), 42);
     * ```kotlin
     * If you want to obtain the maximum value in one step, you can import the following: val bar = 42; val maxFoo = foo.fetchMax(bar, Ordering.SeqCst).max(bar); assert(maxFoo == 42);
     * ```
     */
    public fun fetchMax(value: UByte, order: Ordering): UByte {
        return update(order, Ordering.Relaxed) { previous -> (maxOf(previous, (value).toUByte())).toUByte() }
    }

    public companion object {
        public fun new(value: UByte): AtomicU8 = AtomicU8(value)
    }
}

public fun defaultAtomicU8(): AtomicU8 = AtomicU8(0u)
public fun fromAtomicU8(value: UByte): AtomicU8 = AtomicU8(value)

public class AtomicI16(value: Short) {
    private val cell = KotlinAtomicLong((value).toShort().toLong())

    /**
     * Loads a value from the atomic integer.
     *
     * `load` takes an [Ordering] argument which describes the memory ordering of this operation.
     * Possible values are [SeqCst], [Acquire] and [Relaxed].
     *
     * # Panics
     *
     * Panics if `order` is [Release] or [AcqRel].
     *
     * # Examples
     *
     * assertEq(someVar.load(Ordering::Relaxed), 5);
     * ```kotlin
     */
    public fun load(order: Ordering = Ordering.SeqCst): Short {
        checkAtomicLoadOrdering(order)
        return (cell.load()).toShort()
    }

    /**
     * Stores a value into the atomic integer.
     *
     * `store` takes an [Ordering] argument which describes the memory ordering of this operation.
     *  Possible values are [SeqCst], [Release] and [Relaxed].
     *
     * # Panics
     *
     * Panics if `order` is [Acquire] or [AcqRel].
     *
     * # Examples
     *
     * someVar.store(10, Ordering::Relaxed);
     * assertEq(someVar.load(Ordering::Relaxed), 10);
     * ```kotlin
     */
    public fun store(value: Short, order: Ordering = Ordering.SeqCst) {
        checkAtomicStoreOrdering(order)
        cell.store((value).toShort().toLong())
    }

    /**
     * Stores a value into the atomic integer, returning the previous value.
     *
     * `swap` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(someVar.swap(10, Ordering::Relaxed), 5);
     * ```kotlin
     */
    public fun swap(value: Short, order: Ordering = Ordering.SeqCst): Short {
        return update(order, Ordering.Relaxed) { value }
    }

    /**
     * Consumes the atomic and returns the contained value.
     *
     * This is safe because passing `self` by value guarantees that no other threads are
     * concurrently accessing the atomic data.
     *
     * # Examples
     *
     * assertEq(someVar.intoInner(), 5);
     * ```kotlin
     */
    public fun intoInner(): Short {
        return (cell.load()).toShort()
    }

    /**
     * Stores a value into the atomic integer if the current value is the same as
     * the `current` value.
     *
     * The return value is a result indicating whether the new value was written and
     * containing the previous value. On success this value is guaranteed to be equal to
     * `current`.
     *
     * `compareExchange` takes two [Ordering] arguments to describe the memory
     * ordering of this operation. `success` describes the required ordering for the
     * read-modify-write operation that takes place if the comparison with `current` succeeds.
     * `failure` describes the required ordering for the load operation that takes place when
     * the comparison fails. Using [Acquire] as success ordering makes the store part
     * of this operation [Relaxed], and using [Release] makes the successful load
     * [Relaxed]. The failure ordering can only be [SeqCst], [Acquire] or [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(someVar.compareExchange(5, 10,
     *                                      Ordering::Acquire,
     *                                      Ordering::Relaxed),
     *            Ok(5));
     * assertEq(someVar.load(Ordering::Relaxed), 10);
     *
     * assertEq(someVar.compareExchange(6, 12,
     *                                      Ordering::SeqCst,
     *                                      Ordering::Acquire),
     *            Err(10));
     * assertEq(someVar.load(Ordering::Relaxed), 10);
     * ```kotlin
     *
     * `compareExchange` is a [compare-and-swap operation] and thus exhibits the usual downsides
     * of CAS operations.In particular, a load of the value followed by a successful
     * `compareExchange` with the previous load *does not ensure* that other threads have not
     * changed the value in the interim !This is usually important when the * equality * check in
     * the `compareExchange` is being used to check the *identity* of a value, but equality
     * does not necessarily imply identity.This is a particularly common case for pointers, as
     * a pointer holding the same address does not imply that the same object exists at that
     * address! In this case, `compareExchange` can lead to the [ABA problem].
     *
     * [ABA Problem]: https:
     * [compare - and - swap operation]: https:
     * ```
     */
    public fun compareExchange(current: Short, new: Short, success: Ordering, failure: Ordering): AtomicResult<Short> {
        checkAtomicFailureOrdering(failure)
        // Every success ordering is valid for an RMW; Kotlin performs SeqCst.
        strongestFailureOrdering(success)
        val previous = cell.compareAndExchange((current).toShort().toLong(), (new).toShort().toLong())
        return AtomicResult((previous).toShort(), previous == (current).toShort().toLong())
    }

    /**
     * Stores a value into the atomic integer if the current value is the same as
     * the `current` value.
     *
     * this function is allowed to spuriously fail even
     * when the comparison succeeds, which can result in more efficient code on some
     * platforms. The return value is a result indicating whether the new value was
     * written and containing the previous value.
     *
     * `compareExchangeWeak` takes two [Ordering] arguments to describe the memory
     * ordering of this operation. `success` describes the required ordering for the
     * read-modify-write operation that takes place if the comparison with `current` succeeds.
     * `failure` describes the required ordering for the load operation that takes place when
     * the comparison fails. Using [Acquire] as success ordering makes the store part
     * of this operation [Relaxed], and using [Release] makes the successful load
     * [Relaxed]. The failure ordering can only be [SeqCst], [Acquire] or [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * let mut old = val.load(Ordering::Relaxed);
     * loop {
     *     let new = old * 2;
     *     match val.compareExchangeWeak(old, new, Ordering::SeqCst, Ordering::Relaxed) {
     *         Ok(_) => break,
     *         Err(x) => old = x,
     *     }
     * }
     * ```kotlin
     *
     * `compareExchange` is a [compare-and-swap operation] and thus exhibits the usual downsides
     * of CAS operations.In particular, a load of the value followed by a successful
     * `compareExchange` with the previous load *does not ensure* that other threads have not
     * changed the value in the interim.This is usually important when the * equality * check in
     * the `compareExchange` is being used to check the *identity* of a value, but equality
     * does not necessarily imply identity.This is a particularly common case for pointers, as
     * a pointer holding the same address does not imply that the same object exists at that
     * address! In this case, `compareExchange` can lead to the [ABA problem].
     *
     * [ABA Problem]: https:
     * [compare - and - swap operation]: https:
     * ```
     */
    public fun compareExchangeWeak(current: Short, new: Short, success: Ordering, failure: Ordering): AtomicResult<Short> {
        return compareExchange(current, new, success, failure)
    }

    /**
     * Stores a value into the atomic integer if the current value is the same as
     * the `current` value.
     *
     * The return value is always the previous value. If it is equal to `current`, then the
     * value was updated.
     *
     * `compareAndSwap` also takes an [Ordering] argument which describes the memory
     * ordering of this operation. Notice that even when using [AcqRel], the operation
     * might fail and hence just perform an `Acquire` load, but not have `Release` semantics.
     * Using [Acquire] makes the store part of this operation [Relaxed] if it
     * happens, and using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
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
     * `compareExchange(...).unwrapOrElse(| x | x)` to recover the behavior of `compareAndSwap`,
     * but in most cases it is more idiomatic to check whether the return value is `Ok` or `Err`
     * rather than to infer success vs failure based on the value that was read.
     *
     * During migration, consider whether it makes sense to use `compareExchangeWeak` instead.
     * `compareExchangeWeak` is allowed to fail spuriously even when the comparison succeeds,
     * which allows the compiler to generate better assembly code when the compare and swap
     * is used in a loop.
     *
     * # Examples
     *
     * assertEq(someVar.compareAndSwap(5, 10, Ordering::Relaxed), 5);
     * assertEq(someVar.load(Ordering::Relaxed), 10);
     *
     * assertEq(someVar.compareAndSwap(6, 12, Ordering::Relaxed), 10);
     * assertEq(someVar.load(Ordering::Relaxed), 10);
     * ```kotlin
     */
    public fun compareAndSwap(current: Short, new: Short, order: Ordering): Short {
        return compareExchange(current, new, order, strongestFailureOrdering(order)).value
    }

    /**
     * Fetches the value, and applies a function to it that returns an optional
     * new value. Returns a `Result` of `Ok(previousValue)` if the function returned `Some(_)`, else
     * `Err(previousValue)`.
     *
     * Note: This may call the function multiple times if the value has been changed from other threads in
     * the meantime, as long as the function returns `Some(_)`, but the function will have been applied
     * only once to the stored value.
     *
     * `tryUpdate` takes two [Ordering] arguments to describe the memory ordering of this operation.
     * The first describes the required ordering for when the operation finally succeeds while the second
     * describes the required ordering for loads. These correspond to the success and failure orderings of
     * respectively.
     *
     * Using [Acquire] as success ordering makes the store part
     * of this operation [Relaxed], and using [Release] makes the final successful load
     * [Relaxed]. The (failed) load ordering can only be [SeqCst], [Acquire] or [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Considerations
     *
     * This method is not magic; it is not provided by the hardware, and does not act like a
     * critical section or mutex.
     *
     * It is implemented on top of an atomic [compare-and-swap operation], and thus is subject to
     * the usual drawbacks of CAS operations. In particular, be careful of the [ABA problem]
     * if this atomic integer is an index or more generally if knowledge of only the *bitwise value*
     * of the atomic is not in and of itself sufficient to ensure any required preconditions.
     *
     * [ABA Problem]: https://en.wikipedia.org/wiki/AbaProblem
     * [compare-and-swap operation]: https://en.wikipedia.org/wiki/Compare-and-swap
     *
     * # Examples
     *
     * assertEq(x.tryUpdate(Ordering::SeqCst, Ordering::SeqCst, |_| None), Err(7));
     * assertEq(x.tryUpdate(Ordering::SeqCst, Ordering::SeqCst, |x| Some(x + 1)), Ok(7));
     * assertEq(x.tryUpdate(Ordering::SeqCst, Ordering::SeqCst, |x| Some(x + 1)), Ok(8));
     * assertEq(x.load(Ordering::SeqCst), 9);
     * ```kotlin
     */
    public fun tryUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (Short) -> Short?): AtomicResult<Short> {
        checkAtomicFailureOrdering(fetchOrder)
        var previous = load(fetchOrder)
        while (true) {
            val next = f(previous) ?: return AtomicResult(previous, false)
            val result = compareExchangeWeak(previous, next, setOrder, fetchOrder)
            if (result.success) return result
            previous = result.value
        }
    }

    /**
     * An alias for
     * .
     */
    public fun fetchUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (Short) -> Short?): AtomicResult<Short> {
        return tryUpdate(setOrder, fetchOrder, f)
    }

    /**
     * Fetches the value, applies a function to it that it return a new value.
     * The new value is stored and the old value is returned.
     *
     * Note: This may call the function multiple times if the value has been changed from other threads in
     * the meantime, but the function will have been applied only once to the stored value.
     *
     * `update` takes two [Ordering] arguments to describe the memory ordering of this operation.
     * The first describes the required ordering for when the operation finally succeeds while the second
     * describes the required ordering for loads. These correspond to the success and failure orderings of
     * respectively.
     *
     * Using [Acquire] as success ordering makes the store part
     * of this operation [Relaxed], and using [Release] makes the final successful load
     * [Relaxed]. The (failed) load ordering can only be [SeqCst], [Acquire] or [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Considerations
     *
     * [CAS operation]: https://en.wikipedia.org/wiki/Compare-and-swap
     * This method is not magic; it is not provided by the hardware, and does not act like a
     * critical section or mutex.
     *
     * It is implemented on top of an atomic [compare-and-swap operation], and thus is subject to
     * the usual drawbacks of CAS operations. In particular, be careful of the [ABA problem]
     * if this atomic integer is an index or more generally if knowledge of only the *bitwise value*
     * of the atomic is not in and of itself sufficient to ensure any required preconditions.
     *
     * [ABA Problem]: https://en.wikipedia.org/wiki/AbaProblem
     * [compare-and-swap operation]: https://en.wikipedia.org/wiki/Compare-and-swap
     *
     * # Examples
     *
     * assertEq(x.update(Ordering::SeqCst, Ordering::SeqCst, |x| x + 1), 7);
     * assertEq(x.update(Ordering::SeqCst, Ordering::SeqCst, |x| x + 1), 8);
     * assertEq(x.load(Ordering::SeqCst), 9);
     * ```kotlin
     */
    public fun update(setOrder: Ordering, fetchOrder: Ordering, f: (Short) -> Short): Short {
        return tryUpdate(setOrder, fetchOrder, f).value
    }

    /**
     * Adds to the current value, returning the previous value.
     *
     * This operation wraps around on overflow.
     *
     * `fetchAdd` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchAdd(10, Ordering::SeqCst), 0);
     * assertEq(foo.load(Ordering::SeqCst), 10);
     * ```kotlin
     */
    public fun fetchAdd(value: Short, order: Ordering): Short {
        return update(order, Ordering.Relaxed) { previous -> (previous + value).toShort() }
    }

    /**
     * Subtracts from the current value, returning the previous value.
     *
     * This operation wraps around on overflow.
     *
     * `fetchSub` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchSub(10, Ordering::SeqCst), 20);
     * assertEq(foo.load(Ordering::SeqCst), 10);
     * ```kotlin
     */
    public fun fetchSub(value: Short, order: Ordering): Short {
        return update(order, Ordering.Relaxed) { previous -> (previous - value).toShort() }
    }

    /**
     * Bitwise "and" with the current value.
     *
     * Performs a bitwise "and" operation on the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchAnd` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchAnd(0b110011, Ordering::SeqCst), 0b101101);
     * assertEq(foo.load(Ordering::SeqCst), 0b100001);
     * ```kotlin
     */
    public fun fetchAnd(value: Short, order: Ordering): Short {
        return update(order, Ordering.Relaxed) { previous -> (previous.toLong() and value.toLong()).toShort() }
    }

    /**
     * Bitwise "or" with the current value.
     *
     * Performs a bitwise "or" operation on the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchOr` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchOr(0b110011, Ordering::SeqCst), 0b101101);
     * assertEq(foo.load(Ordering::SeqCst), 0b111111);
     * ```kotlin
     */
    public fun fetchOr(value: Short, order: Ordering): Short {
        return update(order, Ordering.Relaxed) { previous -> (previous.toLong() or value.toLong()).toShort() }
    }

    /**
     * Bitwise "xor" with the current value.
     *
     * Performs a bitwise "xor" operation on the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchXor` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchXor(0b110011, Ordering::SeqCst), 0b101101);
     * assertEq(foo.load(Ordering::SeqCst), 0b011110);
     * ```kotlin
     */
    public fun fetchXor(value: Short, order: Ordering): Short {
        return update(order, Ordering.Relaxed) { previous -> (previous.toLong() xor value.toLong()).toShort() }
    }

    /**
     * Bitwise "nand" with the current value.
     *
     * Performs a bitwise "nand" operation on the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchNand` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchNand(0x31, Ordering::SeqCst), 0x13);
     * assertEq(foo.load(Ordering::SeqCst), !(0x13 & 0x31));
     * ```kotlin
     */
    public fun fetchNand(value: Short, order: Ordering): Short {
        return update(order, Ordering.Relaxed) { previous -> ((previous.toLong() and value.toLong()).inv()).toShort() }
    }

    /**
     * Minimum with the current value.
     *
     * Finds the minimum of the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchMin` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchMin(42, Ordering::Relaxed), 23);
     * assertEq(foo.load(Ordering::Relaxed), 23);
     * assertEq(foo.fetchMin(22, Ordering::Relaxed), 23);
     * assertEq(foo.load(Ordering::Relaxed), 22);
     * ```kotlin
     * If you want to obtain the minimum value in one step, you can import the following: val bar = 12; val minFoo = foo.fetchMin(bar, Ordering.SeqCst).min(bar); assertEq(minFoo, 12);
     * ```
     */
    public fun fetchMin(value: Short, order: Ordering): Short {
        return update(order, Ordering.Relaxed) { previous -> (minOf(previous, (value).toShort())).toShort() }
    }

    /**
     * Maximum with the current value.
     *
     * Finds the maximum of the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchMax` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchMax(42, Ordering::SeqCst), 23);
     * assertEq(foo.load(Ordering::SeqCst), 42);
     * ```kotlin
     * If you want to obtain the maximum value in one step, you can import the following: val bar = 42; val maxFoo = foo.fetchMax(bar, Ordering.SeqCst).max(bar); assert(maxFoo == 42);
     * ```
     */
    public fun fetchMax(value: Short, order: Ordering): Short {
        return update(order, Ordering.Relaxed) { previous -> (maxOf(previous, (value).toShort())).toShort() }
    }

    public companion object {
        public fun new(value: Short): AtomicI16 = AtomicI16(value)
    }
}

public fun defaultAtomicI16(): AtomicI16 = AtomicI16(0)
public fun fromAtomicI16(value: Short): AtomicI16 = AtomicI16(value)

public class AtomicU16(value: UShort) {
    private val cell = KotlinAtomicLong((value).toUShort().toLong())

    /**
     * Loads a value from the atomic integer.
     *
     * `load` takes an [Ordering] argument which describes the memory ordering of this operation.
     * Possible values are [SeqCst], [Acquire] and [Relaxed].
     *
     * # Panics
     *
     * Panics if `order` is [Release] or [AcqRel].
     *
     * # Examples
     *
     * assertEq(someVar.load(Ordering::Relaxed), 5);
     * ```kotlin
     */
    public fun load(order: Ordering = Ordering.SeqCst): UShort {
        checkAtomicLoadOrdering(order)
        return (cell.load()).toUShort()
    }

    /**
     * Stores a value into the atomic integer.
     *
     * `store` takes an [Ordering] argument which describes the memory ordering of this operation.
     *  Possible values are [SeqCst], [Release] and [Relaxed].
     *
     * # Panics
     *
     * Panics if `order` is [Acquire] or [AcqRel].
     *
     * # Examples
     *
     * someVar.store(10, Ordering::Relaxed);
     * assertEq(someVar.load(Ordering::Relaxed), 10);
     * ```kotlin
     */
    public fun store(value: UShort, order: Ordering = Ordering.SeqCst) {
        checkAtomicStoreOrdering(order)
        cell.store((value).toUShort().toLong())
    }

    /**
     * Stores a value into the atomic integer, returning the previous value.
     *
     * `swap` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(someVar.swap(10, Ordering::Relaxed), 5);
     * ```kotlin
     */
    public fun swap(value: UShort, order: Ordering = Ordering.SeqCst): UShort {
        return update(order, Ordering.Relaxed) { value }
    }

    /**
     * Consumes the atomic and returns the contained value.
     *
     * This is safe because passing `self` by value guarantees that no other threads are
     * concurrently accessing the atomic data.
     *
     * # Examples
     *
     * assertEq(someVar.intoInner(), 5);
     * ```kotlin
     */
    public fun intoInner(): UShort {
        return (cell.load()).toUShort()
    }

    /**
     * Stores a value into the atomic integer if the current value is the same as
     * the `current` value.
     *
     * The return value is a result indicating whether the new value was written and
     * containing the previous value. On success this value is guaranteed to be equal to
     * `current`.
     *
     * `compareExchange` takes two [Ordering] arguments to describe the memory
     * ordering of this operation. `success` describes the required ordering for the
     * read-modify-write operation that takes place if the comparison with `current` succeeds.
     * `failure` describes the required ordering for the load operation that takes place when
     * the comparison fails. Using [Acquire] as success ordering makes the store part
     * of this operation [Relaxed], and using [Release] makes the successful load
     * [Relaxed]. The failure ordering can only be [SeqCst], [Acquire] or [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(someVar.compareExchange(5, 10,
     *                                      Ordering::Acquire,
     *                                      Ordering::Relaxed),
     *            Ok(5));
     * assertEq(someVar.load(Ordering::Relaxed), 10);
     *
     * assertEq(someVar.compareExchange(6, 12,
     *                                      Ordering::SeqCst,
     *                                      Ordering::Acquire),
     *            Err(10));
     * assertEq(someVar.load(Ordering::Relaxed), 10);
     * ```kotlin
     *
     * `compareExchange` is a [compare-and-swap operation] and thus exhibits the usual downsides
     * of CAS operations.In particular, a load of the value followed by a successful
     * `compareExchange` with the previous load *does not ensure* that other threads have not
     * changed the value in the interim !This is usually important when the * equality * check in
     * the `compareExchange` is being used to check the *identity* of a value, but equality
     * does not necessarily imply identity.This is a particularly common case for pointers, as
     * a pointer holding the same address does not imply that the same object exists at that
     * address! In this case, `compareExchange` can lead to the [ABA problem].
     *
     * [ABA Problem]: https:
     * [compare - and - swap operation]: https:
     * ```
     */
    public fun compareExchange(current: UShort, new: UShort, success: Ordering, failure: Ordering): AtomicResult<UShort> {
        checkAtomicFailureOrdering(failure)
        // Every success ordering is valid for an RMW; Kotlin performs SeqCst.
        strongestFailureOrdering(success)
        val previous = cell.compareAndExchange((current).toUShort().toLong(), (new).toUShort().toLong())
        return AtomicResult((previous).toUShort(), previous == (current).toUShort().toLong())
    }

    /**
     * Stores a value into the atomic integer if the current value is the same as
     * the `current` value.
     *
     * this function is allowed to spuriously fail even
     * when the comparison succeeds, which can result in more efficient code on some
     * platforms. The return value is a result indicating whether the new value was
     * written and containing the previous value.
     *
     * `compareExchangeWeak` takes two [Ordering] arguments to describe the memory
     * ordering of this operation. `success` describes the required ordering for the
     * read-modify-write operation that takes place if the comparison with `current` succeeds.
     * `failure` describes the required ordering for the load operation that takes place when
     * the comparison fails. Using [Acquire] as success ordering makes the store part
     * of this operation [Relaxed], and using [Release] makes the successful load
     * [Relaxed]. The failure ordering can only be [SeqCst], [Acquire] or [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * let mut old = val.load(Ordering::Relaxed);
     * loop {
     *     let new = old * 2;
     *     match val.compareExchangeWeak(old, new, Ordering::SeqCst, Ordering::Relaxed) {
     *         Ok(_) => break,
     *         Err(x) => old = x,
     *     }
     * }
     * ```kotlin
     *
     * `compareExchange` is a [compare-and-swap operation] and thus exhibits the usual downsides
     * of CAS operations.In particular, a load of the value followed by a successful
     * `compareExchange` with the previous load *does not ensure* that other threads have not
     * changed the value in the interim.This is usually important when the * equality * check in
     * the `compareExchange` is being used to check the *identity* of a value, but equality
     * does not necessarily imply identity.This is a particularly common case for pointers, as
     * a pointer holding the same address does not imply that the same object exists at that
     * address! In this case, `compareExchange` can lead to the [ABA problem].
     *
     * [ABA Problem]: https:
     * [compare - and - swap operation]: https:
     * ```
     */
    public fun compareExchangeWeak(current: UShort, new: UShort, success: Ordering, failure: Ordering): AtomicResult<UShort> {
        return compareExchange(current, new, success, failure)
    }

    /**
     * Stores a value into the atomic integer if the current value is the same as
     * the `current` value.
     *
     * The return value is always the previous value. If it is equal to `current`, then the
     * value was updated.
     *
     * `compareAndSwap` also takes an [Ordering] argument which describes the memory
     * ordering of this operation. Notice that even when using [AcqRel], the operation
     * might fail and hence just perform an `Acquire` load, but not have `Release` semantics.
     * Using [Acquire] makes the store part of this operation [Relaxed] if it
     * happens, and using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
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
     * `compareExchange(...).unwrapOrElse(| x | x)` to recover the behavior of `compareAndSwap`,
     * but in most cases it is more idiomatic to check whether the return value is `Ok` or `Err`
     * rather than to infer success vs failure based on the value that was read.
     *
     * During migration, consider whether it makes sense to use `compareExchangeWeak` instead.
     * `compareExchangeWeak` is allowed to fail spuriously even when the comparison succeeds,
     * which allows the compiler to generate better assembly code when the compare and swap
     * is used in a loop.
     *
     * # Examples
     *
     * assertEq(someVar.compareAndSwap(5, 10, Ordering::Relaxed), 5);
     * assertEq(someVar.load(Ordering::Relaxed), 10);
     *
     * assertEq(someVar.compareAndSwap(6, 12, Ordering::Relaxed), 10);
     * assertEq(someVar.load(Ordering::Relaxed), 10);
     * ```kotlin
     */
    public fun compareAndSwap(current: UShort, new: UShort, order: Ordering): UShort {
        return compareExchange(current, new, order, strongestFailureOrdering(order)).value
    }

    /**
     * Fetches the value, and applies a function to it that returns an optional
     * new value. Returns a `Result` of `Ok(previousValue)` if the function returned `Some(_)`, else
     * `Err(previousValue)`.
     *
     * Note: This may call the function multiple times if the value has been changed from other threads in
     * the meantime, as long as the function returns `Some(_)`, but the function will have been applied
     * only once to the stored value.
     *
     * `tryUpdate` takes two [Ordering] arguments to describe the memory ordering of this operation.
     * The first describes the required ordering for when the operation finally succeeds while the second
     * describes the required ordering for loads. These correspond to the success and failure orderings of
     * respectively.
     *
     * Using [Acquire] as success ordering makes the store part
     * of this operation [Relaxed], and using [Release] makes the final successful load
     * [Relaxed]. The (failed) load ordering can only be [SeqCst], [Acquire] or [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Considerations
     *
     * This method is not magic; it is not provided by the hardware, and does not act like a
     * critical section or mutex.
     *
     * It is implemented on top of an atomic [compare-and-swap operation], and thus is subject to
     * the usual drawbacks of CAS operations. In particular, be careful of the [ABA problem]
     * if this atomic integer is an index or more generally if knowledge of only the *bitwise value*
     * of the atomic is not in and of itself sufficient to ensure any required preconditions.
     *
     * [ABA Problem]: https://en.wikipedia.org/wiki/AbaProblem
     * [compare-and-swap operation]: https://en.wikipedia.org/wiki/Compare-and-swap
     *
     * # Examples
     *
     * assertEq(x.tryUpdate(Ordering::SeqCst, Ordering::SeqCst, |_| None), Err(7));
     * assertEq(x.tryUpdate(Ordering::SeqCst, Ordering::SeqCst, |x| Some(x + 1)), Ok(7));
     * assertEq(x.tryUpdate(Ordering::SeqCst, Ordering::SeqCst, |x| Some(x + 1)), Ok(8));
     * assertEq(x.load(Ordering::SeqCst), 9);
     * ```kotlin
     */
    public fun tryUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (UShort) -> UShort?): AtomicResult<UShort> {
        checkAtomicFailureOrdering(fetchOrder)
        var previous = load(fetchOrder)
        while (true) {
            val next = f(previous) ?: return AtomicResult(previous, false)
            val result = compareExchangeWeak(previous, next, setOrder, fetchOrder)
            if (result.success) return result
            previous = result.value
        }
    }

    /**
     * An alias for
     * .
     */
    public fun fetchUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (UShort) -> UShort?): AtomicResult<UShort> {
        return tryUpdate(setOrder, fetchOrder, f)
    }

    /**
     * Fetches the value, applies a function to it that it return a new value.
     * The new value is stored and the old value is returned.
     *
     * Note: This may call the function multiple times if the value has been changed from other threads in
     * the meantime, but the function will have been applied only once to the stored value.
     *
     * `update` takes two [Ordering] arguments to describe the memory ordering of this operation.
     * The first describes the required ordering for when the operation finally succeeds while the second
     * describes the required ordering for loads. These correspond to the success and failure orderings of
     * respectively.
     *
     * Using [Acquire] as success ordering makes the store part
     * of this operation [Relaxed], and using [Release] makes the final successful load
     * [Relaxed]. The (failed) load ordering can only be [SeqCst], [Acquire] or [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Considerations
     *
     * [CAS operation]: https://en.wikipedia.org/wiki/Compare-and-swap
     * This method is not magic; it is not provided by the hardware, and does not act like a
     * critical section or mutex.
     *
     * It is implemented on top of an atomic [compare-and-swap operation], and thus is subject to
     * the usual drawbacks of CAS operations. In particular, be careful of the [ABA problem]
     * if this atomic integer is an index or more generally if knowledge of only the *bitwise value*
     * of the atomic is not in and of itself sufficient to ensure any required preconditions.
     *
     * [ABA Problem]: https://en.wikipedia.org/wiki/AbaProblem
     * [compare-and-swap operation]: https://en.wikipedia.org/wiki/Compare-and-swap
     *
     * # Examples
     *
     * assertEq(x.update(Ordering::SeqCst, Ordering::SeqCst, |x| x + 1), 7);
     * assertEq(x.update(Ordering::SeqCst, Ordering::SeqCst, |x| x + 1), 8);
     * assertEq(x.load(Ordering::SeqCst), 9);
     * ```kotlin
     */
    public fun update(setOrder: Ordering, fetchOrder: Ordering, f: (UShort) -> UShort): UShort {
        return tryUpdate(setOrder, fetchOrder, f).value
    }

    /**
     * Adds to the current value, returning the previous value.
     *
     * This operation wraps around on overflow.
     *
     * `fetchAdd` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchAdd(10, Ordering::SeqCst), 0);
     * assertEq(foo.load(Ordering::SeqCst), 10);
     * ```kotlin
     */
    public fun fetchAdd(value: UShort, order: Ordering): UShort {
        return update(order, Ordering.Relaxed) { previous -> (previous + value).toUShort() }
    }

    /**
     * Subtracts from the current value, returning the previous value.
     *
     * This operation wraps around on overflow.
     *
     * `fetchSub` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchSub(10, Ordering::SeqCst), 20);
     * assertEq(foo.load(Ordering::SeqCst), 10);
     * ```kotlin
     */
    public fun fetchSub(value: UShort, order: Ordering): UShort {
        return update(order, Ordering.Relaxed) { previous -> (previous - value).toUShort() }
    }

    /**
     * Bitwise "and" with the current value.
     *
     * Performs a bitwise "and" operation on the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchAnd` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchAnd(0b110011, Ordering::SeqCst), 0b101101);
     * assertEq(foo.load(Ordering::SeqCst), 0b100001);
     * ```kotlin
     */
    public fun fetchAnd(value: UShort, order: Ordering): UShort {
        return update(order, Ordering.Relaxed) { previous -> (previous.toLong() and value.toLong()).toUShort() }
    }

    /**
     * Bitwise "or" with the current value.
     *
     * Performs a bitwise "or" operation on the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchOr` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchOr(0b110011, Ordering::SeqCst), 0b101101);
     * assertEq(foo.load(Ordering::SeqCst), 0b111111);
     * ```kotlin
     */
    public fun fetchOr(value: UShort, order: Ordering): UShort {
        return update(order, Ordering.Relaxed) { previous -> (previous.toLong() or value.toLong()).toUShort() }
    }

    /**
     * Bitwise "xor" with the current value.
     *
     * Performs a bitwise "xor" operation on the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchXor` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchXor(0b110011, Ordering::SeqCst), 0b101101);
     * assertEq(foo.load(Ordering::SeqCst), 0b011110);
     * ```kotlin
     */
    public fun fetchXor(value: UShort, order: Ordering): UShort {
        return update(order, Ordering.Relaxed) { previous -> (previous.toLong() xor value.toLong()).toUShort() }
    }

    /**
     * Bitwise "nand" with the current value.
     *
     * Performs a bitwise "nand" operation on the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchNand` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchNand(0x31, Ordering::SeqCst), 0x13);
     * assertEq(foo.load(Ordering::SeqCst), !(0x13 & 0x31));
     * ```kotlin
     */
    public fun fetchNand(value: UShort, order: Ordering): UShort {
        return update(order, Ordering.Relaxed) { previous -> ((previous.toLong() and value.toLong()).inv()).toUShort() }
    }

    /**
     * Minimum with the current value.
     *
     * Finds the minimum of the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchMin` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchMin(42, Ordering::Relaxed), 23);
     * assertEq(foo.load(Ordering::Relaxed), 23);
     * assertEq(foo.fetchMin(22, Ordering::Relaxed), 23);
     * assertEq(foo.load(Ordering::Relaxed), 22);
     * ```kotlin
     * If you want to obtain the minimum value in one step, you can import the following: val bar = 12; val minFoo = foo.fetchMin(bar, Ordering.SeqCst).min(bar); assertEq(minFoo, 12);
     * ```
     */
    public fun fetchMin(value: UShort, order: Ordering): UShort {
        return update(order, Ordering.Relaxed) { previous -> (minOf(previous, (value).toUShort())).toUShort() }
    }

    /**
     * Maximum with the current value.
     *
     * Finds the maximum of the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchMax` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchMax(42, Ordering::SeqCst), 23);
     * assertEq(foo.load(Ordering::SeqCst), 42);
     * ```kotlin
     * If you want to obtain the maximum value in one step, you can import the following: val bar = 42; val maxFoo = foo.fetchMax(bar, Ordering.SeqCst).max(bar); assert(maxFoo == 42);
     * ```
     */
    public fun fetchMax(value: UShort, order: Ordering): UShort {
        return update(order, Ordering.Relaxed) { previous -> (maxOf(previous, (value).toUShort())).toUShort() }
    }

    public companion object {
        public fun new(value: UShort): AtomicU16 = AtomicU16(value)
    }
}

public fun defaultAtomicU16(): AtomicU16 = AtomicU16(0u)
public fun fromAtomicU16(value: UShort): AtomicU16 = AtomicU16(value)

public class AtomicI32(value: Int) {
    private val cell = KotlinAtomicLong((value).toInt().toLong())

    /**
     * Loads a value from the atomic integer.
     *
     * `load` takes an [Ordering] argument which describes the memory ordering of this operation.
     * Possible values are [SeqCst], [Acquire] and [Relaxed].
     *
     * # Panics
     *
     * Panics if `order` is [Release] or [AcqRel].
     *
     * # Examples
     *
     * assertEq(someVar.load(Ordering::Relaxed), 5);
     * ```kotlin
     */
    public fun load(order: Ordering = Ordering.SeqCst): Int {
        checkAtomicLoadOrdering(order)
        return (cell.load()).toInt()
    }

    /**
     * Stores a value into the atomic integer.
     *
     * `store` takes an [Ordering] argument which describes the memory ordering of this operation.
     *  Possible values are [SeqCst], [Release] and [Relaxed].
     *
     * # Panics
     *
     * Panics if `order` is [Acquire] or [AcqRel].
     *
     * # Examples
     *
     * someVar.store(10, Ordering::Relaxed);
     * assertEq(someVar.load(Ordering::Relaxed), 10);
     * ```kotlin
     */
    public fun store(value: Int, order: Ordering = Ordering.SeqCst) {
        checkAtomicStoreOrdering(order)
        cell.store((value).toInt().toLong())
    }

    /**
     * Stores a value into the atomic integer, returning the previous value.
     *
     * `swap` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(someVar.swap(10, Ordering::Relaxed), 5);
     * ```kotlin
     */
    public fun swap(value: Int, order: Ordering = Ordering.SeqCst): Int {
        return update(order, Ordering.Relaxed) { value }
    }

    /**
     * Consumes the atomic and returns the contained value.
     *
     * This is safe because passing `self` by value guarantees that no other threads are
     * concurrently accessing the atomic data.
     *
     * # Examples
     *
     * assertEq(someVar.intoInner(), 5);
     * ```kotlin
     */
    public fun intoInner(): Int {
        return (cell.load()).toInt()
    }

    /**
     * Stores a value into the atomic integer if the current value is the same as
     * the `current` value.
     *
     * The return value is a result indicating whether the new value was written and
     * containing the previous value. On success this value is guaranteed to be equal to
     * `current`.
     *
     * `compareExchange` takes two [Ordering] arguments to describe the memory
     * ordering of this operation. `success` describes the required ordering for the
     * read-modify-write operation that takes place if the comparison with `current` succeeds.
     * `failure` describes the required ordering for the load operation that takes place when
     * the comparison fails. Using [Acquire] as success ordering makes the store part
     * of this operation [Relaxed], and using [Release] makes the successful load
     * [Relaxed]. The failure ordering can only be [SeqCst], [Acquire] or [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(someVar.compareExchange(5, 10,
     *                                      Ordering::Acquire,
     *                                      Ordering::Relaxed),
     *            Ok(5));
     * assertEq(someVar.load(Ordering::Relaxed), 10);
     *
     * assertEq(someVar.compareExchange(6, 12,
     *                                      Ordering::SeqCst,
     *                                      Ordering::Acquire),
     *            Err(10));
     * assertEq(someVar.load(Ordering::Relaxed), 10);
     * ```kotlin
     *
     * `compareExchange` is a [compare-and-swap operation] and thus exhibits the usual downsides
     * of CAS operations.In particular, a load of the value followed by a successful
     * `compareExchange` with the previous load *does not ensure* that other threads have not
     * changed the value in the interim !This is usually important when the * equality * check in
     * the `compareExchange` is being used to check the *identity* of a value, but equality
     * does not necessarily imply identity.This is a particularly common case for pointers, as
     * a pointer holding the same address does not imply that the same object exists at that
     * address! In this case, `compareExchange` can lead to the [ABA problem].
     *
     * [ABA Problem]: https:
     * [compare - and - swap operation]: https:
     * ```
     */
    public fun compareExchange(current: Int, new: Int, success: Ordering, failure: Ordering): AtomicResult<Int> {
        checkAtomicFailureOrdering(failure)
        // Every success ordering is valid for an RMW; Kotlin performs SeqCst.
        strongestFailureOrdering(success)
        val previous = cell.compareAndExchange((current).toInt().toLong(), (new).toInt().toLong())
        return AtomicResult((previous).toInt(), previous == (current).toInt().toLong())
    }

    /**
     * Stores a value into the atomic integer if the current value is the same as
     * the `current` value.
     *
     * this function is allowed to spuriously fail even
     * when the comparison succeeds, which can result in more efficient code on some
     * platforms. The return value is a result indicating whether the new value was
     * written and containing the previous value.
     *
     * `compareExchangeWeak` takes two [Ordering] arguments to describe the memory
     * ordering of this operation. `success` describes the required ordering for the
     * read-modify-write operation that takes place if the comparison with `current` succeeds.
     * `failure` describes the required ordering for the load operation that takes place when
     * the comparison fails. Using [Acquire] as success ordering makes the store part
     * of this operation [Relaxed], and using [Release] makes the successful load
     * [Relaxed]. The failure ordering can only be [SeqCst], [Acquire] or [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * let mut old = val.load(Ordering::Relaxed);
     * loop {
     *     let new = old * 2;
     *     match val.compareExchangeWeak(old, new, Ordering::SeqCst, Ordering::Relaxed) {
     *         Ok(_) => break,
     *         Err(x) => old = x,
     *     }
     * }
     * ```kotlin
     *
     * `compareExchange` is a [compare-and-swap operation] and thus exhibits the usual downsides
     * of CAS operations.In particular, a load of the value followed by a successful
     * `compareExchange` with the previous load *does not ensure* that other threads have not
     * changed the value in the interim.This is usually important when the * equality * check in
     * the `compareExchange` is being used to check the *identity* of a value, but equality
     * does not necessarily imply identity.This is a particularly common case for pointers, as
     * a pointer holding the same address does not imply that the same object exists at that
     * address! In this case, `compareExchange` can lead to the [ABA problem].
     *
     * [ABA Problem]: https:
     * [compare - and - swap operation]: https:
     * ```
     */
    public fun compareExchangeWeak(current: Int, new: Int, success: Ordering, failure: Ordering): AtomicResult<Int> {
        return compareExchange(current, new, success, failure)
    }

    /**
     * Stores a value into the atomic integer if the current value is the same as
     * the `current` value.
     *
     * The return value is always the previous value. If it is equal to `current`, then the
     * value was updated.
     *
     * `compareAndSwap` also takes an [Ordering] argument which describes the memory
     * ordering of this operation. Notice that even when using [AcqRel], the operation
     * might fail and hence just perform an `Acquire` load, but not have `Release` semantics.
     * Using [Acquire] makes the store part of this operation [Relaxed] if it
     * happens, and using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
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
     * `compareExchange(...).unwrapOrElse(| x | x)` to recover the behavior of `compareAndSwap`,
     * but in most cases it is more idiomatic to check whether the return value is `Ok` or `Err`
     * rather than to infer success vs failure based on the value that was read.
     *
     * During migration, consider whether it makes sense to use `compareExchangeWeak` instead.
     * `compareExchangeWeak` is allowed to fail spuriously even when the comparison succeeds,
     * which allows the compiler to generate better assembly code when the compare and swap
     * is used in a loop.
     *
     * # Examples
     *
     * assertEq(someVar.compareAndSwap(5, 10, Ordering::Relaxed), 5);
     * assertEq(someVar.load(Ordering::Relaxed), 10);
     *
     * assertEq(someVar.compareAndSwap(6, 12, Ordering::Relaxed), 10);
     * assertEq(someVar.load(Ordering::Relaxed), 10);
     * ```kotlin
     */
    public fun compareAndSwap(current: Int, new: Int, order: Ordering): Int {
        return compareExchange(current, new, order, strongestFailureOrdering(order)).value
    }

    /**
     * Fetches the value, and applies a function to it that returns an optional
     * new value. Returns a `Result` of `Ok(previousValue)` if the function returned `Some(_)`, else
     * `Err(previousValue)`.
     *
     * Note: This may call the function multiple times if the value has been changed from other threads in
     * the meantime, as long as the function returns `Some(_)`, but the function will have been applied
     * only once to the stored value.
     *
     * `tryUpdate` takes two [Ordering] arguments to describe the memory ordering of this operation.
     * The first describes the required ordering for when the operation finally succeeds while the second
     * describes the required ordering for loads. These correspond to the success and failure orderings of
     * respectively.
     *
     * Using [Acquire] as success ordering makes the store part
     * of this operation [Relaxed], and using [Release] makes the final successful load
     * [Relaxed]. The (failed) load ordering can only be [SeqCst], [Acquire] or [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Considerations
     *
     * This method is not magic; it is not provided by the hardware, and does not act like a
     * critical section or mutex.
     *
     * It is implemented on top of an atomic [compare-and-swap operation], and thus is subject to
     * the usual drawbacks of CAS operations. In particular, be careful of the [ABA problem]
     * if this atomic integer is an index or more generally if knowledge of only the *bitwise value*
     * of the atomic is not in and of itself sufficient to ensure any required preconditions.
     *
     * [ABA Problem]: https://en.wikipedia.org/wiki/AbaProblem
     * [compare-and-swap operation]: https://en.wikipedia.org/wiki/Compare-and-swap
     *
     * # Examples
     *
     * assertEq(x.tryUpdate(Ordering::SeqCst, Ordering::SeqCst, |_| None), Err(7));
     * assertEq(x.tryUpdate(Ordering::SeqCst, Ordering::SeqCst, |x| Some(x + 1)), Ok(7));
     * assertEq(x.tryUpdate(Ordering::SeqCst, Ordering::SeqCst, |x| Some(x + 1)), Ok(8));
     * assertEq(x.load(Ordering::SeqCst), 9);
     * ```kotlin
     */
    public fun tryUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (Int) -> Int?): AtomicResult<Int> {
        checkAtomicFailureOrdering(fetchOrder)
        var previous = load(fetchOrder)
        while (true) {
            val next = f(previous) ?: return AtomicResult(previous, false)
            val result = compareExchangeWeak(previous, next, setOrder, fetchOrder)
            if (result.success) return result
            previous = result.value
        }
    }

    /**
     * An alias for
     * .
     */
    public fun fetchUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (Int) -> Int?): AtomicResult<Int> {
        return tryUpdate(setOrder, fetchOrder, f)
    }

    /**
     * Fetches the value, applies a function to it that it return a new value.
     * The new value is stored and the old value is returned.
     *
     * Note: This may call the function multiple times if the value has been changed from other threads in
     * the meantime, but the function will have been applied only once to the stored value.
     *
     * `update` takes two [Ordering] arguments to describe the memory ordering of this operation.
     * The first describes the required ordering for when the operation finally succeeds while the second
     * describes the required ordering for loads. These correspond to the success and failure orderings of
     * respectively.
     *
     * Using [Acquire] as success ordering makes the store part
     * of this operation [Relaxed], and using [Release] makes the final successful load
     * [Relaxed]. The (failed) load ordering can only be [SeqCst], [Acquire] or [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Considerations
     *
     * [CAS operation]: https://en.wikipedia.org/wiki/Compare-and-swap
     * This method is not magic; it is not provided by the hardware, and does not act like a
     * critical section or mutex.
     *
     * It is implemented on top of an atomic [compare-and-swap operation], and thus is subject to
     * the usual drawbacks of CAS operations. In particular, be careful of the [ABA problem]
     * if this atomic integer is an index or more generally if knowledge of only the *bitwise value*
     * of the atomic is not in and of itself sufficient to ensure any required preconditions.
     *
     * [ABA Problem]: https://en.wikipedia.org/wiki/AbaProblem
     * [compare-and-swap operation]: https://en.wikipedia.org/wiki/Compare-and-swap
     *
     * # Examples
     *
     * assertEq(x.update(Ordering::SeqCst, Ordering::SeqCst, |x| x + 1), 7);
     * assertEq(x.update(Ordering::SeqCst, Ordering::SeqCst, |x| x + 1), 8);
     * assertEq(x.load(Ordering::SeqCst), 9);
     * ```kotlin
     */
    public fun update(setOrder: Ordering, fetchOrder: Ordering, f: (Int) -> Int): Int {
        return tryUpdate(setOrder, fetchOrder, f).value
    }

    /**
     * Adds to the current value, returning the previous value.
     *
     * This operation wraps around on overflow.
     *
     * `fetchAdd` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchAdd(10, Ordering::SeqCst), 0);
     * assertEq(foo.load(Ordering::SeqCst), 10);
     * ```kotlin
     */
    public fun fetchAdd(value: Int, order: Ordering): Int {
        return update(order, Ordering.Relaxed) { previous -> (previous + value).toInt() }
    }

    /**
     * Subtracts from the current value, returning the previous value.
     *
     * This operation wraps around on overflow.
     *
     * `fetchSub` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchSub(10, Ordering::SeqCst), 20);
     * assertEq(foo.load(Ordering::SeqCst), 10);
     * ```kotlin
     */
    public fun fetchSub(value: Int, order: Ordering): Int {
        return update(order, Ordering.Relaxed) { previous -> (previous - value).toInt() }
    }

    /**
     * Bitwise "and" with the current value.
     *
     * Performs a bitwise "and" operation on the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchAnd` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchAnd(0b110011, Ordering::SeqCst), 0b101101);
     * assertEq(foo.load(Ordering::SeqCst), 0b100001);
     * ```kotlin
     */
    public fun fetchAnd(value: Int, order: Ordering): Int {
        return update(order, Ordering.Relaxed) { previous -> (previous.toLong() and value.toLong()).toInt() }
    }

    /**
     * Bitwise "or" with the current value.
     *
     * Performs a bitwise "or" operation on the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchOr` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchOr(0b110011, Ordering::SeqCst), 0b101101);
     * assertEq(foo.load(Ordering::SeqCst), 0b111111);
     * ```kotlin
     */
    public fun fetchOr(value: Int, order: Ordering): Int {
        return update(order, Ordering.Relaxed) { previous -> (previous.toLong() or value.toLong()).toInt() }
    }

    /**
     * Bitwise "xor" with the current value.
     *
     * Performs a bitwise "xor" operation on the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchXor` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchXor(0b110011, Ordering::SeqCst), 0b101101);
     * assertEq(foo.load(Ordering::SeqCst), 0b011110);
     * ```kotlin
     */
    public fun fetchXor(value: Int, order: Ordering): Int {
        return update(order, Ordering.Relaxed) { previous -> (previous.toLong() xor value.toLong()).toInt() }
    }

    /**
     * Bitwise "nand" with the current value.
     *
     * Performs a bitwise "nand" operation on the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchNand` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchNand(0x31, Ordering::SeqCst), 0x13);
     * assertEq(foo.load(Ordering::SeqCst), !(0x13 & 0x31));
     * ```kotlin
     */
    public fun fetchNand(value: Int, order: Ordering): Int {
        return update(order, Ordering.Relaxed) { previous -> ((previous.toLong() and value.toLong()).inv()).toInt() }
    }

    /**
     * Minimum with the current value.
     *
     * Finds the minimum of the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchMin` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchMin(42, Ordering::Relaxed), 23);
     * assertEq(foo.load(Ordering::Relaxed), 23);
     * assertEq(foo.fetchMin(22, Ordering::Relaxed), 23);
     * assertEq(foo.load(Ordering::Relaxed), 22);
     * ```kotlin
     * If you want to obtain the minimum value in one step, you can import the following: val bar = 12; val minFoo = foo.fetchMin(bar, Ordering.SeqCst).min(bar); assertEq(minFoo, 12);
     * ```
     */
    public fun fetchMin(value: Int, order: Ordering): Int {
        return update(order, Ordering.Relaxed) { previous -> (minOf(previous, (value).toInt())).toInt() }
    }

    /**
     * Maximum with the current value.
     *
     * Finds the maximum of the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchMax` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchMax(42, Ordering::SeqCst), 23);
     * assertEq(foo.load(Ordering::SeqCst), 42);
     * ```kotlin
     * If you want to obtain the maximum value in one step, you can import the following: val bar = 42; val maxFoo = foo.fetchMax(bar, Ordering.SeqCst).max(bar); assert(maxFoo == 42);
     * ```
     */
    public fun fetchMax(value: Int, order: Ordering): Int {
        return update(order, Ordering.Relaxed) { previous -> (maxOf(previous, (value).toInt())).toInt() }
    }

    public companion object {
        public fun new(value: Int): AtomicI32 = AtomicI32(value)
    }
}

public fun defaultAtomicI32(): AtomicI32 = AtomicI32(0)
public fun fromAtomicI32(value: Int): AtomicI32 = AtomicI32(value)

public class AtomicU32(value: UInt) {
    private val cell = KotlinAtomicLong((value).toUInt().toLong())

    /**
     * Loads a value from the atomic integer.
     *
     * `load` takes an [Ordering] argument which describes the memory ordering of this operation.
     * Possible values are [SeqCst], [Acquire] and [Relaxed].
     *
     * # Panics
     *
     * Panics if `order` is [Release] or [AcqRel].
     *
     * # Examples
     *
     * assertEq(someVar.load(Ordering::Relaxed), 5);
     * ```kotlin
     */
    public fun load(order: Ordering = Ordering.SeqCst): UInt {
        checkAtomicLoadOrdering(order)
        return (cell.load()).toUInt()
    }

    /**
     * Stores a value into the atomic integer.
     *
     * `store` takes an [Ordering] argument which describes the memory ordering of this operation.
     *  Possible values are [SeqCst], [Release] and [Relaxed].
     *
     * # Panics
     *
     * Panics if `order` is [Acquire] or [AcqRel].
     *
     * # Examples
     *
     * someVar.store(10, Ordering::Relaxed);
     * assertEq(someVar.load(Ordering::Relaxed), 10);
     * ```kotlin
     */
    public fun store(value: UInt, order: Ordering = Ordering.SeqCst) {
        checkAtomicStoreOrdering(order)
        cell.store((value).toUInt().toLong())
    }

    /**
     * Stores a value into the atomic integer, returning the previous value.
     *
     * `swap` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(someVar.swap(10, Ordering::Relaxed), 5);
     * ```kotlin
     */
    public fun swap(value: UInt, order: Ordering = Ordering.SeqCst): UInt {
        return update(order, Ordering.Relaxed) { value }
    }

    /**
     * Consumes the atomic and returns the contained value.
     *
     * This is safe because passing `self` by value guarantees that no other threads are
     * concurrently accessing the atomic data.
     *
     * # Examples
     *
     * assertEq(someVar.intoInner(), 5);
     * ```kotlin
     */
    public fun intoInner(): UInt {
        return (cell.load()).toUInt()
    }

    /**
     * Stores a value into the atomic integer if the current value is the same as
     * the `current` value.
     *
     * The return value is a result indicating whether the new value was written and
     * containing the previous value. On success this value is guaranteed to be equal to
     * `current`.
     *
     * `compareExchange` takes two [Ordering] arguments to describe the memory
     * ordering of this operation. `success` describes the required ordering for the
     * read-modify-write operation that takes place if the comparison with `current` succeeds.
     * `failure` describes the required ordering for the load operation that takes place when
     * the comparison fails. Using [Acquire] as success ordering makes the store part
     * of this operation [Relaxed], and using [Release] makes the successful load
     * [Relaxed]. The failure ordering can only be [SeqCst], [Acquire] or [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(someVar.compareExchange(5, 10,
     *                                      Ordering::Acquire,
     *                                      Ordering::Relaxed),
     *            Ok(5));
     * assertEq(someVar.load(Ordering::Relaxed), 10);
     *
     * assertEq(someVar.compareExchange(6, 12,
     *                                      Ordering::SeqCst,
     *                                      Ordering::Acquire),
     *            Err(10));
     * assertEq(someVar.load(Ordering::Relaxed), 10);
     * ```kotlin
     *
     * `compareExchange` is a [compare-and-swap operation] and thus exhibits the usual downsides
     * of CAS operations.In particular, a load of the value followed by a successful
     * `compareExchange` with the previous load *does not ensure* that other threads have not
     * changed the value in the interim !This is usually important when the * equality * check in
     * the `compareExchange` is being used to check the *identity* of a value, but equality
     * does not necessarily imply identity.This is a particularly common case for pointers, as
     * a pointer holding the same address does not imply that the same object exists at that
     * address! In this case, `compareExchange` can lead to the [ABA problem].
     *
     * [ABA Problem]: https:
     * [compare - and - swap operation]: https:
     * ```
     */
    public fun compareExchange(current: UInt, new: UInt, success: Ordering, failure: Ordering): AtomicResult<UInt> {
        checkAtomicFailureOrdering(failure)
        // Every success ordering is valid for an RMW; Kotlin performs SeqCst.
        strongestFailureOrdering(success)
        val previous = cell.compareAndExchange((current).toUInt().toLong(), (new).toUInt().toLong())
        return AtomicResult((previous).toUInt(), previous == (current).toUInt().toLong())
    }

    /**
     * Stores a value into the atomic integer if the current value is the same as
     * the `current` value.
     *
     * this function is allowed to spuriously fail even
     * when the comparison succeeds, which can result in more efficient code on some
     * platforms. The return value is a result indicating whether the new value was
     * written and containing the previous value.
     *
     * `compareExchangeWeak` takes two [Ordering] arguments to describe the memory
     * ordering of this operation. `success` describes the required ordering for the
     * read-modify-write operation that takes place if the comparison with `current` succeeds.
     * `failure` describes the required ordering for the load operation that takes place when
     * the comparison fails. Using [Acquire] as success ordering makes the store part
     * of this operation [Relaxed], and using [Release] makes the successful load
     * [Relaxed]. The failure ordering can only be [SeqCst], [Acquire] or [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * let mut old = val.load(Ordering::Relaxed);
     * loop {
     *     let new = old * 2;
     *     match val.compareExchangeWeak(old, new, Ordering::SeqCst, Ordering::Relaxed) {
     *         Ok(_) => break,
     *         Err(x) => old = x,
     *     }
     * }
     * ```kotlin
     *
     * `compareExchange` is a [compare-and-swap operation] and thus exhibits the usual downsides
     * of CAS operations.In particular, a load of the value followed by a successful
     * `compareExchange` with the previous load *does not ensure* that other threads have not
     * changed the value in the interim.This is usually important when the * equality * check in
     * the `compareExchange` is being used to check the *identity* of a value, but equality
     * does not necessarily imply identity.This is a particularly common case for pointers, as
     * a pointer holding the same address does not imply that the same object exists at that
     * address! In this case, `compareExchange` can lead to the [ABA problem].
     *
     * [ABA Problem]: https:
     * [compare - and - swap operation]: https:
     * ```
     */
    public fun compareExchangeWeak(current: UInt, new: UInt, success: Ordering, failure: Ordering): AtomicResult<UInt> {
        return compareExchange(current, new, success, failure)
    }

    /**
     * Stores a value into the atomic integer if the current value is the same as
     * the `current` value.
     *
     * The return value is always the previous value. If it is equal to `current`, then the
     * value was updated.
     *
     * `compareAndSwap` also takes an [Ordering] argument which describes the memory
     * ordering of this operation. Notice that even when using [AcqRel], the operation
     * might fail and hence just perform an `Acquire` load, but not have `Release` semantics.
     * Using [Acquire] makes the store part of this operation [Relaxed] if it
     * happens, and using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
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
     * `compareExchange(...).unwrapOrElse(| x | x)` to recover the behavior of `compareAndSwap`,
     * but in most cases it is more idiomatic to check whether the return value is `Ok` or `Err`
     * rather than to infer success vs failure based on the value that was read.
     *
     * During migration, consider whether it makes sense to use `compareExchangeWeak` instead.
     * `compareExchangeWeak` is allowed to fail spuriously even when the comparison succeeds,
     * which allows the compiler to generate better assembly code when the compare and swap
     * is used in a loop.
     *
     * # Examples
     *
     * assertEq(someVar.compareAndSwap(5, 10, Ordering::Relaxed), 5);
     * assertEq(someVar.load(Ordering::Relaxed), 10);
     *
     * assertEq(someVar.compareAndSwap(6, 12, Ordering::Relaxed), 10);
     * assertEq(someVar.load(Ordering::Relaxed), 10);
     * ```kotlin
     */
    public fun compareAndSwap(current: UInt, new: UInt, order: Ordering): UInt {
        return compareExchange(current, new, order, strongestFailureOrdering(order)).value
    }

    /**
     * Fetches the value, and applies a function to it that returns an optional
     * new value. Returns a `Result` of `Ok(previousValue)` if the function returned `Some(_)`, else
     * `Err(previousValue)`.
     *
     * Note: This may call the function multiple times if the value has been changed from other threads in
     * the meantime, as long as the function returns `Some(_)`, but the function will have been applied
     * only once to the stored value.
     *
     * `tryUpdate` takes two [Ordering] arguments to describe the memory ordering of this operation.
     * The first describes the required ordering for when the operation finally succeeds while the second
     * describes the required ordering for loads. These correspond to the success and failure orderings of
     * respectively.
     *
     * Using [Acquire] as success ordering makes the store part
     * of this operation [Relaxed], and using [Release] makes the final successful load
     * [Relaxed]. The (failed) load ordering can only be [SeqCst], [Acquire] or [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Considerations
     *
     * This method is not magic; it is not provided by the hardware, and does not act like a
     * critical section or mutex.
     *
     * It is implemented on top of an atomic [compare-and-swap operation], and thus is subject to
     * the usual drawbacks of CAS operations. In particular, be careful of the [ABA problem]
     * if this atomic integer is an index or more generally if knowledge of only the *bitwise value*
     * of the atomic is not in and of itself sufficient to ensure any required preconditions.
     *
     * [ABA Problem]: https://en.wikipedia.org/wiki/AbaProblem
     * [compare-and-swap operation]: https://en.wikipedia.org/wiki/Compare-and-swap
     *
     * # Examples
     *
     * assertEq(x.tryUpdate(Ordering::SeqCst, Ordering::SeqCst, |_| None), Err(7));
     * assertEq(x.tryUpdate(Ordering::SeqCst, Ordering::SeqCst, |x| Some(x + 1)), Ok(7));
     * assertEq(x.tryUpdate(Ordering::SeqCst, Ordering::SeqCst, |x| Some(x + 1)), Ok(8));
     * assertEq(x.load(Ordering::SeqCst), 9);
     * ```kotlin
     */
    public fun tryUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (UInt) -> UInt?): AtomicResult<UInt> {
        checkAtomicFailureOrdering(fetchOrder)
        var previous = load(fetchOrder)
        while (true) {
            val next = f(previous) ?: return AtomicResult(previous, false)
            val result = compareExchangeWeak(previous, next, setOrder, fetchOrder)
            if (result.success) return result
            previous = result.value
        }
    }

    /**
     * An alias for
     * .
     */
    public fun fetchUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (UInt) -> UInt?): AtomicResult<UInt> {
        return tryUpdate(setOrder, fetchOrder, f)
    }

    /**
     * Fetches the value, applies a function to it that it return a new value.
     * The new value is stored and the old value is returned.
     *
     * Note: This may call the function multiple times if the value has been changed from other threads in
     * the meantime, but the function will have been applied only once to the stored value.
     *
     * `update` takes two [Ordering] arguments to describe the memory ordering of this operation.
     * The first describes the required ordering for when the operation finally succeeds while the second
     * describes the required ordering for loads. These correspond to the success and failure orderings of
     * respectively.
     *
     * Using [Acquire] as success ordering makes the store part
     * of this operation [Relaxed], and using [Release] makes the final successful load
     * [Relaxed]. The (failed) load ordering can only be [SeqCst], [Acquire] or [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Considerations
     *
     * [CAS operation]: https://en.wikipedia.org/wiki/Compare-and-swap
     * This method is not magic; it is not provided by the hardware, and does not act like a
     * critical section or mutex.
     *
     * It is implemented on top of an atomic [compare-and-swap operation], and thus is subject to
     * the usual drawbacks of CAS operations. In particular, be careful of the [ABA problem]
     * if this atomic integer is an index or more generally if knowledge of only the *bitwise value*
     * of the atomic is not in and of itself sufficient to ensure any required preconditions.
     *
     * [ABA Problem]: https://en.wikipedia.org/wiki/AbaProblem
     * [compare-and-swap operation]: https://en.wikipedia.org/wiki/Compare-and-swap
     *
     * # Examples
     *
     * assertEq(x.update(Ordering::SeqCst, Ordering::SeqCst, |x| x + 1), 7);
     * assertEq(x.update(Ordering::SeqCst, Ordering::SeqCst, |x| x + 1), 8);
     * assertEq(x.load(Ordering::SeqCst), 9);
     * ```kotlin
     */
    public fun update(setOrder: Ordering, fetchOrder: Ordering, f: (UInt) -> UInt): UInt {
        return tryUpdate(setOrder, fetchOrder, f).value
    }

    /**
     * Adds to the current value, returning the previous value.
     *
     * This operation wraps around on overflow.
     *
     * `fetchAdd` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchAdd(10, Ordering::SeqCst), 0);
     * assertEq(foo.load(Ordering::SeqCst), 10);
     * ```kotlin
     */
    public fun fetchAdd(value: UInt, order: Ordering): UInt {
        return update(order, Ordering.Relaxed) { previous -> (previous + value).toUInt() }
    }

    /**
     * Subtracts from the current value, returning the previous value.
     *
     * This operation wraps around on overflow.
     *
     * `fetchSub` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchSub(10, Ordering::SeqCst), 20);
     * assertEq(foo.load(Ordering::SeqCst), 10);
     * ```kotlin
     */
    public fun fetchSub(value: UInt, order: Ordering): UInt {
        return update(order, Ordering.Relaxed) { previous -> (previous - value).toUInt() }
    }

    /**
     * Bitwise "and" with the current value.
     *
     * Performs a bitwise "and" operation on the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchAnd` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchAnd(0b110011, Ordering::SeqCst), 0b101101);
     * assertEq(foo.load(Ordering::SeqCst), 0b100001);
     * ```kotlin
     */
    public fun fetchAnd(value: UInt, order: Ordering): UInt {
        return update(order, Ordering.Relaxed) { previous -> (previous.toLong() and value.toLong()).toUInt() }
    }

    /**
     * Bitwise "or" with the current value.
     *
     * Performs a bitwise "or" operation on the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchOr` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchOr(0b110011, Ordering::SeqCst), 0b101101);
     * assertEq(foo.load(Ordering::SeqCst), 0b111111);
     * ```kotlin
     */
    public fun fetchOr(value: UInt, order: Ordering): UInt {
        return update(order, Ordering.Relaxed) { previous -> (previous.toLong() or value.toLong()).toUInt() }
    }

    /**
     * Bitwise "xor" with the current value.
     *
     * Performs a bitwise "xor" operation on the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchXor` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchXor(0b110011, Ordering::SeqCst), 0b101101);
     * assertEq(foo.load(Ordering::SeqCst), 0b011110);
     * ```kotlin
     */
    public fun fetchXor(value: UInt, order: Ordering): UInt {
        return update(order, Ordering.Relaxed) { previous -> (previous.toLong() xor value.toLong()).toUInt() }
    }

    /**
     * Bitwise "nand" with the current value.
     *
     * Performs a bitwise "nand" operation on the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchNand` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchNand(0x31, Ordering::SeqCst), 0x13);
     * assertEq(foo.load(Ordering::SeqCst), !(0x13 & 0x31));
     * ```kotlin
     */
    public fun fetchNand(value: UInt, order: Ordering): UInt {
        return update(order, Ordering.Relaxed) { previous -> ((previous.toLong() and value.toLong()).inv()).toUInt() }
    }

    /**
     * Minimum with the current value.
     *
     * Finds the minimum of the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchMin` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchMin(42, Ordering::Relaxed), 23);
     * assertEq(foo.load(Ordering::Relaxed), 23);
     * assertEq(foo.fetchMin(22, Ordering::Relaxed), 23);
     * assertEq(foo.load(Ordering::Relaxed), 22);
     * ```kotlin
     * If you want to obtain the minimum value in one step, you can import the following: val bar = 12; val minFoo = foo.fetchMin(bar, Ordering.SeqCst).min(bar); assertEq(minFoo, 12);
     * ```
     */
    public fun fetchMin(value: UInt, order: Ordering): UInt {
        return update(order, Ordering.Relaxed) { previous -> (minOf(previous, (value).toUInt())).toUInt() }
    }

    /**
     * Maximum with the current value.
     *
     * Finds the maximum of the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchMax` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchMax(42, Ordering::SeqCst), 23);
     * assertEq(foo.load(Ordering::SeqCst), 42);
     * ```kotlin
     * If you want to obtain the maximum value in one step, you can import the following: val bar = 42; val maxFoo = foo.fetchMax(bar, Ordering.SeqCst).max(bar); assert(maxFoo == 42);
     * ```
     */
    public fun fetchMax(value: UInt, order: Ordering): UInt {
        return update(order, Ordering.Relaxed) { previous -> (maxOf(previous, (value).toUInt())).toUInt() }
    }

    public companion object {
        public fun new(value: UInt): AtomicU32 = AtomicU32(value)
    }
}

public fun defaultAtomicU32(): AtomicU32 = AtomicU32(0u)
public fun fromAtomicU32(value: UInt): AtomicU32 = AtomicU32(value)

public class AtomicI64(value: Long) {
    private val cell = KotlinAtomicLong((value).toLong().toLong())

    /**
     * Loads a value from the atomic integer.
     *
     * `load` takes an [Ordering] argument which describes the memory ordering of this operation.
     * Possible values are [SeqCst], [Acquire] and [Relaxed].
     *
     * # Panics
     *
     * Panics if `order` is [Release] or [AcqRel].
     *
     * # Examples
     *
     * assertEq(someVar.load(Ordering::Relaxed), 5);
     * ```kotlin
     */
    public fun load(order: Ordering = Ordering.SeqCst): Long {
        checkAtomicLoadOrdering(order)
        return (cell.load()).toLong()
    }

    /**
     * Stores a value into the atomic integer.
     *
     * `store` takes an [Ordering] argument which describes the memory ordering of this operation.
     *  Possible values are [SeqCst], [Release] and [Relaxed].
     *
     * # Panics
     *
     * Panics if `order` is [Acquire] or [AcqRel].
     *
     * # Examples
     *
     * someVar.store(10, Ordering::Relaxed);
     * assertEq(someVar.load(Ordering::Relaxed), 10);
     * ```kotlin
     */
    public fun store(value: Long, order: Ordering = Ordering.SeqCst) {
        checkAtomicStoreOrdering(order)
        cell.store((value).toLong().toLong())
    }

    /**
     * Stores a value into the atomic integer, returning the previous value.
     *
     * `swap` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(someVar.swap(10, Ordering::Relaxed), 5);
     * ```kotlin
     */
    public fun swap(value: Long, order: Ordering = Ordering.SeqCst): Long {
        return update(order, Ordering.Relaxed) { value }
    }

    /**
     * Consumes the atomic and returns the contained value.
     *
     * This is safe because passing `self` by value guarantees that no other threads are
     * concurrently accessing the atomic data.
     *
     * # Examples
     *
     * assertEq(someVar.intoInner(), 5);
     * ```kotlin
     */
    public fun intoInner(): Long {
        return (cell.load()).toLong()
    }

    /**
     * Stores a value into the atomic integer if the current value is the same as
     * the `current` value.
     *
     * The return value is a result indicating whether the new value was written and
     * containing the previous value. On success this value is guaranteed to be equal to
     * `current`.
     *
     * `compareExchange` takes two [Ordering] arguments to describe the memory
     * ordering of this operation. `success` describes the required ordering for the
     * read-modify-write operation that takes place if the comparison with `current` succeeds.
     * `failure` describes the required ordering for the load operation that takes place when
     * the comparison fails. Using [Acquire] as success ordering makes the store part
     * of this operation [Relaxed], and using [Release] makes the successful load
     * [Relaxed]. The failure ordering can only be [SeqCst], [Acquire] or [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(someVar.compareExchange(5, 10,
     *                                      Ordering::Acquire,
     *                                      Ordering::Relaxed),
     *            Ok(5));
     * assertEq(someVar.load(Ordering::Relaxed), 10);
     *
     * assertEq(someVar.compareExchange(6, 12,
     *                                      Ordering::SeqCst,
     *                                      Ordering::Acquire),
     *            Err(10));
     * assertEq(someVar.load(Ordering::Relaxed), 10);
     * ```kotlin
     *
     * `compareExchange` is a [compare-and-swap operation] and thus exhibits the usual downsides
     * of CAS operations.In particular, a load of the value followed by a successful
     * `compareExchange` with the previous load *does not ensure* that other threads have not
     * changed the value in the interim !This is usually important when the * equality * check in
     * the `compareExchange` is being used to check the *identity* of a value, but equality
     * does not necessarily imply identity.This is a particularly common case for pointers, as
     * a pointer holding the same address does not imply that the same object exists at that
     * address! In this case, `compareExchange` can lead to the [ABA problem].
     *
     * [ABA Problem]: https:
     * [compare - and - swap operation]: https:
     * ```
     */
    public fun compareExchange(current: Long, new: Long, success: Ordering, failure: Ordering): AtomicResult<Long> {
        checkAtomicFailureOrdering(failure)
        // Every success ordering is valid for an RMW; Kotlin performs SeqCst.
        strongestFailureOrdering(success)
        val previous = cell.compareAndExchange((current).toLong().toLong(), (new).toLong().toLong())
        return AtomicResult((previous).toLong(), previous == (current).toLong().toLong())
    }

    /**
     * Stores a value into the atomic integer if the current value is the same as
     * the `current` value.
     *
     * this function is allowed to spuriously fail even
     * when the comparison succeeds, which can result in more efficient code on some
     * platforms. The return value is a result indicating whether the new value was
     * written and containing the previous value.
     *
     * `compareExchangeWeak` takes two [Ordering] arguments to describe the memory
     * ordering of this operation. `success` describes the required ordering for the
     * read-modify-write operation that takes place if the comparison with `current` succeeds.
     * `failure` describes the required ordering for the load operation that takes place when
     * the comparison fails. Using [Acquire] as success ordering makes the store part
     * of this operation [Relaxed], and using [Release] makes the successful load
     * [Relaxed]. The failure ordering can only be [SeqCst], [Acquire] or [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * let mut old = val.load(Ordering::Relaxed);
     * loop {
     *     let new = old * 2;
     *     match val.compareExchangeWeak(old, new, Ordering::SeqCst, Ordering::Relaxed) {
     *         Ok(_) => break,
     *         Err(x) => old = x,
     *     }
     * }
     * ```kotlin
     *
     * `compareExchange` is a [compare-and-swap operation] and thus exhibits the usual downsides
     * of CAS operations.In particular, a load of the value followed by a successful
     * `compareExchange` with the previous load *does not ensure* that other threads have not
     * changed the value in the interim.This is usually important when the * equality * check in
     * the `compareExchange` is being used to check the *identity* of a value, but equality
     * does not necessarily imply identity.This is a particularly common case for pointers, as
     * a pointer holding the same address does not imply that the same object exists at that
     * address! In this case, `compareExchange` can lead to the [ABA problem].
     *
     * [ABA Problem]: https:
     * [compare - and - swap operation]: https:
     * ```
     */
    public fun compareExchangeWeak(current: Long, new: Long, success: Ordering, failure: Ordering): AtomicResult<Long> {
        return compareExchange(current, new, success, failure)
    }

    /**
     * Stores a value into the atomic integer if the current value is the same as
     * the `current` value.
     *
     * The return value is always the previous value. If it is equal to `current`, then the
     * value was updated.
     *
     * `compareAndSwap` also takes an [Ordering] argument which describes the memory
     * ordering of this operation. Notice that even when using [AcqRel], the operation
     * might fail and hence just perform an `Acquire` load, but not have `Release` semantics.
     * Using [Acquire] makes the store part of this operation [Relaxed] if it
     * happens, and using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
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
     * `compareExchange(...).unwrapOrElse(| x | x)` to recover the behavior of `compareAndSwap`,
     * but in most cases it is more idiomatic to check whether the return value is `Ok` or `Err`
     * rather than to infer success vs failure based on the value that was read.
     *
     * During migration, consider whether it makes sense to use `compareExchangeWeak` instead.
     * `compareExchangeWeak` is allowed to fail spuriously even when the comparison succeeds,
     * which allows the compiler to generate better assembly code when the compare and swap
     * is used in a loop.
     *
     * # Examples
     *
     * assertEq(someVar.compareAndSwap(5, 10, Ordering::Relaxed), 5);
     * assertEq(someVar.load(Ordering::Relaxed), 10);
     *
     * assertEq(someVar.compareAndSwap(6, 12, Ordering::Relaxed), 10);
     * assertEq(someVar.load(Ordering::Relaxed), 10);
     * ```kotlin
     */
    public fun compareAndSwap(current: Long, new: Long, order: Ordering): Long {
        return compareExchange(current, new, order, strongestFailureOrdering(order)).value
    }

    /**
     * Fetches the value, and applies a function to it that returns an optional
     * new value. Returns a `Result` of `Ok(previousValue)` if the function returned `Some(_)`, else
     * `Err(previousValue)`.
     *
     * Note: This may call the function multiple times if the value has been changed from other threads in
     * the meantime, as long as the function returns `Some(_)`, but the function will have been applied
     * only once to the stored value.
     *
     * `tryUpdate` takes two [Ordering] arguments to describe the memory ordering of this operation.
     * The first describes the required ordering for when the operation finally succeeds while the second
     * describes the required ordering for loads. These correspond to the success and failure orderings of
     * respectively.
     *
     * Using [Acquire] as success ordering makes the store part
     * of this operation [Relaxed], and using [Release] makes the final successful load
     * [Relaxed]. The (failed) load ordering can only be [SeqCst], [Acquire] or [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Considerations
     *
     * This method is not magic; it is not provided by the hardware, and does not act like a
     * critical section or mutex.
     *
     * It is implemented on top of an atomic [compare-and-swap operation], and thus is subject to
     * the usual drawbacks of CAS operations. In particular, be careful of the [ABA problem]
     * if this atomic integer is an index or more generally if knowledge of only the *bitwise value*
     * of the atomic is not in and of itself sufficient to ensure any required preconditions.
     *
     * [ABA Problem]: https://en.wikipedia.org/wiki/AbaProblem
     * [compare-and-swap operation]: https://en.wikipedia.org/wiki/Compare-and-swap
     *
     * # Examples
     *
     * assertEq(x.tryUpdate(Ordering::SeqCst, Ordering::SeqCst, |_| None), Err(7));
     * assertEq(x.tryUpdate(Ordering::SeqCst, Ordering::SeqCst, |x| Some(x + 1)), Ok(7));
     * assertEq(x.tryUpdate(Ordering::SeqCst, Ordering::SeqCst, |x| Some(x + 1)), Ok(8));
     * assertEq(x.load(Ordering::SeqCst), 9);
     * ```kotlin
     */
    public fun tryUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (Long) -> Long?): AtomicResult<Long> {
        checkAtomicFailureOrdering(fetchOrder)
        var previous = load(fetchOrder)
        while (true) {
            val next = f(previous) ?: return AtomicResult(previous, false)
            val result = compareExchangeWeak(previous, next, setOrder, fetchOrder)
            if (result.success) return result
            previous = result.value
        }
    }

    /**
     * An alias for
     * .
     */
    public fun fetchUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (Long) -> Long?): AtomicResult<Long> {
        return tryUpdate(setOrder, fetchOrder, f)
    }

    /**
     * Fetches the value, applies a function to it that it return a new value.
     * The new value is stored and the old value is returned.
     *
     * Note: This may call the function multiple times if the value has been changed from other threads in
     * the meantime, but the function will have been applied only once to the stored value.
     *
     * `update` takes two [Ordering] arguments to describe the memory ordering of this operation.
     * The first describes the required ordering for when the operation finally succeeds while the second
     * describes the required ordering for loads. These correspond to the success and failure orderings of
     * respectively.
     *
     * Using [Acquire] as success ordering makes the store part
     * of this operation [Relaxed], and using [Release] makes the final successful load
     * [Relaxed]. The (failed) load ordering can only be [SeqCst], [Acquire] or [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Considerations
     *
     * [CAS operation]: https://en.wikipedia.org/wiki/Compare-and-swap
     * This method is not magic; it is not provided by the hardware, and does not act like a
     * critical section or mutex.
     *
     * It is implemented on top of an atomic [compare-and-swap operation], and thus is subject to
     * the usual drawbacks of CAS operations. In particular, be careful of the [ABA problem]
     * if this atomic integer is an index or more generally if knowledge of only the *bitwise value*
     * of the atomic is not in and of itself sufficient to ensure any required preconditions.
     *
     * [ABA Problem]: https://en.wikipedia.org/wiki/AbaProblem
     * [compare-and-swap operation]: https://en.wikipedia.org/wiki/Compare-and-swap
     *
     * # Examples
     *
     * assertEq(x.update(Ordering::SeqCst, Ordering::SeqCst, |x| x + 1), 7);
     * assertEq(x.update(Ordering::SeqCst, Ordering::SeqCst, |x| x + 1), 8);
     * assertEq(x.load(Ordering::SeqCst), 9);
     * ```kotlin
     */
    public fun update(setOrder: Ordering, fetchOrder: Ordering, f: (Long) -> Long): Long {
        return tryUpdate(setOrder, fetchOrder, f).value
    }

    /**
     * Adds to the current value, returning the previous value.
     *
     * This operation wraps around on overflow.
     *
     * `fetchAdd` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchAdd(10, Ordering::SeqCst), 0);
     * assertEq(foo.load(Ordering::SeqCst), 10);
     * ```kotlin
     */
    public fun fetchAdd(value: Long, order: Ordering): Long {
        return update(order, Ordering.Relaxed) { previous -> (previous + value).toLong() }
    }

    /**
     * Subtracts from the current value, returning the previous value.
     *
     * This operation wraps around on overflow.
     *
     * `fetchSub` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchSub(10, Ordering::SeqCst), 20);
     * assertEq(foo.load(Ordering::SeqCst), 10);
     * ```kotlin
     */
    public fun fetchSub(value: Long, order: Ordering): Long {
        return update(order, Ordering.Relaxed) { previous -> (previous - value).toLong() }
    }

    /**
     * Bitwise "and" with the current value.
     *
     * Performs a bitwise "and" operation on the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchAnd` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchAnd(0b110011, Ordering::SeqCst), 0b101101);
     * assertEq(foo.load(Ordering::SeqCst), 0b100001);
     * ```kotlin
     */
    public fun fetchAnd(value: Long, order: Ordering): Long {
        return update(order, Ordering.Relaxed) { previous -> (previous.toLong() and value.toLong()).toLong() }
    }

    /**
     * Bitwise "or" with the current value.
     *
     * Performs a bitwise "or" operation on the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchOr` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchOr(0b110011, Ordering::SeqCst), 0b101101);
     * assertEq(foo.load(Ordering::SeqCst), 0b111111);
     * ```kotlin
     */
    public fun fetchOr(value: Long, order: Ordering): Long {
        return update(order, Ordering.Relaxed) { previous -> (previous.toLong() or value.toLong()).toLong() }
    }

    /**
     * Bitwise "xor" with the current value.
     *
     * Performs a bitwise "xor" operation on the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchXor` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchXor(0b110011, Ordering::SeqCst), 0b101101);
     * assertEq(foo.load(Ordering::SeqCst), 0b011110);
     * ```kotlin
     */
    public fun fetchXor(value: Long, order: Ordering): Long {
        return update(order, Ordering.Relaxed) { previous -> (previous.toLong() xor value.toLong()).toLong() }
    }

    /**
     * Bitwise "nand" with the current value.
     *
     * Performs a bitwise "nand" operation on the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchNand` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchNand(0x31, Ordering::SeqCst), 0x13);
     * assertEq(foo.load(Ordering::SeqCst), !(0x13 & 0x31));
     * ```kotlin
     */
    public fun fetchNand(value: Long, order: Ordering): Long {
        return update(order, Ordering.Relaxed) { previous -> ((previous.toLong() and value.toLong()).inv()).toLong() }
    }

    /**
     * Minimum with the current value.
     *
     * Finds the minimum of the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchMin` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchMin(42, Ordering::Relaxed), 23);
     * assertEq(foo.load(Ordering::Relaxed), 23);
     * assertEq(foo.fetchMin(22, Ordering::Relaxed), 23);
     * assertEq(foo.load(Ordering::Relaxed), 22);
     * ```kotlin
     * If you want to obtain the minimum value in one step, you can import the following: val bar = 12; val minFoo = foo.fetchMin(bar, Ordering.SeqCst).min(bar); assertEq(minFoo, 12);
     * ```
     */
    public fun fetchMin(value: Long, order: Ordering): Long {
        return update(order, Ordering.Relaxed) { previous -> (minOf(previous, (value).toLong())).toLong() }
    }

    /**
     * Maximum with the current value.
     *
     * Finds the maximum of the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchMax` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchMax(42, Ordering::SeqCst), 23);
     * assertEq(foo.load(Ordering::SeqCst), 42);
     * ```kotlin
     * If you want to obtain the maximum value in one step, you can import the following: val bar = 42; val maxFoo = foo.fetchMax(bar, Ordering.SeqCst).max(bar); assert(maxFoo == 42);
     * ```
     */
    public fun fetchMax(value: Long, order: Ordering): Long {
        return update(order, Ordering.Relaxed) { previous -> (maxOf(previous, (value).toLong())).toLong() }
    }

    public companion object {
        public fun new(value: Long): AtomicI64 = AtomicI64(value)
    }
}

public fun defaultAtomicI64(): AtomicI64 = AtomicI64(0L)
public fun fromAtomicI64(value: Long): AtomicI64 = AtomicI64(value)

public class AtomicU64(value: ULong) {
    private val cell = KotlinAtomicLong((value).toULong().toLong())

    /**
     * Loads a value from the atomic integer.
     *
     * `load` takes an [Ordering] argument which describes the memory ordering of this operation.
     * Possible values are [SeqCst], [Acquire] and [Relaxed].
     *
     * # Panics
     *
     * Panics if `order` is [Release] or [AcqRel].
     *
     * # Examples
     *
     * assertEq(someVar.load(Ordering::Relaxed), 5);
     * ```kotlin
     */
    public fun load(order: Ordering = Ordering.SeqCst): ULong {
        checkAtomicLoadOrdering(order)
        return (cell.load()).toULong()
    }

    /**
     * Stores a value into the atomic integer.
     *
     * `store` takes an [Ordering] argument which describes the memory ordering of this operation.
     *  Possible values are [SeqCst], [Release] and [Relaxed].
     *
     * # Panics
     *
     * Panics if `order` is [Acquire] or [AcqRel].
     *
     * # Examples
     *
     * someVar.store(10, Ordering::Relaxed);
     * assertEq(someVar.load(Ordering::Relaxed), 10);
     * ```kotlin
     */
    public fun store(value: ULong, order: Ordering = Ordering.SeqCst) {
        checkAtomicStoreOrdering(order)
        cell.store((value).toULong().toLong())
    }

    /**
     * Stores a value into the atomic integer, returning the previous value.
     *
     * `swap` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(someVar.swap(10, Ordering::Relaxed), 5);
     * ```kotlin
     */
    public fun swap(value: ULong, order: Ordering = Ordering.SeqCst): ULong {
        return update(order, Ordering.Relaxed) { value }
    }

    /**
     * Consumes the atomic and returns the contained value.
     *
     * This is safe because passing `self` by value guarantees that no other threads are
     * concurrently accessing the atomic data.
     *
     * # Examples
     *
     * assertEq(someVar.intoInner(), 5);
     * ```kotlin
     */
    public fun intoInner(): ULong {
        return (cell.load()).toULong()
    }

    /**
     * Stores a value into the atomic integer if the current value is the same as
     * the `current` value.
     *
     * The return value is a result indicating whether the new value was written and
     * containing the previous value. On success this value is guaranteed to be equal to
     * `current`.
     *
     * `compareExchange` takes two [Ordering] arguments to describe the memory
     * ordering of this operation. `success` describes the required ordering for the
     * read-modify-write operation that takes place if the comparison with `current` succeeds.
     * `failure` describes the required ordering for the load operation that takes place when
     * the comparison fails. Using [Acquire] as success ordering makes the store part
     * of this operation [Relaxed], and using [Release] makes the successful load
     * [Relaxed]. The failure ordering can only be [SeqCst], [Acquire] or [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(someVar.compareExchange(5, 10,
     *                                      Ordering::Acquire,
     *                                      Ordering::Relaxed),
     *            Ok(5));
     * assertEq(someVar.load(Ordering::Relaxed), 10);
     *
     * assertEq(someVar.compareExchange(6, 12,
     *                                      Ordering::SeqCst,
     *                                      Ordering::Acquire),
     *            Err(10));
     * assertEq(someVar.load(Ordering::Relaxed), 10);
     * ```kotlin
     *
     * `compareExchange` is a [compare-and-swap operation] and thus exhibits the usual downsides
     * of CAS operations.In particular, a load of the value followed by a successful
     * `compareExchange` with the previous load *does not ensure* that other threads have not
     * changed the value in the interim !This is usually important when the * equality * check in
     * the `compareExchange` is being used to check the *identity* of a value, but equality
     * does not necessarily imply identity.This is a particularly common case for pointers, as
     * a pointer holding the same address does not imply that the same object exists at that
     * address! In this case, `compareExchange` can lead to the [ABA problem].
     *
     * [ABA Problem]: https:
     * [compare - and - swap operation]: https:
     * ```
     */
    public fun compareExchange(current: ULong, new: ULong, success: Ordering, failure: Ordering): AtomicResult<ULong> {
        checkAtomicFailureOrdering(failure)
        // Every success ordering is valid for an RMW; Kotlin performs SeqCst.
        strongestFailureOrdering(success)
        val previous = cell.compareAndExchange((current).toULong().toLong(), (new).toULong().toLong())
        return AtomicResult((previous).toULong(), previous == (current).toULong().toLong())
    }

    /**
     * Stores a value into the atomic integer if the current value is the same as
     * the `current` value.
     *
     * this function is allowed to spuriously fail even
     * when the comparison succeeds, which can result in more efficient code on some
     * platforms. The return value is a result indicating whether the new value was
     * written and containing the previous value.
     *
     * `compareExchangeWeak` takes two [Ordering] arguments to describe the memory
     * ordering of this operation. `success` describes the required ordering for the
     * read-modify-write operation that takes place if the comparison with `current` succeeds.
     * `failure` describes the required ordering for the load operation that takes place when
     * the comparison fails. Using [Acquire] as success ordering makes the store part
     * of this operation [Relaxed], and using [Release] makes the successful load
     * [Relaxed]. The failure ordering can only be [SeqCst], [Acquire] or [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * let mut old = val.load(Ordering::Relaxed);
     * loop {
     *     let new = old * 2;
     *     match val.compareExchangeWeak(old, new, Ordering::SeqCst, Ordering::Relaxed) {
     *         Ok(_) => break,
     *         Err(x) => old = x,
     *     }
     * }
     * ```kotlin
     *
     * `compareExchange` is a [compare-and-swap operation] and thus exhibits the usual downsides
     * of CAS operations.In particular, a load of the value followed by a successful
     * `compareExchange` with the previous load *does not ensure* that other threads have not
     * changed the value in the interim.This is usually important when the * equality * check in
     * the `compareExchange` is being used to check the *identity* of a value, but equality
     * does not necessarily imply identity.This is a particularly common case for pointers, as
     * a pointer holding the same address does not imply that the same object exists at that
     * address! In this case, `compareExchange` can lead to the [ABA problem].
     *
     * [ABA Problem]: https:
     * [compare - and - swap operation]: https:
     * ```
     */
    public fun compareExchangeWeak(current: ULong, new: ULong, success: Ordering, failure: Ordering): AtomicResult<ULong> {
        return compareExchange(current, new, success, failure)
    }

    /**
     * Stores a value into the atomic integer if the current value is the same as
     * the `current` value.
     *
     * The return value is always the previous value. If it is equal to `current`, then the
     * value was updated.
     *
     * `compareAndSwap` also takes an [Ordering] argument which describes the memory
     * ordering of this operation. Notice that even when using [AcqRel], the operation
     * might fail and hence just perform an `Acquire` load, but not have `Release` semantics.
     * Using [Acquire] makes the store part of this operation [Relaxed] if it
     * happens, and using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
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
     * `compareExchange(...).unwrapOrElse(| x | x)` to recover the behavior of `compareAndSwap`,
     * but in most cases it is more idiomatic to check whether the return value is `Ok` or `Err`
     * rather than to infer success vs failure based on the value that was read.
     *
     * During migration, consider whether it makes sense to use `compareExchangeWeak` instead.
     * `compareExchangeWeak` is allowed to fail spuriously even when the comparison succeeds,
     * which allows the compiler to generate better assembly code when the compare and swap
     * is used in a loop.
     *
     * # Examples
     *
     * assertEq(someVar.compareAndSwap(5, 10, Ordering::Relaxed), 5);
     * assertEq(someVar.load(Ordering::Relaxed), 10);
     *
     * assertEq(someVar.compareAndSwap(6, 12, Ordering::Relaxed), 10);
     * assertEq(someVar.load(Ordering::Relaxed), 10);
     * ```kotlin
     */
    public fun compareAndSwap(current: ULong, new: ULong, order: Ordering): ULong {
        return compareExchange(current, new, order, strongestFailureOrdering(order)).value
    }

    /**
     * Fetches the value, and applies a function to it that returns an optional
     * new value. Returns a `Result` of `Ok(previousValue)` if the function returned `Some(_)`, else
     * `Err(previousValue)`.
     *
     * Note: This may call the function multiple times if the value has been changed from other threads in
     * the meantime, as long as the function returns `Some(_)`, but the function will have been applied
     * only once to the stored value.
     *
     * `tryUpdate` takes two [Ordering] arguments to describe the memory ordering of this operation.
     * The first describes the required ordering for when the operation finally succeeds while the second
     * describes the required ordering for loads. These correspond to the success and failure orderings of
     * respectively.
     *
     * Using [Acquire] as success ordering makes the store part
     * of this operation [Relaxed], and using [Release] makes the final successful load
     * [Relaxed]. The (failed) load ordering can only be [SeqCst], [Acquire] or [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Considerations
     *
     * This method is not magic; it is not provided by the hardware, and does not act like a
     * critical section or mutex.
     *
     * It is implemented on top of an atomic [compare-and-swap operation], and thus is subject to
     * the usual drawbacks of CAS operations. In particular, be careful of the [ABA problem]
     * if this atomic integer is an index or more generally if knowledge of only the *bitwise value*
     * of the atomic is not in and of itself sufficient to ensure any required preconditions.
     *
     * [ABA Problem]: https://en.wikipedia.org/wiki/AbaProblem
     * [compare-and-swap operation]: https://en.wikipedia.org/wiki/Compare-and-swap
     *
     * # Examples
     *
     * assertEq(x.tryUpdate(Ordering::SeqCst, Ordering::SeqCst, |_| None), Err(7));
     * assertEq(x.tryUpdate(Ordering::SeqCst, Ordering::SeqCst, |x| Some(x + 1)), Ok(7));
     * assertEq(x.tryUpdate(Ordering::SeqCst, Ordering::SeqCst, |x| Some(x + 1)), Ok(8));
     * assertEq(x.load(Ordering::SeqCst), 9);
     * ```kotlin
     */
    public fun tryUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (ULong) -> ULong?): AtomicResult<ULong> {
        checkAtomicFailureOrdering(fetchOrder)
        var previous = load(fetchOrder)
        while (true) {
            val next = f(previous) ?: return AtomicResult(previous, false)
            val result = compareExchangeWeak(previous, next, setOrder, fetchOrder)
            if (result.success) return result
            previous = result.value
        }
    }

    /**
     * An alias for
     * .
     */
    public fun fetchUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (ULong) -> ULong?): AtomicResult<ULong> {
        return tryUpdate(setOrder, fetchOrder, f)
    }

    /**
     * Fetches the value, applies a function to it that it return a new value.
     * The new value is stored and the old value is returned.
     *
     * Note: This may call the function multiple times if the value has been changed from other threads in
     * the meantime, but the function will have been applied only once to the stored value.
     *
     * `update` takes two [Ordering] arguments to describe the memory ordering of this operation.
     * The first describes the required ordering for when the operation finally succeeds while the second
     * describes the required ordering for loads. These correspond to the success and failure orderings of
     * respectively.
     *
     * Using [Acquire] as success ordering makes the store part
     * of this operation [Relaxed], and using [Release] makes the final successful load
     * [Relaxed]. The (failed) load ordering can only be [SeqCst], [Acquire] or [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Considerations
     *
     * [CAS operation]: https://en.wikipedia.org/wiki/Compare-and-swap
     * This method is not magic; it is not provided by the hardware, and does not act like a
     * critical section or mutex.
     *
     * It is implemented on top of an atomic [compare-and-swap operation], and thus is subject to
     * the usual drawbacks of CAS operations. In particular, be careful of the [ABA problem]
     * if this atomic integer is an index or more generally if knowledge of only the *bitwise value*
     * of the atomic is not in and of itself sufficient to ensure any required preconditions.
     *
     * [ABA Problem]: https://en.wikipedia.org/wiki/AbaProblem
     * [compare-and-swap operation]: https://en.wikipedia.org/wiki/Compare-and-swap
     *
     * # Examples
     *
     * assertEq(x.update(Ordering::SeqCst, Ordering::SeqCst, |x| x + 1), 7);
     * assertEq(x.update(Ordering::SeqCst, Ordering::SeqCst, |x| x + 1), 8);
     * assertEq(x.load(Ordering::SeqCst), 9);
     * ```kotlin
     */
    public fun update(setOrder: Ordering, fetchOrder: Ordering, f: (ULong) -> ULong): ULong {
        return tryUpdate(setOrder, fetchOrder, f).value
    }

    /**
     * Adds to the current value, returning the previous value.
     *
     * This operation wraps around on overflow.
     *
     * `fetchAdd` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchAdd(10, Ordering::SeqCst), 0);
     * assertEq(foo.load(Ordering::SeqCst), 10);
     * ```kotlin
     */
    public fun fetchAdd(value: ULong, order: Ordering): ULong {
        return update(order, Ordering.Relaxed) { previous -> (previous + value).toULong() }
    }

    /**
     * Subtracts from the current value, returning the previous value.
     *
     * This operation wraps around on overflow.
     *
     * `fetchSub` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchSub(10, Ordering::SeqCst), 20);
     * assertEq(foo.load(Ordering::SeqCst), 10);
     * ```kotlin
     */
    public fun fetchSub(value: ULong, order: Ordering): ULong {
        return update(order, Ordering.Relaxed) { previous -> (previous - value).toULong() }
    }

    /**
     * Bitwise "and" with the current value.
     *
     * Performs a bitwise "and" operation on the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchAnd` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchAnd(0b110011, Ordering::SeqCst), 0b101101);
     * assertEq(foo.load(Ordering::SeqCst), 0b100001);
     * ```kotlin
     */
    public fun fetchAnd(value: ULong, order: Ordering): ULong {
        return update(order, Ordering.Relaxed) { previous -> (previous.toLong() and value.toLong()).toULong() }
    }

    /**
     * Bitwise "or" with the current value.
     *
     * Performs a bitwise "or" operation on the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchOr` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchOr(0b110011, Ordering::SeqCst), 0b101101);
     * assertEq(foo.load(Ordering::SeqCst), 0b111111);
     * ```kotlin
     */
    public fun fetchOr(value: ULong, order: Ordering): ULong {
        return update(order, Ordering.Relaxed) { previous -> (previous.toLong() or value.toLong()).toULong() }
    }

    /**
     * Bitwise "xor" with the current value.
     *
     * Performs a bitwise "xor" operation on the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchXor` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchXor(0b110011, Ordering::SeqCst), 0b101101);
     * assertEq(foo.load(Ordering::SeqCst), 0b011110);
     * ```kotlin
     */
    public fun fetchXor(value: ULong, order: Ordering): ULong {
        return update(order, Ordering.Relaxed) { previous -> (previous.toLong() xor value.toLong()).toULong() }
    }

    /**
     * Bitwise "nand" with the current value.
     *
     * Performs a bitwise "nand" operation on the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchNand` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchNand(0x31, Ordering::SeqCst), 0x13);
     * assertEq(foo.load(Ordering::SeqCst), !(0x13 & 0x31));
     * ```kotlin
     */
    public fun fetchNand(value: ULong, order: Ordering): ULong {
        return update(order, Ordering.Relaxed) { previous -> ((previous.toLong() and value.toLong()).inv()).toULong() }
    }

    /**
     * Minimum with the current value.
     *
     * Finds the minimum of the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchMin` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchMin(42, Ordering::Relaxed), 23);
     * assertEq(foo.load(Ordering::Relaxed), 23);
     * assertEq(foo.fetchMin(22, Ordering::Relaxed), 23);
     * assertEq(foo.load(Ordering::Relaxed), 22);
     * ```kotlin
     * If you want to obtain the minimum value in one step, you can import the following: val bar = 12; val minFoo = foo.fetchMin(bar, Ordering.SeqCst).min(bar); assertEq(minFoo, 12);
     * ```
     */
    public fun fetchMin(value: ULong, order: Ordering): ULong {
        return update(order, Ordering.Relaxed) { previous -> (minOf(previous, (value).toULong())).toULong() }
    }

    /**
     * Maximum with the current value.
     *
     * Finds the maximum of the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchMax` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchMax(42, Ordering::SeqCst), 23);
     * assertEq(foo.load(Ordering::SeqCst), 42);
     * ```kotlin
     * If you want to obtain the maximum value in one step, you can import the following: val bar = 42; val maxFoo = foo.fetchMax(bar, Ordering.SeqCst).max(bar); assert(maxFoo == 42);
     * ```
     */
    public fun fetchMax(value: ULong, order: Ordering): ULong {
        return update(order, Ordering.Relaxed) { previous -> (maxOf(previous, (value).toULong())).toULong() }
    }

    public companion object {
        public fun new(value: ULong): AtomicU64 = AtomicU64(value)
    }
}

public fun defaultAtomicU64(): AtomicU64 = AtomicU64(0uL)
public fun fromAtomicU64(value: ULong): AtomicU64 = AtomicU64(value)

public class AtomicIsize(value: Long) {
    private val cell = KotlinAtomicLong(normalizeAtomicIsize((value).toLong()).toLong())

    /**
     * Loads a value from the atomic integer.
     *
     * `load` takes an [Ordering] argument which describes the memory ordering of this operation.
     * Possible values are [SeqCst], [Acquire] and [Relaxed].
     *
     * # Panics
     *
     * Panics if `order` is [Release] or [AcqRel].
     *
     * # Examples
     *
     * assertEq(someVar.load(Ordering::Relaxed), 5);
     * ```kotlin
     */
    public fun load(order: Ordering = Ordering.SeqCst): Long {
        checkAtomicLoadOrdering(order)
        return normalizeAtomicIsize((cell.load()).toLong())
    }

    /**
     * Stores a value into the atomic integer.
     *
     * `store` takes an [Ordering] argument which describes the memory ordering of this operation.
     *  Possible values are [SeqCst], [Release] and [Relaxed].
     *
     * # Panics
     *
     * Panics if `order` is [Acquire] or [AcqRel].
     *
     * # Examples
     *
     * someVar.store(10, Ordering::Relaxed);
     * assertEq(someVar.load(Ordering::Relaxed), 10);
     * ```kotlin
     */
    public fun store(value: Long, order: Ordering = Ordering.SeqCst) {
        checkAtomicStoreOrdering(order)
        cell.store(normalizeAtomicIsize((value).toLong()).toLong())
    }

    /**
     * Stores a value into the atomic integer, returning the previous value.
     *
     * `swap` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(someVar.swap(10, Ordering::Relaxed), 5);
     * ```kotlin
     */
    public fun swap(value: Long, order: Ordering = Ordering.SeqCst): Long {
        return update(order, Ordering.Relaxed) { value }
    }

    /**
     * Consumes the atomic and returns the contained value.
     *
     * This is safe because passing `self` by value guarantees that no other threads are
     * concurrently accessing the atomic data.
     *
     * # Examples
     *
     * assertEq(someVar.intoInner(), 5);
     * ```kotlin
     */
    public fun intoInner(): Long {
        return normalizeAtomicIsize((cell.load()).toLong())
    }

    /**
     * Stores a value into the atomic integer if the current value is the same as
     * the `current` value.
     *
     * The return value is a result indicating whether the new value was written and
     * containing the previous value. On success this value is guaranteed to be equal to
     * `current`.
     *
     * `compareExchange` takes two [Ordering] arguments to describe the memory
     * ordering of this operation. `success` describes the required ordering for the
     * read-modify-write operation that takes place if the comparison with `current` succeeds.
     * `failure` describes the required ordering for the load operation that takes place when
     * the comparison fails. Using [Acquire] as success ordering makes the store part
     * of this operation [Relaxed], and using [Release] makes the successful load
     * [Relaxed]. The failure ordering can only be [SeqCst], [Acquire] or [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(someVar.compareExchange(5, 10,
     *                                      Ordering::Acquire,
     *                                      Ordering::Relaxed),
     *            Ok(5));
     * assertEq(someVar.load(Ordering::Relaxed), 10);
     *
     * assertEq(someVar.compareExchange(6, 12,
     *                                      Ordering::SeqCst,
     *                                      Ordering::Acquire),
     *            Err(10));
     * assertEq(someVar.load(Ordering::Relaxed), 10);
     * ```kotlin
     *
     * `compareExchange` is a [compare-and-swap operation] and thus exhibits the usual downsides
     * of CAS operations.In particular, a load of the value followed by a successful
     * `compareExchange` with the previous load *does not ensure* that other threads have not
     * changed the value in the interim !This is usually important when the * equality * check in
     * the `compareExchange` is being used to check the *identity* of a value, but equality
     * does not necessarily imply identity.This is a particularly common case for pointers, as
     * a pointer holding the same address does not imply that the same object exists at that
     * address! In this case, `compareExchange` can lead to the [ABA problem].
     *
     * [ABA Problem]: https:
     * [compare - and - swap operation]: https:
     * ```
     */
    public fun compareExchange(current: Long, new: Long, success: Ordering, failure: Ordering): AtomicResult<Long> {
        checkAtomicFailureOrdering(failure)
        // Every success ordering is valid for an RMW; Kotlin performs SeqCst.
        strongestFailureOrdering(success)
        val previous = cell.compareAndExchange(normalizeAtomicIsize((current).toLong()).toLong(), normalizeAtomicIsize((new).toLong()).toLong())
        return AtomicResult(normalizeAtomicIsize((previous).toLong()), previous == normalizeAtomicIsize((current).toLong()).toLong())
    }

    /**
     * Stores a value into the atomic integer if the current value is the same as
     * the `current` value.
     *
     * this function is allowed to spuriously fail even
     * when the comparison succeeds, which can result in more efficient code on some
     * platforms. The return value is a result indicating whether the new value was
     * written and containing the previous value.
     *
     * `compareExchangeWeak` takes two [Ordering] arguments to describe the memory
     * ordering of this operation. `success` describes the required ordering for the
     * read-modify-write operation that takes place if the comparison with `current` succeeds.
     * `failure` describes the required ordering for the load operation that takes place when
     * the comparison fails. Using [Acquire] as success ordering makes the store part
     * of this operation [Relaxed], and using [Release] makes the successful load
     * [Relaxed]. The failure ordering can only be [SeqCst], [Acquire] or [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * let mut old = val.load(Ordering::Relaxed);
     * loop {
     *     let new = old * 2;
     *     match val.compareExchangeWeak(old, new, Ordering::SeqCst, Ordering::Relaxed) {
     *         Ok(_) => break,
     *         Err(x) => old = x,
     *     }
     * }
     * ```kotlin
     *
     * `compareExchange` is a [compare-and-swap operation] and thus exhibits the usual downsides
     * of CAS operations.In particular, a load of the value followed by a successful
     * `compareExchange` with the previous load *does not ensure* that other threads have not
     * changed the value in the interim.This is usually important when the * equality * check in
     * the `compareExchange` is being used to check the *identity* of a value, but equality
     * does not necessarily imply identity.This is a particularly common case for pointers, as
     * a pointer holding the same address does not imply that the same object exists at that
     * address! In this case, `compareExchange` can lead to the [ABA problem].
     *
     * [ABA Problem]: https:
     * [compare - and - swap operation]: https:
     * ```
     */
    public fun compareExchangeWeak(current: Long, new: Long, success: Ordering, failure: Ordering): AtomicResult<Long> {
        return compareExchange(current, new, success, failure)
    }

    /**
     * Stores a value into the atomic integer if the current value is the same as
     * the `current` value.
     *
     * The return value is always the previous value. If it is equal to `current`, then the
     * value was updated.
     *
     * `compareAndSwap` also takes an [Ordering] argument which describes the memory
     * ordering of this operation. Notice that even when using [AcqRel], the operation
     * might fail and hence just perform an `Acquire` load, but not have `Release` semantics.
     * Using [Acquire] makes the store part of this operation [Relaxed] if it
     * happens, and using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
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
     * `compareExchange(...).unwrapOrElse(| x | x)` to recover the behavior of `compareAndSwap`,
     * but in most cases it is more idiomatic to check whether the return value is `Ok` or `Err`
     * rather than to infer success vs failure based on the value that was read.
     *
     * During migration, consider whether it makes sense to use `compareExchangeWeak` instead.
     * `compareExchangeWeak` is allowed to fail spuriously even when the comparison succeeds,
     * which allows the compiler to generate better assembly code when the compare and swap
     * is used in a loop.
     *
     * # Examples
     *
     * assertEq(someVar.compareAndSwap(5, 10, Ordering::Relaxed), 5);
     * assertEq(someVar.load(Ordering::Relaxed), 10);
     *
     * assertEq(someVar.compareAndSwap(6, 12, Ordering::Relaxed), 10);
     * assertEq(someVar.load(Ordering::Relaxed), 10);
     * ```kotlin
     */
    public fun compareAndSwap(current: Long, new: Long, order: Ordering): Long {
        return compareExchange(current, new, order, strongestFailureOrdering(order)).value
    }

    /**
     * Fetches the value, and applies a function to it that returns an optional
     * new value. Returns a `Result` of `Ok(previousValue)` if the function returned `Some(_)`, else
     * `Err(previousValue)`.
     *
     * Note: This may call the function multiple times if the value has been changed from other threads in
     * the meantime, as long as the function returns `Some(_)`, but the function will have been applied
     * only once to the stored value.
     *
     * `tryUpdate` takes two [Ordering] arguments to describe the memory ordering of this operation.
     * The first describes the required ordering for when the operation finally succeeds while the second
     * describes the required ordering for loads. These correspond to the success and failure orderings of
     * respectively.
     *
     * Using [Acquire] as success ordering makes the store part
     * of this operation [Relaxed], and using [Release] makes the final successful load
     * [Relaxed]. The (failed) load ordering can only be [SeqCst], [Acquire] or [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Considerations
     *
     * This method is not magic; it is not provided by the hardware, and does not act like a
     * critical section or mutex.
     *
     * It is implemented on top of an atomic [compare-and-swap operation], and thus is subject to
     * the usual drawbacks of CAS operations. In particular, be careful of the [ABA problem]
     * if this atomic integer is an index or more generally if knowledge of only the *bitwise value*
     * of the atomic is not in and of itself sufficient to ensure any required preconditions.
     *
     * [ABA Problem]: https://en.wikipedia.org/wiki/AbaProblem
     * [compare-and-swap operation]: https://en.wikipedia.org/wiki/Compare-and-swap
     *
     * # Examples
     *
     * assertEq(x.tryUpdate(Ordering::SeqCst, Ordering::SeqCst, |_| None), Err(7));
     * assertEq(x.tryUpdate(Ordering::SeqCst, Ordering::SeqCst, |x| Some(x + 1)), Ok(7));
     * assertEq(x.tryUpdate(Ordering::SeqCst, Ordering::SeqCst, |x| Some(x + 1)), Ok(8));
     * assertEq(x.load(Ordering::SeqCst), 9);
     * ```kotlin
     */
    public fun tryUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (Long) -> Long?): AtomicResult<Long> {
        checkAtomicFailureOrdering(fetchOrder)
        var previous = load(fetchOrder)
        while (true) {
            val next = f(previous) ?: return AtomicResult(previous, false)
            val result = compareExchangeWeak(previous, next, setOrder, fetchOrder)
            if (result.success) return result
            previous = result.value
        }
    }

    /**
     * An alias for
     * .
     */
    public fun fetchUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (Long) -> Long?): AtomicResult<Long> {
        return tryUpdate(setOrder, fetchOrder, f)
    }

    /**
     * Fetches the value, applies a function to it that it return a new value.
     * The new value is stored and the old value is returned.
     *
     * Note: This may call the function multiple times if the value has been changed from other threads in
     * the meantime, but the function will have been applied only once to the stored value.
     *
     * `update` takes two [Ordering] arguments to describe the memory ordering of this operation.
     * The first describes the required ordering for when the operation finally succeeds while the second
     * describes the required ordering for loads. These correspond to the success and failure orderings of
     * respectively.
     *
     * Using [Acquire] as success ordering makes the store part
     * of this operation [Relaxed], and using [Release] makes the final successful load
     * [Relaxed]. The (failed) load ordering can only be [SeqCst], [Acquire] or [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Considerations
     *
     * [CAS operation]: https://en.wikipedia.org/wiki/Compare-and-swap
     * This method is not magic; it is not provided by the hardware, and does not act like a
     * critical section or mutex.
     *
     * It is implemented on top of an atomic [compare-and-swap operation], and thus is subject to
     * the usual drawbacks of CAS operations. In particular, be careful of the [ABA problem]
     * if this atomic integer is an index or more generally if knowledge of only the *bitwise value*
     * of the atomic is not in and of itself sufficient to ensure any required preconditions.
     *
     * [ABA Problem]: https://en.wikipedia.org/wiki/AbaProblem
     * [compare-and-swap operation]: https://en.wikipedia.org/wiki/Compare-and-swap
     *
     * # Examples
     *
     * assertEq(x.update(Ordering::SeqCst, Ordering::SeqCst, |x| x + 1), 7);
     * assertEq(x.update(Ordering::SeqCst, Ordering::SeqCst, |x| x + 1), 8);
     * assertEq(x.load(Ordering::SeqCst), 9);
     * ```kotlin
     */
    public fun update(setOrder: Ordering, fetchOrder: Ordering, f: (Long) -> Long): Long {
        return tryUpdate(setOrder, fetchOrder, f).value
    }

    /**
     * Adds to the current value, returning the previous value.
     *
     * This operation wraps around on overflow.
     *
     * `fetchAdd` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchAdd(10, Ordering::SeqCst), 0);
     * assertEq(foo.load(Ordering::SeqCst), 10);
     * ```kotlin
     */
    public fun fetchAdd(value: Long, order: Ordering): Long {
        return update(order, Ordering.Relaxed) { previous -> normalizeAtomicIsize((previous + value).toLong()) }
    }

    /**
     * Subtracts from the current value, returning the previous value.
     *
     * This operation wraps around on overflow.
     *
     * `fetchSub` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchSub(10, Ordering::SeqCst), 20);
     * assertEq(foo.load(Ordering::SeqCst), 10);
     * ```kotlin
     */
    public fun fetchSub(value: Long, order: Ordering): Long {
        return update(order, Ordering.Relaxed) { previous -> normalizeAtomicIsize((previous - value).toLong()) }
    }

    /**
     * Bitwise "and" with the current value.
     *
     * Performs a bitwise "and" operation on the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchAnd` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchAnd(0b110011, Ordering::SeqCst), 0b101101);
     * assertEq(foo.load(Ordering::SeqCst), 0b100001);
     * ```kotlin
     */
    public fun fetchAnd(value: Long, order: Ordering): Long {
        return update(order, Ordering.Relaxed) { previous -> normalizeAtomicIsize((previous.toLong() and value.toLong()).toLong()) }
    }

    /**
     * Bitwise "or" with the current value.
     *
     * Performs a bitwise "or" operation on the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchOr` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchOr(0b110011, Ordering::SeqCst), 0b101101);
     * assertEq(foo.load(Ordering::SeqCst), 0b111111);
     * ```kotlin
     */
    public fun fetchOr(value: Long, order: Ordering): Long {
        return update(order, Ordering.Relaxed) { previous -> normalizeAtomicIsize((previous.toLong() or value.toLong()).toLong()) }
    }

    /**
     * Bitwise "xor" with the current value.
     *
     * Performs a bitwise "xor" operation on the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchXor` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchXor(0b110011, Ordering::SeqCst), 0b101101);
     * assertEq(foo.load(Ordering::SeqCst), 0b011110);
     * ```kotlin
     */
    public fun fetchXor(value: Long, order: Ordering): Long {
        return update(order, Ordering.Relaxed) { previous -> normalizeAtomicIsize((previous.toLong() xor value.toLong()).toLong()) }
    }

    /**
     * Bitwise "nand" with the current value.
     *
     * Performs a bitwise "nand" operation on the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchNand` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchNand(0x31, Ordering::SeqCst), 0x13);
     * assertEq(foo.load(Ordering::SeqCst), !(0x13 & 0x31));
     * ```kotlin
     */
    public fun fetchNand(value: Long, order: Ordering): Long {
        return update(order, Ordering.Relaxed) { previous -> normalizeAtomicIsize(((previous.toLong() and value.toLong()).inv()).toLong()) }
    }

    /**
     * Minimum with the current value.
     *
     * Finds the minimum of the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchMin` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchMin(42, Ordering::Relaxed), 23);
     * assertEq(foo.load(Ordering::Relaxed), 23);
     * assertEq(foo.fetchMin(22, Ordering::Relaxed), 23);
     * assertEq(foo.load(Ordering::Relaxed), 22);
     * ```kotlin
     * If you want to obtain the minimum value in one step, you can import the following: val bar = 12; val minFoo = foo.fetchMin(bar, Ordering.SeqCst).min(bar); assertEq(minFoo, 12);
     * ```
     */
    public fun fetchMin(value: Long, order: Ordering): Long {
        return update(order, Ordering.Relaxed) { previous -> normalizeAtomicIsize((minOf(previous, normalizeAtomicIsize((value).toLong()))).toLong()) }
    }

    /**
     * Maximum with the current value.
     *
     * Finds the maximum of the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchMax` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchMax(42, Ordering::SeqCst), 23);
     * assertEq(foo.load(Ordering::SeqCst), 42);
     * ```kotlin
     * If you want to obtain the maximum value in one step, you can import the following: val bar = 42; val maxFoo = foo.fetchMax(bar, Ordering.SeqCst).max(bar); assert(maxFoo == 42);
     * ```
     */
    public fun fetchMax(value: Long, order: Ordering): Long {
        return update(order, Ordering.Relaxed) { previous -> normalizeAtomicIsize((maxOf(previous, normalizeAtomicIsize((value).toLong()))).toLong()) }
    }

    public companion object {
        public fun new(value: Long): AtomicIsize = AtomicIsize(value)
    }
}

public fun defaultAtomicIsize(): AtomicIsize = AtomicIsize(0L)
public fun fromAtomicIsize(value: Long): AtomicIsize = AtomicIsize(value)

public class AtomicUsize(value: ULong) {
    private val cell = KotlinAtomicLong(normalizeAtomicUsize((value).toULong()).toLong())

    /**
     * Loads a value from the atomic integer.
     *
     * `load` takes an [Ordering] argument which describes the memory ordering of this operation.
     * Possible values are [SeqCst], [Acquire] and [Relaxed].
     *
     * # Panics
     *
     * Panics if `order` is [Release] or [AcqRel].
     *
     * # Examples
     *
     * assertEq(someVar.load(Ordering::Relaxed), 5);
     * ```kotlin
     */
    public fun load(order: Ordering = Ordering.SeqCst): ULong {
        checkAtomicLoadOrdering(order)
        return normalizeAtomicUsize((cell.load()).toULong())
    }

    /**
     * Stores a value into the atomic integer.
     *
     * `store` takes an [Ordering] argument which describes the memory ordering of this operation.
     *  Possible values are [SeqCst], [Release] and [Relaxed].
     *
     * # Panics
     *
     * Panics if `order` is [Acquire] or [AcqRel].
     *
     * # Examples
     *
     * someVar.store(10, Ordering::Relaxed);
     * assertEq(someVar.load(Ordering::Relaxed), 10);
     * ```kotlin
     */
    public fun store(value: ULong, order: Ordering = Ordering.SeqCst) {
        checkAtomicStoreOrdering(order)
        cell.store(normalizeAtomicUsize((value).toULong()).toLong())
    }

    /**
     * Stores a value into the atomic integer, returning the previous value.
     *
     * `swap` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(someVar.swap(10, Ordering::Relaxed), 5);
     * ```kotlin
     */
    public fun swap(value: ULong, order: Ordering = Ordering.SeqCst): ULong {
        return update(order, Ordering.Relaxed) { value }
    }

    /**
     * Consumes the atomic and returns the contained value.
     *
     * This is safe because passing `self` by value guarantees that no other threads are
     * concurrently accessing the atomic data.
     *
     * # Examples
     *
     * assertEq(someVar.intoInner(), 5);
     * ```kotlin
     */
    public fun intoInner(): ULong {
        return normalizeAtomicUsize((cell.load()).toULong())
    }

    /**
     * Stores a value into the atomic integer if the current value is the same as
     * the `current` value.
     *
     * The return value is a result indicating whether the new value was written and
     * containing the previous value. On success this value is guaranteed to be equal to
     * `current`.
     *
     * `compareExchange` takes two [Ordering] arguments to describe the memory
     * ordering of this operation. `success` describes the required ordering for the
     * read-modify-write operation that takes place if the comparison with `current` succeeds.
     * `failure` describes the required ordering for the load operation that takes place when
     * the comparison fails. Using [Acquire] as success ordering makes the store part
     * of this operation [Relaxed], and using [Release] makes the successful load
     * [Relaxed]. The failure ordering can only be [SeqCst], [Acquire] or [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(someVar.compareExchange(5, 10,
     *                                      Ordering::Acquire,
     *                                      Ordering::Relaxed),
     *            Ok(5));
     * assertEq(someVar.load(Ordering::Relaxed), 10);
     *
     * assertEq(someVar.compareExchange(6, 12,
     *                                      Ordering::SeqCst,
     *                                      Ordering::Acquire),
     *            Err(10));
     * assertEq(someVar.load(Ordering::Relaxed), 10);
     * ```kotlin
     *
     * `compareExchange` is a [compare-and-swap operation] and thus exhibits the usual downsides
     * of CAS operations.In particular, a load of the value followed by a successful
     * `compareExchange` with the previous load *does not ensure* that other threads have not
     * changed the value in the interim !This is usually important when the * equality * check in
     * the `compareExchange` is being used to check the *identity* of a value, but equality
     * does not necessarily imply identity.This is a particularly common case for pointers, as
     * a pointer holding the same address does not imply that the same object exists at that
     * address! In this case, `compareExchange` can lead to the [ABA problem].
     *
     * [ABA Problem]: https:
     * [compare - and - swap operation]: https:
     * ```
     */
    public fun compareExchange(current: ULong, new: ULong, success: Ordering, failure: Ordering): AtomicResult<ULong> {
        checkAtomicFailureOrdering(failure)
        // Every success ordering is valid for an RMW; Kotlin performs SeqCst.
        strongestFailureOrdering(success)
        val previous = cell.compareAndExchange(normalizeAtomicUsize((current).toULong()).toLong(), normalizeAtomicUsize((new).toULong()).toLong())
        return AtomicResult(normalizeAtomicUsize((previous).toULong()), previous == normalizeAtomicUsize((current).toULong()).toLong())
    }

    /**
     * Stores a value into the atomic integer if the current value is the same as
     * the `current` value.
     *
     * this function is allowed to spuriously fail even
     * when the comparison succeeds, which can result in more efficient code on some
     * platforms. The return value is a result indicating whether the new value was
     * written and containing the previous value.
     *
     * `compareExchangeWeak` takes two [Ordering] arguments to describe the memory
     * ordering of this operation. `success` describes the required ordering for the
     * read-modify-write operation that takes place if the comparison with `current` succeeds.
     * `failure` describes the required ordering for the load operation that takes place when
     * the comparison fails. Using [Acquire] as success ordering makes the store part
     * of this operation [Relaxed], and using [Release] makes the successful load
     * [Relaxed]. The failure ordering can only be [SeqCst], [Acquire] or [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * let mut old = val.load(Ordering::Relaxed);
     * loop {
     *     let new = old * 2;
     *     match val.compareExchangeWeak(old, new, Ordering::SeqCst, Ordering::Relaxed) {
     *         Ok(_) => break,
     *         Err(x) => old = x,
     *     }
     * }
     * ```kotlin
     *
     * `compareExchange` is a [compare-and-swap operation] and thus exhibits the usual downsides
     * of CAS operations.In particular, a load of the value followed by a successful
     * `compareExchange` with the previous load *does not ensure* that other threads have not
     * changed the value in the interim.This is usually important when the * equality * check in
     * the `compareExchange` is being used to check the *identity* of a value, but equality
     * does not necessarily imply identity.This is a particularly common case for pointers, as
     * a pointer holding the same address does not imply that the same object exists at that
     * address! In this case, `compareExchange` can lead to the [ABA problem].
     *
     * [ABA Problem]: https:
     * [compare - and - swap operation]: https:
     * ```
     */
    public fun compareExchangeWeak(current: ULong, new: ULong, success: Ordering, failure: Ordering): AtomicResult<ULong> {
        return compareExchange(current, new, success, failure)
    }

    /**
     * Stores a value into the atomic integer if the current value is the same as
     * the `current` value.
     *
     * The return value is always the previous value. If it is equal to `current`, then the
     * value was updated.
     *
     * `compareAndSwap` also takes an [Ordering] argument which describes the memory
     * ordering of this operation. Notice that even when using [AcqRel], the operation
     * might fail and hence just perform an `Acquire` load, but not have `Release` semantics.
     * Using [Acquire] makes the store part of this operation [Relaxed] if it
     * happens, and using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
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
     * `compareExchange(...).unwrapOrElse(| x | x)` to recover the behavior of `compareAndSwap`,
     * but in most cases it is more idiomatic to check whether the return value is `Ok` or `Err`
     * rather than to infer success vs failure based on the value that was read.
     *
     * During migration, consider whether it makes sense to use `compareExchangeWeak` instead.
     * `compareExchangeWeak` is allowed to fail spuriously even when the comparison succeeds,
     * which allows the compiler to generate better assembly code when the compare and swap
     * is used in a loop.
     *
     * # Examples
     *
     * assertEq(someVar.compareAndSwap(5, 10, Ordering::Relaxed), 5);
     * assertEq(someVar.load(Ordering::Relaxed), 10);
     *
     * assertEq(someVar.compareAndSwap(6, 12, Ordering::Relaxed), 10);
     * assertEq(someVar.load(Ordering::Relaxed), 10);
     * ```kotlin
     */
    public fun compareAndSwap(current: ULong, new: ULong, order: Ordering): ULong {
        return compareExchange(current, new, order, strongestFailureOrdering(order)).value
    }

    /**
     * Fetches the value, and applies a function to it that returns an optional
     * new value. Returns a `Result` of `Ok(previousValue)` if the function returned `Some(_)`, else
     * `Err(previousValue)`.
     *
     * Note: This may call the function multiple times if the value has been changed from other threads in
     * the meantime, as long as the function returns `Some(_)`, but the function will have been applied
     * only once to the stored value.
     *
     * `tryUpdate` takes two [Ordering] arguments to describe the memory ordering of this operation.
     * The first describes the required ordering for when the operation finally succeeds while the second
     * describes the required ordering for loads. These correspond to the success and failure orderings of
     * respectively.
     *
     * Using [Acquire] as success ordering makes the store part
     * of this operation [Relaxed], and using [Release] makes the final successful load
     * [Relaxed]. The (failed) load ordering can only be [SeqCst], [Acquire] or [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Considerations
     *
     * This method is not magic; it is not provided by the hardware, and does not act like a
     * critical section or mutex.
     *
     * It is implemented on top of an atomic [compare-and-swap operation], and thus is subject to
     * the usual drawbacks of CAS operations. In particular, be careful of the [ABA problem]
     * if this atomic integer is an index or more generally if knowledge of only the *bitwise value*
     * of the atomic is not in and of itself sufficient to ensure any required preconditions.
     *
     * [ABA Problem]: https://en.wikipedia.org/wiki/AbaProblem
     * [compare-and-swap operation]: https://en.wikipedia.org/wiki/Compare-and-swap
     *
     * # Examples
     *
     * assertEq(x.tryUpdate(Ordering::SeqCst, Ordering::SeqCst, |_| None), Err(7));
     * assertEq(x.tryUpdate(Ordering::SeqCst, Ordering::SeqCst, |x| Some(x + 1)), Ok(7));
     * assertEq(x.tryUpdate(Ordering::SeqCst, Ordering::SeqCst, |x| Some(x + 1)), Ok(8));
     * assertEq(x.load(Ordering::SeqCst), 9);
     * ```kotlin
     */
    public fun tryUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (ULong) -> ULong?): AtomicResult<ULong> {
        checkAtomicFailureOrdering(fetchOrder)
        var previous = load(fetchOrder)
        while (true) {
            val next = f(previous) ?: return AtomicResult(previous, false)
            val result = compareExchangeWeak(previous, next, setOrder, fetchOrder)
            if (result.success) return result
            previous = result.value
        }
    }

    /**
     * An alias for
     * .
     */
    public fun fetchUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (ULong) -> ULong?): AtomicResult<ULong> {
        return tryUpdate(setOrder, fetchOrder, f)
    }

    /**
     * Fetches the value, applies a function to it that it return a new value.
     * The new value is stored and the old value is returned.
     *
     * Note: This may call the function multiple times if the value has been changed from other threads in
     * the meantime, but the function will have been applied only once to the stored value.
     *
     * `update` takes two [Ordering] arguments to describe the memory ordering of this operation.
     * The first describes the required ordering for when the operation finally succeeds while the second
     * describes the required ordering for loads. These correspond to the success and failure orderings of
     * respectively.
     *
     * Using [Acquire] as success ordering makes the store part
     * of this operation [Relaxed], and using [Release] makes the final successful load
     * [Relaxed]. The (failed) load ordering can only be [SeqCst], [Acquire] or [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Considerations
     *
     * [CAS operation]: https://en.wikipedia.org/wiki/Compare-and-swap
     * This method is not magic; it is not provided by the hardware, and does not act like a
     * critical section or mutex.
     *
     * It is implemented on top of an atomic [compare-and-swap operation], and thus is subject to
     * the usual drawbacks of CAS operations. In particular, be careful of the [ABA problem]
     * if this atomic integer is an index or more generally if knowledge of only the *bitwise value*
     * of the atomic is not in and of itself sufficient to ensure any required preconditions.
     *
     * [ABA Problem]: https://en.wikipedia.org/wiki/AbaProblem
     * [compare-and-swap operation]: https://en.wikipedia.org/wiki/Compare-and-swap
     *
     * # Examples
     *
     * assertEq(x.update(Ordering::SeqCst, Ordering::SeqCst, |x| x + 1), 7);
     * assertEq(x.update(Ordering::SeqCst, Ordering::SeqCst, |x| x + 1), 8);
     * assertEq(x.load(Ordering::SeqCst), 9);
     * ```kotlin
     */
    public fun update(setOrder: Ordering, fetchOrder: Ordering, f: (ULong) -> ULong): ULong {
        return tryUpdate(setOrder, fetchOrder, f).value
    }

    /**
     * Adds to the current value, returning the previous value.
     *
     * This operation wraps around on overflow.
     *
     * `fetchAdd` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchAdd(10, Ordering::SeqCst), 0);
     * assertEq(foo.load(Ordering::SeqCst), 10);
     * ```kotlin
     */
    public fun fetchAdd(value: ULong, order: Ordering): ULong {
        return update(order, Ordering.Relaxed) { previous -> normalizeAtomicUsize((previous + value).toULong()) }
    }

    /**
     * Subtracts from the current value, returning the previous value.
     *
     * This operation wraps around on overflow.
     *
     * `fetchSub` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchSub(10, Ordering::SeqCst), 20);
     * assertEq(foo.load(Ordering::SeqCst), 10);
     * ```kotlin
     */
    public fun fetchSub(value: ULong, order: Ordering): ULong {
        return update(order, Ordering.Relaxed) { previous -> normalizeAtomicUsize((previous - value).toULong()) }
    }

    /**
     * Bitwise "and" with the current value.
     *
     * Performs a bitwise "and" operation on the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchAnd` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchAnd(0b110011, Ordering::SeqCst), 0b101101);
     * assertEq(foo.load(Ordering::SeqCst), 0b100001);
     * ```kotlin
     */
    public fun fetchAnd(value: ULong, order: Ordering): ULong {
        return update(order, Ordering.Relaxed) { previous -> normalizeAtomicUsize((previous.toLong() and value.toLong()).toULong()) }
    }

    /**
     * Bitwise "or" with the current value.
     *
     * Performs a bitwise "or" operation on the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchOr` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchOr(0b110011, Ordering::SeqCst), 0b101101);
     * assertEq(foo.load(Ordering::SeqCst), 0b111111);
     * ```kotlin
     */
    public fun fetchOr(value: ULong, order: Ordering): ULong {
        return update(order, Ordering.Relaxed) { previous -> normalizeAtomicUsize((previous.toLong() or value.toLong()).toULong()) }
    }

    /**
     * Bitwise "xor" with the current value.
     *
     * Performs a bitwise "xor" operation on the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchXor` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchXor(0b110011, Ordering::SeqCst), 0b101101);
     * assertEq(foo.load(Ordering::SeqCst), 0b011110);
     * ```kotlin
     */
    public fun fetchXor(value: ULong, order: Ordering): ULong {
        return update(order, Ordering.Relaxed) { previous -> normalizeAtomicUsize((previous.toLong() xor value.toLong()).toULong()) }
    }

    /**
     * Bitwise "nand" with the current value.
     *
     * Performs a bitwise "nand" operation on the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchNand` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchNand(0x31, Ordering::SeqCst), 0x13);
     * assertEq(foo.load(Ordering::SeqCst), !(0x13 & 0x31));
     * ```kotlin
     */
    public fun fetchNand(value: ULong, order: Ordering): ULong {
        return update(order, Ordering.Relaxed) { previous -> normalizeAtomicUsize(((previous.toLong() and value.toLong()).inv()).toULong()) }
    }

    /**
     * Minimum with the current value.
     *
     * Finds the minimum of the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchMin` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchMin(42, Ordering::Relaxed), 23);
     * assertEq(foo.load(Ordering::Relaxed), 23);
     * assertEq(foo.fetchMin(22, Ordering::Relaxed), 23);
     * assertEq(foo.load(Ordering::Relaxed), 22);
     * ```kotlin
     * If you want to obtain the minimum value in one step, you can import the following: val bar = 12; val minFoo = foo.fetchMin(bar, Ordering.SeqCst).min(bar); assertEq(minFoo, 12);
     * ```
     */
    public fun fetchMin(value: ULong, order: Ordering): ULong {
        return update(order, Ordering.Relaxed) { previous -> normalizeAtomicUsize((minOf(previous, normalizeAtomicUsize((value).toULong()))).toULong()) }
    }

    /**
     * Maximum with the current value.
     *
     * Finds the maximum of the current value and the argument `val`, and
     * sets the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchMax` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic operations on
     *
     * # Examples
     *
     * assertEq(foo.fetchMax(42, Ordering::SeqCst), 23);
     * assertEq(foo.load(Ordering::SeqCst), 42);
     * ```kotlin
     * If you want to obtain the maximum value in one step, you can import the following: val bar = 42; val maxFoo = foo.fetchMax(bar, Ordering.SeqCst).max(bar); assert(maxFoo == 42);
     * ```
     */
    public fun fetchMax(value: ULong, order: Ordering): ULong {
        return update(order, Ordering.Relaxed) { previous -> normalizeAtomicUsize((maxOf(previous, normalizeAtomicUsize((value).toULong()))).toULong()) }
    }

    public companion object {
        public fun new(value: ULong): AtomicUsize = AtomicUsize(value)
    }
}

public fun defaultAtomicUsize(): AtomicUsize = AtomicUsize(0uL)
public fun fromAtomicUsize(value: ULong): AtomicUsize = AtomicUsize(value)
