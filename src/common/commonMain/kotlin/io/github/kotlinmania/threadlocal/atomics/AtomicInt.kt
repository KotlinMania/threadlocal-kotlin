// port-lint: source tmp/rust_core/sync/atomic.rs
package io.github.kotlinmania.threadlocal.atomics

import io.github.kotlinmania.threadlocal.compat.CPointer
import org.rustlang.core.option.Option
import org.rustlang.core.result.Result
import org.rustlang.runtime.RustDrop
import org.rustlang.runtime.rustDropValue

public class AtomicI8 internal constructor(
    internal val cell: AtomicWordStorage,
) : AutoCloseable,
    RustDrop {
    override fun rustDrop() = close()

    public constructor(value: Byte) : this(atomicWordStorage(AtomicWordKind.I8, value.toLong()))

    public fun loadVolatile(order: Ordering): Byte = load(order)
    public fun storeVolatile(value: Byte, order: Ordering) {
        store(value, order)
    }
    override fun toString(): String = load().toString()

    public override fun close() {
        cell.close()
    }

    public fun asPtr(): CPointer<Byte> = CPointer(cell.address, AtomicLayouts.i8)

    public fun getMut(): AtomicMutableI8 = AtomicMutableI8({ load() }, { store(it) }, cell)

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
     */
    public fun store(value: Byte, order: Ordering = Ordering.SeqCst) {
        checkAtomicStoreOrdering(order)
        cell.store(value.toLong())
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
     */
    public fun swap(value: Byte, order: Ordering = Ordering.SeqCst): Byte = update(order, Ordering.Relaxed) { value }

    /**
     * Consumes the atomic and returns the contained value.
     *
     * This is safe because passing `self` by value guarantees that no other threads are
     * concurrently accessing the atomic data.
     *
     */
    public fun intoInner(): Byte {
        val value = (cell.load()).toByte()
        close()
        return value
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
     */
    public fun compareExchange(current: Byte, new: Byte, success: Ordering, failure: Ordering): Result<Byte, Byte> {
        checkAtomicFailureOrdering(failure)
        // Every success ordering is valid for an RMW; Kotlin performs SeqCst.
        strongestFailureOrdering(success)
        val previous = cell.compareAndExchange(current.toLong(), new.toLong())
        return atomicResult((previous).toByte(), previous == current.toLong())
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
     */
    public fun compareExchangeWeak(current: Byte, new: Byte, success: Ordering, failure: Ordering): Result<Byte, Byte> = compareExchange(current, new, success, failure)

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
     */
    public fun compareAndSwap(current: Byte, new: Byte, order: Ordering): Byte = compareExchange(current, new, order, strongestFailureOrdering(order)).unwrapOrElse { it }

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
     */
    public fun tryUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (Byte) -> Option<Byte>): Result<Byte, Byte> {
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
     * An alias for
     * .
     */
    public fun fetchUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (Byte) -> Option<Byte>): Result<Byte, Byte> = tryUpdate(setOrder, fetchOrder, f)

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
     */
    public fun update(setOrder: Ordering, fetchOrder: Ordering, f: (Byte) -> Byte): Byte =
        try {
            tryUpdate(setOrder, fetchOrder) { Option.Some(f(it)) }.unwrapOrElse { it }
        } finally {
            rustDropValue(f)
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
     */
    public fun fetchAdd(value: Byte, order: Ordering): Byte = update(order, Ordering.Relaxed) { previous -> (previous + value).toByte() }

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
     */
    public fun fetchSub(value: Byte, order: Ordering): Byte = update(order, Ordering.Relaxed) { previous -> (previous - value).toByte() }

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
     */
    public fun fetchAnd(value: Byte, order: Ordering): Byte = update(order, Ordering.Relaxed) { previous -> (previous.toLong() and value.toLong()).toByte() }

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
     */
    public fun fetchOr(value: Byte, order: Ordering): Byte = update(order, Ordering.Relaxed) { previous -> (previous.toLong() or value.toLong()).toByte() }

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
     */
    public fun fetchXor(value: Byte, order: Ordering): Byte = update(order, Ordering.Relaxed) { previous -> (previous.toLong() xor value.toLong()).toByte() }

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
     */
    public fun fetchNand(value: Byte, order: Ordering): Byte = update(order, Ordering.Relaxed) { previous -> ((previous.toLong() and value.toLong()).inv()).toByte() }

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
     */
    public fun fetchMin(value: Byte, order: Ordering): Byte = update(order, Ordering.Relaxed) { previous -> minOf(previous, value) }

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
     */
    public fun fetchMax(value: Byte, order: Ordering): Byte = update(order, Ordering.Relaxed) { previous -> maxOf(previous, value) }

    public companion object {
        public fun fromPtrRaw(pointer: CPointer<Byte>): AtomicI8 = fromPtr(pointer)

        public fun getMutSlice(values: List<AtomicI8>): List<AtomicMutableI8> = values.map { it.getMut() }
        public fun fromMutSlice(values: List<AtomicMutableI8>): List<AtomicI8> = values.map { fromMut(it) }
        public fun fromPtr(pointer: CPointer<Byte>): AtomicI8 = AtomicI8(atomicWordView(AtomicWordKind.I8, pointer.address))
        public fun fromMut(value: AtomicMutableI8): AtomicI8 = AtomicI8(value.cell.borrow())

        public fun new(value: Byte): AtomicI8 = AtomicI8(value)
    }
}

public fun defaultAtomicI8(): AtomicI8 = AtomicI8(0)
public fun fromAtomicI8(value: Byte): AtomicI8 = AtomicI8(value)

public class AtomicU8 internal constructor(
    internal val cell: AtomicWordStorage,
) : AutoCloseable,
    RustDrop {
    override fun rustDrop() = close()

    public constructor(value: UByte) : this(atomicWordStorage(AtomicWordKind.U8, value.toLong()))

    public fun loadVolatile(order: Ordering): UByte = load(order)
    public fun storeVolatile(value: UByte, order: Ordering) {
        store(value, order)
    }
    override fun toString(): String = load().toString()

    public override fun close() {
        cell.close()
    }

    public fun asPtr(): CPointer<UByte> = CPointer(cell.address, AtomicLayouts.u8)

    public fun getMut(): AtomicMutableU8 = AtomicMutableU8({ load() }, { store(it) }, cell)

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
     */
    public fun store(value: UByte, order: Ordering = Ordering.SeqCst) {
        checkAtomicStoreOrdering(order)
        cell.store(value.toLong())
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
     */
    public fun swap(value: UByte, order: Ordering = Ordering.SeqCst): UByte = update(order, Ordering.Relaxed) { value }

    /**
     * Consumes the atomic and returns the contained value.
     *
     * This is safe because passing `self` by value guarantees that no other threads are
     * concurrently accessing the atomic data.
     *
     */
    public fun intoInner(): UByte {
        val value = (cell.load()).toUByte()
        close()
        return value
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
     */
    public fun compareExchange(current: UByte, new: UByte, success: Ordering, failure: Ordering): Result<UByte, UByte> {
        checkAtomicFailureOrdering(failure)
        // Every success ordering is valid for an RMW; Kotlin performs SeqCst.
        strongestFailureOrdering(success)
        val previous = cell.compareAndExchange(current.toLong(), new.toLong())
        return atomicResult((previous).toUByte(), previous == current.toLong())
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
     */
    public fun compareExchangeWeak(current: UByte, new: UByte, success: Ordering, failure: Ordering): Result<UByte, UByte> = compareExchange(current, new, success, failure)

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
     */
    public fun compareAndSwap(current: UByte, new: UByte, order: Ordering): UByte = compareExchange(current, new, order, strongestFailureOrdering(order)).unwrapOrElse { it }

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
     */
    public fun tryUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (UByte) -> Option<UByte>): Result<UByte, UByte> {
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
     * An alias for
     * .
     */
    public fun fetchUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (UByte) -> Option<UByte>): Result<UByte, UByte> = tryUpdate(setOrder, fetchOrder, f)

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
     */
    public fun update(setOrder: Ordering, fetchOrder: Ordering, f: (UByte) -> UByte): UByte =
        try {
            tryUpdate(setOrder, fetchOrder) { Option.Some(f(it)) }.unwrapOrElse { it }
        } finally {
            rustDropValue(f)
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
     */
    public fun fetchAdd(value: UByte, order: Ordering): UByte = update(order, Ordering.Relaxed) { previous -> (previous + value).toUByte() }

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
     */
    public fun fetchSub(value: UByte, order: Ordering): UByte = update(order, Ordering.Relaxed) { previous -> (previous - value).toUByte() }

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
     */
    public fun fetchAnd(value: UByte, order: Ordering): UByte = update(order, Ordering.Relaxed) { previous -> (previous.toLong() and value.toLong()).toUByte() }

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
     */
    public fun fetchOr(value: UByte, order: Ordering): UByte = update(order, Ordering.Relaxed) { previous -> (previous.toLong() or value.toLong()).toUByte() }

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
     */
    public fun fetchXor(value: UByte, order: Ordering): UByte = update(order, Ordering.Relaxed) { previous -> (previous.toLong() xor value.toLong()).toUByte() }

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
     */
    public fun fetchNand(value: UByte, order: Ordering): UByte = update(order, Ordering.Relaxed) { previous -> ((previous.toLong() and value.toLong()).inv()).toUByte() }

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
     */
    public fun fetchMin(value: UByte, order: Ordering): UByte = update(order, Ordering.Relaxed) { previous -> minOf(previous, value) }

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
     */
    public fun fetchMax(value: UByte, order: Ordering): UByte = update(order, Ordering.Relaxed) { previous -> maxOf(previous, value) }

    public companion object {
        public fun fromPtrRaw(pointer: CPointer<UByte>): AtomicU8 = fromPtr(pointer)

        public fun getMutSlice(values: List<AtomicU8>): List<AtomicMutableU8> = values.map { it.getMut() }
        public fun fromMutSlice(values: List<AtomicMutableU8>): List<AtomicU8> = values.map { fromMut(it) }
        public fun fromPtr(pointer: CPointer<UByte>): AtomicU8 = AtomicU8(atomicWordView(AtomicWordKind.U8, pointer.address))
        public fun fromMut(value: AtomicMutableU8): AtomicU8 = AtomicU8(value.cell.borrow())

        public fun new(value: UByte): AtomicU8 = AtomicU8(value)
    }
}

public fun defaultAtomicU8(): AtomicU8 = AtomicU8(0u)
public fun fromAtomicU8(value: UByte): AtomicU8 = AtomicU8(value)

public class AtomicI16 internal constructor(
    internal val cell: AtomicWordStorage,
) : AutoCloseable,
    RustDrop {
    override fun rustDrop() = close()

    public constructor(value: Short) : this(atomicWordStorage(AtomicWordKind.I16, value.toLong()))

    public fun loadVolatile(order: Ordering): Short = load(order)
    public fun storeVolatile(value: Short, order: Ordering) {
        store(value, order)
    }
    override fun toString(): String = load().toString()

    public override fun close() {
        cell.close()
    }

    public fun asPtr(): CPointer<Short> = CPointer(cell.address, AtomicLayouts.i16)

    public fun getMut(): AtomicMutableI16 = AtomicMutableI16({ load() }, { store(it) }, cell)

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
     */
    public fun store(value: Short, order: Ordering = Ordering.SeqCst) {
        checkAtomicStoreOrdering(order)
        cell.store(value.toLong())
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
     */
    public fun swap(value: Short, order: Ordering = Ordering.SeqCst): Short = update(order, Ordering.Relaxed) { value }

    /**
     * Consumes the atomic and returns the contained value.
     *
     * This is safe because passing `self` by value guarantees that no other threads are
     * concurrently accessing the atomic data.
     *
     */
    public fun intoInner(): Short {
        val value = (cell.load()).toShort()
        close()
        return value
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
     */
    public fun compareExchange(current: Short, new: Short, success: Ordering, failure: Ordering): Result<Short, Short> {
        checkAtomicFailureOrdering(failure)
        // Every success ordering is valid for an RMW; Kotlin performs SeqCst.
        strongestFailureOrdering(success)
        val previous = cell.compareAndExchange(current.toLong(), new.toLong())
        return atomicResult((previous).toShort(), previous == current.toLong())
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
     */
    public fun compareExchangeWeak(current: Short, new: Short, success: Ordering, failure: Ordering): Result<Short, Short> = compareExchange(current, new, success, failure)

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
     */
    public fun compareAndSwap(current: Short, new: Short, order: Ordering): Short = compareExchange(current, new, order, strongestFailureOrdering(order)).unwrapOrElse { it }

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
     */
    public fun tryUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (Short) -> Option<Short>): Result<Short, Short> {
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
     * An alias for
     * .
     */
    public fun fetchUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (Short) -> Option<Short>): Result<Short, Short> = tryUpdate(setOrder, fetchOrder, f)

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
     */
    public fun update(setOrder: Ordering, fetchOrder: Ordering, f: (Short) -> Short): Short =
        try {
            tryUpdate(setOrder, fetchOrder) { Option.Some(f(it)) }.unwrapOrElse { it }
        } finally {
            rustDropValue(f)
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
     */
    public fun fetchAdd(value: Short, order: Ordering): Short = update(order, Ordering.Relaxed) { previous -> (previous + value).toShort() }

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
     */
    public fun fetchSub(value: Short, order: Ordering): Short = update(order, Ordering.Relaxed) { previous -> (previous - value).toShort() }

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
     */
    public fun fetchAnd(value: Short, order: Ordering): Short = update(order, Ordering.Relaxed) { previous -> (previous.toLong() and value.toLong()).toShort() }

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
     */
    public fun fetchOr(value: Short, order: Ordering): Short = update(order, Ordering.Relaxed) { previous -> (previous.toLong() or value.toLong()).toShort() }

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
     */
    public fun fetchXor(value: Short, order: Ordering): Short = update(order, Ordering.Relaxed) { previous -> (previous.toLong() xor value.toLong()).toShort() }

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
     */
    public fun fetchNand(value: Short, order: Ordering): Short = update(order, Ordering.Relaxed) { previous -> ((previous.toLong() and value.toLong()).inv()).toShort() }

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
     */
    public fun fetchMin(value: Short, order: Ordering): Short = update(order, Ordering.Relaxed) { previous -> minOf(previous, value) }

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
     */
    public fun fetchMax(value: Short, order: Ordering): Short = update(order, Ordering.Relaxed) { previous -> maxOf(previous, value) }

    public companion object {
        public fun fromPtrRaw(pointer: CPointer<Short>): AtomicI16 = fromPtr(pointer)

        public fun getMutSlice(values: List<AtomicI16>): List<AtomicMutableI16> = values.map { it.getMut() }
        public fun fromMutSlice(values: List<AtomicMutableI16>): List<AtomicI16> = values.map { fromMut(it) }
        public fun fromPtr(pointer: CPointer<Short>): AtomicI16 = AtomicI16(atomicWordView(AtomicWordKind.I16, pointer.address))
        public fun fromMut(value: AtomicMutableI16): AtomicI16 = AtomicI16(value.cell.borrow())

        public fun new(value: Short): AtomicI16 = AtomicI16(value)
    }
}

public fun defaultAtomicI16(): AtomicI16 = AtomicI16(0)
public fun fromAtomicI16(value: Short): AtomicI16 = AtomicI16(value)

public class AtomicU16 internal constructor(
    internal val cell: AtomicWordStorage,
) : AutoCloseable,
    RustDrop {
    override fun rustDrop() = close()

    public constructor(value: UShort) : this(atomicWordStorage(AtomicWordKind.U16, value.toLong()))

    public fun loadVolatile(order: Ordering): UShort = load(order)
    public fun storeVolatile(value: UShort, order: Ordering) {
        store(value, order)
    }
    override fun toString(): String = load().toString()

    public override fun close() {
        cell.close()
    }

    public fun asPtr(): CPointer<UShort> = CPointer(cell.address, AtomicLayouts.u16)

    public fun getMut(): AtomicMutableU16 = AtomicMutableU16({ load() }, { store(it) }, cell)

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
     */
    public fun store(value: UShort, order: Ordering = Ordering.SeqCst) {
        checkAtomicStoreOrdering(order)
        cell.store(value.toLong())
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
     */
    public fun swap(value: UShort, order: Ordering = Ordering.SeqCst): UShort = update(order, Ordering.Relaxed) { value }

    /**
     * Consumes the atomic and returns the contained value.
     *
     * This is safe because passing `self` by value guarantees that no other threads are
     * concurrently accessing the atomic data.
     *
     */
    public fun intoInner(): UShort {
        val value = (cell.load()).toUShort()
        close()
        return value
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
     */
    public fun compareExchange(current: UShort, new: UShort, success: Ordering, failure: Ordering): Result<UShort, UShort> {
        checkAtomicFailureOrdering(failure)
        // Every success ordering is valid for an RMW; Kotlin performs SeqCst.
        strongestFailureOrdering(success)
        val previous = cell.compareAndExchange(current.toLong(), new.toLong())
        return atomicResult((previous).toUShort(), previous == current.toLong())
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
     */
    public fun compareExchangeWeak(current: UShort, new: UShort, success: Ordering, failure: Ordering): Result<UShort, UShort> = compareExchange(current, new, success, failure)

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
     */
    public fun compareAndSwap(current: UShort, new: UShort, order: Ordering): UShort = compareExchange(current, new, order, strongestFailureOrdering(order)).unwrapOrElse { it }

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
     */
    public fun tryUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (UShort) -> Option<UShort>): Result<UShort, UShort> {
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
     * An alias for
     * .
     */
    public fun fetchUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (UShort) -> Option<UShort>): Result<UShort, UShort> = tryUpdate(setOrder, fetchOrder, f)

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
     */
    public fun update(setOrder: Ordering, fetchOrder: Ordering, f: (UShort) -> UShort): UShort =
        try {
            tryUpdate(setOrder, fetchOrder) { Option.Some(f(it)) }.unwrapOrElse { it }
        } finally {
            rustDropValue(f)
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
     */
    public fun fetchAdd(value: UShort, order: Ordering): UShort = update(order, Ordering.Relaxed) { previous -> (previous + value).toUShort() }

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
     */
    public fun fetchSub(value: UShort, order: Ordering): UShort = update(order, Ordering.Relaxed) { previous -> (previous - value).toUShort() }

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
     */
    public fun fetchAnd(value: UShort, order: Ordering): UShort = update(order, Ordering.Relaxed) { previous -> (previous.toLong() and value.toLong()).toUShort() }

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
     */
    public fun fetchOr(value: UShort, order: Ordering): UShort = update(order, Ordering.Relaxed) { previous -> (previous.toLong() or value.toLong()).toUShort() }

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
     */
    public fun fetchXor(value: UShort, order: Ordering): UShort = update(order, Ordering.Relaxed) { previous -> (previous.toLong() xor value.toLong()).toUShort() }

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
     */
    public fun fetchNand(value: UShort, order: Ordering): UShort = update(order, Ordering.Relaxed) { previous -> ((previous.toLong() and value.toLong()).inv()).toUShort() }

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
     */
    public fun fetchMin(value: UShort, order: Ordering): UShort = update(order, Ordering.Relaxed) { previous -> minOf(previous, value) }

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
     */
    public fun fetchMax(value: UShort, order: Ordering): UShort = update(order, Ordering.Relaxed) { previous -> maxOf(previous, value) }

    public companion object {
        public fun fromPtrRaw(pointer: CPointer<UShort>): AtomicU16 = fromPtr(pointer)

        public fun getMutSlice(values: List<AtomicU16>): List<AtomicMutableU16> = values.map { it.getMut() }
        public fun fromMutSlice(values: List<AtomicMutableU16>): List<AtomicU16> = values.map { fromMut(it) }
        public fun fromPtr(pointer: CPointer<UShort>): AtomicU16 = AtomicU16(atomicWordView(AtomicWordKind.U16, pointer.address))
        public fun fromMut(value: AtomicMutableU16): AtomicU16 = AtomicU16(value.cell.borrow())

        public fun new(value: UShort): AtomicU16 = AtomicU16(value)
    }
}

public fun defaultAtomicU16(): AtomicU16 = AtomicU16(0u)
public fun fromAtomicU16(value: UShort): AtomicU16 = AtomicU16(value)

public class AtomicI32 internal constructor(
    internal val cell: AtomicWordStorage,
) : AutoCloseable,
    RustDrop {
    override fun rustDrop() = close()

    public constructor(value: Int) : this(atomicWordStorage(AtomicWordKind.I32, value.toLong()))

    public fun loadVolatile(order: Ordering): Int = load(order)
    public fun storeVolatile(value: Int, order: Ordering) {
        store(value, order)
    }
    override fun toString(): String = load().toString()

    public override fun close() {
        cell.close()
    }

    public fun asPtr(): CPointer<Int> = CPointer(cell.address, AtomicLayouts.i32)

    public fun getMut(): AtomicMutableI32 = AtomicMutableI32({ load() }, { store(it) }, cell)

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
     */
    public fun store(value: Int, order: Ordering = Ordering.SeqCst) {
        checkAtomicStoreOrdering(order)
        cell.store(value.toLong())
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
     */
    public fun swap(value: Int, order: Ordering = Ordering.SeqCst): Int = update(order, Ordering.Relaxed) { value }

    /**
     * Consumes the atomic and returns the contained value.
     *
     * This is safe because passing `self` by value guarantees that no other threads are
     * concurrently accessing the atomic data.
     *
     */
    public fun intoInner(): Int {
        val value = (cell.load()).toInt()
        close()
        return value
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
     */
    public fun compareExchange(current: Int, new: Int, success: Ordering, failure: Ordering): Result<Int, Int> {
        checkAtomicFailureOrdering(failure)
        // Every success ordering is valid for an RMW; Kotlin performs SeqCst.
        strongestFailureOrdering(success)
        val previous = cell.compareAndExchange(current.toLong(), new.toLong())
        return atomicResult((previous).toInt(), previous == current.toLong())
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
     */
    public fun compareExchangeWeak(current: Int, new: Int, success: Ordering, failure: Ordering): Result<Int, Int> = compareExchange(current, new, success, failure)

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
     */
    public fun compareAndSwap(current: Int, new: Int, order: Ordering): Int = compareExchange(current, new, order, strongestFailureOrdering(order)).unwrapOrElse { it }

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
     */
    public fun tryUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (Int) -> Option<Int>): Result<Int, Int> {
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
     * An alias for
     * .
     */
    public fun fetchUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (Int) -> Option<Int>): Result<Int, Int> = tryUpdate(setOrder, fetchOrder, f)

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
     */
    public fun update(setOrder: Ordering, fetchOrder: Ordering, f: (Int) -> Int): Int =
        try {
            tryUpdate(setOrder, fetchOrder) { Option.Some(f(it)) }.unwrapOrElse { it }
        } finally {
            rustDropValue(f)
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
     */
    public fun fetchAdd(value: Int, order: Ordering): Int = update(order, Ordering.Relaxed) { previous -> previous + value }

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
     */
    public fun fetchSub(value: Int, order: Ordering): Int = update(order, Ordering.Relaxed) { previous -> previous - value }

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
     */
    public fun fetchAnd(value: Int, order: Ordering): Int = update(order, Ordering.Relaxed) { previous -> (previous.toLong() and value.toLong()).toInt() }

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
     */
    public fun fetchOr(value: Int, order: Ordering): Int = update(order, Ordering.Relaxed) { previous -> (previous.toLong() or value.toLong()).toInt() }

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
     */
    public fun fetchXor(value: Int, order: Ordering): Int = update(order, Ordering.Relaxed) { previous -> (previous.toLong() xor value.toLong()).toInt() }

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
     */
    public fun fetchNand(value: Int, order: Ordering): Int = update(order, Ordering.Relaxed) { previous -> ((previous.toLong() and value.toLong()).inv()).toInt() }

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
     */
    public fun fetchMin(value: Int, order: Ordering): Int = update(order, Ordering.Relaxed) { previous -> minOf(previous, value) }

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
     */
    public fun fetchMax(value: Int, order: Ordering): Int = update(order, Ordering.Relaxed) { previous -> maxOf(previous, value) }

    public companion object {
        public fun fromPtrRaw(pointer: CPointer<Int>): AtomicI32 = fromPtr(pointer)

        public fun getMutSlice(values: List<AtomicI32>): List<AtomicMutableI32> = values.map { it.getMut() }
        public fun fromMutSlice(values: List<AtomicMutableI32>): List<AtomicI32> = values.map { fromMut(it) }
        public fun fromPtr(pointer: CPointer<Int>): AtomicI32 = AtomicI32(atomicWordView(AtomicWordKind.I32, pointer.address))
        public fun fromMut(value: AtomicMutableI32): AtomicI32 = AtomicI32(value.cell.borrow())

        public fun new(value: Int): AtomicI32 = AtomicI32(value)
    }
}

public fun defaultAtomicI32(): AtomicI32 = AtomicI32(0)
public fun fromAtomicI32(value: Int): AtomicI32 = AtomicI32(value)

public class AtomicU32 internal constructor(
    internal val cell: AtomicWordStorage,
) : AutoCloseable,
    RustDrop {
    override fun rustDrop() = close()

    public constructor(value: UInt) : this(atomicWordStorage(AtomicWordKind.U32, value.toLong()))

    public fun loadVolatile(order: Ordering): UInt = load(order)
    public fun storeVolatile(value: UInt, order: Ordering) {
        store(value, order)
    }
    override fun toString(): String = load().toString()

    public override fun close() {
        cell.close()
    }

    public fun asPtr(): CPointer<UInt> = CPointer(cell.address, AtomicLayouts.u32)

    public fun getMut(): AtomicMutableU32 = AtomicMutableU32({ load() }, { store(it) }, cell)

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
     */
    public fun store(value: UInt, order: Ordering = Ordering.SeqCst) {
        checkAtomicStoreOrdering(order)
        cell.store(value.toLong())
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
     */
    public fun swap(value: UInt, order: Ordering = Ordering.SeqCst): UInt = update(order, Ordering.Relaxed) { value }

    /**
     * Consumes the atomic and returns the contained value.
     *
     * This is safe because passing `self` by value guarantees that no other threads are
     * concurrently accessing the atomic data.
     *
     */
    public fun intoInner(): UInt {
        val value = (cell.load()).toUInt()
        close()
        return value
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
     */
    public fun compareExchange(current: UInt, new: UInt, success: Ordering, failure: Ordering): Result<UInt, UInt> {
        checkAtomicFailureOrdering(failure)
        // Every success ordering is valid for an RMW; Kotlin performs SeqCst.
        strongestFailureOrdering(success)
        val previous = cell.compareAndExchange(current.toLong(), new.toLong())
        return atomicResult((previous).toUInt(), previous == current.toLong())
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
     */
    public fun compareExchangeWeak(current: UInt, new: UInt, success: Ordering, failure: Ordering): Result<UInt, UInt> = compareExchange(current, new, success, failure)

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
     */
    public fun compareAndSwap(current: UInt, new: UInt, order: Ordering): UInt = compareExchange(current, new, order, strongestFailureOrdering(order)).unwrapOrElse { it }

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
     */
    public fun tryUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (UInt) -> Option<UInt>): Result<UInt, UInt> {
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
     * An alias for
     * .
     */
    public fun fetchUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (UInt) -> Option<UInt>): Result<UInt, UInt> = tryUpdate(setOrder, fetchOrder, f)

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
     */
    public fun update(setOrder: Ordering, fetchOrder: Ordering, f: (UInt) -> UInt): UInt =
        try {
            tryUpdate(setOrder, fetchOrder) { Option.Some(f(it)) }.unwrapOrElse { it }
        } finally {
            rustDropValue(f)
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
     */
    public fun fetchAdd(value: UInt, order: Ordering): UInt = update(order, Ordering.Relaxed) { previous -> previous + value }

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
     */
    public fun fetchSub(value: UInt, order: Ordering): UInt = update(order, Ordering.Relaxed) { previous -> previous - value }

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
     */
    public fun fetchAnd(value: UInt, order: Ordering): UInt = update(order, Ordering.Relaxed) { previous -> (previous.toLong() and value.toLong()).toUInt() }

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
     */
    public fun fetchOr(value: UInt, order: Ordering): UInt = update(order, Ordering.Relaxed) { previous -> (previous.toLong() or value.toLong()).toUInt() }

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
     */
    public fun fetchXor(value: UInt, order: Ordering): UInt = update(order, Ordering.Relaxed) { previous -> (previous.toLong() xor value.toLong()).toUInt() }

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
     */
    public fun fetchNand(value: UInt, order: Ordering): UInt = update(order, Ordering.Relaxed) { previous -> ((previous.toLong() and value.toLong()).inv()).toUInt() }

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
     */
    public fun fetchMin(value: UInt, order: Ordering): UInt = update(order, Ordering.Relaxed) { previous -> minOf(previous, value) }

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
     */
    public fun fetchMax(value: UInt, order: Ordering): UInt = update(order, Ordering.Relaxed) { previous -> maxOf(previous, value) }

    public companion object {
        public fun fromPtrRaw(pointer: CPointer<UInt>): AtomicU32 = fromPtr(pointer)

        public fun getMutSlice(values: List<AtomicU32>): List<AtomicMutableU32> = values.map { it.getMut() }
        public fun fromMutSlice(values: List<AtomicMutableU32>): List<AtomicU32> = values.map { fromMut(it) }
        public fun fromPtr(pointer: CPointer<UInt>): AtomicU32 = AtomicU32(atomicWordView(AtomicWordKind.U32, pointer.address))
        public fun fromMut(value: AtomicMutableU32): AtomicU32 = AtomicU32(value.cell.borrow())

        public fun new(value: UInt): AtomicU32 = AtomicU32(value)
    }
}

public fun defaultAtomicU32(): AtomicU32 = AtomicU32(0u)
public fun fromAtomicU32(value: UInt): AtomicU32 = AtomicU32(value)

public class AtomicI64 internal constructor(
    internal val cell: AtomicWordStorage,
) : AutoCloseable,
    RustDrop {
    override fun rustDrop() = close()

    public constructor(value: Long) : this(atomicWordStorage(AtomicWordKind.I64, value))

    public fun loadVolatile(order: Ordering): Long = load(order)
    public fun storeVolatile(value: Long, order: Ordering) {
        store(value, order)
    }
    override fun toString(): String = load().toString()

    public override fun close() {
        cell.close()
    }

    public fun asPtr(): CPointer<Long> = CPointer(cell.address, AtomicLayouts.i64)

    public fun getMut(): AtomicMutableI64 = AtomicMutableI64({ load() }, { store(it) }, cell)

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
     */
    public fun load(order: Ordering = Ordering.SeqCst): Long {
        checkAtomicLoadOrdering(order)
        return cell.load()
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
     */
    public fun store(value: Long, order: Ordering = Ordering.SeqCst) {
        checkAtomicStoreOrdering(order)
        cell.store(value)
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
     */
    public fun swap(value: Long, order: Ordering = Ordering.SeqCst): Long = update(order, Ordering.Relaxed) { value }

    /**
     * Consumes the atomic and returns the contained value.
     *
     * This is safe because passing `self` by value guarantees that no other threads are
     * concurrently accessing the atomic data.
     *
     */
    public fun intoInner(): Long {
        val value = cell.load()
        close()
        return value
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
     */
    public fun compareExchange(current: Long, new: Long, success: Ordering, failure: Ordering): Result<Long, Long> {
        checkAtomicFailureOrdering(failure)
        // Every success ordering is valid for an RMW; Kotlin performs SeqCst.
        strongestFailureOrdering(success)
        val previous = cell.compareAndExchange(current, new)
        return atomicResult(previous, previous == current)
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
     */
    public fun compareExchangeWeak(current: Long, new: Long, success: Ordering, failure: Ordering): Result<Long, Long> = compareExchange(current, new, success, failure)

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
     */
    public fun compareAndSwap(current: Long, new: Long, order: Ordering): Long = compareExchange(current, new, order, strongestFailureOrdering(order)).unwrapOrElse { it }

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
     */
    public fun tryUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (Long) -> Option<Long>): Result<Long, Long> {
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
     * An alias for
     * .
     */
    public fun fetchUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (Long) -> Option<Long>): Result<Long, Long> = tryUpdate(setOrder, fetchOrder, f)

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
     */
    public fun update(setOrder: Ordering, fetchOrder: Ordering, f: (Long) -> Long): Long =
        try {
            tryUpdate(setOrder, fetchOrder) { Option.Some(f(it)) }.unwrapOrElse { it }
        } finally {
            rustDropValue(f)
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
     */
    public fun fetchAdd(value: Long, order: Ordering): Long = update(order, Ordering.Relaxed) { previous -> previous + value }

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
     */
    public fun fetchSub(value: Long, order: Ordering): Long = update(order, Ordering.Relaxed) { previous -> previous - value }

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
     */
    public fun fetchAnd(value: Long, order: Ordering): Long = update(order, Ordering.Relaxed) { previous -> previous and value }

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
     */
    public fun fetchOr(value: Long, order: Ordering): Long = update(order, Ordering.Relaxed) { previous -> previous or value }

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
     */
    public fun fetchXor(value: Long, order: Ordering): Long = update(order, Ordering.Relaxed) { previous -> previous xor value }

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
     */
    public fun fetchNand(value: Long, order: Ordering): Long = update(order, Ordering.Relaxed) { previous -> (previous and value).inv() }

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
     */
    public fun fetchMin(value: Long, order: Ordering): Long = update(order, Ordering.Relaxed) { previous -> minOf(previous, value) }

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
     */
    public fun fetchMax(value: Long, order: Ordering): Long = update(order, Ordering.Relaxed) { previous -> maxOf(previous, value) }

    public companion object {
        public fun fromPtrRaw(pointer: CPointer<Long>): AtomicI64 = fromPtr(pointer)

        public fun getMutSlice(values: List<AtomicI64>): List<AtomicMutableI64> = values.map { it.getMut() }
        public fun fromMutSlice(values: List<AtomicMutableI64>): List<AtomicI64> = values.map { fromMut(it) }
        public fun fromPtr(pointer: CPointer<Long>): AtomicI64 = AtomicI64(atomicWordView(AtomicWordKind.I64, pointer.address))
        public fun fromMut(value: AtomicMutableI64): AtomicI64 = AtomicI64(value.cell.borrow())

        public fun new(value: Long): AtomicI64 = AtomicI64(value)
    }
}

public fun defaultAtomicI64(): AtomicI64 = AtomicI64(0L)
public fun fromAtomicI64(value: Long): AtomicI64 = AtomicI64(value)

public class AtomicU64 internal constructor(
    internal val cell: AtomicWordStorage,
) : AutoCloseable,
    RustDrop {
    override fun rustDrop() = close()

    public constructor(value: ULong) : this(atomicWordStorage(AtomicWordKind.U64, value.toLong()))

    public fun loadVolatile(order: Ordering): ULong = load(order)
    public fun storeVolatile(value: ULong, order: Ordering) {
        store(value, order)
    }
    override fun toString(): String = load().toString()

    public override fun close() {
        cell.close()
    }

    public fun asPtr(): CPointer<ULong> = CPointer(cell.address, AtomicLayouts.u64)

    public fun getMut(): AtomicMutableU64 = AtomicMutableU64({ load() }, { store(it) }, cell)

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
     */
    public fun store(value: ULong, order: Ordering = Ordering.SeqCst) {
        checkAtomicStoreOrdering(order)
        cell.store(value.toLong())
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
     */
    public fun swap(value: ULong, order: Ordering = Ordering.SeqCst): ULong = update(order, Ordering.Relaxed) { value }

    /**
     * Consumes the atomic and returns the contained value.
     *
     * This is safe because passing `self` by value guarantees that no other threads are
     * concurrently accessing the atomic data.
     *
     */
    public fun intoInner(): ULong {
        val value = (cell.load()).toULong()
        close()
        return value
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
     */
    public fun compareExchange(current: ULong, new: ULong, success: Ordering, failure: Ordering): Result<ULong, ULong> {
        checkAtomicFailureOrdering(failure)
        // Every success ordering is valid for an RMW; Kotlin performs SeqCst.
        strongestFailureOrdering(success)
        val previous = cell.compareAndExchange(current.toLong(), new.toLong())
        return atomicResult((previous).toULong(), previous == current.toLong())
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
     */
    public fun compareExchangeWeak(current: ULong, new: ULong, success: Ordering, failure: Ordering): Result<ULong, ULong> = compareExchange(current, new, success, failure)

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
     */
    public fun compareAndSwap(current: ULong, new: ULong, order: Ordering): ULong = compareExchange(current, new, order, strongestFailureOrdering(order)).unwrapOrElse { it }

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
     */
    public fun tryUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (ULong) -> Option<ULong>): Result<ULong, ULong> {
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
     * An alias for
     * .
     */
    public fun fetchUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (ULong) -> Option<ULong>): Result<ULong, ULong> = tryUpdate(setOrder, fetchOrder, f)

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
     */
    public fun update(setOrder: Ordering, fetchOrder: Ordering, f: (ULong) -> ULong): ULong =
        try {
            tryUpdate(setOrder, fetchOrder) { Option.Some(f(it)) }.unwrapOrElse { it }
        } finally {
            rustDropValue(f)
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
     */
    public fun fetchAdd(value: ULong, order: Ordering): ULong = update(order, Ordering.Relaxed) { previous -> previous + value }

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
     */
    public fun fetchSub(value: ULong, order: Ordering): ULong = update(order, Ordering.Relaxed) { previous -> previous - value }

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
     */
    public fun fetchAnd(value: ULong, order: Ordering): ULong = update(order, Ordering.Relaxed) { previous -> (previous.toLong() and value.toLong()).toULong() }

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
     */
    public fun fetchOr(value: ULong, order: Ordering): ULong = update(order, Ordering.Relaxed) { previous -> (previous.toLong() or value.toLong()).toULong() }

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
     */
    public fun fetchXor(value: ULong, order: Ordering): ULong = update(order, Ordering.Relaxed) { previous -> (previous.toLong() xor value.toLong()).toULong() }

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
     */
    public fun fetchNand(value: ULong, order: Ordering): ULong = update(order, Ordering.Relaxed) { previous -> ((previous.toLong() and value.toLong()).inv()).toULong() }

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
     */
    public fun fetchMin(value: ULong, order: Ordering): ULong = update(order, Ordering.Relaxed) { previous -> minOf(previous, value) }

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
     */
    public fun fetchMax(value: ULong, order: Ordering): ULong = update(order, Ordering.Relaxed) { previous -> maxOf(previous, value) }

    public companion object {
        public fun fromPtrRaw(pointer: CPointer<ULong>): AtomicU64 = fromPtr(pointer)

        public fun getMutSlice(values: List<AtomicU64>): List<AtomicMutableU64> = values.map { it.getMut() }
        public fun fromMutSlice(values: List<AtomicMutableU64>): List<AtomicU64> = values.map { fromMut(it) }
        public fun fromPtr(pointer: CPointer<ULong>): AtomicU64 = AtomicU64(atomicWordView(AtomicWordKind.U64, pointer.address))
        public fun fromMut(value: AtomicMutableU64): AtomicU64 = AtomicU64(value.cell.borrow())

        public fun new(value: ULong): AtomicU64 = AtomicU64(value)
    }
}

public fun defaultAtomicU64(): AtomicU64 = AtomicU64(0uL)
public fun fromAtomicU64(value: ULong): AtomicU64 = AtomicU64(value)

public class AtomicIsize internal constructor(
    internal val cell: AtomicWordStorage,
) : AutoCloseable,
    RustDrop {
    override fun rustDrop() = close()

    public constructor(value: Long) : this(atomicWordStorage(AtomicWordKind.ISIZE, normalizeAtomicIsize(value)))

    public fun loadVolatile(order: Ordering): Long = load(order)
    public fun storeVolatile(value: Long, order: Ordering) {
        store(value, order)
    }
    override fun toString(): String = load().toString()

    public override fun close() {
        cell.close()
    }

    public fun asPtr(): CPointer<Long> = CPointer(cell.address, AtomicLayouts.isize)

    public fun getMut(): AtomicMutableIsize = AtomicMutableIsize({ load() }, { store(it) }, cell)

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
     */
    public fun load(order: Ordering = Ordering.SeqCst): Long {
        checkAtomicLoadOrdering(order)
        return normalizeAtomicIsize(cell.load())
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
     */
    public fun store(value: Long, order: Ordering = Ordering.SeqCst) {
        checkAtomicStoreOrdering(order)
        cell.store(normalizeAtomicIsize(value))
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
     */
    public fun swap(value: Long, order: Ordering = Ordering.SeqCst): Long = update(order, Ordering.Relaxed) { value }

    /**
     * Consumes the atomic and returns the contained value.
     *
     * This is safe because passing `self` by value guarantees that no other threads are
     * concurrently accessing the atomic data.
     *
     */
    public fun intoInner(): Long {
        val value = normalizeAtomicIsize(cell.load())
        close()
        return value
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
     */
    public fun compareExchange(current: Long, new: Long, success: Ordering, failure: Ordering): Result<Long, Long> {
        checkAtomicFailureOrdering(failure)
        // Every success ordering is valid for an RMW; Kotlin performs SeqCst.
        strongestFailureOrdering(success)
        val previous = cell.compareAndExchange(normalizeAtomicIsize(current), normalizeAtomicIsize(new))
        return atomicResult(normalizeAtomicIsize(previous), previous == normalizeAtomicIsize(current))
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
     */
    public fun compareExchangeWeak(current: Long, new: Long, success: Ordering, failure: Ordering): Result<Long, Long> = compareExchange(current, new, success, failure)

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
     */
    public fun compareAndSwap(current: Long, new: Long, order: Ordering): Long = compareExchange(current, new, order, strongestFailureOrdering(order)).unwrapOrElse { it }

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
     */
    public fun tryUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (Long) -> Option<Long>): Result<Long, Long> {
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
     * An alias for
     * .
     */
    public fun fetchUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (Long) -> Option<Long>): Result<Long, Long> = tryUpdate(setOrder, fetchOrder, f)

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
     */
    public fun update(setOrder: Ordering, fetchOrder: Ordering, f: (Long) -> Long): Long =
        try {
            tryUpdate(setOrder, fetchOrder) { Option.Some(f(it)) }.unwrapOrElse { it }
        } finally {
            rustDropValue(f)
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
     */
    public fun fetchAdd(value: Long, order: Ordering): Long = update(order, Ordering.Relaxed) { previous -> normalizeAtomicIsize(previous + value) }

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
     */
    public fun fetchSub(value: Long, order: Ordering): Long = update(order, Ordering.Relaxed) { previous -> normalizeAtomicIsize(previous - value) }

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
     */
    public fun fetchAnd(value: Long, order: Ordering): Long = update(order, Ordering.Relaxed) { previous -> normalizeAtomicIsize(previous and value) }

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
     */
    public fun fetchOr(value: Long, order: Ordering): Long = update(order, Ordering.Relaxed) { previous -> normalizeAtomicIsize(previous or value) }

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
     */
    public fun fetchXor(value: Long, order: Ordering): Long = update(order, Ordering.Relaxed) { previous -> normalizeAtomicIsize(previous xor value) }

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
     */
    public fun fetchNand(value: Long, order: Ordering): Long = update(order, Ordering.Relaxed) { previous -> normalizeAtomicIsize((previous and value).inv()) }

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
     */
    public fun fetchMin(value: Long, order: Ordering): Long = update(order, Ordering.Relaxed) { previous -> minOf(previous, normalizeAtomicIsize(value)) }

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
     */
    public fun fetchMax(value: Long, order: Ordering): Long = update(order, Ordering.Relaxed) { previous -> maxOf(previous, normalizeAtomicIsize(value)) }

    public companion object {
        public fun fromPtrRaw(pointer: CPointer<Long>): AtomicIsize = fromPtr(pointer)

        public fun getMutSlice(values: List<AtomicIsize>): List<AtomicMutableIsize> = values.map { it.getMut() }
        public fun fromMutSlice(values: List<AtomicMutableIsize>): List<AtomicIsize> = values.map { fromMut(it) }
        public fun fromPtr(pointer: CPointer<Long>): AtomicIsize = AtomicIsize(atomicWordView(AtomicWordKind.ISIZE, pointer.address))
        public fun fromMut(value: AtomicMutableIsize): AtomicIsize = AtomicIsize(value.cell.borrow())

        public fun new(value: Long): AtomicIsize = AtomicIsize(value)
    }
}

public fun defaultAtomicIsize(): AtomicIsize = AtomicIsize(0L)
public fun fromAtomicIsize(value: Long): AtomicIsize = AtomicIsize(value)

public class AtomicUsize internal constructor(
    internal val cell: AtomicWordStorage,
) : AutoCloseable,
    RustDrop {
    override fun rustDrop() = close()

    public constructor(value: ULong) : this(atomicWordStorage(AtomicWordKind.USIZE, normalizeAtomicUsize(value).toLong()))

    public fun loadVolatile(order: Ordering): ULong = load(order)
    public fun storeVolatile(value: ULong, order: Ordering) {
        store(value, order)
    }
    override fun toString(): String = load().toString()

    public override fun close() {
        cell.close()
    }

    public fun asPtr(): CPointer<ULong> = CPointer(cell.address, AtomicLayouts.usize)

    public fun getMut(): AtomicMutableUsize = AtomicMutableUsize({ load() }, { store(it) }, cell)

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
     */
    public fun store(value: ULong, order: Ordering = Ordering.SeqCst) {
        checkAtomicStoreOrdering(order)
        cell.store(normalizeAtomicUsize(value).toLong())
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
     */
    public fun swap(value: ULong, order: Ordering = Ordering.SeqCst): ULong = update(order, Ordering.Relaxed) { value }

    /**
     * Consumes the atomic and returns the contained value.
     *
     * This is safe because passing `self` by value guarantees that no other threads are
     * concurrently accessing the atomic data.
     *
     */
    public fun intoInner(): ULong {
        val value = normalizeAtomicUsize((cell.load()).toULong())
        close()
        return value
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
     */
    public fun compareExchange(current: ULong, new: ULong, success: Ordering, failure: Ordering): Result<ULong, ULong> {
        checkAtomicFailureOrdering(failure)
        // Every success ordering is valid for an RMW; Kotlin performs SeqCst.
        strongestFailureOrdering(success)
        val previous = cell.compareAndExchange(normalizeAtomicUsize(current).toLong(), normalizeAtomicUsize(new).toLong())
        return atomicResult(normalizeAtomicUsize((previous).toULong()), previous == normalizeAtomicUsize(current).toLong())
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
     */
    public fun compareExchangeWeak(current: ULong, new: ULong, success: Ordering, failure: Ordering): Result<ULong, ULong> = compareExchange(current, new, success, failure)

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
     */
    public fun compareAndSwap(current: ULong, new: ULong, order: Ordering): ULong = compareExchange(current, new, order, strongestFailureOrdering(order)).unwrapOrElse { it }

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
     */
    public fun tryUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (ULong) -> Option<ULong>): Result<ULong, ULong> {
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
     * An alias for
     * .
     */
    public fun fetchUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (ULong) -> Option<ULong>): Result<ULong, ULong> = tryUpdate(setOrder, fetchOrder, f)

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
     */
    public fun update(setOrder: Ordering, fetchOrder: Ordering, f: (ULong) -> ULong): ULong =
        try {
            tryUpdate(setOrder, fetchOrder) { Option.Some(f(it)) }.unwrapOrElse { it }
        } finally {
            rustDropValue(f)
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
     */
    public fun fetchAdd(value: ULong, order: Ordering): ULong = update(order, Ordering.Relaxed) { previous -> normalizeAtomicUsize(previous + value) }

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
     */
    public fun fetchSub(value: ULong, order: Ordering): ULong = update(order, Ordering.Relaxed) { previous -> normalizeAtomicUsize(previous - value) }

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
     */
    public fun fetchAnd(value: ULong, order: Ordering): ULong = update(order, Ordering.Relaxed) { previous -> normalizeAtomicUsize((previous.toLong() and value.toLong()).toULong()) }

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
     */
    public fun fetchOr(value: ULong, order: Ordering): ULong = update(order, Ordering.Relaxed) { previous -> normalizeAtomicUsize((previous.toLong() or value.toLong()).toULong()) }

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
     */
    public fun fetchXor(value: ULong, order: Ordering): ULong = update(order, Ordering.Relaxed) { previous -> normalizeAtomicUsize((previous.toLong() xor value.toLong()).toULong()) }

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
     */
    public fun fetchNand(value: ULong, order: Ordering): ULong = update(order, Ordering.Relaxed) { previous -> normalizeAtomicUsize(((previous.toLong() and value.toLong()).inv()).toULong()) }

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
     */
    public fun fetchMin(value: ULong, order: Ordering): ULong = update(order, Ordering.Relaxed) { previous -> minOf(previous, normalizeAtomicUsize(value)) }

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
     */
    public fun fetchMax(value: ULong, order: Ordering): ULong = update(order, Ordering.Relaxed) { previous -> maxOf(previous, normalizeAtomicUsize(value)) }

    public companion object {
        public fun fromPtrRaw(pointer: CPointer<ULong>): AtomicUsize = fromPtr(pointer)

        public fun getMutSlice(values: List<AtomicUsize>): List<AtomicMutableUsize> = values.map { it.getMut() }
        public fun fromMutSlice(values: List<AtomicMutableUsize>): List<AtomicUsize> = values.map { fromMut(it) }
        public fun fromPtr(pointer: CPointer<ULong>): AtomicUsize = AtomicUsize(atomicWordView(AtomicWordKind.USIZE, pointer.address))
        public fun fromMut(value: AtomicMutableUsize): AtomicUsize = AtomicUsize(value.cell.borrow())

        public fun new(value: ULong): AtomicUsize = AtomicUsize(value)
    }
}

public fun defaultAtomicUsize(): AtomicUsize = AtomicUsize(0uL)
public fun fromAtomicUsize(value: ULong): AtomicUsize = AtomicUsize(value)
