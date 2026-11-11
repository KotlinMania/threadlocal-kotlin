// port-lint: source tmp/rust_core/sync/atomic.rs
package io.github.kotlinmania.threadlocal.atomics

import io.github.kotlinmania.threadlocal.compat.CPointer
import org.rustlang.core.option.Option
import org.rustlang.core.result.Result
import org.rustlang.runtime.RustDrop

/** Two-word, little-significance-first carrier for the 128-bit atomic ABI. */
public data class Atomic128Bits(
    public val low: ULong,
    public val high: ULong,
) {
    public companion object {
        public fun unsigned(value: ULong): Atomic128Bits = Atomic128Bits(value, 0uL)
        public fun signed(value: Long): Atomic128Bits = Atomic128Bits(value.toULong(), if (value < 0L) ULong.MAX_VALUE else 0uL)
    }
}

/** A source-proven 16-byte value representation, encoded without changing its bits. */
public class AtomicWideLayout<T> public constructor(
    public val signed: Boolean,
    internal val encode: (T) -> Atomic128Bits,
    internal val decode: (Atomic128Bits) -> T,
)

public object AtomicWideLayouts {
    public val i128: AtomicWideLayout<Atomic128Bits> = AtomicWideLayout(true, { it }, { it })
    public val u128: AtomicWideLayout<Atomic128Bits> = AtomicWideLayout(false, { it }, { it })
}

internal interface AtomicWideStorage : AutoCloseable {
    val address: Long?
    fun load(): Atomic128Bits
    fun store(value: Atomic128Bits)
    fun compare(expected: Atomic128Bits, desired: Atomic128Bits): Result<Atomic128Bits, Atomic128Bits>
    fun fetch(operation: Int, value: Atomic128Bits): Atomic128Bits
}

internal expect fun atomicWideStorage(signed: Boolean, initial: Atomic128Bits): AtomicWideStorage
internal expect fun atomicWideView(signed: Boolean, address: Long): AtomicWideStorage

internal fun wideTransform(old: Atomic128Bits, value: Atomic128Bits, operation: Int, signed: Boolean): Atomic128Bits =
    when (operation) {
        0 -> {
            val low = old.low + value.low
            Atomic128Bits(low, old.high + value.high + if (low < old.low) 1uL else 0uL)
        }
        1 -> Atomic128Bits(old.low - value.low, old.high - value.high - if (old.low < value.low) 1uL else 0uL)
        2 -> Atomic128Bits(old.low and value.low, old.high and value.high)
        3 -> Atomic128Bits(old.low or value.low, old.high or value.high)
        4 -> Atomic128Bits(old.low xor value.low, old.high xor value.high)
        5 -> Atomic128Bits((old.low and value.low).inv(), (old.high and value.high).inv())
        6, 7 -> {
            val highCompare = if (signed) old.high.toLong().compareTo(value.high.toLong()) else old.high.compareTo(value.high)
            val compare = if (highCompare == 0) old.low.compareTo(value.low) else highCompare
            if ((operation == 6 && compare < 0) || (operation == 7 && compare > 0)) value else old
        }
        else -> error("Unknown atomic operation")
    }

internal class ManagedAtomicWideStorage(
    private val signed: Boolean,
    initial: Atomic128Bits,
) : AtomicWideStorage {
    private val value = kotlin.concurrent.atomics.AtomicReference(initial)
    override val address: Long? get() = null
    override fun close() = Unit
    override fun load(): Atomic128Bits = value.load()
    override fun store(value: Atomic128Bits) {
        this.value.store(value)
    }
    override fun compare(expected: Atomic128Bits, desired: Atomic128Bits): Result<Atomic128Bits, Atomic128Bits> {
        while (true) {
            val previous = value.load()
            if (previous != expected) return atomicResult(previous, false)
            if (value.compareAndSet(previous, desired)) return atomicResult(previous, true)
        }
    }
    override fun fetch(operation: Int, value: Atomic128Bits): Atomic128Bits {
        var previous = load()
        while (true) {
            val result = compare(previous, wideTransform(previous, value, operation, signed))
            if (result.isOk()) return result.unwrapOrElse { it }
            previous = result.unwrapOrElse { it }
        }
    }
}

