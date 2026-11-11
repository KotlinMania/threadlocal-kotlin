// port-lint: source tmp/rust_core/sync/atomic.rs
package io.github.kotlinmania.threadlocal.atomics

import io.github.kotlinmania.threadlocal.compat.CPointer
import org.rustlang.core.option.Option
import org.rustlang.core.result.Result
import org.rustlang.runtime.RustDrop
import org.rustlang.runtime.rustDropValue

public class AtomicBool internal constructor(
    internal val cell: AtomicWordStorage,
) : AutoCloseable,
    RustDrop {
    override fun rustDrop() = close()

    public constructor(value: Boolean) : this(atomicWordStorage(AtomicWordKind.BOOL, if (value) 1L else 0L))
    public fun loadVolatile(order: Ordering): Boolean = load(order)
    public fun storeVolatile(value: Boolean, order: Ordering) {
        store(value, order)
    }
    override fun toString(): String = load().toString()

    public override fun close() {
        cell.close()
    }
    public fun asPtr(): CPointer<Boolean> = CPointer(cell.address, AtomicLayouts.bool)
    public fun getMut(): AtomicMutableBool = AtomicMutableBool({ load() }, { store(it) }, cell)

    /**
     * Loads a value from the bool.
     *
     * `load` takes an [Ordering] argument which describes the memory ordering
     * of this operation. Possible values are [SeqCst], [Acquire] and [Relaxed].
     *
     * # Panics
     *
     * Panics if `order` is [Release] or [AcqRel].
     *
     */
    public fun load(order: Ordering = Ordering.SeqCst): Boolean {
        checkAtomicLoadOrdering(order)
        return cell.load() != 0L
    }

    /**
     * Stores a value into the bool.
     *
     * `store` takes an [Ordering] argument which describes the memory ordering
     * of this operation. Possible values are [SeqCst], [Release] and [Relaxed].
     *
     * # Panics
     *
     * Panics if `order` is [Acquire] or [AcqRel].
     *
     */
    public fun store(value: Boolean, order: Ordering = Ordering.SeqCst) {
        checkAtomicStoreOrdering(order)
        cell.store(if (value) 1L else 0L)
    }

    /**
     * Stores a value into the bool, returning the previous value.
     *
     * `swap` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note:** This method is only available on platforms that support atomic
     * operations on `UByte`.
     *
     */
    public fun swap(value: Boolean, order: Ordering = Ordering.SeqCst): Boolean = update(order, Ordering.Relaxed) { value }

    /**
     * Consumes the atomic and returns the contained value.
     *
     * This is safe because passing `self` by value guarantees that no other threads are
     * concurrently accessing the atomic data.
     *
     */
    public fun intoInner(): Boolean {
        val value = cell.load() != 0L
        close()
        return value
    }

    /**
     * Stores a value into the [bool] if the current value is the same as the `current` value.
     *
     * The return value is a result indicating whether the new value was written and containing
     * the previous value. On success this value is guaranteed to be equal to `current`.
     *
     * `compareExchange` takes two [Ordering] arguments to describe the memory
     * ordering of this operation. `success` describes the required ordering for the
     * read-modify-write operation that takes place if the comparison with `current` succeeds.
     * `failure` describes the required ordering for the load operation that takes place when
     * the comparison fails. Using [Acquire] as success ordering makes the store part
     * of this operation [Relaxed], and using [Release] makes the successful load
     * [Relaxed]. The failure ordering can only be [SeqCst], [Acquire] or [Relaxed].
     *
     * **Note:** This method is only available on platforms that support atomic
     * operations on `UByte`.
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
     * [ABA Problem]: https://en.wikipedia.org/wiki/AbaProblem
     * [compare-and-swap operation]: https://en.wikipedia.org/wiki/Compare-and-swap
     */
    public fun compareExchange(current: Boolean, new: Boolean, success: Ordering, failure: Ordering): Result<Boolean, Boolean> {
        checkAtomicFailureOrdering(failure)
        strongestFailureOrdering(success)
        val previous = cell.compareAndExchange(if (current) 1L else 0L, if (new) 1L else 0L) != 0L
        return atomicResult(previous, previous == current)
    }

    /**
     * Stores a value into the [bool] if the current value is the same as the `current` value.
     *
     * Unlike [AtomicBool.compareExchange], this function is allowed to spuriously fail even when the
     * comparison succeeds, which can result in more efficient code on some platforms. The
     * return value is a result indicating whether the new value was written and containing the
     * previous value.
     *
     * `compareExchangeWeak` takes two [Ordering] arguments to describe the memory
     * ordering of this operation. `success` describes the required ordering for the
     * read-modify-write operation that takes place if the comparison with `current` succeeds.
     * `failure` describes the required ordering for the load operation that takes place when
     * the comparison fails. Using [Acquire] as success ordering makes the store part
     * of this operation [Relaxed], and using [Release] makes the successful load
     * [Relaxed]. The failure ordering can only be [SeqCst], [Acquire] or [Relaxed].
     *
     * **Note:** This method is only available on platforms that support atomic
     * operations on `UByte`.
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
     * [ABA Problem]: https://en.wikipedia.org/wiki/AbaProblem
     * [compare-and-swap operation]: https://en.wikipedia.org/wiki/Compare-and-swap
     */
    public fun compareExchangeWeak(current: Boolean, new: Boolean, success: Ordering, failure: Ordering): Result<Boolean, Boolean> = compareExchange(current, new, success, failure)

    /**
     * Stores a value into the [bool] if the current value is the same as the `current` value.
     *
     * The return value is always the previous value. If it is equal to `current`, then the value
     * was updated.
     *
     * `compareAndSwap` also takes an [Ordering] argument which describes the memory
     * ordering of this operation. Notice that even when using [AcqRel], the operation
     * might fail and hence just perform an `Acquire` load, but not have `Release` semantics.
     * Using [Acquire] makes the store part of this operation [Relaxed] if it
     * happens, and using [Release] makes the load part [Relaxed].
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
     * `compareExchange(...).unwrapOrElse(| x | x)` to recover the behavior of `compareAndSwap`,
     * but in most cases it is more idiomatic to check whether the return value is `Ok` or `Err`
     * rather than to infer success vs failure based on the value that was read.
     *
     * During migration, consider whether it makes sense to use `compareExchangeWeak` instead.
     * `compareExchangeWeak` is allowed to fail spuriously even when the comparison succeeds,
     * which allows the compiler to generate better assembly code when the compare and swap
     * is used in a loop.
     *
     */
    public fun compareAndSwap(current: Boolean, new: Boolean, order: Ordering): Boolean = compareExchange(current, new, order, strongestFailureOrdering(order)).unwrapOrElse { it }

    /**
     * Fetches the value, and applies a function to it that returns an optional
     * new value. Returns a `Result` of `Ok(previousValue)` if the function
     * returned `Some(_)`, else `Err(previousValue)`.
     *
     * See also: [`update`](`AtomicBool.update`).
     *
     * Note: This may call the function multiple times if the value has been
     * changed from other threads in the meantime, as long as the function
     * returns `Some(_)`, but the function will have been applied only once to
     * the stored value.
     *
     * `tryUpdate` takes two [Ordering] arguments to describe the memory
     * ordering of this operation. The first describes the required ordering for
     * when the operation finally succeeds while the second describes the
     * required ordering for loads. These correspond to the success and failure
     * orderings of [AtomicBool.compareExchange] respectively.
     *
     * Using [Acquire] as success ordering makes the store part of this
     * operation [Relaxed], and using [Release] makes the final successful
     * load [Relaxed]. The (failed) load ordering can only be [SeqCst],
     * [Acquire] or [Relaxed].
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
     * [ABA Problem]: https://en.wikipedia.org/wiki/AbaProblem
     * [compare-and-swap operation]: https://en.wikipedia.org/wiki/Compare-and-swap
     *
     */
    public fun tryUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (Boolean) -> Option<Boolean>): Result<Boolean, Boolean> {
        try {
            checkAtomicFailureOrdering(fetchOrder)
            var previous = load(fetchOrder)
            while (true) {
                val selected = f(previous)
                if (selected is Option.None) return Result.Err(previous)
                val next = selected.unwrap()
                val result = compareExchangeWeak(previous, next, setOrder, fetchOrder)
                if (result.isOk()) return result
                previous = result.unwrapOrElse { it }
            }
        } finally {
            rustDropValue(f)
        }
    }

    /**
     * An alias for [AtomicBool.tryUpdate].
     */
    public fun fetchUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (Boolean) -> Option<Boolean>): Result<Boolean, Boolean> = tryUpdate(setOrder, fetchOrder, f)

    /**
     * Fetches the value, applies a function to it that it return a new value.
     * The new value is stored and the old value is returned.
     *
     * See also: [`tryUpdate`](`AtomicBool.tryUpdate`).
     *
     * Note: This may call the function multiple times if the value has been changed from other threads in
     * the meantime, but the function will have been applied only once to the stored value.
     *
     * `update` takes two [Ordering] arguments to describe the memory
     * ordering of this operation. The first describes the required ordering for
     * when the operation finally succeeds while the second describes the
     * required ordering for loads. These correspond to the success and failure
     * orderings of [AtomicBool.compareExchange] respectively.
     *
     * Using [Acquire] as success ordering makes the store part
     * of this operation [Relaxed], and using [Release] makes the final successful load
     * [Relaxed]. The (failed) load ordering can only be [SeqCst], [Acquire] or [Relaxed].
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
     * [ABA Problem]: https://en.wikipedia.org/wiki/AbaProblem
     * [compare-and-swap operation]: https://en.wikipedia.org/wiki/Compare-and-swap
     *
     */
    public fun update(setOrder: Ordering, fetchOrder: Ordering, f: (Boolean) -> Boolean): Boolean =
        try {
            tryUpdate(setOrder, fetchOrder) { Option.Some(f(it)) }.unwrapOrElse { it }
        } finally {
            rustDropValue(f)
        }

    /**
     * Logical "and" with a boolean value.
     *
     * Performs a logical "and" operation on the current value and the argument `val`, and sets
     * the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchAnd` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note:** This method is only available on platforms that support atomic
     * operations on `UByte`.
     *
     */
    public fun fetchAnd(value: Boolean, order: Ordering): Boolean = update(order, Ordering.Relaxed) { previous -> previous and value }

    /**
     * Logical "or" with a boolean value.
     *
     * Performs a logical "or" operation on the current value and the argument `val`, and sets the
     * new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchOr` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note:** This method is only available on platforms that support atomic
     * operations on `UByte`.
     *
     */
    public fun fetchOr(value: Boolean, order: Ordering): Boolean = update(order, Ordering.Relaxed) { previous -> previous or value }

    /**
     * Logical "xor" with a boolean value.
     *
     * Performs a logical "xor" operation on the current value and the argument `val`, and sets
     * the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchXor` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note:** This method is only available on platforms that support atomic
     * operations on `UByte`.
     *
     */
    public fun fetchXor(value: Boolean, order: Ordering): Boolean = update(order, Ordering.Relaxed) { previous -> previous xor value }

    /**
     * Logical "nand" with a boolean value.
     *
     * Performs a logical "nand" operation on the current value and the argument `val`, and sets
     * the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchNand` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note:** This method is only available on platforms that support atomic
     * operations on `UByte`.
     *
     */
    public fun fetchNand(value: Boolean, order: Ordering): Boolean = update(order, Ordering.Relaxed) { previous -> !(previous and value) }

    /**
     * Logical "not" with a boolean value.
     *
     * Performs a logical "not" operation on the current value, and sets
     * the new value to the result.
     *
     * Returns the previous value.
     *
     * `fetchNot` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note:** This method is only available on platforms that support atomic
     * operations on `UByte`.
     *
     */
    public fun fetchNot(order: Ordering): Boolean = update(order, Ordering.Relaxed) { !it }

    public companion object {
        public fun fromPtrRaw(pointer: CPointer<Boolean>): AtomicBool = fromPtr(pointer)

        public fun fromPtr(pointer: CPointer<Boolean>): AtomicBool = AtomicBool(atomicWordView(AtomicWordKind.BOOL, pointer.address))
        public fun fromMut(value: AtomicMutableBool): AtomicBool = AtomicBool(value.cell.borrow())
        public fun getMutSlice(values: List<AtomicBool>): List<AtomicMutableBool> = values.map { it.getMut() }
        public fun fromMutSlice(values: List<AtomicMutableBool>): List<AtomicBool> = values.map { fromMut(it) }

        public fun new(value: Boolean): AtomicBool = AtomicBool(value)
    }
}

public fun defaultAtomicBool(): AtomicBool = AtomicBool(false)
public val ATOMIC_BOOL_INIT: AtomicBool
    get() = AtomicBool(false)
