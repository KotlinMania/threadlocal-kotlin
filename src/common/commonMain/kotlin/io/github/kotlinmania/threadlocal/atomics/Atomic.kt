// port-lint: source tmp/rust_core/sync/atomic.rs
package io.github.kotlinmania.threadlocal.atomics

// slice: source lines 246-401
import io.github.kotlinmania.threadlocal.compat.UnsafeCell
import io.github.kotlinmania.threadlocal.compat.Sized
import io.github.kotlinmania.threadlocal.compat.Copy
import io.github.kotlinmania.threadlocal.atomics.Ordering

class Align1<T>(val value: T)
class Align2<T>(val value: T)
class Align4<T>(val value: T)
class Align8<T>(val value: T)
class Align16<T>(val value: T)

/**
 * A marker trait for primitive types which can be modified atomically.
 *
 * This is an implementation detail for [Atomic]<T> which may disappear or be replaced at any time.
 */
// # Safety
// Types implementing this trait must be primitives that can be modified atomically.
// The associated `Self.Storage` type must have the same size, but may have fewer validity
// invariants or a higher alignment requirement than `Self`.
public interface AtomicPrimitive : Sized, Copy

/**
 * A memory location which can be safely modified from multiple threads.
 *
 * This has the same size and bit validity as the underlying type `T`. However,
 * the alignment of this type is always equal to its size, even on targets where
 * `T` has alignment less than its size.
 *
 * **Note:** This type is only available on platforms that support atomic loads
 * and stores of `T`.
 */
public class Atomic<T : AtomicPrimitive> {
    public val v: UnsafeCell<T>

    public constructor(value: T) {
        v = UnsafeCell(value)
    }

    public fun load(order: Ordering = Ordering.SeqCst): T {
        return v.get()
    }

    public fun store(value: T, order: Ordering = Ordering.SeqCst) {
        v.set(value)
    }

    public fun swap(value: T, order: Ordering = Ordering.SeqCst): T {
        val old = v.get()
        v.set(value)
        return old
    }
}