public class AtomicWideMutableValue internal constructor(
    internal val cell: AtomicWideStorage,
) {
    public var value: Atomic128Bits
        get() = cell.load()
        set(value) {
            cell.store(value)
        }
}

private fun AtomicWideStorage.borrow(): AtomicWideStorage =
    object : AtomicWideStorage by this {
        override fun close() = Unit
    }

public class AtomicI128 internal constructor(
    internal val cell: AtomicWideStorage,
) : AutoCloseable,
    RustDrop {
    override fun rustDrop() = close()

    public constructor(value: Atomic128Bits) : this(atomicWideStorage(true, value))
    public override fun close() {
        cell.close()
    }
    public fun load(order: Ordering = Ordering.SeqCst): Atomic128Bits {
        checkAtomicLoadOrdering(order)
        return cell.load()
    }
    public fun store(value: Atomic128Bits, order: Ordering = Ordering.SeqCst) {
        checkAtomicStoreOrdering(order)
        cell.store(value)
    }
    public fun loadVolatile(order: Ordering): Atomic128Bits = load(order)
    public fun storeVolatile(value: Atomic128Bits, order: Ordering) {
        store(value, order)
    }
    public fun intoInner(): Atomic128Bits {
        val value = cell.load()
        close()
        return value
    }
    public fun getMut(): AtomicWideMutableValue = AtomicWideMutableValue(cell)
    public fun asPtr(): CPointer<Atomic128Bits> = CPointer(checkNotNull(cell.address) { "This backend has no address-bearing 128-bit atomic storage" }, wideLayout = AtomicWideLayouts.i128)
    public fun compareExchange(current: Atomic128Bits, new: Atomic128Bits, success: Ordering, failure: Ordering): Result<Atomic128Bits, Atomic128Bits> {
        checkAtomicFailureOrdering(failure)
        strongestFailureOrdering(success)
        return cell.compare(current, new)
    }
    public fun compareExchangeWeak(current: Atomic128Bits, new: Atomic128Bits, success: Ordering, failure: Ordering): Result<Atomic128Bits, Atomic128Bits> = compareExchange(current, new, success, failure)
    public fun compareAndSwap(current: Atomic128Bits, new: Atomic128Bits, order: Ordering): Atomic128Bits = compareExchange(current, new, order, strongestFailureOrdering(order)).unwrapOrElse { it }
    public fun tryUpdate(setOrder: Ordering, fetchOrder: Ordering, transform: (Atomic128Bits) -> Option<Atomic128Bits>): Result<Atomic128Bits, Atomic128Bits> {
        checkAtomicFailureOrdering(fetchOrder)
        var previous = load(fetchOrder)
        while (true) {
            val selected = transform(previous)
            if (selected is Option.None) return Result.Err(previous)
            val next = selected.unwrap()
            val result = compareExchangeWeak(previous, next, setOrder, fetchOrder)
            if (result.isOk()) return result
            previous = result.unwrapOrElse { it }
        }
    }
    public fun fetchUpdate(setOrder: Ordering, fetchOrder: Ordering, transform: (Atomic128Bits) -> Option<Atomic128Bits>): Result<Atomic128Bits, Atomic128Bits> = tryUpdate(setOrder, fetchOrder, transform)
    public fun update(setOrder: Ordering, fetchOrder: Ordering, transform: (Atomic128Bits) -> Atomic128Bits): Atomic128Bits = tryUpdate(setOrder, fetchOrder) { Option.Some(transform(it)) }.unwrapOrElse { it }
    public fun swap(value: Atomic128Bits, order: Ordering): Atomic128Bits = update(order, Ordering.Relaxed) { value }
    public fun fetchAdd(value: Atomic128Bits, order: Ordering): Atomic128Bits {
        strongestFailureOrdering(order)
        return cell.fetch(0, value)
    }
    public fun fetchSub(value: Atomic128Bits, order: Ordering): Atomic128Bits {
        strongestFailureOrdering(order)
        return cell.fetch(1, value)
    }
    public fun fetchAnd(value: Atomic128Bits, order: Ordering): Atomic128Bits {
        strongestFailureOrdering(order)
        return cell.fetch(2, value)
    }
    public fun fetchOr(value: Atomic128Bits, order: Ordering): Atomic128Bits {
        strongestFailureOrdering(order)
        return cell.fetch(3, value)
    }
    public fun fetchXor(value: Atomic128Bits, order: Ordering): Atomic128Bits {
        strongestFailureOrdering(order)
        return cell.fetch(4, value)
    }
    public fun fetchNand(value: Atomic128Bits, order: Ordering): Atomic128Bits {
        strongestFailureOrdering(order)
        return cell.fetch(5, value)
    }
    public fun fetchMax(value: Atomic128Bits, order: Ordering): Atomic128Bits {
        strongestFailureOrdering(order)
        return cell.fetch(6, value)
    }
    public fun fetchMin(value: Atomic128Bits, order: Ordering): Atomic128Bits {
        strongestFailureOrdering(order)
        return cell.fetch(7, value)
    }
    public fun fetchNot(order: Ordering): Atomic128Bits = update(order, Ordering.Relaxed) { Atomic128Bits(it.low.inv(), it.high.inv()) }
    public fun fetchNeg(order: Ordering): Atomic128Bits =
        update(order, Ordering.Relaxed) {
            val low = 0uL - it.low
            Atomic128Bits(low, it.high.inv() + if (low == 0uL) 1uL else 0uL)
        }
    public companion object {
        public fun new(value: Atomic128Bits): AtomicI128 = AtomicI128(value)
        public fun fromPtr(pointer: CPointer<Atomic128Bits>): AtomicI128 = AtomicI128(atomicWideView(true, pointer.address))
        public fun fromPtrRaw(pointer: CPointer<Atomic128Bits>): AtomicI128 = fromPtr(pointer)
        public fun fromMut(value: AtomicWideMutableValue): AtomicI128 = AtomicI128(value.cell.borrow())
        public fun getMutSlice(values: List<AtomicI128>): List<AtomicWideMutableValue> = values.map { it.getMut() }
        public fun fromMutSlice(values: List<AtomicWideMutableValue>): List<AtomicI128> = values.map { fromMut(it) }
    }
}

