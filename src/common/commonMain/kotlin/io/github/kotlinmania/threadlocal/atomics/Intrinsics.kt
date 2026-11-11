// port-lint: source tmp/rust_core/sync/atomic.rs
package io.github.kotlinmania.threadlocal.atomics

import io.github.kotlinmania.threadlocal.compat.CPointer
import org.rustlang.core.result.Result

private fun <T> CPointer<T>.atomicLayout(): AtomicLayout<T> = checkNotNull(layout) { "A typed atomic layout is required for raw-memory access" }

public fun <T> atomicStore(dst: CPointer<T>, value: T, order: Ordering) {
    checkAtomicStoreOrdering(order)
    val wide = dst.wideLayout
    if (wide != null) {
        atomicWideView(wide.signed, dst.address).store(wide.encode(value))
        return
    }
    val layout = dst.atomicLayout()
    atomicWordView(layout.kind, dst.address).store(layout.encode(value))
}

public fun <T> atomicLoad(dst: CPointer<T>, order: Ordering): T {
    checkAtomicLoadOrdering(order)
    val wide = dst.wideLayout
    if (wide != null) return wide.decode(atomicWideView(wide.signed, dst.address).load())
    val layout = dst.atomicLayout()
    return layout.decode(atomicWordView(layout.kind, dst.address).load())
}

public fun <T> atomicCompareExchange(dst: CPointer<T>, old: T, new: T, success: Ordering, failure: Ordering): Result<T, T> {
    checkAtomicFailureOrdering(failure)
    strongestFailureOrdering(success)
    val wide = dst.wideLayout
    if (wide != null) {
        val result = atomicWideView(wide.signed, dst.address).compare(wide.encode(old), wide.encode(new))
        return result.map(wide.decode).mapErr(wide.decode)
    }
    val layout = dst.atomicLayout()
    val expected = layout.encode(old)
    val previous = atomicWordView(layout.kind, dst.address).compareAndExchange(expected, layout.encode(new))
    val value = layout.decode(previous)
    return atomicResult(value, layout.encode(value) == expected)
}

public fun <T> atomicCompareExchangeWeak(dst: CPointer<T>, old: T, new: T, success: Ordering, failure: Ordering): Result<T, T> =
    atomicCompareExchange(dst, old, new, success, failure)

private inline fun <T> atomicUpdate(dst: CPointer<T>, order: Ordering, transform: (Long) -> Long): T {
    strongestFailureOrdering(order)
    val layout = dst.atomicLayout()
    val storage = atomicWordView(layout.kind, dst.address)
    var previous = layout.encode(layout.decode(storage.load()))
    while (true) {
        val desired = layout.encode(layout.decode(transform(previous)))
        val observed = layout.encode(layout.decode(storage.compareAndExchange(previous, desired)))
        if (observed == previous) return layout.decode(previous)
        previous = observed
    }
}

public fun <T> atomicSwap(dst: CPointer<T>, value: T, order: Ordering): T {
    val wide = dst.wideLayout
    if (wide != null) {
        strongestFailureOrdering(order)
        val storage = atomicWideView(wide.signed, dst.address)
        var previous = storage.load()
        while (true) {
            val result = storage.compare(previous, wide.encode(value))
            if (result.isOk()) return wide.decode(previous)
            previous = result.unwrapOrElse { it }
        }
    }
    return atomicUpdate(dst, order) { dst.atomicLayout().encode(value) }
}

private inline fun <T> atomicFetch(dst: CPointer<T>, value: T, order: Ordering, operation: Int, signed: Boolean? = null, transform: (Long, Long) -> Long): T {
    strongestFailureOrdering(order)
    val wide = dst.wideLayout
    if (wide != null) return wide.decode(atomicWideView(signed ?: wide.signed, dst.address).fetch(operation, wide.encode(value)))
    val operand = dst.atomicLayout().encode(value)
    return atomicUpdate(dst, order) { transform(it, operand) }
}
public fun <T> atomicAdd(dst: CPointer<T>, value: T, order: Ordering): T = atomicFetch(dst, value, order, 0) { old, operand -> old + operand }
public fun <T> atomicSub(dst: CPointer<T>, value: T, order: Ordering): T = atomicFetch(dst, value, order, 1) { old, operand -> old - operand }
public fun <T> atomicAnd(dst: CPointer<T>, value: T, order: Ordering): T = atomicFetch(dst, value, order, 2) { old, operand -> old and operand }
public fun <T> atomicOr(dst: CPointer<T>, value: T, order: Ordering): T = atomicFetch(dst, value, order, 3) { old, operand -> old or operand }
public fun <T> atomicXor(dst: CPointer<T>, value: T, order: Ordering): T = atomicFetch(dst, value, order, 4) { old, operand -> old xor operand }
public fun <T> atomicNand(dst: CPointer<T>, value: T, order: Ordering): T = atomicFetch(dst, value, order, 5) { old, operand -> (old and operand).inv() }
public fun <T> atomicMax(dst: CPointer<T>, value: T, order: Ordering): T = atomicFetch(dst, value, order, 6, true) { old, operand -> maxOf(old, operand) }
public fun <T> atomicMin(dst: CPointer<T>, value: T, order: Ordering): T = atomicFetch(dst, value, order, 7, true) { old, operand -> minOf(old, operand) }
public fun <T> atomicUmax(dst: CPointer<T>, value: T, order: Ordering): T = atomicFetch(dst, value, order, 6, false) { old, operand -> maxOf(old.toULong(), operand.toULong()).toLong() }
public fun <T> atomicUmin(dst: CPointer<T>, value: T, order: Ordering): T = atomicFetch(dst, value, order, 7, false) { old, operand -> minOf(old.toULong(), operand.toULong()).toLong() }
public fun <T> atomicAdd(dst: CPointer<CPointer<T>?>, value: ULong, order: Ordering): CPointer<T>? = atomicUpdate(dst, order) { it + value.toLong() }
public fun <T> atomicSub(dst: CPointer<CPointer<T>?>, value: ULong, order: Ordering): CPointer<T>? = atomicUpdate(dst, order) { it - value.toLong() }
public fun <T> atomicAnd(dst: CPointer<CPointer<T>?>, value: ULong, order: Ordering): CPointer<T>? = atomicUpdate(dst, order) { it and value.toLong() }
public fun <T> atomicOr(dst: CPointer<CPointer<T>?>, value: ULong, order: Ordering): CPointer<T>? = atomicUpdate(dst, order) { it or value.toLong() }
public fun <T> atomicXor(dst: CPointer<CPointer<T>?>, value: ULong, order: Ordering): CPointer<T>? = atomicUpdate(dst, order) { it xor value.toLong() }
public fun <T> atomicNand(dst: CPointer<CPointer<T>?>, value: ULong, order: Ordering): CPointer<T>? = atomicUpdate(dst, order) { (it and value.toLong()).inv() }
public fun atomicFence(order: Ordering = Ordering.SeqCst) {
    fence(order)
}
