// port-lint: source tmp/rust_core/sync/atomic.rs
package io.github.kotlinmania.threadlocal.atomics

import io.github.kotlinmania.threadlocal.compat.CPointer
import org.rustlang.core.option.Option
import org.rustlang.core.result.Result
import org.rustlang.runtime.RustDrop
import org.rustlang.runtime.rustDropValue

public class AtomicPtr<T> internal constructor(
    internal val cell: AtomicUsize,
) : AutoCloseable,
    RustDrop {
    override fun rustDrop() = close()

    public constructor(pointer: CPointer<T>?) : this(AtomicUsize(atomicWordStorage(AtomicWordKind.PTR, pointer?.address ?: 0L)))
    public fun loadVolatile(order: Ordering): CPointer<T>? = load(order)
    public fun storeVolatile(value: CPointer<T>?, order: Ordering) {
        store(value, order)
    }
    public override fun close() {
        cell.close()
    }
    public fun asPtr(): CPointer<CPointer<T>?> = CPointer(cell.cell.address, AtomicLayouts.pointer())
    public fun getMut(): AtomicMutablePointer<T> = AtomicMutablePointer({ load(Ordering.Relaxed) }, { store(it, Ordering.Relaxed) }, cell.cell)
    public fun fetchPtrAdd(value: ULong, elementSize: ULong, order: Ordering): CPointer<T>? = fetchByteAdd(value * elementSize, order)
    public fun fetchPtrSub(value: ULong, elementSize: ULong, order: Ordering): CPointer<T>? = fetchByteSub(value * elementSize, order)

    private fun pointer(bits: ULong): CPointer<T>? =
        if (bits == 0uL) null else CPointer(bits.toLong())

    /**
     * Loads a value from the pointer.
     *
     * `load` takes an [Ordering] argument which describes the memory ordering
     * of this operation. Possible values are [SeqCst], [Acquire] and [Relaxed].
     *
     * # Panics
     *
     * Panics if `order` is [Release] or [AcqRel].
     *
     */
    public fun load(order: Ordering = Ordering.SeqCst): CPointer<T>? = pointer(cell.load(order))

    /**
     * Stores a value into the pointer.
     *
     * `store` takes an [Ordering] argument which describes the memory ordering
     * of this operation. Possible values are [SeqCst], [Release] and [Relaxed].
     *
     * # Panics
     *
     * Panics if `order` is [Acquire] or [AcqRel].
     *
     */
    public fun store(pointer: CPointer<T>?, order: Ordering = Ordering.SeqCst) {
        cell.store(pointer?.address?.toULong() ?: 0uL, order)
    }

    /**
     * Stores a value into the pointer, returning the previous value.
     *
     * `swap` takes an [Ordering] argument which describes the memory ordering
     * of this operation. All ordering modes are possible. Note that using
     * [Acquire] makes the store part of this operation [Relaxed], and
     * using [Release] makes the load part [Relaxed].
     *
     * **Note:** This method is only available on platforms that support atomic
     * operations on pointers.
     *
     */
    public fun swap(newPointer: CPointer<T>?, order: Ordering = Ordering.SeqCst): CPointer<T>? = pointer(cell.swap(newPointer?.address?.toULong() ?: 0uL, order))

    /**
     * Consumes the atomic and returns the contained value.
     *
     * This is safe because passing `self` by value guarantees that no other threads are
     * concurrently accessing the atomic data.
     *
     */
    public fun intoInner(): CPointer<T>? = pointer(cell.intoInner())

    /**
     * Stores a value into the pointer if the current value is the same as the `current` value.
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
     * operations on pointers.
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
     * [ABA Problem]: https://en.wikipedia.org/wiki/AbaProblem
     * [compare-and-swap operation]: https://en.wikipedia.org/wiki/Compare-and-swap
     */
    public fun compareExchange(current: CPointer<T>?, new: CPointer<T>?, success: Ordering, failure: Ordering): Result<CPointer<T>?, CPointer<T>?> {
        val result = cell.compareExchange(current?.address?.toULong() ?: 0uL, new?.address?.toULong() ?: 0uL, success, failure)
        return result.map(::pointer).mapErr(::pointer)
    }

    /**
     * Stores a value into the pointer if the current value is the same as the `current` value.
     *
     * Unlike [AtomicPtr.compareExchange], this function is allowed to spuriously fail even when the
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
     * operations on pointers.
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
     * [ABA Problem]: https://en.wikipedia.org/wiki/AbaProblem
     * [compare-and-swap operation]: https://en.wikipedia.org/wiki/Compare-and-swap
     */
    public fun compareExchangeWeak(current: CPointer<T>?, new: CPointer<T>?, success: Ordering, failure: Ordering): Result<CPointer<T>?, CPointer<T>?> = compareExchange(current, new, success, failure)

    /**
     * Stores a value into the pointer if the current value is the same as the `current` value.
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
    public fun compareAndSwap(current: CPointer<T>?, new: CPointer<T>?, order: Ordering): CPointer<T>? = compareExchange(current, new, order, strongestFailureOrdering(order)).unwrapOrElse { it }

    /**
     * Fetches the value, and applies a function to it that returns an optional
     * new value. Returns a `Result` of `Ok(previousValue)` if the function
     * returned `Some(_)`, else `Err(previousValue)`.
     *
     * See also: [`update`](`AtomicPtr.update`).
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
     * orderings of [AtomicPtr.compareExchange] respectively.
     *
     * Using [Acquire] as success ordering makes the store part of this
     * operation [Relaxed], and using [Release] makes the final successful
     * load [Relaxed]. The (failed) load ordering can only be [SeqCst],
     * [Acquire] or [Relaxed].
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
     * [ABA Problem]: https://en.wikipedia.org/wiki/AbaProblem
     * [compare-and-swap operation]: https://en.wikipedia.org/wiki/Compare-and-swap
     *
     */
    public fun tryUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (CPointer<T>?) -> Option<CPointer<T>?>): Result<CPointer<T>?, CPointer<T>?> {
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
     * An alias for [AtomicPtr.tryUpdate].
     */
    public fun fetchUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (CPointer<T>?) -> Option<CPointer<T>?>): Result<CPointer<T>?, CPointer<T>?> = tryUpdate(setOrder, fetchOrder, f)

    /**
     * Fetches the value, applies a function to it that it return a new value.
     * The new value is stored and the old value is returned.
     *
     * See also: [`tryUpdate`](`AtomicPtr.tryUpdate`).
     *
     * Note: This may call the function multiple times if the value has been changed from other threads in
     * the meantime, but the function will have been applied only once to the stored value.
     *
     * `update` takes two [Ordering] arguments to describe the memory
     * ordering of this operation. The first describes the required ordering for
     * when the operation finally succeeds while the second describes the
     * required ordering for loads. These correspond to the success and failure
     * orderings of [AtomicPtr.compareExchange] respectively.
     *
     * Using [Acquire] as success ordering makes the store part
     * of this operation [Relaxed], and using [Release] makes the final successful load
     * [Relaxed]. The (failed) load ordering can only be [SeqCst], [Acquire] or [Relaxed].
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
     * [ABA Problem]: https://en.wikipedia.org/wiki/AbaProblem
     * [compare-and-swap operation]: https://en.wikipedia.org/wiki/Compare-and-swap
     *
     */
    public fun update(setOrder: Ordering, fetchOrder: Ordering, f: (CPointer<T>?) -> CPointer<T>?): CPointer<T>? =
        try {
            tryUpdate(setOrder, fetchOrder) { Option.Some(f(it)) }.unwrapOrElse { it }
        } finally {
            rustDropValue(f)
        }

    /**
     * Offsets the pointer's address by adding `val` *bytes*, returning the
     * previous pointer.
     *
     * This is equivalent to using [wrappingByteAdd] to atomically
     * perform `ptr = ptr.wrappingByteAdd(val)`.
     *
     * `fetchByteAdd` takes an [Ordering] argument which describes the
     * memory ordering of this operation. All ordering modes are possible. Note
     * that using [Acquire] makes the store part of this operation
     * [Relaxed], and using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic
     * operations on [AtomicPtr].
     *
     * [wrappingByteAdd]: pointer.wrappingByteAdd
     *
     */
    public fun fetchByteAdd(value: ULong, order: Ordering): CPointer<T>? = pointer(cell.fetchAdd(value, order))

    /**
     * Offsets the pointer's address by subtracting `val` *bytes*, returning the
     * previous pointer.
     *
     * This is equivalent to using [wrappingByteSub] to atomically
     * perform `ptr = ptr.wrappingByteSub(val)`.
     *
     * `fetchByteSub` takes an [Ordering] argument which describes the
     * memory ordering of this operation. All ordering modes are possible. Note
     * that using [Acquire] makes the store part of this operation
     * [Relaxed], and using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic
     * operations on [AtomicPtr].
     *
     * [wrappingByteSub]: pointer.wrappingByteSub
     *
     */
    public fun fetchByteSub(value: ULong, order: Ordering): CPointer<T>? = pointer(cell.fetchSub(value, order))

    /**
     * Performs a bitwise "or" operation on the address of the current pointer,
     * and the argument `val`, and stores a pointer with provenance of the
     * current pointer and the resulting address.
     *
     * This is equivalent to using [mapAddr] to atomically perform
     * `ptr = ptr.mapAddr(| a | a | val)`. This can be used in tagged
     * pointer schemes to atomically set tag bits.
     *
     * **Caveat**: This operation returns the previous value. To compute the
     * stored value without losing provenance, you may use [mapAddr]. For
     * example: `a.fetchOr(val).mapAddr(| a | a | val)`.
     *
     * `fetchOr` takes an [Ordering] argument which describes the memory
     * ordering of this operation. All ordering modes are possible. Note that
     * using [Acquire] makes the store part of this operation [Relaxed],
     * and using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic
     * operations on [AtomicPtr].
     *
     * This API and its claimed semantics are part of the Strict Provenance
     * experiment, see the [module documentation for `ptr`][CPointer] for
     * details.
     *
     * [mapAddr]: pointer.mapAddr
     *
     */
    public fun fetchOr(value: ULong, order: Ordering): CPointer<T>? = pointer(cell.fetchOr(value, order))

    /**
     * Performs a bitwise "and" operation on the address of the current
     * pointer, and the argument `val`, and stores a pointer with provenance of
     * the current pointer and the resulting address.
     *
     * This is equivalent to using [mapAddr] to atomically perform
     * `ptr = ptr.mapAddr(| a | a & val)`. This can be used in tagged
     * pointer schemes to atomically unset tag bits.
     *
     * **Caveat**: This operation returns the previous value. To compute the
     * stored value without losing provenance, you may use [mapAddr]. For
     * example: `a.fetchAnd(val).mapAddr(| a | a & val)`.
     *
     * `fetchAnd` takes an [Ordering] argument which describes the memory
     * ordering of this operation. All ordering modes are possible. Note that
     * using [Acquire] makes the store part of this operation [Relaxed],
     * and using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic
     * operations on [AtomicPtr].
     *
     * This API and its claimed semantics are part of the Strict Provenance
     * experiment, see the [module documentation for `ptr`][CPointer] for
     * details.
     *
     * [mapAddr]: pointer.mapAddr
     *
     */
    public fun fetchAnd(value: ULong, order: Ordering): CPointer<T>? = pointer(cell.fetchAnd(value, order))

    /**
     * Performs a bitwise "xor" operation on the address of the current
     * pointer, and the argument `val`, and stores a pointer with provenance of
     * the current pointer and the resulting address.
     *
     * This is equivalent to using [mapAddr] to atomically perform
     * `ptr = ptr.mapAddr(| a | a ^ val)`. This can be used in tagged
     * pointer schemes to atomically toggle tag bits.
     *
     * **Caveat**: This operation returns the previous value. To compute the
     * stored value without losing provenance, you may use [mapAddr]. For
     * example: `a.fetchXor(val).mapAddr(| a | a ^ val)`.
     *
     * `fetchXor` takes an [Ordering] argument which describes the memory
     * ordering of this operation. All ordering modes are possible. Note that
     * using [Acquire] makes the store part of this operation [Relaxed],
     * and using [Release] makes the load part [Relaxed].
     *
     * **Note**: This method is only available on platforms that support atomic
     * operations on [AtomicPtr].
     *
     * This API and its claimed semantics are part of the Strict Provenance
     * experiment, see the [module documentation for `ptr`][CPointer] for
     * details.
     *
     * [mapAddr]: pointer.mapAddr
     *
     */
    public fun fetchXor(value: ULong, order: Ordering): CPointer<T>? = pointer(cell.fetchXor(value, order))

    public companion object {
        public fun <T> fromPtrRaw(pointer: CPointer<CPointer<T>?>): AtomicPtr<T> = fromPtr(pointer)

        public fun <T> fromPtr(pointer: CPointer<CPointer<T>?>): AtomicPtr<T> = AtomicPtr(AtomicUsize(atomicWordView(AtomicWordKind.PTR, pointer.address)))
        public fun <T> fromMut(value: AtomicMutablePointer<T>): AtomicPtr<T> = AtomicPtr(AtomicUsize(value.cell.borrow()))
        public fun <T> getMutSlice(values: List<AtomicPtr<T>>): List<AtomicMutablePointer<T>> = values.map { it.getMut() }
        public fun <T> fromMutSlice(values: List<AtomicMutablePointer<T>>): List<AtomicPtr<T>> = values.map { fromMut(it) }

        public fun <T> new(pointer: CPointer<T>?): AtomicPtr<T> = AtomicPtr(pointer)
        public fun <T> nullVal(): AtomicPtr<T> = AtomicPtr(null)
    }
}

public fun <T> defaultAtomicPtrT(): AtomicPtr<T> = AtomicPtr(null)
public fun <T> fromAtomicPtrT(pointer: CPointer<T>?): AtomicPtr<T> = AtomicPtr(pointer)