public class AtomicU128 internal constructor(
    internal val cell: AtomicWideStorage,
) : AutoCloseable,
    RustDrop {
    override fun rustDrop() = close()

    public constructor(value: Atomic128Bits) : this(atomicWideStorage(false, value))
    public override fun close() {
        cell.close()
    }
    public fun load(order: Ordering = Ordering.SeqCst): Atomic128Bits {
        checkAtomicLoadOrdering(order)
        return cell.load()
    }
    public fun store(value: Atomic128Bits, order: Ordering = Ordering.SeqCst) {
        checkAtomicStoreOrdering(order)
        cell.store(value)
    }
    public fun loadVolatile(order: Ordering): Atomic128Bits = load(order)
    public fun storeVolatile(value: Atomic128Bits, order: Ordering) {
        store(value, order)
    }
    public fun intoInner(): Atomic128Bits {
        val value = cell.load()
        close()
        return value
    }
    public fun getMut(): AtomicWideMutableValue = AtomicWideMutableValue(cell)
    public fun asPtr(): CPointer<Atomic128Bits> = CPointer(checkNotNull(cell.address) { "This backend has no address-bearing 128-bit atomic storage" }, wideLayout = AtomicWideLayouts.u128)
    public fun compareExchange(current: Atomic128Bits, new: Atomic128Bits, success: Ordering, failure: Ordering): Result<Atomic128Bits, Atomic128Bits> {
        checkAtomicFailureOrdering(failure)
        strongestFailureOrdering(success)
        return cell.compare(current, new)
    }
    public fun compareExchangeWeak(current: Atomic128Bits, new: Atomic128Bits, success: Ordering, failure: Ordering): Result<Atomic128Bits, Atomic128Bits> = compareExchange(current, new, success, failure)
    public fun compareAndSwap(current: Atomic128Bits, new: Atomic128Bits, order: Ordering): Atomic128Bits = compareExchange(current, new, order, strongestFailureOrdering(order)).unwrapOrElse { it }
    public fun tryUpdate(setOrder: Ordering, fetchOrder: Ordering, transform: (Atomic128Bits) -> Option<Atomic128Bits>): Result<Atomic128Bits, Atomic128Bits> {
        checkAtomicFailureOrdering(fetchOrder)
        var previous = load(fetchOrder)
        while (true) {
            val selected = transform(previous)
            if (selected is Option.None) return Result.Err(previous)
            val next = selected.unwrap()
            val result = compareExchangeWeak(previous, next, setOrder, fetchOrder)
            if (result.isOk()) return result
            previous = result.unwrapOrElse { it }
        }
    }
    public fun fetchUpdate(setOrder: Ordering, fetchOrder: Ordering, transform: (Atomic128Bits) -> Option<Atomic128Bits>): Result<Atomic128Bits, Atomic128Bits> = tryUpdate(setOrder, fetchOrder, transform)
    public fun update(setOrder: Ordering, fetchOrder: Ordering, transform: (Atomic128Bits) -> Atomic128Bits): Atomic128Bits = tryUpdate(setOrder, fetchOrder) { Option.Some(transform(it)) }.unwrapOrElse { it }
    public fun swap(value: Atomic128Bits, order: Ordering): Atomic128Bits = update(order, Ordering.Relaxed) { value }
    public fun fetchAdd(value: Atomic128Bits, order: Ordering): Atomic128Bits {
        strongestFailureOrdering(order)
        return cell.fetch(0, value)
    }
    public fun fetchSub(value: Atomic128Bits, order: Ordering): Atomic128Bits {
        strongestFailureOrdering(order)
        return cell.fetch(1, value)
    }
    public fun fetchAnd(value: Atomic128Bits, order: Ordering): Atomic128Bits {
        strongestFailureOrdering(order)
        return cell.fetch(2, value)
    }
    public fun fetchOr(value: Atomic128Bits, order: Ordering): Atomic128Bits {
        strongestFailureOrdering(order)
        return cell.fetch(3, value)
    }
    public fun fetchXor(value: Atomic128Bits, order: Ordering): Atomic128Bits {
        strongestFailureOrdering(order)
        return cell.fetch(4, value)
    }
    public fun fetchNand(value: Atomic128Bits, order: Ordering): Atomic128Bits {
        strongestFailureOrdering(order)
        return cell.fetch(5, value)
    }
    public fun fetchMax(value: Atomic128Bits, order: Ordering): Atomic128Bits {
        strongestFailureOrdering(order)
        return cell.fetch(6, value)
    }
    public fun fetchMin(value: Atomic128Bits, order: Ordering): Atomic128Bits {
        strongestFailureOrdering(order)
        return cell.fetch(7, value)
    }
    public fun fetchNot(order: Ordering): Atomic128Bits = update(order, Ordering.Relaxed) { Atomic128Bits(it.low.inv(), it.high.inv()) }
    public fun fetchNeg(order: Ordering): Atomic128Bits =
        update(order, Ordering.Relaxed) {
            val low = 0uL - it.low
            Atomic128Bits(low, it.high.inv() + if (low == 0uL) 1uL else 0uL)
        }
    public companion object {
        public fun new(value: Atomic128Bits): AtomicU128 = AtomicU128(value)
        public fun fromPtr(pointer: CPointer<Atomic128Bits>): AtomicU128 = AtomicU128(atomicWideView(false, pointer.address))
        public fun fromPtrRaw(pointer: CPointer<Atomic128Bits>): AtomicU128 = fromPtr(pointer)
        public fun fromMut(value: AtomicWideMutableValue): AtomicU128 = AtomicU128(value.cell.borrow())
        public fun getMutSlice(values: List<AtomicU128>): List<AtomicWideMutableValue> = values.map { it.getMut() }
        public fun fromMutSlice(values: List<AtomicWideMutableValue>): List<AtomicU128> = values.map { fromMut(it) }
    }
}
