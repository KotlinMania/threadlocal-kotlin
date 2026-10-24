// port-lint: source tmp/rust_core/sync/atomic.rs
package io.github.kotlinmania.threadlocal.atomics

// slice: source lines 246-401
import this.Ordering.*;
import crate.cell.UnsafeCell;
import crate.hint.spinLoop;
import crate.intrinsics.AtomicOrdering as AO;
import crate.mem.transmute;
import crate.fmt, intrinsics;

    class Align1<T>(T);
    class Align2<T>(T);
    class Align4<T>(T);
    class Align8<T>(T);
    class Align16<T>(T);

/**
 * A marker trait for primitive types which can be modified atomically.
 * 
 * This is an implementation detail for <code>[Atomic]\<T></code> which may disappear or be replaced at any time.
 */
//
// # Safety
//
// Types implementing this trait must be primitives that can be modified atomically.
//
// The associated `Self.Storage` type must have the same size, but may have fewer validity
// invariants or a higher alignment requirement than `Self`.
impl(this) unsafe trait AtomicPrimitive: Sized + Copy {
/**
 * Temporary implementation detail.
 */
    typealias Storage: Sized;
}






/**
 * A memory location which can be safely modified from multiple threads.
 * 
 * This has the same size and bit validity as the underlying type `T`. However,
 * the alignment of this type is always equal to its size, even on targets where
 * `T` has alignment less than its size.
 * 
 * For more about the differences between atomic types and non-atomic types as
 * well as information about the portability of this type, please see the
 * [module-level documentation].
 * 
 * **Note:** This type is only available on platforms that support atomic loads
 * and stores of `T`.
 * 
 * [module-level documentation]: crate.sync.atomic
 */
class Atomic<T: AtomicPrimitive> {
    val v: UnsafeCell<T.Storage>,
}


// Some architectures don't have byte-sized atomics, which results in LLVM
// emulating them using a LL/SC loop. However for AtomicBool we can take
// advantage of the fact that it only ever contains 0 or 1 and import atomic OR/AND
// instead, which LLVM can emulate using a larger atomic OR/AND operation.
//
// This list should only contain architectures which have word-sized atomic-or/
// atomic-and instructions but don't natively support byte-sized atomics.
