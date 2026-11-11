@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.threadlocal.atomics

import io.github.kotlinmania.threadlocal.COpaquePointer
import io.github.kotlinmania.threadlocal.atomics.ordering.*
import io.github.kotlinmania.threadlocal.cell.UnsafeCell
import io.github.kotlinmania.threadlocal.fmt
import io.github.kotlinmania.threadlocal.hint.spinLoop
import io.github.kotlinmania.threadlocal.intrinsics
import io.github.kotlinmania.threadlocal.intrinsics.AtomicOrdering as AO
import io.github.kotlinmania.threadlocal.mem.transmute
import io.github.kotlinmania.threadlocal.ptr.nullMut

// Atomic types
//
// Atomic types provide primitive shared-memory communication between
// threads, and are the building blocks of other concurrent
// types.
//
// This module defines atomic versions of a select number of primitive
// types, including [AtomicBool], [AtomicIsize], [AtomicUsize],
// [AtomicI8], [AtomicU16], etc.
// Atomic types present operations that, when used correctly, synchronize
// updates between threads.
//
// Atomic variables are safe to share between threads (they implement [Sync])
// but they do not themselves provide the mechanism for sharing and follow the
// [threading model](../../../std/thread/index.html#the-threading-model) of Rust.
// The most common way to share an atomic variable is to put it into an [`Arc`][arc] (an
// atomically-reference-counted shared pointer).
//
// [arc]: ../../../std/sync/struct.Arc.html
//
// Atomic types may be stored in static variables, initialized using
// the constant initializers like [AtomicBool.new]. Atomic statics
// are often used for lazy global initialization.
//
// ## Memory model for atomic accesses
//
// Rust atomics currently follow the same rules as [C++20 atomics][cpp], specifically the rules
// from the [`intro.races`][cpp-intro.races] section, without the "consume" memory ordering. Since
// C++ uses an object-based memory model whereas Rust is access-based, a bit of translation work
// has to be done to apply the C++ rules to Rust: whenever C++ talks about "the value of an
// object", we understand that to mean the resulting bytes obtained when doing a read. When the C++
// standard talks about "the value of an atomic object", this refers to the result of doing an
// atomic load (via the operations provided in this module). A "modification of an atomic object"
// refers to an atomic store.
//
// The end result is *almost* equivalent to saying that creating a *shared reference* to one of the
// Rust atomic types corresponds to creating an `atomicRef` in C++, with the `atomicRef` being
// destroyed when the scope of the shared reference ends. The main difference is that Rust
// permits concurrent atomic and non-atomic reads to the same memory as those cause no issue in the
// C++ memory model, they are just forbidden in C++ because memory is partitioned into "atomic
// objects" and "non-atomic objects" (with `atomicRef` temporarily converting a non-atomic object
// into an atomic object).
//
// The most important aspect of this model is that *data races* are undefined behavior. A data race
// is defined as conflicting non-synchronized accesses where at least one of the accesses is
// non-atomic. Here, accesses are *conflicting* if they affect overlapping regions of memory and at
// least one of them is a write. (A `compareExchange` or `compareExchangeWeak` that does not
// succeed is not considered a write.) They are *non-synchronized* if neither of them
// *happens-before* the other, according to the happens-before order of the memory model.
//
// The other possible cause of undefined behavior in the memory model are mixed-size accesses: Rust
// inherits the C++ limitation that non-synchronized conflicting atomic accesses may not partially
// overlap. In other words, every pair of non-synchronized atomic accesses must be either disjoint,
// access the exact same memory (including using the same access size), or both be reads.
//
// Each atomic access takes an [Ordering] which defines how the operation interacts with the
// happens-before order. These orderings behave the same as the corresponding [C++20 atomic
// orderings][cppMemoryOrder]. For more information, see the [nomicon].
//
// [cpp]: https://en.cppreference.com/w/cpp/atomic
// [cpp-intro.races]: https://timsong-cpp.github.io/cppwp/n4868/intro.multithread#intro.races
// [cppMemoryOrder]: https://en.cppreference.com/w/cpp/atomic/memoryOrder
// [nomicon]: ../../../nomicon/atomics.html
//
// ```kotlin
// import std.mem.reinterpret
// import std.sync.atomic.AtomicU16
// import std.sync.atomic.AtomicU8
// import std.sync.atomic.Ordering
//
// val atomic = AtomicU16.new(0)
// thread.scope({ s ->
//     // This is UB: conflicting non-synchronized accesses, at least one of which is non-atomic.
//     s.spawn({ atomic.store(1, Ordering.Relaxed) })
//     // atomic store
//     s.spawn({ atomic.write(2) })
// })
// thread.scope({ s ->
//     // This is fine: the accesses do not conflict (as none of them performs any modification).
//     // In C++ this would be disallowed since creating an `atomicRef` precludes
//     // further non-atomic accesses, but Rust does not have that limitation.
//     s.spawn({ atomic.load(Ordering.Relaxed) })
//     // atomic load
//     s.spawn({ atomic })
// })
// thread.scope({ s ->
//     // This is fine: `join` synchronizes the code in a way such that the atomic
//     // store happens-before the non-atomic write.
//     val handle = s.spawn({ atomic.store(1, Ordering.Relaxed) })
//     // atomic store
//     handle.join().expect("thread won't panic")
//     // synchronize
//     s.spawn({ atomic.write(2) })
// })
// thread.scope({ s ->
//     // This is UB: non-synchronized conflicting differently-sized atomic accesses.
//     s.spawn({ atomic.store(1, Ordering.Relaxed) })
//     s.spawn({ run {
//         val differentlySized = reinterpret<AtomicU16, AtomicU8>(atomic)
//         differentlySized.store(2, Ordering.Relaxed)
//     } })
// })
// thread.scope({ s ->
//     // This is fine: `join` synchronizes the code in a way such that
//     // the 1-byte store happens-before the 2-byte store.
//     val handle = s.spawn({ atomic.store(1, Ordering.Relaxed) })
//     handle.join().expect("thread won't panic")
//     s.spawn({ run {
//         val differentlySized = reinterpret<AtomicU16, AtomicU8>(atomic)
//         differentlySized.store(2, Ordering.Relaxed)
//     } })
// })
// ```
//
// # Portability
//
// All atomic types in this module are guaranteed to be [lock-free] if they're
// available. This means they don't internally acquire a global mutex. Atomic
// types and operations are not guaranteed to be wait-free. This means that
// operations like `fetchOr` may be implemented with a compare-and-swap loop.
//
// Atomic operations may be implemented at the instruction layer with
// larger-size atomics. For example some platforms use 4-byte atomic
// instructions to implement `AtomicI8`. Note that this emulation should not
// have an impact on correctness of code, it's just something to be aware of.
//
// The atomic types in this module might not be available on all platforms. The
// atomic types here are all widely available, however, and can generally be
// relied upon existing. Some notable exceptions are:
//
// * PowerPC and MIPS platforms with 32-bit pointers do not have `AtomicU64` or
//   `AtomicI64` types.
// * Legacy ARM platforms like ARMv4T and ARMv5TE have very limited hardware
//   support for atomics. The bare-metal targets disable this module
//   entirely, but the Linux targets [use the kernel] to assist (which comes
//   with a performance penalty). It's not until ARMv6K onwards that ARM CPUs
//   have support for load/store and Compare and Swap (CAS) atomics in hardware.
// * ARMv6-M and ARMv8-M baseline targets (`thumbv6m - *` and
//   `thumbv8m.base - *`) only provide `load` and `store` operations, and do
//   not support Compare and Swap (CAS) operations, such as `swap`,
//   `fetchAdd`, etc. Full CAS support is available on ARMv7-M and ARMv8-M
//   Mainline (`thumbv7m - *`, `thumbv7em *` and `thumbv8m.main - *`).
//
// [use the kernel]: https://www.kernel.org/doc/Documentation/arm/kernelUserHelpers.txt
//
// Note that future platforms may be added that also do not have support for
// some atomic operations. Maximally portable code will want to be careful
// about which atomic types are used. `AtomicUsize` and `AtomicIsize` are
// generally the most portable, but even then they're not available everywhere.
// For reference, the `std` library requires `AtomicBool`s and pointer-sized atomics, although
// `core` does not.
//
// The `@cfg(targetHasAtomic)` attribute can be used to conditionally
// compile based on the target's supported bit widths. It is a key-value
// option set for each supported size, with values "8", "16", "32", "64",
// "128", and "ptr" for pointer-sized atomics.
//
// [lock-free]: https://en.wikipedia.org/wiki/Non-blockingAlgorithm
//
// # Atomic accesses to read-only memory
//
// In general, *all* atomic accesses on read-only memory are undefined behavior. For instance, attempting
// to do a `compareExchange` that will definitely fail (making it conceptually a read-only
// operation) can still cause a segmentation fault if the underlying memory page is mapped read-only. Since
// atomic `load`s might be implemented using compare-exchange operations, even a `load` can fault
// on read-only memory.
//
// For the purpose of this section, "read-only memory" is defined as memory that is read-only in
// the underlying target, i.e., the pages are mapped with a read-only flag and any attempt to write
// will cause a page fault. In particular, an `ULong` reference that points to memory that is
// read-write mapped is *not* considered to point to "read-only memory". In Rust, almost all memory
// is read-write; the only exceptions are memory created by `const` items or `static` items without
// interior mutability, and memory that was specifically marked as read-only by the operating
// system via platform-specific APIs.
//
// As an exception from the general rule stated above, "sufficiently small" atomic loads with
// `Ordering.Relaxed` are implemented in a way that works on read-only memory, and are hence not
// undefined behavior. The exact size limit for what makes a load "sufficiently small" varies
// depending on the target:
//
// | `targetArch` | Size limit |
// |---------------|---------|
// | `x86`, `arm`, `loongarch32`, `mips`, `mips32r6`, `powerpc`, `riscv32`, `sparc`, `hexagon` | 4 bytes |
// | `x8664`, `aarch64`, `loongarch64`, `mips64`, `mips64r6`, `powerpc64`, `riscv64`, `sparc64`, `s390x` | 8 bytes |
//
// Atomics loads that are larger than this limit as well as atomic loads with ordering other
// than `Relaxed`, as well as *all* atomic loads on targets not listed in the table, might still be
// read-only under certain conditions, but that is not a stable guarantee and should not be relied
// upon.
//
// If you need to do an acquire load on read-only memory, you can do a relaxed load followed by an
// acquire fence instead.
//
// # Examples
//
// A simple spinlock:
//
// ```kotlin
// import std.sync.atomic.AtomicUsize
// import std.sync.atomic.Ordering
//
// fun main() {
//     val spinlock = AtomicUsize.new(1)
//     val spinlockClone = Arc.clone(spinlock)
//     val thread = thread.spawn({
//         spinlockClone.store(0, Ordering.Release)
//     })
//     // Wait for the other thread to release the lock
//     while (spinlock.load(Ordering.Acquire) != 0) {
//         hint.spinLoop()
//     }
//     when (val matchVal = thread.join()) {
//         is Err -> {
//             val (panic) = matchVal
//             println("Thread had an error: $panic")
//         }
//         else -> {}
//     }
// }
// ```
//
// Keep a global count of live threads:
//
// ```kotlin
// import std.sync.atomic.AtomicUsize
// import std.sync.atomic.Ordering
//
// var GLOBAL_THREAD_COUNT: AtomicUsize = AtomicUsize.new(0)
// // Note that Relaxed ordering doesn't synchronize anything
// // except the global thread counter itself.
// val oldThreadCount = GLOBAL_THREAD_COUNT.fetchAdd(1, Ordering.Relaxed)
// // Note that this number may not be true at the moment of printing
// // because some other thread may have changed static value already.
// println("live threads: ${oldThreadCount + 1}")
// ```

public class U128(
    public val high: ULong = 0uL,
    public val low: ULong = 0uL,
) : Comparable<U128> {
    public infix fun shr(bitCount: Int): U128 {
        val n = bitCount and 127
        return when {
            n == 0 -> this
            n < 64 -> U128(high shr n, (low shr n) or (high shl (64 - n)))
            else -> U128(0uL, high shr (n - 64))
        }
    }

    public infix fun shl(bitCount: Int): U128 {
        val n = bitCount and 127
        return when {
            n == 0 -> this
            n < 64 -> U128((high shl n) or (low shr (64 - n)), low shl n)
            else -> U128(low shl (n - 64), 0uL)
        }
    }

    public infix fun and(other: U128): U128 = U128(high and other.high, low and other.low)
    public infix fun and(mask: ULong): U128 = U128(0uL, low and mask)
    public infix fun and(mask: UInt): U128 = U128(0uL, low and mask.toULong())
    public infix fun and(mask: Long): U128 = and(fromLong(mask))
    public infix fun and(mask: Int): U128 = and(fromLong(mask.toLong()))

    public infix fun or(other: U128): U128 = U128(high or other.high, low or other.low)
    public infix fun or(mask: ULong): U128 = U128(high, low or mask)
    public infix fun or(mask: UInt): U128 = U128(high, low or mask.toULong())
    public infix fun or(mask: Long): U128 = or(fromLong(mask))
    public infix fun or(mask: Int): U128 = or(fromLong(mask.toLong()))

    public infix fun xor(other: U128): U128 = U128(high xor other.high, low xor other.low)
    public infix fun xor(mask: ULong): U128 = U128(high, low xor mask)
    public infix fun xor(mask: UInt): U128 = U128(high, low xor mask.toULong())
    public infix fun xor(mask: Long): U128 = xor(fromLong(mask))
    public infix fun xor(mask: Int): U128 = xor(fromLong(mask.toLong()))

    public fun inv(): U128 = U128(high.inv(), low.inv())

    public operator fun plus(other: U128): U128 {
        val newLow = low + other.low
        val carry = if (newLow < low) 1uL else 0uL
        return U128(high + other.high + carry, newLow)
    }

    public operator fun minus(other: U128): U128 {
        val borrow = if (low < other.low) 1uL else 0uL
        return U128(high - other.high - borrow, low - other.low)
    }

    public operator fun times(other: U128): U128 {
        val a0 = low and 0xFFFF_FFFFuL
        val a1 = low shr 32
        val a2 = high and 0xFFFF_FFFFuL
        val a3 = high shr 32
        val b0 = other.low and 0xFFFF_FFFFuL
        val b1 = other.low shr 32
        val b2 = other.high and 0xFFFF_FFFFuL
        val b3 = other.high shr 32

        val p00 = a0 * b0
        val r0 = p00 and 0xFFFF_FFFFuL
        var c = p00 shr 32

        val s1 = a0 * b1 + c
        val t1 = a1 * b0
        val u1 = (s1 and 0xFFFF_FFFFuL) + (t1 and 0xFFFF_FFFFuL)
        val r1 = u1 and 0xFFFF_FFFFuL
        c = (s1 shr 32) + (t1 shr 32) + (u1 shr 32)

        val m20 = a0 * b2
        val m11 = a1 * b1
        val m02 = a2 * b0
        val u2 = (m20 and 0xFFFF_FFFFuL) + (m11 and 0xFFFF_FFFFuL) + (m02 and 0xFFFF_FFFFuL) + (c and 0xFFFF_FFFFuL)
        val r2 = u2 and 0xFFFF_FFFFuL
        c = (m20 shr 32) + (m11 shr 32) + (m02 shr 32) + (c shr 32) + (u2 shr 32)

        val r3 = (a0 * b3 + a1 * b2 + a2 * b1 + a3 * b0 + c) and 0xFFFF_FFFFuL
        return U128((r3 shl 32) or r2, (r1 shl 32) or r0)
    }

    public operator fun div(other: U128): U128 = divRem(other).first
    public operator fun rem(other: U128): U128 = divRem(other).second

    private fun divRem(divisor: U128): Pair<U128, U128> {
        check(divisor.high != 0uL || divisor.low != 0uL) { "attempt to divide by zero" }
        if (this < divisor) return ZERO to this
        var quotient = ZERO
        var remainder = ZERO
        for (bit in 127 downTo 0) {
            remainder = remainder shl 1
            val bitVal =
                if (bit >= 64) {
                    (high shr (bit - 64)) and 1uL
                } else {
                    (low shr bit) and 1uL
                }
            if (bitVal != 0uL) {
                remainder = U128(remainder.high, remainder.low or 1uL)
            }
            if (remainder >= divisor) {
                remainder -= divisor
                quotient =
                    if (bit >= 64) {
                        U128(quotient.high or (1uL shl (bit - 64)), quotient.low)
                    } else {
                        U128(quotient.high, quotient.low or (1uL shl bit))
                    }
            }
        }
        return quotient to remainder
    }

    public fun toByte(): Byte = low.toByte()
    public fun toUByte(): UByte = low.toUByte()
    public fun toShort(): Short = low.toShort()
    public fun toUShort(): UShort = low.toUShort()
    public fun toInt(): Int = low.toInt()
    public fun toUInt(): UInt = low.toUInt()
    public fun toLong(): Long = low.toLong()
    public fun toULong(): ULong = low
    public fun toFloat(): Float = high.toDouble().toFloat() * 18446744073709551616.0f + low.toDouble().toFloat()
    public fun toDouble(): Double = high.toDouble() * 18446744073709551616.0 + low.toDouble()
    public fun toU128(): U128 = this
    public fun toI128(): I128 = I128(high.toLong(), low)

    public fun toBeBytes(): UByteArray =
        ubyteArrayOf(
            (high shr 56).toUByte(),
            (high shr 48).toUByte(),
            (high shr 40).toUByte(),
            (high shr 32).toUByte(),
            (high shr 24).toUByte(),
            (high shr 16).toUByte(),
            (high shr 8).toUByte(),
            high.toUByte(),
            (low shr 56).toUByte(),
            (low shr 48).toUByte(),
            (low shr 40).toUByte(),
            (low shr 32).toUByte(),
            (low shr 24).toUByte(),
            (low shr 16).toUByte(),
            (low shr 8).toUByte(),
            low.toUByte(),
        )

    public fun toLeBytes(): UByteArray =
        ubyteArrayOf(
            low.toUByte(),
            (low shr 8).toUByte(),
            (low shr 16).toUByte(),
            (low shr 24).toUByte(),
            (low shr 32).toUByte(),
            (low shr 40).toUByte(),
            (low shr 48).toUByte(),
            (low shr 56).toUByte(),
            high.toUByte(),
            (high shr 8).toUByte(),
            (high shr 16).toUByte(),
            (high shr 24).toUByte(),
            (high shr 32).toUByte(),
            (high shr 40).toUByte(),
            (high shr 48).toUByte(),
            (high shr 56).toUByte(),
        )

    public fun toNeBytes(): UByteArray = toLeBytes()

    override fun compareTo(other: U128): Int {
        val hc = high.compareTo(other.high)
        return if (hc != 0) hc else low.compareTo(other.low)
    }

    override fun equals(other: Any?): Boolean =
        other is U128 && high == other.high && low == other.low

    override fun hashCode(): Int = 31 * high.hashCode() + low.hashCode()

    override fun toString(): String {
        if (high == 0uL) return low.toString()
        val ten = U128(0uL, 10uL)
        val sb = StringBuilder()
        var cur = this
        while (cur.high != 0uL || cur.low != 0uL) {
            val (q, r) = cur.divRem(ten)
            sb.append(('0'.code + r.low.toInt()).toChar())
            cur = q
        }
        return sb.reverse().toString()
    }

    public companion object {
        public val ZERO: U128 = U128(0uL, 0uL)
        public val ONE: U128 = U128(0uL, 1uL)
        public val MIN: U128 = ZERO
        public val MAX: U128 = U128(ULong.MAX_VALUE, ULong.MAX_VALUE)
        public val MIN_VALUE: U128 = MIN
        public val MAX_VALUE: U128 = MAX

        public fun fromULong(v: ULong): U128 = U128(0uL, v)
        public fun fromUInt(v: UInt): U128 = U128(0uL, v.toULong())
        public fun fromUShort(v: UShort): U128 = U128(0uL, v.toULong())
        public fun fromUByte(v: UByte): U128 = U128(0uL, v.toULong())
        public fun fromLong(v: Long): U128 = U128(if (v < 0L) ULong.MAX_VALUE else 0uL, v.toULong())
        public fun fromInt(v: Int): U128 = fromLong(v.toLong())
        public fun fromShort(v: Short): U128 = fromLong(v.toLong())
        public fun fromByte(v: Byte): U128 = fromLong(v.toLong())

        public fun fromBeBytes(bytes: UByteArray): U128 {
            var hi = 0uL
            var lo = 0uL
            for (i in 0 until 8) hi = (hi shl 8) or bytes[i].toULong()
            for (i in 8 until 16) lo = (lo shl 8) or bytes[i].toULong()
            return U128(hi, lo)
        }

        public fun fromBeBytes(bytes: List<UByte>): U128 {
            var hi = 0uL
            var lo = 0uL
            for (i in 0 until 8) hi = (hi shl 8) or bytes[i].toULong()
            for (i in 8 until 16) lo = (lo shl 8) or bytes[i].toULong()
            return U128(hi, lo)
        }

        public fun fromLeBytes(bytes: UByteArray): U128 {
            var hi = 0uL
            var lo = 0uL
            for (i in 7 downTo 0) lo = (lo shl 8) or bytes[i].toULong()
            for (i in 15 downTo 8) hi = (hi shl 8) or bytes[i].toULong()
            return U128(hi, lo)
        }

        public fun fromLeBytes(bytes: List<UByte>): U128 {
            var hi = 0uL
            var lo = 0uL
            for (i in 7 downTo 0) lo = (lo shl 8) or bytes[i].toULong()
            for (i in 15 downTo 8) hi = (hi shl 8) or bytes[i].toULong()
            return U128(hi, lo)
        }
    }
}

public class I128(
    public val high: Long = 0L,
    public val low: ULong = 0uL,
) : Comparable<I128> {
    public infix fun shr(bitCount: Int): I128 {
        val n = bitCount and 127
        return when {
            n == 0 -> this
            n < 64 -> I128(high shr n, (low shr n) or (high.toULong() shl (64 - n)))
            else -> {
                val signFill = if (high < 0L) -1L else 0L
                I128(signFill, (high shr (n - 64)).toULong())
            }
        }
    }

    public infix fun shl(bitCount: Int): I128 {
        val u = U128(high.toULong(), low) shl bitCount
        return I128(u.high.toLong(), u.low)
    }

    public infix fun and(other: I128): I128 = I128(high and other.high, low and other.low)
    public infix fun and(mask: Long): I128 = and(fromLong(mask))
    public infix fun and(mask: Int): I128 = and(fromLong(mask.toLong()))
    public infix fun and(mask: ULong): I128 = I128(0L, low and mask)
    public infix fun and(mask: UInt): I128 = I128(0L, low and mask.toULong())

    public infix fun or(other: I128): I128 = I128(high or other.high, low or other.low)
    public infix fun or(mask: Long): I128 = or(fromLong(mask))
    public infix fun or(mask: Int): I128 = or(fromLong(mask.toLong()))
    public infix fun or(mask: ULong): I128 = I128(high, low or mask)
    public infix fun or(mask: UInt): I128 = I128(high, low or mask.toULong())

    public infix fun xor(other: I128): I128 = I128(high xor other.high, low xor other.low)
    public infix fun xor(mask: Long): I128 = xor(fromLong(mask))
    public infix fun xor(mask: Int): I128 = xor(fromLong(mask.toLong()))
    public infix fun xor(mask: ULong): I128 = I128(high, low xor mask)
    public infix fun xor(mask: UInt): I128 = I128(high, low xor mask.toULong())

    public fun inv(): I128 = I128(high.inv(), low.inv())

    public operator fun unaryMinus(): I128 {
        val invLow = low.inv() + 1uL
        val carry = if (invLow == 0uL) 1L else 0L
        return I128(high.inv() + carry, invLow)
    }

    public operator fun plus(other: I128): I128 {
        val u = U128(high.toULong(), low) + U128(other.high.toULong(), other.low)
        return I128(u.high.toLong(), u.low)
    }

    public operator fun minus(other: I128): I128 {
        val u = U128(high.toULong(), low) - U128(other.high.toULong(), other.low)
        return I128(u.high.toLong(), u.low)
    }

    public operator fun times(other: I128): I128 {
        val u = U128(high.toULong(), low) * U128(other.high.toULong(), other.low)
        return I128(u.high.toLong(), u.low)
    }

    public operator fun div(other: I128): I128 {
        val negA = high < 0L
        val negB = other.high < 0L
        val absA = if (negA) -this else this
        val absB = if (negB) -other else other
        val q = U128(absA.high.toULong(), absA.low) / U128(absB.high.toULong(), absB.low)
        val signedQ = I128(q.high.toLong(), q.low)
        return if (negA != negB) -signedQ else signedQ
    }

    public operator fun rem(other: I128): I128 {
        val negA = high < 0L
        val negB = other.high < 0L
        val absA = if (negA) -this else this
        val absB = if (negB) -other else other
        val r = U128(absA.high.toULong(), absA.low) % U128(absB.high.toULong(), absB.low)
        val signedR = I128(r.high.toLong(), r.low)
        return if (negA) -signedR else signedR
    }

    public fun toByte(): Byte = low.toByte()
    public fun toUByte(): UByte = low.toUByte()
    public fun toShort(): Short = low.toShort()
    public fun toUShort(): UShort = low.toUShort()
    public fun toInt(): Int = low.toInt()
    public fun toUInt(): UInt = low.toUInt()
    public fun toLong(): Long = low.toLong()
    public fun toULong(): ULong = low
    public fun toFloat(): Float = toDouble().toFloat()
    public fun toDouble(): Double =
        if (high < 0L) {
            val mag = -this
            -(U128(mag.high.toULong(), mag.low).toDouble())
        } else {
            U128(high.toULong(), low).toDouble()
        }
    public fun toU128(): U128 = U128(high.toULong(), low)
    public fun toI128(): I128 = this

    public fun toBeBytes(): UByteArray = U128(high.toULong(), low).toBeBytes()
    public fun toLeBytes(): UByteArray = U128(high.toULong(), low).toLeBytes()
    public fun toNeBytes(): UByteArray = U128(high.toULong(), low).toNeBytes()

    override fun compareTo(other: I128): Int {
        val hc = high.compareTo(other.high)
        return if (hc != 0) hc else low.compareTo(other.low)
    }

    override fun equals(other: Any?): Boolean =
        other is I128 && high == other.high && low == other.low

    override fun hashCode(): Int = 31 * high.hashCode() + low.hashCode()

    override fun toString(): String {
        if (high >= 0L) return U128(high.toULong(), low).toString()
        val mag = -this
        return "-${U128(mag.high.toULong(), mag.low)}"
    }

    public companion object {
        public val ZERO: I128 = I128(0L, 0uL)
        public val ONE: I128 = I128(0L, 1uL)
        public val MIN: I128 = I128(Long.MIN_VALUE, 0uL)
        public val MAX: I128 = I128(Long.MAX_VALUE, ULong.MAX_VALUE)
        public val MIN_VALUE: I128 = MIN
        public val MAX_VALUE: I128 = MAX

        public fun fromLong(v: Long): I128 = I128(if (v < 0L) -1L else 0L, v.toULong())
        public fun fromInt(v: Int): I128 = fromLong(v.toLong())
        public fun fromShort(v: Short): I128 = fromLong(v.toLong())
        public fun fromByte(v: Byte): I128 = fromLong(v.toLong())
        public fun fromULong(v: ULong): I128 = I128(0L, v)
        public fun fromUInt(v: UInt): I128 = I128(0L, v.toULong())
        public fun fromUShort(v: UShort): I128 = I128(0L, v.toULong())
        public fun fromUByte(v: UByte): I128 = I128(0L, v.toULong())

        public fun fromBeBytes(bytes: UByteArray): I128 = U128.fromBeBytes(bytes).toI128()
        public fun fromBeBytes(bytes: List<UByte>): I128 = U128.fromBeBytes(bytes).toI128()
        public fun fromLeBytes(bytes: UByteArray): I128 = U128.fromLeBytes(bytes).toI128()
        public fun fromLeBytes(bytes: List<UByte>): I128 = U128.fromLeBytes(bytes).toI128()
    }
}

public typealias Storage = Align1<UByte>

public open class Align1<T>(public var value: T) {
    public var field0: T
        get() = value
        set(v) {
            value = v
        }
}

public open class Align2<T>(public var value: T) {
    public var field0: T
        get() = value
        set(v) {
            value = v
        }
}

public open class Align4<T>(public var value: T) {
    public var field0: T
        get() = value
        set(v) {
            value = v
        }
}

public open class Align8<T>(public var value: T) {
    public var field0: T
        get() = value
        set(v) {
            value = v
        }
}

public open class Align16<T>(public var value: T) {
    public var field0: T
        get() = value
        set(v) {
            value = v
        }
}

//
// # Safety
//
// Types implementing this trait must be primitives that can be modified atomically.
//
// The associated `Self.Storage` type must have the same size, but may have fewer validity
// invariants or a higher alignment requirement than `Self`.

/**
 * A marker trait for primitive types which can be modified atomically.
 *
 * This is an implementation detail for <code>[Atomic]\<T></code> which may disappear or be replaced at any time.
 */
public interface AtomicPrimitive<Storage>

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
 */
public open class Atomic<T : AtomicPrimitive>(public var v: UnsafeCell<Storage>)

// Some architectures don't have byte-sized atomics, which results in LLVM
// emulating them using a LL/SC loop. However for AtomicBool we can take
// advantage of the fact that it only ever contains 0 or 1 and use atomic OR/AND
// instead, which LLVM can emulate using a larger atomic OR/AND operation.
//
// This list should only contain architectures which have word-sized atomic-or/
// atomic-and instructions but don't natively support byte-sized atomics.
public val EMULATE_ATOMIC_BOOL: Boolean = false

/**
 * A boolean type which can be safely shared between threads.
 *
 * This type has the same size, alignment, and bit validity as a [bool].
 *
 * **Note**: This type is only available on platforms that support atomic
 * loads and stores of `UByte`.
 */
public typealias AtomicBool = Atomic<Boolean>

/**
 * Creates an `AtomicBool` initialized to `false`.
 */
public fun defaultAtomicBool(): AtomicBool {
    return AtomicBool.new(false)
}

/**
 * A raw pointer type which can be safely shared between threads.
 *
 * This type has the same size and bit validity as a `* T`.
 *
 * **Note**: This type is only available on platforms that support atomic
 * loads and stores of pointers. Its size depends on the target pointer's size.
 */
public typealias AtomicPtr<T> = Atomic<T?>

/**
 * Creates a null `AtomicPtr<T>`.
 */
public fun <T> defaultAtomicPtrT(): AtomicPtr<T> {
    return AtomicPtr.new(null)
}

/**
 * Atomic memory orderings
 *
 * Memory orderings specify the way atomic operations synchronize memory.
 * In its weakest [Ordering.Relaxed], only the memory directly touched by the
 * operation is synchronized. On the other hand, a store-load pair of [Ordering.SeqCst]
 * operations synchronize other memory while additionally preserving a total order of such
 * operations across all threads.
 *
 * Rust's memory orderings are [the same as those of
 * C++20](https://en.cppreference.com/w/cpp/atomic/memoryOrder).
 *
 * For more information see the [nomicon].
 *
 * [nomicon]: ../../../nomicon/atomics.html
 */
public sealed class Ordering {
    /**
     * No ordering constraints, only atomic operations.
     *
     * Corresponds to [memoryOrderRelaxed] in C++20.
     *
     * [memoryOrderRelaxed]: https://en.cppreference.com/w/cpp/atomic/memoryOrder#RelaxedOrdering
     */
    public data object Relaxed : Ordering()
    /**
     * When coupled with a store, all previous operations become ordered
     * before any load of this value with [Acquire] (or stronger) ordering.
     * In particular, all previous writes become visible to all threads
     * that perform an [Acquire] (or stronger) load of this value.
     *
     * Notice that using this ordering for an operation that combines loads
     * and stores leads to a [Relaxed] load operation!
     *
     * This ordering is only applicable for operations that can perform a store.
     *
     * Corresponds to [memoryOrderRelease] in C++20.
     *
     * [memoryOrderRelease]: https://en.cppreference.com/w/cpp/atomic/memoryOrder#Release-AcquireOrdering
     */
    public data object Release : Ordering()
    /**
     * When coupled with a load, if the loaded value was written by a store operation with
     * [Release] (or stronger) ordering, then all subsequent operations
     * become ordered after that store. In particular, all subsequent loads will see data
     * written before the store.
     *
     * Notice that using this ordering for an operation that combines loads
     * and stores leads to a [Relaxed] store operation!
     *
     * This ordering is only applicable for operations that can perform a load.
     *
     * Corresponds to [memoryOrderAcquire] in C++20.
     *
     * [memoryOrderAcquire]: https://en.cppreference.com/w/cpp/atomic/memoryOrder#Release-AcquireOrdering
     */
    public data object Acquire : Ordering()
    /**
     * Has the effects of both [Acquire] and [Release] together:
     * For loads it uses [Acquire] ordering. For stores it uses the [Release] ordering.
     *
     * Notice that in the case of `compareAndSwap`, it is possible that the operation ends up
     * not performing any store and hence it has just [Acquire] ordering. However,
     * `AcqRel` will never perform [Relaxed] accesses.
     *
     * This ordering is only applicable for operations that combine both loads and stores.
     *
     * Corresponds to [memoryOrderAcqRel] in C++20.
     *
     * [memoryOrderAcqRel]: https://en.cppreference.com/w/cpp/atomic/memoryOrder#Release-AcquireOrdering
     */
    public data object AcqRel : Ordering()
    /**
     * Like [Acquire]/[Release]/[AcqRel] (for load, store, and load-with-store
     * operations, respectively) with the additional guarantee that all threads see all
     * sequentially consistent operations in the same order.
     *
     * Corresponds to [memoryOrderSeqCst] in C++20.
     *
     * [memoryOrderSeqCst]: https://en.cppreference.com/w/cpp/atomic/memoryOrder#Sequentially-consistentOrdering
     */
    public data object SeqCst : Ordering()
}

/**
 * An [AtomicBool] initialized to `false`.
 */
public val ATOMIC_BOOL_INIT: AtomicBool = AtomicBool.new(false)

/**
 * Creates a new `AtomicBool`.
 *
 * # Examples
 *
 * ```kotlin
 * import std.sync.atomic.AtomicBool
 *
 * val atomicTrue = AtomicBool.new(true)
 * val atomicFalse = AtomicBool.new(false)
 * ```
 */
public fun AtomicBool.Companion.new(v: Boolean): AtomicBool {
    // SAFETY:
    // `Atomic<T>` is essentially a transparent wrapper around `T`.
    return transmute(v)
}

/**
 * Creates a new `AtomicBool` from a pointer.
 *
 * # Examples
 *
 * ```kotlin
 * import std.sync.atomic.AtomicBool
 *
 * // Get a pointer to an allocated value
 * val ptr: Boolean? = Holder.intoRaw(false)
 * check(((ptr as Any?) as AtomicBool?).isAligned())
 * run {
 *     // Create an atomic view of the allocated value
 *     val atomic = AtomicBool.fromPtr(ptr)
 *     // Use `atomic` for atomic operations, possibly share it with other threads
 *     atomic.store(true, atomic.Ordering.Relaxed)
 * }
 * // It's ok to non-atomically access the value behind `ptr`,
 * // since the reference to the atomic ended its scope in the block above
 * check(ptr!! == true)
 * // Deallocate the value
 * drop(Holder.fromRaw(ptr))
 * ```
 *
 * # Safety
 *
 * * `ptr` must be aligned to `alignOf<AtomicBool>()` (note that this is always true, since
 *   `alignOf<AtomicBool>() == 1`).
 * * `ptr` must be [valid] for both reads and writes for the whole scope `a`.
 * * You must adhere to the [Memory model for atomic accesses]. In particular, it is not
 *   allowed to mix conflicting atomic and non-atomic accesses, or atomic accesses of different
 *   sizes, without synchronization.
 *
 * [Memory model for atomic accesses]: self#memory-model-for-atomic-accesses
 */
public fun AtomicBool.Companion.fromPtr(ptr: Boolean?): AtomicBool {
    // SAFETY: guaranteed by the caller
    return ((ptr as Any?) as AtomicBool?)!!
}

/**
 * Returns a mutable reference to the underlying [bool].
 *
 * This is safe because the mutable reference guarantees that no other threads are
 * concurrently accessing the atomic data.
 *
 * # Examples
 *
 * ```kotlin
 * import std.sync.atomic.AtomicBool
 * import std.sync.atomic.Ordering
 *
 * var someBool = AtomicBool.new(true)
 * check(someBool.getMut() == true)
 * someBool.getMut() = false
 * check(someBool.load(Ordering.SeqCst) == false)
 * ```
 */
public fun AtomicBool.getMut(): Boolean {
    // SAFETY: the mutable reference guarantees unique ownership.
    return this!!
}

/**
 * Gets atomic access to a `Boolean`.
 *
 * # Examples
 *
 * ```kotlin
 * import std.sync.atomic.AtomicBool
 * import std.sync.atomic.Ordering
 *
 * var someBool = true
 * val a = AtomicBool.fromMut(someBool)
 * a.store(false, Ordering.Relaxed)
 * check(someBool == false)
 * ```
 */
public fun AtomicBool.Companion.fromMut(v: Boolean): AtomicBool {
    // SAFETY: the mutable reference guarantees unique ownership, and
    // alignment of both `Boolean` and `Self` is 1.
    return (((((v as Any?) as Boolean?) as Any?) as AtomicBool?))!!
}

/**
 * Gets non-atomic access to a `[AtomicBool]` slice.
 *
 * This is safe because the mutable reference guarantees that no other threads are
 * concurrently accessing the atomic data.
 *
 * # Examples
 *
 * ```kotlin
 * import std.sync.atomic.AtomicBool
 * import std.sync.atomic.Ordering
 *
 * var someBools = List(10) { AtomicBool.new(false) }
 * val view: List<Boolean> = AtomicBool.getMutSlice(someBools)
 * check(view == List(10) { false })
 * view[0 until 5].copyFromSlice(List(5) { true })
 * scope({ s ->
 *     for (t in someBools[0 until 5]) {
 *         s.spawn({ check(t.load(Ordering.Relaxed) == true) })
 *     }
 *     for (f in someBools[5 until someBools.size]) {
 *         s.spawn({ check(f.load(Ordering.Relaxed) == false) })
 *     }
 * })
 * ```
 */
public fun AtomicBool.Companion.getMutSlice(thisRef: List<AtomicBool>): List<Boolean> {
    // SAFETY: the mutable reference guarantees unique ownership.
    return (((((thisRef as Any?) as List<AtomicBool>?) as Any?) as List<Boolean>?))!!
}

/**
 * Gets atomic access to a `[Boolean]` slice.
 *
 * # Examples
 *
 * ```kotlin
 * import std.sync.atomic.AtomicBool
 * import std.sync.atomic.Ordering
 *
 * var someBools = List(10) { false }
 * val a = AtomicBool.fromMutSlice(someBools)
 * scope({ s ->
 *     for (i in 0 until a.len()) {
 *         s.spawn({ a[i].store(true, Ordering.Relaxed) })
 *     }
 * })
 * check(someBools == List(10) { true })
 * ```
 */
public fun AtomicBool.Companion.fromMutSlice(v: List<Boolean>): List<AtomicBool> {
    // SAFETY: the mutable reference guarantees unique ownership, and
    // alignment of both `Boolean` and `Self` is 1.
    return (((((v as Any?) as List<Boolean>?) as Any?) as List<AtomicBool>?))!!
}

/**
 * Consumes the atomic and returns the contained value.
 *
 * This is safe because passing `self` by value guarantees that no other threads are
 * concurrently accessing the atomic data.
 *
 * # Examples
 *
 * ```kotlin
 * import std.sync.atomic.AtomicBool
 *
 * val someBool = AtomicBool.new(true)
 * check(someBool.intoInner() == true)
 * ```
 */
public fun AtomicBool.intoInner(): Boolean {
    // SAFETY:
    // * `Atomic<T>` is essentially a transparent wrapper around `T`.
    // * all operations on `Atomic<Boolean>` ensure that `T.Storage` remains
    // a valid `Boolean`.
    return transmute(this)
}

// even without panics, this helps for Miri backtraces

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
 * # Examples
 *
 * ```kotlin
 * import std.sync.atomic.AtomicBool
 * import std.sync.atomic.Ordering
 *
 * val someBool = AtomicBool.new(true)
 * check(someBool.load(Ordering.Relaxed) == true)
 * ```
 */
public fun AtomicBool.load(order: Ordering): Boolean {
    // SAFETY: any data races are prevented by atomic intrinsics and the raw
    // pointer passed in is valid because we got it from a reference.
    return atomicLoad(COpaquePointer((this.v.get()).hashCode().toLong()), order) != 0
}

// even without panics, this helps for Miri backtraces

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
 * # Examples
 *
 * ```kotlin
 * import std.sync.atomic.AtomicBool
 * import std.sync.atomic.Ordering
 *
 * val someBool = AtomicBool.new(true)
 * someBool.store(false, Ordering.Relaxed)
 * check(someBool.load(Ordering.Relaxed) == false)
 * ```
 */
public fun AtomicBool.store(value: Boolean, order: Ordering) {
    // SAFETY: any data races are prevented by atomic intrinsics and the raw
    // pointer passed in is valid because we got it from a reference.
    run {
        atomicStore(COpaquePointer((this.v.get()).hashCode().toLong()), value.toUByte(), order)
    }
}

// even without panics, this helps for Miri backtraces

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
 * # Examples
 *
 * ```kotlin
 * import std.sync.atomic.AtomicBool
 * import std.sync.atomic.Ordering
 *
 * val someBool = AtomicBool.new(true)
 * check(someBool.swap(false, Ordering.Relaxed) == true)
 * check(someBool.load(Ordering.Relaxed) == false)
 * ```
 */
public fun AtomicBool.swap(value: Boolean, order: Ordering): Boolean {
    return if (EMULATE_ATOMIC_BOOL) {
        if (value) {
            this.fetchOr(true, order)
        } else {
            this.fetchAnd(false, order)
        }
    } else {
        // SAFETY: data races are prevented by atomic intrinsics.
        atomicSwap(COpaquePointer((this.v.get()).hashCode().toLong()), value.toUByte(), order) != 0
    }
}

// even without panics, this helps for Miri backtraces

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
 * # Examples
 *
 * ```kotlin
 * import std.sync.atomic.AtomicBool
 * import std.sync.atomic.Ordering
 *
 * val someBool = AtomicBool.new(true)
 * check(someBool.compareAndSwap(true, false, Ordering.Relaxed) == true)
 * check(someBool.load(Ordering.Relaxed) == false)
 * check(someBool.compareAndSwap(true, true, Ordering.Relaxed) == false)
 * check(someBool.load(Ordering.Relaxed) == false)
 * ```
 */
public fun AtomicBool.compareAndSwap(current: Boolean, new: Boolean, order: Ordering): Boolean {
    return run {
        val matchVal = this.compareExchange(current, new, order, strongestFailureOrdering(order))
        if (matchVal.isSuccess) {
            val x = matchVal.getOrThrow()
            x
        } else {
            val x1 = matchVal.exceptionOrNull()!!
            x1
        }
    }
}

// even without panics, this helps for Miri backtraces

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
 * # Examples
 *
 * ```kotlin
 * import std.sync.atomic.AtomicBool
 * import std.sync.atomic.Ordering
 *
 * val someBool = AtomicBool.new(true)
 * check(someBool.compareExchange(true, false, Ordering.Acquire, Ordering.Relaxed) == Result.success(true))
 * check(someBool.load(Ordering.Relaxed) == false)
 * check(someBool.compareExchange(true, true, Ordering.SeqCst, Ordering.Acquire) == Result.failure(false))
 * check(someBool.load(Ordering.Relaxed) == false)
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
 * [ABA Problem]: https://en.wikipedia.org/wiki/AbaProblem
 * [compare-and-swap operation]: https://en.wikipedia.org/wiki/Compare-and-swap
 */
public fun AtomicBool.compareExchange(current: Boolean, new: Boolean, success: Ordering, failure: Ordering): Result<Boolean> {
    return if (EMULATE_ATOMIC_BOOL) {
        // Pick the strongest ordering from success and failure.
        val order = run {
            val matchVal = Pair(success, failure)
            when {
                matchVal.first == SeqCst -> SeqCst
                matchVal.second == SeqCst -> SeqCst
                matchVal.first == AcqRel -> AcqRel
                matchVal.second == AcqRel -> {
                    return error("there is no such thing as an acquire-release failure ordering")
                }
                matchVal.first == Release && matchVal.second == Acquire -> AcqRel
                matchVal.first == Acquire -> Acquire
                matchVal.second == Acquire -> Acquire
                matchVal.first == Release && matchVal.second == Relaxed -> Release
                matchVal.second == Release -> error("there is no such thing as a release failure ordering")
                else -> Relaxed
            }
        }
        val old = if (current == new) {
            // This is a no-op, but we still need to perform the operation
            // for memory ordering reasons.
            this.fetchOr(false, order)
        } else {
            // This sets the value to the new one and returns the old one.
            this.swap(new, order)
        }
        if (old == current) {
            Result.success(old)
        } else {
            Result.failure(old)
        }
    } else {
        // SAFETY: data races are prevented by atomic intrinsics.
        run {
            val matchVal1 = atomicCompareExchange(COpaquePointer((this.v.get()).hashCode().toLong()), current.toUByte(), new.toUByte(), success, failure)
            if (matchVal1.isSuccess) {
                val x = matchVal1.getOrThrow()
                Result.success(x != 0)
            } else {
                val x1 = matchVal1.exceptionOrNull()!!
                Result.failure(x1 != 0)
            }
        }
    }
}

// even without panics, this helps for Miri backtraces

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
 * # Examples
 *
 * ```kotlin
 * import std.sync.atomic.AtomicBool
 * import std.sync.atomic.Ordering
 *
 * val value = AtomicBool.new(false)
 * val new = true
 * var old = value.load(Ordering.Relaxed)
 * while (true) {
 *     run {
 *         val matchVal = value.compareExchangeWeak(old, new, Ordering.SeqCst, Ordering.Relaxed)
 *         if (matchVal.isSuccess) {
 *             break
 *         } else {
 *             val x = matchVal.exceptionOrNull()!!
 *             old = x
 *         }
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
 * [ABA Problem]: https://en.wikipedia.org/wiki/AbaProblem
 * [compare-and-swap operation]: https://en.wikipedia.org/wiki/Compare-and-swap
 */
public fun AtomicBool.compareExchangeWeak(current: Boolean, new: Boolean, success: Ordering, failure: Ordering): Result<Boolean> {
    if (EMULATE_ATOMIC_BOOL) {
        return this.compareExchange(current, new, success, failure)
    }
    // SAFETY: data races are prevented by atomic intrinsics.
    return run {
        val matchVal = atomicCompareExchangeWeak(COpaquePointer((this.v.get()).hashCode().toLong()), current.toUByte(), new.toUByte(), success, failure)
        if (matchVal.isSuccess) {
            val x = matchVal.getOrThrow()
            Result.success(x != 0)
        } else {
            val x1 = matchVal.exceptionOrNull()!!
            Result.failure(x1 != 0)
        }
    }
}

// even without panics, this helps for Miri backtraces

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
 * # Examples
 *
 * ```kotlin
 * import std.sync.atomic.AtomicBool
 * import std.sync.atomic.Ordering
 *
 * val foo = AtomicBool.new(true)
 * check(foo.fetchAnd(false, Ordering.SeqCst) == true)
 * check(foo.load(Ordering.SeqCst) == false)
 * val foo1 = AtomicBool.new(true)
 * check(foo1.fetchAnd(true, Ordering.SeqCst) == true)
 * check(foo1.load(Ordering.SeqCst) == true)
 * val foo2 = AtomicBool.new(false)
 * check(foo2.fetchAnd(false, Ordering.SeqCst) == false)
 * check(foo2.load(Ordering.SeqCst) == false)
 * ```
 */
public fun AtomicBool.fetchAnd(value: Boolean, order: Ordering): Boolean {
    // SAFETY: data races are prevented by atomic intrinsics.
    return atomicAnd(COpaquePointer((this.v.get()).hashCode().toLong()), value.toUByte(), order) != 0
}

// even without panics, this helps for Miri backtraces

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
 * # Examples
 *
 * ```kotlin
 * import std.sync.atomic.AtomicBool
 * import std.sync.atomic.Ordering
 *
 * val foo = AtomicBool.new(true)
 * check(foo.fetchNand(false, Ordering.SeqCst) == true)
 * check(foo.load(Ordering.SeqCst) == true)
 * val foo1 = AtomicBool.new(true)
 * check(foo1.fetchNand(true, Ordering.SeqCst) == true)
 * check(foo1.load(Ordering.SeqCst).toInt() == 0)
 * check(foo1.load(Ordering.SeqCst) == false)
 * val foo2 = AtomicBool.new(false)
 * check(foo2.fetchNand(false, Ordering.SeqCst) == false)
 * check(foo2.load(Ordering.SeqCst) == true)
 * ```
 */
public fun AtomicBool.fetchNand(value: Boolean, order: Ordering): Boolean {
    // We can't use atomicNand here because it can result in a bool with
    // an invalid value. This happens because the atomic operation is done
    // with an 8-bit integer internally, which would set the upper 7 bits.
    // So we just use fetchXor or swap instead.
    return if (value) {
        // !(x & true) == !x
        // We must invert the bool.
        this.fetchXor(true, order)
    } else {
        // !(x & false) == true
        // We must set the bool to true.
        this.swap(true, order)
    }
}

// even without panics, this helps for Miri backtraces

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
 * # Examples
 *
 * ```kotlin
 * import std.sync.atomic.AtomicBool
 * import std.sync.atomic.Ordering
 *
 * val foo = AtomicBool.new(true)
 * check(foo.fetchOr(false, Ordering.SeqCst) == true)
 * check(foo.load(Ordering.SeqCst) == true)
 * val foo1 = AtomicBool.new(false)
 * check(foo1.fetchOr(true, Ordering.SeqCst) == false)
 * check(foo1.load(Ordering.SeqCst) == true)
 * val foo2 = AtomicBool.new(false)
 * check(foo2.fetchOr(false, Ordering.SeqCst) == false)
 * check(foo2.load(Ordering.SeqCst) == false)
 * ```
 */
public fun AtomicBool.fetchOr(value: Boolean, order: Ordering): Boolean {
    // SAFETY: data races are prevented by atomic intrinsics.
    return atomicOr(COpaquePointer((this.v.get()).hashCode().toLong()), value.toUByte(), order) != 0
}

// even without panics, this helps for Miri backtraces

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
 * # Examples
 *
 * ```kotlin
 * import std.sync.atomic.AtomicBool
 * import std.sync.atomic.Ordering
 *
 * val foo = AtomicBool.new(true)
 * check(foo.fetchXor(false, Ordering.SeqCst) == true)
 * check(foo.load(Ordering.SeqCst) == true)
 * val foo1 = AtomicBool.new(true)
 * check(foo1.fetchXor(true, Ordering.SeqCst) == true)
 * check(foo1.load(Ordering.SeqCst) == false)
 * val foo2 = AtomicBool.new(false)
 * check(foo2.fetchXor(false, Ordering.SeqCst) == false)
 * check(foo2.load(Ordering.SeqCst) == false)
 * ```
 */
public fun AtomicBool.fetchXor(value: Boolean, order: Ordering): Boolean {
    // SAFETY: data races are prevented by atomic intrinsics.
    return atomicXor(COpaquePointer((this.v.get()).hashCode().toLong()), value.toUByte(), order) != 0
}

// even without panics, this helps for Miri backtraces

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
 * # Examples
 *
 * ```kotlin
 * import std.sync.atomic.AtomicBool
 * import std.sync.atomic.Ordering
 *
 * val foo = AtomicBool.new(true)
 * check(foo.fetchNot(Ordering.SeqCst) == true)
 * check(foo.load(Ordering.SeqCst) == false)
 * val foo1 = AtomicBool.new(false)
 * check(foo1.fetchNot(Ordering.SeqCst) == false)
 * check(foo1.load(Ordering.SeqCst) == true)
 * ```
 */
public fun AtomicBool.fetchNot(order: Ordering): Boolean {
    return this.fetchXor(true, order)
}

/**
 * Returns a mutable pointer to the underlying [bool].
 *
 * Doing non-atomic reads and writes on the resulting boolean can be a data race.
 * This method is mostly useful for FFI, where the function signature may use
 * `* Boolean` instead of `AtomicBool`.
 *
 * Returning an `*` pointer from a shared reference to this atomic is safe because the
 * atomic types work with interior mutability. All modifications of an atomic change the value
 * through a shared reference, and can do so safely as long as they use atomic operations. Any
 * use of the returned raw pointer requires an `unchecked` block and still has to uphold the
 * requirements of the [memory model].
 *
 * # Examples
 *
 * ```kotlin
 * import std.sync.atomic.AtomicBool
 *
 * fun myAtomicOp(arg: COpaquePointer?) {}
 * var atomic = AtomicBool.new(true)
 * run {
 *     myAtomicOp(atomic)
 * }
 * ```
 *
 * [memory model]: self#memory-model-for-atomic-accesses
 */
public fun AtomicBool.asPtr(): Boolean? {
    return ((this.v.get() as Any?) as Boolean?)
}

// even without panics, this helps for Miri backtraces

/**
 * An alias for [AtomicBool.tryUpdate].
 */
public fun AtomicBool.fetchUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (Boolean) -> Boolean?): Result<Boolean> {
    return this.tryUpdate(setOrder, fetchOrder, f)
}

// even without panics, this helps for Miri backtraces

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
 * # Examples
 *
 * ```kotlin
 * import std.sync.atomic.AtomicBool
 * import std.sync.atomic.Ordering
 *
 * val x = AtomicBool.new(false)
 * check(x.tryUpdate(Ordering.SeqCst, Ordering.SeqCst, { null }) == Result.failure(false))
 * check(x.tryUpdate(Ordering.SeqCst, Ordering.SeqCst, { x1 -> !x1 }) == Result.success(false))
 * check(x.tryUpdate(Ordering.SeqCst, Ordering.SeqCst, { x1 -> !x1 }) == Result.success(true))
 * check(x.load(Ordering.SeqCst) == false)
 * ```
 */
public fun AtomicBool.tryUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (Boolean) -> Boolean?): Result<Boolean> {
    var prev = this.load(fetchOrder)
    while (true) {
        val matchVal = f(prev)
        if (matchVal == null) break
        val next = matchVal
        when (val matchVal1 = this.compareExchangeWeak(prev, next, setOrder, fetchOrder)) {
            is Ok -> {
                val x = matchVal1
                return x
            }
            is Err -> {
                val (nextPrev) = matchVal1
                prev = nextPrev
            }
        }
    }
    return Result.failure(prev)
}

// even without panics, this helps for Miri backtraces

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
 * # Examples
 *
 * ```kotlin
 * import std.sync.atomic.AtomicBool
 * import std.sync.atomic.Ordering
 *
 * val x = AtomicBool.new(false)
 * check(x.update(Ordering.SeqCst, Ordering.SeqCst, { x1 -> !x1 }) == false)
 * check(x.update(Ordering.SeqCst, Ordering.SeqCst, { x1 -> !x1 }) == true)
 * check(x.load(Ordering.SeqCst) == false)
 * ```
 */
public fun AtomicBool.update(setOrder: Ordering, fetchOrder: Ordering, f: (Boolean) -> Boolean): Boolean {
    var prev = this.load(fetchOrder)
    while (true) {
        run {
            val matchVal = this.compareExchangeWeak(prev, f(prev), setOrder, fetchOrder)
            if (matchVal.isSuccess) {
                val x = matchVal.getOrThrow()
                break
            } else {
                val nextPrev = matchVal.exceptionOrNull()!!
                prev = nextPrev
            }
        }
    }
}

/**
 * Creates a new `AtomicPtr`.
 *
 * # Examples
 *
 * ```kotlin
 * import std.sync.atomic.AtomicPtr
 *
 * val ptr = 5
 * val atomicPtr = AtomicPtr.new(ptr)
 * ```
 */
public fun <T> AtomicPtr.Companion.new(p: T?): AtomicPtr<T> {
    // SAFETY:
    // `Atomic<T>` is essentially a transparent wrapper around `T`.
    return transmute(p)
}

/**
 * Creates a new `AtomicPtr` from a pointer.
 *
 * # Examples
 *
 * ```kotlin
 * import std.sync.atomic.AtomicPtr
 *
 * // Get a pointer to an allocated value
 * val ptr: COpaquePointer? = Holder.intoRaw(null)
 * check(((ptr as Any?) as AtomicPtr<UByte>?).isAligned())
 * run {
 *     // Create an atomic view of the allocated value
 *     val atomic = AtomicPtr.fromPtr(ptr)
 *     // Use `atomic` for atomic operations, possibly share it with other threads
 *     atomic.store(NonNull.dangling(), atomic.Ordering.Relaxed)
 * }
 * // It's ok to non-atomically access the value behind `ptr`,
 * // since the reference to the atomic ended its scope in the block above
 * check(!(ptr == null))
 * // Deallocate the value
 * drop(Holder.fromRaw(ptr))
 * ```
 *
 * # Safety
 *
 * * `ptr` must be aligned to `alignOf<AtomicPtr<T>>()` (note that on some platforms this
 *   can be bigger than `alignOf< * T>()`).
 * * `ptr` must be [valid] for both reads and writes for the whole scope `a`.
 * * You must adhere to the [Memory model for atomic accesses]. In particular, it is not
 *   allowed to mix conflicting atomic and non-atomic accesses, or atomic accesses of different
 *   sizes, without synchronization.
 *
 * [Memory model for atomic accesses]: self#memory-model-for-atomic-accesses
 */
public fun <T> AtomicPtr.Companion.fromPtr(ptr: COpaquePointer?): AtomicPtr<T> {
    // SAFETY: guaranteed by the caller
    return ((ptr as Any?) as AtomicPtr<T>?)!!
}

/**
 * Creates a new `AtomicPtr` initialized with a null pointer.
 *
 * # Examples
 *
 * ```kotlin
 * import std.sync.atomic.AtomicPtr
 * import std.sync.atomic.Ordering
 *
 * @feature(atomicPtrNull)
 * public fun doctestEntry() {
 *     val atomicPtr = null
 *     check((atomicPtr.load(Ordering.Relaxed) == null))
 * }
 * ```
 */
public fun <T> AtomicPtr.Companion.nullVal(): AtomicPtr<T> {
    return AtomicPtr.new(null)
}

/**
 * Returns a mutable reference to the underlying pointer.
 *
 * This is safe because the mutable reference guarantees that no other threads are
 * concurrently accessing the atomic data.
 *
 * # Examples
 *
 * ```kotlin
 * import std.sync.atomic.AtomicPtr
 * import std.sync.atomic.Ordering
 *
 * var data = 10
 * var atomicPtr = AtomicPtr.new(data)
 * var otherData = 5
 * atomicPtr.getMut() = otherData
 * check(atomicPtr.load(Ordering.SeqCst) == 5)
 * ```
 */
public fun <T> AtomicPtr<T>.getMut(): T? {
    // SAFETY:
    // `Atomic<T>` is essentially a transparent wrapper around `T`.
    return this
}

/**
 * Gets atomic access to a pointer.
 *
 * **Note:** This function is only available on targets where `AtomicPtr<T>` has the same alignment as `* const T`
 *
 * # Examples
 *
 * ```kotlin
 * import std.sync.atomic.AtomicPtr
 * import std.sync.atomic.Ordering
 *
 * var data = 123
 * var somePtr = ((data as Any?) as Int?)
 * val a = AtomicPtr.fromMut(somePtr)
 * var otherData = 456
 * a.store(otherData, Ordering.Relaxed)
 * check(somePtr!! == 456)
 * ```
 */
public fun <T> AtomicPtr.Companion.fromMut(v: T?): AtomicPtr<T> {
    val unused = List(alignOf<AtomicPtr<Unit>>() - alignOf<COpaquePointer?>()) { Unit }
    // SAFETY:
    // - the mutable reference guarantees unique ownership.
    // - the alignment of `* T` and `Self` is the same on all platforms
    // supported by rust, as verified above.
    return (null)!!
}

/**
 * Gets non-atomic access to a `[AtomicPtr]` slice.
 *
 * This is safe because the mutable reference guarantees that no other threads are
 * concurrently accessing the atomic data.
 *
 * # Examples
 *
 * ```kotlin
 * import std.ptr.nullMut
 * import std.sync.atomic.AtomicPtr
 * import std.sync.atomic.Ordering
 *
 * var somePtrs = List(10) { AtomicPtr.new(null) }
 * val view: List<String?> = AtomicPtr.getMutSlice(somePtrs)
 * check(view == List(10) { null })
 * view.enumerate().forEach({ (i, ptr) -> ptr = Holder.intoRaw("iteration#$i") })
 * scope({ s ->
 *     for (ptr in somePtrs) {
 *         s.spawn({
 *             val ptr1 = ptr.load(Ordering.Relaxed)
 *             check(!(ptr1 == null))
 *             val name = Holder.fromRaw(ptr1)
 *             println("Hello, $name!")
 *         })
 *     }
 * })
 * ```
 */
public fun <T> AtomicPtr.Companion.getMutSlice(thisRef: List<AtomicPtr<T>>): List<T?> {
    // SAFETY: the mutable reference guarantees unique ownership.
    return (((((thisRef as Any?) as List<AtomicPtr<T>>?) as Any?) as List<T?>?))!!
}

/**
 * Gets atomic access to a slice of pointers.
 *
 * **Note:** This function is only available on targets where `AtomicPtr<T>` has the same alignment as `* const T`
 *
 * # Examples
 *
 * ```kotlin
 * import std.ptr.nullMut
 * import std.sync.atomic.AtomicPtr
 * import std.sync.atomic.Ordering
 *
 * var somePtrs = List(10) { null }
 * val a = AtomicPtr.fromMutSlice(somePtrs)
 * scope({ s ->
 *     for (i in 0 until a.len()) {
 *         s.spawn({
 *             val name = "thread$i"
 *             a[i].store(Holder.intoRaw(name), Ordering.Relaxed)
 *         })
 *     }
 * })
 * for (p in somePtrs) {
 *     check(!(p == null))
 *     val name = Holder.fromRaw(p)
 *     println("Hello, $name!")
 * }
 * ```
 */
public fun <T> AtomicPtr.Companion.fromMutSlice(v: List<T?>): List<AtomicPtr<T>> {
    // SAFETY:
    // - the mutable reference guarantees unique ownership.
    // - the alignment of `* T` and `Self` is the same on all platforms
    // supported by rust, as verified above.
    return (((((v as Any?) as List<T?>?) as Any?) as List<AtomicPtr<T>>?))!!
}

/**
 * Consumes the atomic and returns the contained value.
 *
 * This is safe because passing `self` by value guarantees that no other threads are
 * concurrently accessing the atomic data.
 *
 * # Examples
 *
 * ```kotlin
 * import std.sync.atomic.AtomicPtr
 *
 * var data = 5
 * val atomicPtr = AtomicPtr.new(data)
 * check(atomicPtr.intoInner() == 5)
 * ```
 */
public fun <T> AtomicPtr<T>.intoInner(): T? {
    // SAFETY:
    // `Atomic<T>` is essentially a transparent wrapper around `T`.
    return transmute(this)
}

// even without panics, this helps for Miri backtraces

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
 * # Examples
 *
 * ```kotlin
 * import std.sync.atomic.AtomicPtr
 * import std.sync.atomic.Ordering
 *
 * val ptr = 5
 * val somePtr = AtomicPtr.new(ptr)
 * val value = somePtr.load(Ordering.Relaxed)
 * ```
 */
public fun <T> AtomicPtr<T>.load(order: Ordering): T? {
    // SAFETY: data races are prevented by atomic intrinsics.
    return atomicLoad(this, order)
}

// even without panics, this helps for Miri backtraces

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
 * # Examples
 *
 * ```kotlin
 * import std.sync.atomic.AtomicPtr
 * import std.sync.atomic.Ordering
 *
 * val ptr = 5
 * val somePtr = AtomicPtr.new(ptr)
 * val otherPtr = 10
 * somePtr.store(otherPtr, Ordering.Relaxed)
 * ```
 */
public fun <T> AtomicPtr<T>.store(ptr: T?, order: Ordering) {
    // SAFETY: data races are prevented by atomic intrinsics.
    run {
        atomicStore(this, ptr, order)
    }
}

// even without panics, this helps for Miri backtraces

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
 * # Examples
 *
 * ```kotlin
 * import std.sync.atomic.AtomicPtr
 * import std.sync.atomic.Ordering
 *
 * val ptr = 5
 * val somePtr = AtomicPtr.new(ptr)
 * val otherPtr = 10
 * val value = somePtr.swap(otherPtr, Ordering.Relaxed)
 * ```
 */
public fun <T> AtomicPtr<T>.swap(ptr: T?, order: Ordering): T? {
    // SAFETY: data races are prevented by atomic intrinsics.
    return atomicSwap(this, ptr, order)
}

// even without panics, this helps for Miri backtraces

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
 * # Examples
 *
 * ```kotlin
 * import std.sync.atomic.AtomicPtr
 * import std.sync.atomic.Ordering
 *
 * val ptr = 5
 * val somePtr = AtomicPtr.new(ptr)
 * val otherPtr = 10
 * val value = somePtr.compareAndSwap(ptr, otherPtr, Ordering.Relaxed)
 * ```
 */
public fun <T> AtomicPtr<T>.compareAndSwap(current: T?, new: T?, order: Ordering): T? {
    return run {
        val matchVal = this.compareExchange(current, new, order, strongestFailureOrdering(order))
        if (matchVal.isSuccess) {
            val x = matchVal.getOrThrow()
            x
        } else {
            val x1 = matchVal.exceptionOrNull()!!
            x1
        }
    }
}

// even without panics, this helps for Miri backtraces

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
 * # Examples
 *
 * ```kotlin
 * import std.sync.atomic.AtomicPtr
 * import std.sync.atomic.Ordering
 *
 * val ptr = 5
 * val somePtr = AtomicPtr.new(ptr)
 * val otherPtr = 10
 * val value = somePtr.compareExchange(ptr, otherPtr, Ordering.SeqCst, Ordering.Relaxed)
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
 * [ABA Problem]: https://en.wikipedia.org/wiki/AbaProblem
 * [compare-and-swap operation]: https://en.wikipedia.org/wiki/Compare-and-swap
 */
public fun <T> AtomicPtr<T>.compareExchange(current: T?, new: T?, success: Ordering, failure: Ordering): Result<T?> {
    // SAFETY: data races are prevented by atomic intrinsics.
    return atomicCompareExchange(this, current, new, success, failure)
}

// even without panics, this helps for Miri backtraces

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
 * # Examples
 *
 * ```kotlin
 * import std.sync.atomic.AtomicPtr
 * import std.sync.atomic.Ordering
 *
 * val somePtr = AtomicPtr.new(5)
 * val new = 10
 * var old = somePtr.load(Ordering.Relaxed)
 * while (true) {
 *     run {
 *         val matchVal = somePtr.compareExchangeWeak(old, new, Ordering.SeqCst, Ordering.Relaxed)
 *         if (matchVal.isSuccess) {
 *             break
 *         } else {
 *             val x = matchVal.exceptionOrNull()!!
 *             old = x
 *         }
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
 * [ABA Problem]: https://en.wikipedia.org/wiki/AbaProblem
 * [compare-and-swap operation]: https://en.wikipedia.org/wiki/Compare-and-swap
 */
public fun <T> AtomicPtr<T>.compareExchangeWeak(current: T?, new: T?, success: Ordering, failure: Ordering): Result<T?> {
    // SAFETY: This intrinsic is unchecked because it operates on a raw pointer
    // but we know for sure that the pointer is valid (we just got it from
    // an `UnsafeCell` that we have by reference) and the atomic operation
    // itself allows us to safely mutate the `UnsafeCell` contents.
    return atomicCompareExchangeWeak(this, current, new, success, failure)
}

// even without panics, this helps for Miri backtraces

/**
 * An alias for [AtomicPtr.tryUpdate].
 */
public fun <T> AtomicPtr<T>.fetchUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (T?) -> T?): Result<T?> {
    return this.tryUpdate(setOrder, fetchOrder, f)
}

// even without panics, this helps for Miri backtraces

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
 * # Examples
 *
 * ```kotlin
 * import std.sync.atomic.AtomicPtr
 * import std.sync.atomic.Ordering
 *
 * val ptr: COpaquePointer? = 5
 * val somePtr = AtomicPtr.new(ptr)
 * val new: COpaquePointer? = 10
 * check(somePtr.tryUpdate(Ordering.SeqCst, Ordering.SeqCst, { null }) == Result.failure(ptr))
 * val result = somePtr.tryUpdate(Ordering.SeqCst, Ordering.SeqCst, { x ->
 *     if (x == ptr) {
 *         new
 *     } else {
 *         null
 *     }
 * })
 * check(result == Result.success(ptr))
 * check(somePtr.load(Ordering.SeqCst) == new)
 * ```
 */
public fun <T> AtomicPtr<T>.tryUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (T?) -> T?): Result<T?> {
    var prev = this.load(fetchOrder)
    while (true) {
        val matchVal = f(prev)
        if (matchVal == null) break
        val next = matchVal
        when (val matchVal1 = this.compareExchangeWeak(prev, next, setOrder, fetchOrder)) {
            is Ok -> {
                val x = matchVal1
                return x
            }
            is Err -> {
                val (nextPrev) = matchVal1
                prev = nextPrev
            }
        }
    }
    return Result.failure(prev)
}

// even without panics, this helps for Miri backtraces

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
 * # Examples
 *
 * ```kotlin
 * import std.sync.atomic.AtomicPtr
 * import std.sync.atomic.Ordering
 *
 * val ptr: COpaquePointer? = 5
 * val somePtr = AtomicPtr.new(ptr)
 * val new: COpaquePointer? = 10
 * val result = somePtr.update(Ordering.SeqCst, Ordering.SeqCst, { new })
 * check(result == ptr)
 * check(somePtr.load(Ordering.SeqCst) == new)
 * ```
 */
public fun <T> AtomicPtr<T>.update(setOrder: Ordering, fetchOrder: Ordering, f: (T?) -> T?): T? {
    var prev = this.load(fetchOrder)
    while (true) {
        run {
            val matchVal = this.compareExchangeWeak(prev, f(prev), setOrder, fetchOrder)
            if (matchVal.isSuccess) {
                val x = matchVal.getOrThrow()
                break
            } else {
                val nextPrev = matchVal.exceptionOrNull()!!
                prev = nextPrev
            }
        }
    }
}

// even without panics, this helps for Miri backtraces

/**
 * Offsets the pointer's address by adding `val` (in units of `T`),
 * returning the previous pointer.
 *
 * This is equivalent to using [wrappingAdd] to atomically perform the
 * equivalent of `ptr = ptr.wrappingAdd(val);`.
 *
 * This method operates in units of `T`, which means that it cannot be used
 * to offset the pointer by an amount which is not a multiple of
 * `sizeOf<T>()`. This can sometimes be inconvenient, as you may want to
 * work with a deliberately misaligned pointer. In such cases, you may use
 * the [`fetchByteAdd`](Self::fetchByteAdd) method instead.
 *
 * `fetchPtrAdd` takes an [Ordering] argument which describes the
 * memory ordering of this operation. All ordering modes are possible. Note
 * that using [Acquire] makes the store part of this operation
 * [Relaxed], and using [Release] makes the load part [Relaxed].
 *
 * **Note**: This method is only available on platforms that support atomic
 * operations on [AtomicPtr].
 *
 * [wrappingAdd]: pointer::wrappingAdd
 *
 * # Examples
 *
 * ```kotlin
 * import core.sync.atomic.AtomicPtr
 * import core.sync.atomic.Ordering
 *
 * val atom = AtomicPtr.new(null)
 * check(atom.fetchPtrAdd(1, Ordering.Relaxed).addr() == 0)
 * // Note: units of `sizeOf<Long>()`.
 * check(atom.load(Ordering.Relaxed).addr() == 8)
 * ```
 */
public fun <T> AtomicPtr<T>.fetchPtrAdd(value: Int, order: Ordering): T? {
    return this.fetchByteAdd((value * sizeOf<T>().toInt()), order)
}

// even without panics, this helps for Miri backtraces

/**
 * Offsets the pointer's address by subtracting `val` (in units of `T`),
 * returning the previous pointer.
 *
 * This is equivalent to using [wrappingSub] to atomically perform the
 * equivalent of `ptr = ptr.wrappingSub(val);`.
 *
 * This method operates in units of `T`, which means that it cannot be used
 * to offset the pointer by an amount which is not a multiple of
 * `sizeOf<T>()`. This can sometimes be inconvenient, as you may want to
 * work with a deliberately misaligned pointer. In such cases, you may use
 * the [`fetchByteSub`](Self::fetchByteSub) method instead.
 *
 * `fetchPtrSub` takes an [Ordering] argument which describes the memory
 * ordering of this operation. All ordering modes are possible. Note that
 * using [Acquire] makes the store part of this operation [Relaxed],
 * and using [Release] makes the load part [Relaxed].
 *
 * **Note**: This method is only available on platforms that support atomic
 * operations on [AtomicPtr].
 *
 * [wrappingSub]: pointer::wrappingSub
 *
 * # Examples
 *
 * ```kotlin
 * import core.sync.atomic.AtomicPtr
 * import core.sync.atomic.Ordering
 *
 * val array = listOf(1, 2)
 * val atom = AtomicPtr.new(((array.wrappingAdd(1) as Any?) as COpaquePointer?))
 * check(eq(atom.fetchPtrSub(1, Ordering.Relaxed), array[1]))
 * check(eq(atom.load(Ordering.Relaxed), array[0]))
 * ```
 */
public fun <T> AtomicPtr<T>.fetchPtrSub(value: Int, order: Ordering): T? {
    return this.fetchByteSub((value * sizeOf<T>().toInt()), order)
}

// even without panics, this helps for Miri backtraces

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
 * [wrappingByteAdd]: pointer::wrappingByteAdd
 *
 * # Examples
 *
 * ```kotlin
 * import core.sync.atomic.AtomicPtr
 * import core.sync.atomic.Ordering
 *
 * val atom = AtomicPtr.new(null)
 * check(atom.fetchByteAdd(1, Ordering.Relaxed).addr() == 0)
 * // Note: in units of bytes, not `sizeOf<Long>()`.
 * check(atom.load(Ordering.Relaxed).addr() == 1)
 * ```
 */
public fun <T> AtomicPtr<T>.fetchByteAdd(value: Int, order: Ordering): T? {
    // SAFETY: data races are prevented by atomic intrinsics.
    return ((atomicAdd(this, value, order) as Any?) as T?)
}

// even without panics, this helps for Miri backtraces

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
 * [wrappingByteSub]: pointer::wrappingByteSub
 *
 * # Examples
 *
 * ```kotlin
 * import core.sync.atomic.AtomicPtr
 * import core.sync.atomic.Ordering
 *
 * var arr = listOf(0L, 1)
 * val atom = AtomicPtr.new(arr[1])
 * check(atom.fetchByteSub(8, Ordering.Relaxed).addr() == (arr[1]).addr())
 * check(atom.load(Ordering.Relaxed).addr() == (arr[0]).addr())
 * ```
 */
public fun <T> AtomicPtr<T>.fetchByteSub(value: Int, order: Ordering): T? {
    // SAFETY: data races are prevented by atomic intrinsics.
    return ((atomicSub(this, value, order) as Any?) as T?)
}

// even without panics, this helps for Miri backtraces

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
 * experiment, see the [module documentation for `ptr`][crate::ptr] for
 * details.
 *
 * [mapAddr]: pointer::mapAddr
 *
 * # Examples
 *
 * ```kotlin
 * import core.sync.atomic.AtomicPtr
 * import core.sync.atomic.Ordering
 *
 * val pointer = ((3L as Any?) as Long?)
 * val atom = AtomicPtr.new(pointer)
 * // Tag the bottom bit of the pointer.
 * check(atom.fetchOr(1, Ordering.Relaxed).addr() and 1 == 0)
 * // Extract and untag.
 * val tagged = atom.load(Ordering.Relaxed)
 * check(tagged.addr() and 1 == 1)
 * check(tagged.mapAddr({ p -> p and 1.inv() }) == pointer)
 * ```
 */
public fun <T> AtomicPtr<T>.fetchOr(value: Int, order: Ordering): T? {
    // SAFETY: data races are prevented by atomic intrinsics.
    return ((atomicOr(this, value, order) as Any?) as T?)
}

// even without panics, this helps for Miri backtraces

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
 * experiment, see the [module documentation for `ptr`][crate::ptr] for
 * details.
 *
 * [mapAddr]: pointer::mapAddr
 *
 * # Examples
 *
 * ```kotlin
 * import core.sync.atomic.AtomicPtr
 * import core.sync.atomic.Ordering
 *
 * val pointer = ((3L as Any?) as Long?)
 * // A tagged pointer
 * val atom = AtomicPtr.new(pointer.mapAddr({ a -> a or 1 }))
 * check(atom.fetchOr(1, Ordering.Relaxed).addr() and 1 == 1)
 * // Untag, and extract the previously tagged pointer.
 * val untagged = atom.fetchAnd(1.inv(), Ordering.Relaxed).mapAddr({ a -> a and 1.inv() })
 * check(untagged == pointer)
 * ```
 */
public fun <T> AtomicPtr<T>.fetchAnd(value: Int, order: Ordering): T? {
    // SAFETY: data races are prevented by atomic intrinsics.
    return ((atomicAnd(this, value, order) as Any?) as T?)
}

// even without panics, this helps for Miri backtraces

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
 * experiment, see the [module documentation for `ptr`][crate::ptr] for
 * details.
 *
 * [mapAddr]: pointer::mapAddr
 *
 * # Examples
 *
 * ```kotlin
 * import core.sync.atomic.AtomicPtr
 * import core.sync.atomic.Ordering
 *
 * val pointer = ((3L as Any?) as Long?)
 * val atom = AtomicPtr.new(pointer)
 * // Toggle a tag bit on the pointer.
 * atom.fetchXor(1, Ordering.Relaxed)
 * check(atom.load(Ordering.Relaxed).addr() and 1 == 1)
 * ```
 */
public fun <T> AtomicPtr<T>.fetchXor(value: Int, order: Ordering): T? {
    // SAFETY: data races are prevented by atomic intrinsics.
    return ((atomicXor(this, value, order) as Any?) as T?)
}

/**
 * Returns a mutable pointer to the underlying pointer.
 *
 * Doing non-atomic reads and writes on the resulting pointer can be a data race.
 * This method is mostly useful for FFI, where the function signature may use
 * `* * T` instead of `AtomicPtr<T>`.
 *
 * Returning an `*` pointer from a shared reference to this atomic is safe because the
 * atomic types work with interior mutability. All modifications of an atomic change the value
 * through a shared reference, and can do so safely as long as they use atomic operations. Any
 * use of the returned raw pointer requires an `unchecked` block and still has to uphold the
 * requirements of the [memory model].
 *
 * # Examples
 *
 * ```kotlin
 * import std.sync.atomic.AtomicPtr
 *
 * fun myAtomicOp(arg: COpaquePointer?) {}
 * var value = 17
 * val atomic = AtomicPtr.new(value)
 * // SAFETY: Safe as long as `myAtomicOp` is atomic.
 * run {
 *     myAtomicOp(atomic)
 * }
 * ```
 *
 * [memory model]: self#memory-model-for-atomic-accesses
 */
public fun <T> AtomicPtr<T>.asPtr(): COpaquePointer? {
    return COpaquePointer((this.v.get()).hashCode().toLong())
}

/**
 * Converts a `Boolean` into an `AtomicBool`.
 *
 * # Examples
 *
 * ```kotlin
 * import std.sync.atomic.AtomicBool
 *
 * val atomicBool = AtomicBool.from(true)
 * check("$atomicBool" == "true")
 * ```
 */
public fun fromAtomicBool(b: Boolean): AtomicBool {
    return AtomicBool.new(b)
}

/**
 * Converts a `* T` into an `AtomicPtr<T>`.
 */
public fun <T> fromAtomicPtrT(p: COpaquePointer?): AtomicPtr<T> {
    return AtomicPtr.new(p)
}

/**
 * An integer type which can be safely shared between threads.
 *
 * This type has the same
 * as the underlying integer type, [`
 * i8
 * `].
 *
 * For more about the differences between atomic types and
 * non-atomic types as well as information about the portability of
 * this type, please see the [module-level documentation].
 *
 * **Note:** This type is only available on platforms that support
 * atomic loads and stores of [`
 * i8
 * `].
 */
public typealias AtomicI8 = Atomic<Byte>

public fun defaultAtomicI8(): AtomicI8 {
    return AtomicI8.new(Default.default())
}

public fun fromAtomicI8(v: Byte): AtomicI8 {
    return AtomicI8.new(v)
}

public fun AtomicI8.fmt(f: StringBuilder) {
    fmt.Debug.fmt(this.load(Ordering.Relaxed), f)
}

/**
 * Creates a new atomic integer.
 *
 * # Examples
 *
 * ```kotlin
 */
public fun AtomicI8.Companion.new(v: Byte): AtomicI8 {
    return transmute(v)
}

/**
 * Creates a new reference to an atomic integer from a pointer.
 *
 * # Examples
 *
 * // Get a pointer to an allocated value
 *
 * {
 *     // Create an atomic view of the allocated value
 *
 *     // Use `atomic` for atomic operations, possibly share it with other threads
 *     atomic.store(1, atomic::Ordering::Relaxed);
 * }
 *
 * // It's ok to non-atomically access the value behind `ptr`,
 * // since the reference to the atomic ended its scope in the block above
 * assertEq(unchecked { *ptr }, 1);
 *
 * // Deallocate the value
 * unchecked { drop(Holder::fromRaw(ptr)) }
 * ```kotlin
 *
 * * `ptr` must be aligned to
 * * `ptr` must be [valid] for both reads and writes for the whole scope `a`.
 * * You must adhere to the[Memory model for atomic accesses].In particular, it is not
 * allowed to mix conflicting atomic and non - atomic accesses, or atomic accesses of different
 * sizes, without synchronization.
 *
 * [valid]: ptr # safety
 * [Memory model for atomic accesses]: self # memory - model - for - atomic - accesses
 * ```
 */
public fun AtomicI8.Companion.fromPtr(ptr: COpaquePointer?): AtomicI8 {
    return ((ptr as Any?) as AtomicI8?)!!
}

/**
 * Returns a mutable reference to the underlying integer.
 *
 * This is safe because the mutable reference guarantees that no other threads are
 * concurrently accessing the atomic data.
 *
 * # Examples
 *
 * assertEq(*someVar.getMut(), 10);
 * *someVar.getMut() = 5;
 * assertEq(someVar.load(Ordering::SeqCst), 5);
 * ```kotlin
 */
public fun AtomicI8.getMut(): Byte {
    return this!!
}

/**
 * # Examples
 *
 * let mut someInt = 123;
 * a.store(100, Ordering::Relaxed);
 * assertEq(someInt, 100);
 * ```kotlin
 * ```
 */
public fun AtomicI8.Companion.fromMut(v: Byte): AtomicI8 {
    val unused = List(alignOf<AtomicI8>() - alignOf<Byte>()) { Unit }
    return (null)!!
}

/**
 * This is safe because the mutable reference guarantees that no other threads are
 * concurrently accessing the atomic data.
 *
 * # Examples
 *
 * assertEq(view, [0; 10]);
 * view
 *     .iterMut()
 *     .enumerate()
 *     .forEach(|(idx, int)| *int = idx as _);
 *
 * std::thread::scope(|s| {
 *     someInts
 *         .iter()
 *         .enumerate()
 *         .forEach(|(idx, int)| {
 *             s.spawn(move || assertEq(int.load(Ordering::Relaxed), idx as _));
 *         })
 * });
 * ```kotlin
 */
public fun AtomicI8.Companion.getMutSlice(thisRef: List<AtomicI8>): List<Byte> {
    return (((((thisRef as Any?) as List<AtomicI8>?) as Any?) as List<Byte>?))!!
}

/**
 * # Examples
 *
 * let mut someInts = [0; 10];
 * std::thread::scope(|s| {
 *     for i in 0..a.len() {
 *         s.spawn(move || a[i].store(i as _, Ordering::Relaxed));
 *     }
 * });
 * for (i, n) in someInts.intoIter().enumerate() {
 *     assertEq(i, n as Int);
 * }
 * ```kotlin
 */
public fun AtomicI8.Companion.fromMutSlice(v: List<Byte>): List<AtomicI8> {
    val unused = List(alignOf<AtomicI8>() - alignOf<Byte>()) { Unit }
    return (((((v as Any?) as List<Byte>?) as Any?) as List<AtomicI8>?))!!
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
public fun AtomicI8.intoInner(): Byte {
    return transmute(this)
}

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
public fun AtomicI8.load(order: Ordering): Byte {
    return atomicLoad(this, order)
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
public fun AtomicI8.store(value: Byte, order: Ordering) {
    run {
        atomicStore(this, value, order)
    }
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
public fun AtomicI8.swap(value: Byte, order: Ordering): Byte {
    return atomicSwap(this, value, order)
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
public fun AtomicI8.compareAndSwap(current: Byte, new: Byte, order: Ordering): Byte {
    return run {
        val matchVal = this.compareExchange(current, new, order, strongestFailureOrdering(order))
        if (matchVal.isSuccess) {
            val x = matchVal.getOrThrow()
            x
        } else {
            val x1 = matchVal.exceptionOrNull()!!
            x1
        }
    }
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
public fun AtomicI8.compareExchange(current: Byte, new: Byte, success: Ordering, failure: Ordering): Result<Byte> {
    return atomicCompareExchange(this, current, new, success, failure)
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
public fun AtomicI8.compareExchangeWeak(current: Byte, new: Byte, success: Ordering, failure: Ordering): Result<Byte> {
    return atomicCompareExchangeWeak(this, current, new, success, failure)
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
public fun AtomicI8.fetchAdd(value: Byte, order: Ordering): Byte {
    return atomicAdd(this, value, order)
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
public fun AtomicI8.fetchSub(value: Byte, order: Ordering): Byte {
    return atomicSub(this, value, order)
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
public fun AtomicI8.fetchAnd(value: Byte, order: Ordering): Byte {
    return atomicAnd(this, value, order)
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
public fun AtomicI8.fetchNand(value: Byte, order: Ordering): Byte {
    return atomicNand(this, value, order)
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
public fun AtomicI8.fetchOr(value: Byte, order: Ordering): Byte {
    return atomicOr(this, value, order)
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
public fun AtomicI8.fetchXor(value: Byte, order: Ordering): Byte {
    return atomicXor(this, value, order)
}

/**
 * An alias for
 * .
 */
public fun AtomicI8.fetchUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (Byte) -> Byte?): Result<Byte> {
    return this.tryUpdate(setOrder, fetchOrder, f)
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
public fun AtomicI8.tryUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (Byte) -> Byte?): Result<Byte> {
    var prev = this.load(fetchOrder)
    while (true) {
        val matchVal = f(prev)
        if (matchVal == null) break
        val next = matchVal
        when (val matchVal1 = this.compareExchangeWeak(prev, next, setOrder, fetchOrder)) {
            is Ok -> {
                val x = matchVal1
                return x
            }
            is Err -> {
                val (nextPrev) = matchVal1
                prev = nextPrev
            }
        }
    }
    return Result.failure(prev)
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
public fun AtomicI8.update(setOrder: Ordering, fetchOrder: Ordering, f: (Byte) -> Byte): Byte {
    var prev = this.load(fetchOrder)
    while (true) {
        run {
            val matchVal = this.compareExchangeWeak(prev, f(prev), setOrder, fetchOrder)
            if (matchVal.isSuccess) {
                val x = matchVal.getOrThrow()
                break
            } else {
                val nextPrev = matchVal.exceptionOrNull()!!
                prev = nextPrev
            }
        }
    }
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
public fun AtomicI8.fetchMax(value: Byte, order: Ordering): Byte {
    return atomicMax(this, value, order)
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
public fun AtomicI8.fetchMin(value: Byte, order: Ordering): Byte {
    return atomicMin(this, value, order)
}

/**
 * Returns a mutable pointer to the underlying integer.
 *
 * Doing non-atomic reads and writes on the resulting integer can be a data race.
 * This method is mostly useful for FFI, where the function signature may use
 *
 * Returning an `*` pointer from a shared reference to this atomic is safe because the
 * atomic types work with interior mutability. All modifications of an atomic change the value
 * through a shared reference, and can do so safely as long as they use atomic operations. Any
 * use of the returned raw pointer requires an `unchecked` block and still has to uphold the
 * requirements of the [memory model].
 *
 * # Examples
 *
 * ```kotlin
 * // SAFETY: Safe as long as `myAtomicOp` is atomic.
 * run {
 *     myAtomicOp(atomic)
 * }
 * ```
 *
 * [memory model]: self#memory-model-for-atomic-accesses
 */
public fun AtomicI8.asPtr(): COpaquePointer? {
    return COpaquePointer((this.v.get()).hashCode().toLong())
}

/**
 * An integer type which can be safely shared between threads.
 *
 * This type has the same
 * as the underlying integer type, [`
 * u8
 * `].
 *
 * For more about the differences between atomic types and
 * non-atomic types as well as information about the portability of
 * this type, please see the [module-level documentation].
 *
 * **Note:** This type is only available on platforms that support
 * atomic loads and stores of [`
 * u8
 * `].
 */
public typealias AtomicU8 = Atomic<UByte>

public fun defaultAtomicU8(): AtomicU8 {
    return AtomicU8.new(Default.default())
}

public fun fromAtomicU8(v: UByte): AtomicU8 {
    return AtomicU8.new(v)
}

public fun AtomicU8.fmt(f: StringBuilder) {
    fmt.Debug.fmt(this.load(Ordering.Relaxed), f)
}

/**
 * Creates a new atomic integer.
 *
 * # Examples
 *
 * ```kotlin
 */
public fun AtomicU8.Companion.new(v: UByte): AtomicU8 {
    return transmute(v)
}

/**
 * Creates a new reference to an atomic integer from a pointer.
 *
 * # Examples
 *
 * // Get a pointer to an allocated value
 *
 * {
 *     // Create an atomic view of the allocated value
 *
 *     // Use `atomic` for atomic operations, possibly share it with other threads
 *     atomic.store(1, atomic::Ordering::Relaxed);
 * }
 *
 * // It's ok to non-atomically access the value behind `ptr`,
 * // since the reference to the atomic ended its scope in the block above
 * assertEq(unchecked { *ptr }, 1);
 *
 * // Deallocate the value
 * unchecked { drop(Holder::fromRaw(ptr)) }
 * ```kotlin
 *
 * * `ptr` must be aligned to
 * * `ptr` must be [valid] for both reads and writes for the whole scope `a`.
 * * You must adhere to the[Memory model for atomic accesses].In particular, it is not
 * allowed to mix conflicting atomic and non - atomic accesses, or atomic accesses of different
 * sizes, without synchronization.
 *
 * [valid]: ptr # safety
 * [Memory model for atomic accesses]: self # memory - model - for - atomic - accesses
 * ```
 */
public fun AtomicU8.Companion.fromPtr(ptr: COpaquePointer?): AtomicU8 {
    return ((ptr as Any?) as AtomicU8?)!!
}

/**
 * Returns a mutable reference to the underlying integer.
 *
 * This is safe because the mutable reference guarantees that no other threads are
 * concurrently accessing the atomic data.
 *
 * # Examples
 *
 * assertEq(*someVar.getMut(), 10);
 * *someVar.getMut() = 5;
 * assertEq(someVar.load(Ordering::SeqCst), 5);
 * ```kotlin
 */
public fun AtomicU8.getMut(): UByte {
    return this!!
}

/**
 * # Examples
 *
 * let mut someInt = 123;
 * a.store(100, Ordering::Relaxed);
 * assertEq(someInt, 100);
 * ```kotlin
 * ```
 */
public fun AtomicU8.Companion.fromMut(v: UByte): AtomicU8 {
    val unused = List(alignOf<AtomicU8>() - alignOf<UByte>()) { Unit }
    return (null)!!
}

/**
 * This is safe because the mutable reference guarantees that no other threads are
 * concurrently accessing the atomic data.
 *
 * # Examples
 *
 * assertEq(view, [0; 10]);
 * view
 *     .iterMut()
 *     .enumerate()
 *     .forEach(|(idx, int)| *int = idx as _);
 *
 * std::thread::scope(|s| {
 *     someInts
 *         .iter()
 *         .enumerate()
 *         .forEach(|(idx, int)| {
 *             s.spawn(move || assertEq(int.load(Ordering::Relaxed), idx as _));
 *         })
 * });
 * ```kotlin
 */
public fun AtomicU8.Companion.getMutSlice(thisRef: List<AtomicU8>): List<UByte> {
    return (((((thisRef as Any?) as List<AtomicU8>?) as Any?) as List<UByte>?))!!
}

/**
 * # Examples
 *
 * let mut someInts = [0; 10];
 * std::thread::scope(|s| {
 *     for i in 0..a.len() {
 *         s.spawn(move || a[i].store(i as _, Ordering::Relaxed));
 *     }
 * });
 * for (i, n) in someInts.intoIter().enumerate() {
 *     assertEq(i, n as Int);
 * }
 * ```kotlin
 */
public fun AtomicU8.Companion.fromMutSlice(v: List<UByte>): List<AtomicU8> {
    val unused = List(alignOf<AtomicU8>() - alignOf<UByte>()) { Unit }
    return (((((v as Any?) as List<UByte>?) as Any?) as List<AtomicU8>?))!!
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
public fun AtomicU8.intoInner(): UByte {
    return transmute(this)
}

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
public fun AtomicU8.load(order: Ordering): UByte {
    return atomicLoad(this, order)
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
public fun AtomicU8.store(value: UByte, order: Ordering) {
    run {
        atomicStore(this, value, order)
    }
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
public fun AtomicU8.swap(value: UByte, order: Ordering): UByte {
    return atomicSwap(this, value, order)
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
public fun AtomicU8.compareAndSwap(current: UByte, new: UByte, order: Ordering): UByte {
    return run {
        val matchVal = this.compareExchange(current, new, order, strongestFailureOrdering(order))
        if (matchVal.isSuccess) {
            val x = matchVal.getOrThrow()
            x
        } else {
            val x1 = matchVal.exceptionOrNull()!!
            x1
        }
    }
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
public fun AtomicU8.compareExchange(current: UByte, new: UByte, success: Ordering, failure: Ordering): Result<UByte> {
    return atomicCompareExchange(this, current, new, success, failure)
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
public fun AtomicU8.compareExchangeWeak(current: UByte, new: UByte, success: Ordering, failure: Ordering): Result<UByte> {
    return atomicCompareExchangeWeak(this, current, new, success, failure)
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
public fun AtomicU8.fetchAdd(value: UByte, order: Ordering): UByte {
    return atomicAdd(this, value, order)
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
public fun AtomicU8.fetchSub(value: UByte, order: Ordering): UByte {
    return atomicSub(this, value, order)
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
public fun AtomicU8.fetchAnd(value: UByte, order: Ordering): UByte {
    return atomicAnd(this, value, order)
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
public fun AtomicU8.fetchNand(value: UByte, order: Ordering): UByte {
    return atomicNand(this, value, order)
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
public fun AtomicU8.fetchOr(value: UByte, order: Ordering): UByte {
    return atomicOr(this, value, order)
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
public fun AtomicU8.fetchXor(value: UByte, order: Ordering): UByte {
    return atomicXor(this, value, order)
}

/**
 * An alias for
 * .
 */
public fun AtomicU8.fetchUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (UByte) -> UByte?): Result<UByte> {
    return this.tryUpdate(setOrder, fetchOrder, f)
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
public fun AtomicU8.tryUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (UByte) -> UByte?): Result<UByte> {
    var prev = this.load(fetchOrder)
    while (true) {
        val matchVal = f(prev)
        if (matchVal == null) break
        val next = matchVal
        when (val matchVal1 = this.compareExchangeWeak(prev, next, setOrder, fetchOrder)) {
            is Ok -> {
                val x = matchVal1
                return x
            }
            is Err -> {
                val (nextPrev) = matchVal1
                prev = nextPrev
            }
        }
    }
    return Result.failure(prev)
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
public fun AtomicU8.update(setOrder: Ordering, fetchOrder: Ordering, f: (UByte) -> UByte): UByte {
    var prev = this.load(fetchOrder)
    while (true) {
        run {
            val matchVal = this.compareExchangeWeak(prev, f(prev), setOrder, fetchOrder)
            if (matchVal.isSuccess) {
                val x = matchVal.getOrThrow()
                break
            } else {
                val nextPrev = matchVal.exceptionOrNull()!!
                prev = nextPrev
            }
        }
    }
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
public fun AtomicU8.fetchMax(value: UByte, order: Ordering): UByte {
    return atomicUmax(this, value, order)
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
public fun AtomicU8.fetchMin(value: UByte, order: Ordering): UByte {
    return atomicUmin(this, value, order)
}

/**
 * Returns a mutable pointer to the underlying integer.
 *
 * Doing non-atomic reads and writes on the resulting integer can be a data race.
 * This method is mostly useful for FFI, where the function signature may use
 *
 * Returning an `*` pointer from a shared reference to this atomic is safe because the
 * atomic types work with interior mutability. All modifications of an atomic change the value
 * through a shared reference, and can do so safely as long as they use atomic operations. Any
 * use of the returned raw pointer requires an `unchecked` block and still has to uphold the
 * requirements of the [memory model].
 *
 * # Examples
 *
 * ```kotlin
 * // SAFETY: Safe as long as `myAtomicOp` is atomic.
 * run {
 *     myAtomicOp(atomic)
 * }
 * ```
 *
 * [memory model]: self#memory-model-for-atomic-accesses
 */
public fun AtomicU8.asPtr(): COpaquePointer? {
    return COpaquePointer((this.v.get()).hashCode().toLong())
}

/**
 * An integer type which can be safely shared between threads.
 *
 * This type has the same
 * as the underlying integer type, [`
 * i16
 * `].
 *
 * For more about the differences between atomic types and
 * non-atomic types as well as information about the portability of
 * this type, please see the [module-level documentation].
 *
 * **Note:** This type is only available on platforms that support
 * atomic loads and stores of [`
 * i16
 * `].
 */
public typealias AtomicI16 = Atomic<Short>

public fun defaultAtomicI16(): AtomicI16 {
    return AtomicI16.new(Default.default())
}

public fun fromAtomicI16(v: Short): AtomicI16 {
    return AtomicI16.new(v)
}

public fun AtomicI16.fmt(f: StringBuilder) {
    fmt.Debug.fmt(this.load(Ordering.Relaxed), f)
}

/**
 * Creates a new atomic integer.
 *
 * # Examples
 *
 * ```kotlin
 */
public fun AtomicI16.Companion.new(v: Short): AtomicI16 {
    return transmute(v)
}

/**
 * Creates a new reference to an atomic integer from a pointer.
 *
 * # Examples
 *
 * // Get a pointer to an allocated value
 *
 * {
 *     // Create an atomic view of the allocated value
 *
 *     // Use `atomic` for atomic operations, possibly share it with other threads
 *     atomic.store(1, atomic::Ordering::Relaxed);
 * }
 *
 * // It's ok to non-atomically access the value behind `ptr`,
 * // since the reference to the atomic ended its scope in the block above
 * assertEq(unchecked { *ptr }, 1);
 *
 * // Deallocate the value
 * unchecked { drop(Holder::fromRaw(ptr)) }
 * ```kotlin
 *
 * * `ptr` must be aligned to
 * * `ptr` must be [valid] for both reads and writes for the whole scope `a`.
 * * You must adhere to the[Memory model for atomic accesses].In particular, it is not
 * allowed to mix conflicting atomic and non - atomic accesses, or atomic accesses of different
 * sizes, without synchronization.
 *
 * [valid]: ptr # safety
 * [Memory model for atomic accesses]: self # memory - model - for - atomic - accesses
 * ```
 */
public fun AtomicI16.Companion.fromPtr(ptr: Short?): AtomicI16 {
    return ((ptr as Any?) as AtomicI16?)!!
}

/**
 * Returns a mutable reference to the underlying integer.
 *
 * This is safe because the mutable reference guarantees that no other threads are
 * concurrently accessing the atomic data.
 *
 * # Examples
 *
 * assertEq(*someVar.getMut(), 10);
 * *someVar.getMut() = 5;
 * assertEq(someVar.load(Ordering::SeqCst), 5);
 * ```kotlin
 */
public fun AtomicI16.getMut(): Short {
    return this!!
}

/**
 * # Examples
 *
 * let mut someInt = 123;
 * a.store(100, Ordering::Relaxed);
 * assertEq(someInt, 100);
 * ```kotlin
 * ```
 */
public fun AtomicI16.Companion.fromMut(v: Short): AtomicI16 {
    val unused = List(alignOf<AtomicI16>() - alignOf<Short>()) { Unit }
    return (null)!!
}

/**
 * This is safe because the mutable reference guarantees that no other threads are
 * concurrently accessing the atomic data.
 *
 * # Examples
 *
 * assertEq(view, [0; 10]);
 * view
 *     .iterMut()
 *     .enumerate()
 *     .forEach(|(idx, int)| *int = idx as _);
 *
 * std::thread::scope(|s| {
 *     someInts
 *         .iter()
 *         .enumerate()
 *         .forEach(|(idx, int)| {
 *             s.spawn(move || assertEq(int.load(Ordering::Relaxed), idx as _));
 *         })
 * });
 * ```kotlin
 */
public fun AtomicI16.Companion.getMutSlice(thisRef: List<AtomicI16>): List<Short> {
    return (((((thisRef as Any?) as List<AtomicI16>?) as Any?) as List<Short>?))!!
}

/**
 * # Examples
 *
 * let mut someInts = [0; 10];
 * std::thread::scope(|s| {
 *     for i in 0..a.len() {
 *         s.spawn(move || a[i].store(i as _, Ordering::Relaxed));
 *     }
 * });
 * for (i, n) in someInts.intoIter().enumerate() {
 *     assertEq(i, n as Int);
 * }
 * ```kotlin
 */
public fun AtomicI16.Companion.fromMutSlice(v: List<Short>): List<AtomicI16> {
    val unused = List(alignOf<AtomicI16>() - alignOf<Short>()) { Unit }
    return (((((v as Any?) as List<Short>?) as Any?) as List<AtomicI16>?))!!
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
public fun AtomicI16.intoInner(): Short {
    return transmute(this)
}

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
public fun AtomicI16.load(order: Ordering): Short {
    return atomicLoad(this, order)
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
public fun AtomicI16.store(value: Short, order: Ordering) {
    run {
        atomicStore(this, value, order)
    }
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
public fun AtomicI16.swap(value: Short, order: Ordering): Short {
    return atomicSwap(this, value, order)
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
public fun AtomicI16.compareAndSwap(current: Short, new: Short, order: Ordering): Short {
    return run {
        val matchVal = this.compareExchange(current, new, order, strongestFailureOrdering(order))
        if (matchVal.isSuccess) {
            val x = matchVal.getOrThrow()
            x
        } else {
            val x1 = matchVal.exceptionOrNull()!!
            x1
        }
    }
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
public fun AtomicI16.compareExchange(current: Short, new: Short, success: Ordering, failure: Ordering): Result<Short> {
    return atomicCompareExchange(this, current, new, success, failure)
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
public fun AtomicI16.compareExchangeWeak(current: Short, new: Short, success: Ordering, failure: Ordering): Result<Short> {
    return atomicCompareExchangeWeak(this, current, new, success, failure)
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
public fun AtomicI16.fetchAdd(value: Short, order: Ordering): Short {
    return atomicAdd(this, value, order)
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
public fun AtomicI16.fetchSub(value: Short, order: Ordering): Short {
    return atomicSub(this, value, order)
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
public fun AtomicI16.fetchAnd(value: Short, order: Ordering): Short {
    return atomicAnd(this, value, order)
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
public fun AtomicI16.fetchNand(value: Short, order: Ordering): Short {
    return atomicNand(this, value, order)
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
public fun AtomicI16.fetchOr(value: Short, order: Ordering): Short {
    return atomicOr(this, value, order)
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
public fun AtomicI16.fetchXor(value: Short, order: Ordering): Short {
    return atomicXor(this, value, order)
}

/**
 * An alias for
 * .
 */
public fun AtomicI16.fetchUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (Short) -> Short?): Result<Short> {
    return this.tryUpdate(setOrder, fetchOrder, f)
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
public fun AtomicI16.tryUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (Short) -> Short?): Result<Short> {
    var prev = this.load(fetchOrder)
    while (true) {
        val matchVal = f(prev)
        if (matchVal == null) break
        val next = matchVal
        when (val matchVal1 = this.compareExchangeWeak(prev, next, setOrder, fetchOrder)) {
            is Ok -> {
                val x = matchVal1
                return x
            }
            is Err -> {
                val (nextPrev) = matchVal1
                prev = nextPrev
            }
        }
    }
    return Result.failure(prev)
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
public fun AtomicI16.update(setOrder: Ordering, fetchOrder: Ordering, f: (Short) -> Short): Short {
    var prev = this.load(fetchOrder)
    while (true) {
        run {
            val matchVal = this.compareExchangeWeak(prev, f(prev), setOrder, fetchOrder)
            if (matchVal.isSuccess) {
                val x = matchVal.getOrThrow()
                break
            } else {
                val nextPrev = matchVal.exceptionOrNull()!!
                prev = nextPrev
            }
        }
    }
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
public fun AtomicI16.fetchMax(value: Short, order: Ordering): Short {
    return atomicMax(this, value, order)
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
public fun AtomicI16.fetchMin(value: Short, order: Ordering): Short {
    return atomicMin(this, value, order)
}

/**
 * Returns a mutable pointer to the underlying integer.
 *
 * Doing non-atomic reads and writes on the resulting integer can be a data race.
 * This method is mostly useful for FFI, where the function signature may use
 *
 * Returning an `*` pointer from a shared reference to this atomic is safe because the
 * atomic types work with interior mutability. All modifications of an atomic change the value
 * through a shared reference, and can do so safely as long as they use atomic operations. Any
 * use of the returned raw pointer requires an `unchecked` block and still has to uphold the
 * requirements of the [memory model].
 *
 * # Examples
 *
 * ```kotlin
 * // SAFETY: Safe as long as `myAtomicOp` is atomic.
 * run {
 *     myAtomicOp(atomic)
 * }
 * ```
 *
 * [memory model]: self#memory-model-for-atomic-accesses
 */
public fun AtomicI16.asPtr(): Short? {
    return COpaquePointer((this.v.get()).hashCode().toLong())
}

/**
 * An integer type which can be safely shared between threads.
 *
 * This type has the same
 * as the underlying integer type, [`
 * u16
 * `].
 *
 * For more about the differences between atomic types and
 * non-atomic types as well as information about the portability of
 * this type, please see the [module-level documentation].
 *
 * **Note:** This type is only available on platforms that support
 * atomic loads and stores of [`
 * u16
 * `].
 */
public typealias AtomicU16 = Atomic<UShort>

public fun defaultAtomicU16(): AtomicU16 {
    return AtomicU16.new(Default.default())
}

public fun fromAtomicU16(v: UShort): AtomicU16 {
    return AtomicU16.new(v)
}

public fun AtomicU16.fmt(f: StringBuilder) {
    fmt.Debug.fmt(this.load(Ordering.Relaxed), f)
}

/**
 * Creates a new atomic integer.
 *
 * # Examples
 *
 * ```kotlin
 */
public fun AtomicU16.Companion.new(v: UShort): AtomicU16 {
    return transmute(v)
}

/**
 * Creates a new reference to an atomic integer from a pointer.
 *
 * # Examples
 *
 * // Get a pointer to an allocated value
 *
 * {
 *     // Create an atomic view of the allocated value
 *
 *     // Use `atomic` for atomic operations, possibly share it with other threads
 *     atomic.store(1, atomic::Ordering::Relaxed);
 * }
 *
 * // It's ok to non-atomically access the value behind `ptr`,
 * // since the reference to the atomic ended its scope in the block above
 * assertEq(unchecked { *ptr }, 1);
 *
 * // Deallocate the value
 * unchecked { drop(Holder::fromRaw(ptr)) }
 * ```kotlin
 *
 * * `ptr` must be aligned to
 * * `ptr` must be [valid] for both reads and writes for the whole scope `a`.
 * * You must adhere to the[Memory model for atomic accesses].In particular, it is not
 * allowed to mix conflicting atomic and non - atomic accesses, or atomic accesses of different
 * sizes, without synchronization.
 *
 * [valid]: ptr # safety
 * [Memory model for atomic accesses]: self # memory - model - for - atomic - accesses
 * ```
 */
public fun AtomicU16.Companion.fromPtr(ptr: COpaquePointer?): AtomicU16 {
    return ((ptr as Any?) as AtomicU16?)!!
}

/**
 * Returns a mutable reference to the underlying integer.
 *
 * This is safe because the mutable reference guarantees that no other threads are
 * concurrently accessing the atomic data.
 *
 * # Examples
 *
 * assertEq(*someVar.getMut(), 10);
 * *someVar.getMut() = 5;
 * assertEq(someVar.load(Ordering::SeqCst), 5);
 * ```kotlin
 */
public fun AtomicU16.getMut(): UShort {
    return this!!
}

/**
 * # Examples
 *
 * let mut someInt = 123;
 * a.store(100, Ordering::Relaxed);
 * assertEq(someInt, 100);
 * ```kotlin
 * ```
 */
public fun AtomicU16.Companion.fromMut(v: UShort): AtomicU16 {
    val unused = List(alignOf<AtomicU16>() - alignOf<UShort>()) { Unit }
    return (null)!!
}

/**
 * This is safe because the mutable reference guarantees that no other threads are
 * concurrently accessing the atomic data.
 *
 * # Examples
 *
 * assertEq(view, [0; 10]);
 * view
 *     .iterMut()
 *     .enumerate()
 *     .forEach(|(idx, int)| *int = idx as _);
 *
 * std::thread::scope(|s| {
 *     someInts
 *         .iter()
 *         .enumerate()
 *         .forEach(|(idx, int)| {
 *             s.spawn(move || assertEq(int.load(Ordering::Relaxed), idx as _));
 *         })
 * });
 * ```kotlin
 */
public fun AtomicU16.Companion.getMutSlice(thisRef: List<AtomicU16>): List<UShort> {
    return (((((thisRef as Any?) as List<AtomicU16>?) as Any?) as List<UShort>?))!!
}

/**
 * # Examples
 *
 * let mut someInts = [0; 10];
 * std::thread::scope(|s| {
 *     for i in 0..a.len() {
 *         s.spawn(move || a[i].store(i as _, Ordering::Relaxed));
 *     }
 * });
 * for (i, n) in someInts.intoIter().enumerate() {
 *     assertEq(i, n as Int);
 * }
 * ```kotlin
 */
public fun AtomicU16.Companion.fromMutSlice(v: List<UShort>): List<AtomicU16> {
    val unused = List(alignOf<AtomicU16>() - alignOf<UShort>()) { Unit }
    return (((((v as Any?) as List<UShort>?) as Any?) as List<AtomicU16>?))!!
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
public fun AtomicU16.intoInner(): UShort {
    return transmute(this)
}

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
public fun AtomicU16.load(order: Ordering): UShort {
    return atomicLoad(this, order)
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
public fun AtomicU16.store(value: UShort, order: Ordering) {
    run {
        atomicStore(this, value, order)
    }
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
public fun AtomicU16.swap(value: UShort, order: Ordering): UShort {
    return atomicSwap(this, value, order)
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
public fun AtomicU16.compareAndSwap(current: UShort, new: UShort, order: Ordering): UShort {
    return run {
        val matchVal = this.compareExchange(current, new, order, strongestFailureOrdering(order))
        if (matchVal.isSuccess) {
            val x = matchVal.getOrThrow()
            x
        } else {
            val x1 = matchVal.exceptionOrNull()!!
            x1
        }
    }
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
public fun AtomicU16.compareExchange(current: UShort, new: UShort, success: Ordering, failure: Ordering): Result<UShort> {
    return atomicCompareExchange(this, current, new, success, failure)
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
public fun AtomicU16.compareExchangeWeak(current: UShort, new: UShort, success: Ordering, failure: Ordering): Result<UShort> {
    return atomicCompareExchangeWeak(this, current, new, success, failure)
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
public fun AtomicU16.fetchAdd(value: UShort, order: Ordering): UShort {
    return atomicAdd(this, value, order)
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
public fun AtomicU16.fetchSub(value: UShort, order: Ordering): UShort {
    return atomicSub(this, value, order)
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
public fun AtomicU16.fetchAnd(value: UShort, order: Ordering): UShort {
    return atomicAnd(this, value, order)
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
public fun AtomicU16.fetchNand(value: UShort, order: Ordering): UShort {
    return atomicNand(this, value, order)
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
public fun AtomicU16.fetchOr(value: UShort, order: Ordering): UShort {
    return atomicOr(this, value, order)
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
public fun AtomicU16.fetchXor(value: UShort, order: Ordering): UShort {
    return atomicXor(this, value, order)
}

/**
 * An alias for
 * .
 */
public fun AtomicU16.fetchUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (UShort) -> UShort?): Result<UShort> {
    return this.tryUpdate(setOrder, fetchOrder, f)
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
public fun AtomicU16.tryUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (UShort) -> UShort?): Result<UShort> {
    var prev = this.load(fetchOrder)
    while (true) {
        val matchVal = f(prev)
        if (matchVal == null) break
        val next = matchVal
        when (val matchVal1 = this.compareExchangeWeak(prev, next, setOrder, fetchOrder)) {
            is Ok -> {
                val x = matchVal1
                return x
            }
            is Err -> {
                val (nextPrev) = matchVal1
                prev = nextPrev
            }
        }
    }
    return Result.failure(prev)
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
public fun AtomicU16.update(setOrder: Ordering, fetchOrder: Ordering, f: (UShort) -> UShort): UShort {
    var prev = this.load(fetchOrder)
    while (true) {
        run {
            val matchVal = this.compareExchangeWeak(prev, f(prev), setOrder, fetchOrder)
            if (matchVal.isSuccess) {
                val x = matchVal.getOrThrow()
                break
            } else {
                val nextPrev = matchVal.exceptionOrNull()!!
                prev = nextPrev
            }
        }
    }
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
public fun AtomicU16.fetchMax(value: UShort, order: Ordering): UShort {
    return atomicUmax(this, value, order)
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
public fun AtomicU16.fetchMin(value: UShort, order: Ordering): UShort {
    return atomicUmin(this, value, order)
}

/**
 * Returns a mutable pointer to the underlying integer.
 *
 * Doing non-atomic reads and writes on the resulting integer can be a data race.
 * This method is mostly useful for FFI, where the function signature may use
 *
 * Returning an `*` pointer from a shared reference to this atomic is safe because the
 * atomic types work with interior mutability. All modifications of an atomic change the value
 * through a shared reference, and can do so safely as long as they use atomic operations. Any
 * use of the returned raw pointer requires an `unchecked` block and still has to uphold the
 * requirements of the [memory model].
 *
 * # Examples
 *
 * ```kotlin
 * // SAFETY: Safe as long as `myAtomicOp` is atomic.
 * run {
 *     myAtomicOp(atomic)
 * }
 * ```
 *
 * [memory model]: self#memory-model-for-atomic-accesses
 */
public fun AtomicU16.asPtr(): COpaquePointer? {
    return COpaquePointer((this.v.get()).hashCode().toLong())
}

/**
 * An integer type which can be safely shared between threads.
 *
 * This type has the same
 * as the underlying integer type, [`
 * i32
 * `].
 *
 * For more about the differences between atomic types and
 * non-atomic types as well as information about the portability of
 * this type, please see the [module-level documentation].
 *
 * **Note:** This type is only available on platforms that support
 * atomic loads and stores of [`
 * i32
 * `].
 */
public typealias AtomicI32 = Atomic<Int>

public fun defaultAtomicI32(): AtomicI32 {
    return AtomicI32.new(Default.default())
}

public fun fromAtomicI32(v: Int): AtomicI32 {
    return AtomicI32.new(v)
}

public fun AtomicI32.fmt(f: StringBuilder) {
    fmt.Debug.fmt(this.load(Ordering.Relaxed), f)
}

/**
 * Creates a new atomic integer.
 *
 * # Examples
 *
 * ```kotlin
 */
public fun AtomicI32.Companion.new(v: Int): AtomicI32 {
    return transmute(v)
}

/**
 * Creates a new reference to an atomic integer from a pointer.
 *
 * # Examples
 *
 * // Get a pointer to an allocated value
 *
 * {
 *     // Create an atomic view of the allocated value
 *
 *     // Use `atomic` for atomic operations, possibly share it with other threads
 *     atomic.store(1, atomic::Ordering::Relaxed);
 * }
 *
 * // It's ok to non-atomically access the value behind `ptr`,
 * // since the reference to the atomic ended its scope in the block above
 * assertEq(unchecked { *ptr }, 1);
 *
 * // Deallocate the value
 * unchecked { drop(Holder::fromRaw(ptr)) }
 * ```kotlin
 *
 * * `ptr` must be aligned to
 * * `ptr` must be [valid] for both reads and writes for the whole scope `a`.
 * * You must adhere to the[Memory model for atomic accesses].In particular, it is not
 * allowed to mix conflicting atomic and non - atomic accesses, or atomic accesses of different
 * sizes, without synchronization.
 *
 * [valid]: ptr # safety
 * [Memory model for atomic accesses]: self # memory - model - for - atomic - accesses
 * ```
 */
public fun AtomicI32.Companion.fromPtr(ptr: Int?): AtomicI32 {
    return ((ptr as Any?) as AtomicI32?)!!
}

/**
 * Returns a mutable reference to the underlying integer.
 *
 * This is safe because the mutable reference guarantees that no other threads are
 * concurrently accessing the atomic data.
 *
 * # Examples
 *
 * assertEq(*someVar.getMut(), 10);
 * *someVar.getMut() = 5;
 * assertEq(someVar.load(Ordering::SeqCst), 5);
 * ```kotlin
 */
public fun AtomicI32.getMut(): Int {
    return this!!
}

/**
 * # Examples
 *
 * let mut someInt = 123;
 * a.store(100, Ordering::Relaxed);
 * assertEq(someInt, 100);
 * ```kotlin
 * ```
 */
public fun AtomicI32.Companion.fromMut(v: Int): AtomicI32 {
    val unused = List(alignOf<AtomicI32>() - alignOf<Int>()) { Unit }
    return (null)!!
}

/**
 * This is safe because the mutable reference guarantees that no other threads are
 * concurrently accessing the atomic data.
 *
 * # Examples
 *
 * assertEq(view, [0; 10]);
 * view
 *     .iterMut()
 *     .enumerate()
 *     .forEach(|(idx, int)| *int = idx as _);
 *
 * std::thread::scope(|s| {
 *     someInts
 *         .iter()
 *         .enumerate()
 *         .forEach(|(idx, int)| {
 *             s.spawn(move || assertEq(int.load(Ordering::Relaxed), idx as _));
 *         })
 * });
 * ```kotlin
 */
public fun AtomicI32.Companion.getMutSlice(thisRef: List<AtomicI32>): List<Int> {
    return (((((thisRef as Any?) as List<AtomicI32>?) as Any?) as List<Int>?))!!
}

/**
 * # Examples
 *
 * let mut someInts = [0; 10];
 * std::thread::scope(|s| {
 *     for i in 0..a.len() {
 *         s.spawn(move || a[i].store(i as _, Ordering::Relaxed));
 *     }
 * });
 * for (i, n) in someInts.intoIter().enumerate() {
 *     assertEq(i, n as Int);
 * }
 * ```kotlin
 */
public fun AtomicI32.Companion.fromMutSlice(v: List<Int>): List<AtomicI32> {
    val unused = List(alignOf<AtomicI32>() - alignOf<Int>()) { Unit }
    return (((((v as Any?) as List<Int>?) as Any?) as List<AtomicI32>?))!!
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
public fun AtomicI32.intoInner(): Int {
    return transmute(this)
}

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
public fun AtomicI32.load(order: Ordering): Int {
    return atomicLoad(this, order)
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
public fun AtomicI32.store(value: Int, order: Ordering) {
    run {
        atomicStore(this, value, order)
    }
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
public fun AtomicI32.swap(value: Int, order: Ordering): Int {
    return atomicSwap(this, value, order)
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
public fun AtomicI32.compareAndSwap(current: Int, new: Int, order: Ordering): Int {
    return run {
        val matchVal = this.compareExchange(current, new, order, strongestFailureOrdering(order))
        if (matchVal.isSuccess) {
            val x = matchVal.getOrThrow()
            x
        } else {
            val x1 = matchVal.exceptionOrNull()!!
            x1
        }
    }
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
public fun AtomicI32.compareExchange(current: Int, new: Int, success: Ordering, failure: Ordering): Result<Int> {
    return atomicCompareExchange(this, current, new, success, failure)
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
public fun AtomicI32.compareExchangeWeak(current: Int, new: Int, success: Ordering, failure: Ordering): Result<Int> {
    return atomicCompareExchangeWeak(this, current, new, success, failure)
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
public fun AtomicI32.fetchAdd(value: Int, order: Ordering): Int {
    return atomicAdd(this, value, order)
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
public fun AtomicI32.fetchSub(value: Int, order: Ordering): Int {
    return atomicSub(this, value, order)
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
public fun AtomicI32.fetchAnd(value: Int, order: Ordering): Int {
    return atomicAnd(this, value, order)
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
public fun AtomicI32.fetchNand(value: Int, order: Ordering): Int {
    return atomicNand(this, value, order)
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
public fun AtomicI32.fetchOr(value: Int, order: Ordering): Int {
    return atomicOr(this, value, order)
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
public fun AtomicI32.fetchXor(value: Int, order: Ordering): Int {
    return atomicXor(this, value, order)
}

/**
 * An alias for
 * .
 */
public fun AtomicI32.fetchUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (Int) -> Int?): Result<Int> {
    return this.tryUpdate(setOrder, fetchOrder, f)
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
public fun AtomicI32.tryUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (Int) -> Int?): Result<Int> {
    var prev = this.load(fetchOrder)
    while (true) {
        val matchVal = f(prev)
        if (matchVal == null) break
        val next = matchVal
        when (val matchVal1 = this.compareExchangeWeak(prev, next, setOrder, fetchOrder)) {
            is Ok -> {
                val x = matchVal1
                return x
            }
            is Err -> {
                val (nextPrev) = matchVal1
                prev = nextPrev
            }
        }
    }
    return Result.failure(prev)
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
public fun AtomicI32.update(setOrder: Ordering, fetchOrder: Ordering, f: (Int) -> Int): Int {
    var prev = this.load(fetchOrder)
    while (true) {
        run {
            val matchVal = this.compareExchangeWeak(prev, f(prev), setOrder, fetchOrder)
            if (matchVal.isSuccess) {
                val x = matchVal.getOrThrow()
                break
            } else {
                val nextPrev = matchVal.exceptionOrNull()!!
                prev = nextPrev
            }
        }
    }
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
public fun AtomicI32.fetchMax(value: Int, order: Ordering): Int {
    return atomicMax(this, value, order)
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
public fun AtomicI32.fetchMin(value: Int, order: Ordering): Int {
    return atomicMin(this, value, order)
}

/**
 * Returns a mutable pointer to the underlying integer.
 *
 * Doing non-atomic reads and writes on the resulting integer can be a data race.
 * This method is mostly useful for FFI, where the function signature may use
 *
 * Returning an `*` pointer from a shared reference to this atomic is safe because the
 * atomic types work with interior mutability. All modifications of an atomic change the value
 * through a shared reference, and can do so safely as long as they use atomic operations. Any
 * use of the returned raw pointer requires an `unchecked` block and still has to uphold the
 * requirements of the [memory model].
 *
 * # Examples
 *
 * ```kotlin
 * // SAFETY: Safe as long as `myAtomicOp` is atomic.
 * run {
 *     myAtomicOp(atomic)
 * }
 * ```
 *
 * [memory model]: self#memory-model-for-atomic-accesses
 */
public fun AtomicI32.asPtr(): Int? {
    return COpaquePointer((this.v.get()).hashCode().toLong())
}

/**
 * An integer type which can be safely shared between threads.
 *
 * This type has the same
 * as the underlying integer type, [`
 * u32
 * `].
 *
 * For more about the differences between atomic types and
 * non-atomic types as well as information about the portability of
 * this type, please see the [module-level documentation].
 *
 * **Note:** This type is only available on platforms that support
 * atomic loads and stores of [`
 * u32
 * `].
 */
public typealias AtomicU32 = Atomic<UInt>

public fun defaultAtomicU32(): AtomicU32 {
    return AtomicU32.new(Default.default())
}

public fun fromAtomicU32(v: UInt): AtomicU32 {
    return AtomicU32.new(v)
}

public fun AtomicU32.fmt(f: StringBuilder) {
    fmt.Debug.fmt(this.load(Ordering.Relaxed), f)
}

/**
 * Creates a new atomic integer.
 *
 * # Examples
 *
 * ```kotlin
 */
public fun AtomicU32.Companion.new(v: UInt): AtomicU32 {
    return transmute(v)
}

/**
 * Creates a new reference to an atomic integer from a pointer.
 *
 * # Examples
 *
 * // Get a pointer to an allocated value
 *
 * {
 *     // Create an atomic view of the allocated value
 *
 *     // Use `atomic` for atomic operations, possibly share it with other threads
 *     atomic.store(1, atomic::Ordering::Relaxed);
 * }
 *
 * // It's ok to non-atomically access the value behind `ptr`,
 * // since the reference to the atomic ended its scope in the block above
 * assertEq(unchecked { *ptr }, 1);
 *
 * // Deallocate the value
 * unchecked { drop(Holder::fromRaw(ptr)) }
 * ```kotlin
 *
 * * `ptr` must be aligned to
 * * `ptr` must be [valid] for both reads and writes for the whole scope `a`.
 * * You must adhere to the[Memory model for atomic accesses].In particular, it is not
 * allowed to mix conflicting atomic and non - atomic accesses, or atomic accesses of different
 * sizes, without synchronization.
 *
 * [valid]: ptr # safety
 * [Memory model for atomic accesses]: self # memory - model - for - atomic - accesses
 * ```
 */
public fun AtomicU32.Companion.fromPtr(ptr: UInt?): AtomicU32 {
    return ((ptr as Any?) as AtomicU32?)!!
}

/**
 * Returns a mutable reference to the underlying integer.
 *
 * This is safe because the mutable reference guarantees that no other threads are
 * concurrently accessing the atomic data.
 *
 * # Examples
 *
 * assertEq(*someVar.getMut(), 10);
 * *someVar.getMut() = 5;
 * assertEq(someVar.load(Ordering::SeqCst), 5);
 * ```kotlin
 */
public fun AtomicU32.getMut(): UInt {
    return this!!
}

/**
 * # Examples
 *
 * let mut someInt = 123;
 * a.store(100, Ordering::Relaxed);
 * assertEq(someInt, 100);
 * ```kotlin
 * ```
 */
public fun AtomicU32.Companion.fromMut(v: UInt): AtomicU32 {
    val unused = List(alignOf<AtomicU32>() - alignOf<UInt>()) { Unit }
    return (null)!!
}

/**
 * This is safe because the mutable reference guarantees that no other threads are
 * concurrently accessing the atomic data.
 *
 * # Examples
 *
 * assertEq(view, [0; 10]);
 * view
 *     .iterMut()
 *     .enumerate()
 *     .forEach(|(idx, int)| *int = idx as _);
 *
 * std::thread::scope(|s| {
 *     someInts
 *         .iter()
 *         .enumerate()
 *         .forEach(|(idx, int)| {
 *             s.spawn(move || assertEq(int.load(Ordering::Relaxed), idx as _));
 *         })
 * });
 * ```kotlin
 */
public fun AtomicU32.Companion.getMutSlice(thisRef: List<AtomicU32>): List<UInt> {
    return (((((thisRef as Any?) as List<AtomicU32>?) as Any?) as List<UInt>?))!!
}

/**
 * # Examples
 *
 * let mut someInts = [0; 10];
 * std::thread::scope(|s| {
 *     for i in 0..a.len() {
 *         s.spawn(move || a[i].store(i as _, Ordering::Relaxed));
 *     }
 * });
 * for (i, n) in someInts.intoIter().enumerate() {
 *     assertEq(i, n as Int);
 * }
 * ```kotlin
 */
public fun AtomicU32.Companion.fromMutSlice(v: List<UInt>): List<AtomicU32> {
    val unused = List(alignOf<AtomicU32>() - alignOf<UInt>()) { Unit }
    return (((((v as Any?) as List<UInt>?) as Any?) as List<AtomicU32>?))!!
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
public fun AtomicU32.intoInner(): UInt {
    return transmute(this)
}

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
public fun AtomicU32.load(order: Ordering): UInt {
    return atomicLoad(this, order)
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
public fun AtomicU32.store(value: UInt, order: Ordering) {
    run {
        atomicStore(this, value, order)
    }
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
public fun AtomicU32.swap(value: UInt, order: Ordering): UInt {
    return atomicSwap(this, value, order)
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
public fun AtomicU32.compareAndSwap(current: UInt, new: UInt, order: Ordering): UInt {
    return run {
        val matchVal = this.compareExchange(current, new, order, strongestFailureOrdering(order))
        if (matchVal.isSuccess) {
            val x = matchVal.getOrThrow()
            x
        } else {
            val x1 = matchVal.exceptionOrNull()!!
            x1
        }
    }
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
public fun AtomicU32.compareExchange(current: UInt, new: UInt, success: Ordering, failure: Ordering): Result<UInt> {
    return atomicCompareExchange(this, current, new, success, failure)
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
public fun AtomicU32.compareExchangeWeak(current: UInt, new: UInt, success: Ordering, failure: Ordering): Result<UInt> {
    return atomicCompareExchangeWeak(this, current, new, success, failure)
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
public fun AtomicU32.fetchAdd(value: UInt, order: Ordering): UInt {
    return atomicAdd(this, value, order)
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
public fun AtomicU32.fetchSub(value: UInt, order: Ordering): UInt {
    return atomicSub(this, value, order)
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
public fun AtomicU32.fetchAnd(value: UInt, order: Ordering): UInt {
    return atomicAnd(this, value, order)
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
public fun AtomicU32.fetchNand(value: UInt, order: Ordering): UInt {
    return atomicNand(this, value, order)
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
public fun AtomicU32.fetchOr(value: UInt, order: Ordering): UInt {
    return atomicOr(this, value, order)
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
public fun AtomicU32.fetchXor(value: UInt, order: Ordering): UInt {
    return atomicXor(this, value, order)
}

/**
 * An alias for
 * .
 */
public fun AtomicU32.fetchUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (UInt) -> UInt?): Result<UInt> {
    return this.tryUpdate(setOrder, fetchOrder, f)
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
public fun AtomicU32.tryUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (UInt) -> UInt?): Result<UInt> {
    var prev = this.load(fetchOrder)
    while (true) {
        val matchVal = f(prev)
        if (matchVal == null) break
        val next = matchVal
        when (val matchVal1 = this.compareExchangeWeak(prev, next, setOrder, fetchOrder)) {
            is Ok -> {
                val x = matchVal1
                return x
            }
            is Err -> {
                val (nextPrev) = matchVal1
                prev = nextPrev
            }
        }
    }
    return Result.failure(prev)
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
public fun AtomicU32.update(setOrder: Ordering, fetchOrder: Ordering, f: (UInt) -> UInt): UInt {
    var prev = this.load(fetchOrder)
    while (true) {
        run {
            val matchVal = this.compareExchangeWeak(prev, f(prev), setOrder, fetchOrder)
            if (matchVal.isSuccess) {
                val x = matchVal.getOrThrow()
                break
            } else {
                val nextPrev = matchVal.exceptionOrNull()!!
                prev = nextPrev
            }
        }
    }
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
public fun AtomicU32.fetchMax(value: UInt, order: Ordering): UInt {
    return atomicUmax(this, value, order)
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
public fun AtomicU32.fetchMin(value: UInt, order: Ordering): UInt {
    return atomicUmin(this, value, order)
}

/**
 * Returns a mutable pointer to the underlying integer.
 *
 * Doing non-atomic reads and writes on the resulting integer can be a data race.
 * This method is mostly useful for FFI, where the function signature may use
 *
 * Returning an `*` pointer from a shared reference to this atomic is safe because the
 * atomic types work with interior mutability. All modifications of an atomic change the value
 * through a shared reference, and can do so safely as long as they use atomic operations. Any
 * use of the returned raw pointer requires an `unchecked` block and still has to uphold the
 * requirements of the [memory model].
 *
 * # Examples
 *
 * ```kotlin
 * // SAFETY: Safe as long as `myAtomicOp` is atomic.
 * run {
 *     myAtomicOp(atomic)
 * }
 * ```
 *
 * [memory model]: self#memory-model-for-atomic-accesses
 */
public fun AtomicU32.asPtr(): UInt? {
    return COpaquePointer((this.v.get()).hashCode().toLong())
}

/**
 * An integer type which can be safely shared between threads.
 *
 * This type has the same
 * as the underlying integer type, [`
 * i64
 * `].
 *
 * For more about the differences between atomic types and
 * non-atomic types as well as information about the portability of
 * this type, please see the [module-level documentation].
 *
 * **Note:** This type is only available on platforms that support
 * atomic loads and stores of [`
 * i64
 * `].
 */
public typealias AtomicI64 = Atomic<Long>

public fun defaultAtomicI64(): AtomicI64 {
    return AtomicI64.new(Default.default())
}

public fun fromAtomicI64(v: Long): AtomicI64 {
    return AtomicI64.new(v)
}

public fun AtomicI64.fmt(f: StringBuilder) {
    fmt.Debug.fmt(this.load(Ordering.Relaxed), f)
}

/**
 * Creates a new atomic integer.
 *
 * # Examples
 *
 * ```kotlin
 */
public fun AtomicI64.Companion.new(v: Long): AtomicI64 {
    return transmute(v)
}

/**
 * Creates a new reference to an atomic integer from a pointer.
 *
 * # Examples
 *
 * // Get a pointer to an allocated value
 *
 * {
 *     // Create an atomic view of the allocated value
 *
 *     // Use `atomic` for atomic operations, possibly share it with other threads
 *     atomic.store(1, atomic::Ordering::Relaxed);
 * }
 *
 * // It's ok to non-atomically access the value behind `ptr`,
 * // since the reference to the atomic ended its scope in the block above
 * assertEq(unchecked { *ptr }, 1);
 *
 * // Deallocate the value
 * unchecked { drop(Holder::fromRaw(ptr)) }
 * ```kotlin
 *
 * * `ptr` must be aligned to
 * * `ptr` must be [valid] for both reads and writes for the whole scope `a`.
 * * You must adhere to the[Memory model for atomic accesses].In particular, it is not
 * allowed to mix conflicting atomic and non - atomic accesses, or atomic accesses of different
 * sizes, without synchronization.
 *
 * [valid]: ptr # safety
 * [Memory model for atomic accesses]: self # memory - model - for - atomic - accesses
 * ```
 */
public fun AtomicI64.Companion.fromPtr(ptr: Long?): AtomicI64 {
    return ((ptr as Any?) as AtomicI64?)!!
}

/**
 * Returns a mutable reference to the underlying integer.
 *
 * This is safe because the mutable reference guarantees that no other threads are
 * concurrently accessing the atomic data.
 *
 * # Examples
 *
 * assertEq(*someVar.getMut(), 10);
 * *someVar.getMut() = 5;
 * assertEq(someVar.load(Ordering::SeqCst), 5);
 * ```kotlin
 */
public fun AtomicI64.getMut(): Long {
    return this!!
}

/**
 * # Examples
 *
 * let mut someInt = 123;
 * a.store(100, Ordering::Relaxed);
 * assertEq(someInt, 100);
 * ```kotlin
 * ```
 */
public fun AtomicI64.Companion.fromMut(v: Long): AtomicI64 {
    val unused = List(alignOf<AtomicI64>() - alignOf<Long>()) { Unit }
    return (null)!!
}

/**
 * This is safe because the mutable reference guarantees that no other threads are
 * concurrently accessing the atomic data.
 *
 * # Examples
 *
 * assertEq(view, [0; 10]);
 * view
 *     .iterMut()
 *     .enumerate()
 *     .forEach(|(idx, int)| *int = idx as _);
 *
 * std::thread::scope(|s| {
 *     someInts
 *         .iter()
 *         .enumerate()
 *         .forEach(|(idx, int)| {
 *             s.spawn(move || assertEq(int.load(Ordering::Relaxed), idx as _));
 *         })
 * });
 * ```kotlin
 */
public fun AtomicI64.Companion.getMutSlice(thisRef: List<AtomicI64>): List<Long> {
    return (((((thisRef as Any?) as List<AtomicI64>?) as Any?) as List<Long>?))!!
}

/**
 * # Examples
 *
 * let mut someInts = [0; 10];
 * std::thread::scope(|s| {
 *     for i in 0..a.len() {
 *         s.spawn(move || a[i].store(i as _, Ordering::Relaxed));
 *     }
 * });
 * for (i, n) in someInts.intoIter().enumerate() {
 *     assertEq(i, n as Int);
 * }
 * ```kotlin
 */
public fun AtomicI64.Companion.fromMutSlice(v: List<Long>): List<AtomicI64> {
    val unused = List(alignOf<AtomicI64>() - alignOf<Long>()) { Unit }
    return (((((v as Any?) as List<Long>?) as Any?) as List<AtomicI64>?))!!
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
public fun AtomicI64.intoInner(): Long {
    return transmute(this)
}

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
public fun AtomicI64.load(order: Ordering): Long {
    return atomicLoad(this, order)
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
public fun AtomicI64.store(value: Long, order: Ordering) {
    run {
        atomicStore(this, value, order)
    }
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
public fun AtomicI64.swap(value: Long, order: Ordering): Long {
    return atomicSwap(this, value, order)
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
public fun AtomicI64.compareAndSwap(current: Long, new: Long, order: Ordering): Long {
    return run {
        val matchVal = this.compareExchange(current, new, order, strongestFailureOrdering(order))
        if (matchVal.isSuccess) {
            val x = matchVal.getOrThrow()
            x
        } else {
            val x1 = matchVal.exceptionOrNull()!!
            x1
        }
    }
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
public fun AtomicI64.compareExchange(current: Long, new: Long, success: Ordering, failure: Ordering): Result<Long> {
    return atomicCompareExchange(this, current, new, success, failure)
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
public fun AtomicI64.compareExchangeWeak(current: Long, new: Long, success: Ordering, failure: Ordering): Result<Long> {
    return atomicCompareExchangeWeak(this, current, new, success, failure)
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
public fun AtomicI64.fetchAdd(value: Long, order: Ordering): Long {
    return atomicAdd(this, value, order)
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
public fun AtomicI64.fetchSub(value: Long, order: Ordering): Long {
    return atomicSub(this, value, order)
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
public fun AtomicI64.fetchAnd(value: Long, order: Ordering): Long {
    return atomicAnd(this, value, order)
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
public fun AtomicI64.fetchNand(value: Long, order: Ordering): Long {
    return atomicNand(this, value, order)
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
public fun AtomicI64.fetchOr(value: Long, order: Ordering): Long {
    return atomicOr(this, value, order)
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
public fun AtomicI64.fetchXor(value: Long, order: Ordering): Long {
    return atomicXor(this, value, order)
}

/**
 * An alias for
 * .
 */
public fun AtomicI64.fetchUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (Long) -> Long?): Result<Long> {
    return this.tryUpdate(setOrder, fetchOrder, f)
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
public fun AtomicI64.tryUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (Long) -> Long?): Result<Long> {
    var prev = this.load(fetchOrder)
    while (true) {
        val matchVal = f(prev)
        if (matchVal == null) break
        val next = matchVal
        when (val matchVal1 = this.compareExchangeWeak(prev, next, setOrder, fetchOrder)) {
            is Ok -> {
                val x = matchVal1
                return x
            }
            is Err -> {
                val (nextPrev) = matchVal1
                prev = nextPrev
            }
        }
    }
    return Result.failure(prev)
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
public fun AtomicI64.update(setOrder: Ordering, fetchOrder: Ordering, f: (Long) -> Long): Long {
    var prev = this.load(fetchOrder)
    while (true) {
        run {
            val matchVal = this.compareExchangeWeak(prev, f(prev), setOrder, fetchOrder)
            if (matchVal.isSuccess) {
                val x = matchVal.getOrThrow()
                break
            } else {
                val nextPrev = matchVal.exceptionOrNull()!!
                prev = nextPrev
            }
        }
    }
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
public fun AtomicI64.fetchMax(value: Long, order: Ordering): Long {
    return atomicMax(this, value, order)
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
public fun AtomicI64.fetchMin(value: Long, order: Ordering): Long {
    return atomicMin(this, value, order)
}

/**
 * Returns a mutable pointer to the underlying integer.
 *
 * Doing non-atomic reads and writes on the resulting integer can be a data race.
 * This method is mostly useful for FFI, where the function signature may use
 *
 * Returning an `*` pointer from a shared reference to this atomic is safe because the
 * atomic types work with interior mutability. All modifications of an atomic change the value
 * through a shared reference, and can do so safely as long as they use atomic operations. Any
 * use of the returned raw pointer requires an `unchecked` block and still has to uphold the
 * requirements of the [memory model].
 *
 * # Examples
 *
 * ```kotlin
 * // SAFETY: Safe as long as `myAtomicOp` is atomic.
 * run {
 *     myAtomicOp(atomic)
 * }
 * ```
 *
 * [memory model]: self#memory-model-for-atomic-accesses
 */
public fun AtomicI64.asPtr(): Long? {
    return COpaquePointer((this.v.get()).hashCode().toLong())
}

/**
 * An integer type which can be safely shared between threads.
 *
 * This type has the same
 * as the underlying integer type, [`
 * u64
 * `].
 *
 * For more about the differences between atomic types and
 * non-atomic types as well as information about the portability of
 * this type, please see the [module-level documentation].
 *
 * **Note:** This type is only available on platforms that support
 * atomic loads and stores of [`
 * u64
 * `].
 */
public typealias AtomicU64 = Atomic<ULong>

public fun defaultAtomicU64(): AtomicU64 {
    return AtomicU64.new(Default.default())
}

public fun fromAtomicU64(v: ULong): AtomicU64 {
    return AtomicU64.new(v)
}

public fun AtomicU64.fmt(f: StringBuilder) {
    fmt.Debug.fmt(this.load(Ordering.Relaxed), f)
}

/**
 * Creates a new atomic integer.
 *
 * # Examples
 *
 * ```kotlin
 */
public fun AtomicU64.Companion.new(v: ULong): AtomicU64 {
    return transmute(v)
}

/**
 * Creates a new reference to an atomic integer from a pointer.
 *
 * # Examples
 *
 * // Get a pointer to an allocated value
 *
 * {
 *     // Create an atomic view of the allocated value
 *
 *     // Use `atomic` for atomic operations, possibly share it with other threads
 *     atomic.store(1, atomic::Ordering::Relaxed);
 * }
 *
 * // It's ok to non-atomically access the value behind `ptr`,
 * // since the reference to the atomic ended its scope in the block above
 * assertEq(unchecked { *ptr }, 1);
 *
 * // Deallocate the value
 * unchecked { drop(Holder::fromRaw(ptr)) }
 * ```kotlin
 *
 * * `ptr` must be aligned to
 * * `ptr` must be [valid] for both reads and writes for the whole scope `a`.
 * * You must adhere to the[Memory model for atomic accesses].In particular, it is not
 * allowed to mix conflicting atomic and non - atomic accesses, or atomic accesses of different
 * sizes, without synchronization.
 *
 * [valid]: ptr # safety
 * [Memory model for atomic accesses]: self # memory - model - for - atomic - accesses
 * ```
 */
public fun AtomicU64.Companion.fromPtr(ptr: ULong?): AtomicU64 {
    return ((ptr as Any?) as AtomicU64?)!!
}

/**
 * Returns a mutable reference to the underlying integer.
 *
 * This is safe because the mutable reference guarantees that no other threads are
 * concurrently accessing the atomic data.
 *
 * # Examples
 *
 * assertEq(*someVar.getMut(), 10);
 * *someVar.getMut() = 5;
 * assertEq(someVar.load(Ordering::SeqCst), 5);
 * ```kotlin
 */
public fun AtomicU64.getMut(): ULong {
    return this!!
}

/**
 * # Examples
 *
 * let mut someInt = 123;
 * a.store(100, Ordering::Relaxed);
 * assertEq(someInt, 100);
 * ```kotlin
 * ```
 */
public fun AtomicU64.Companion.fromMut(v: ULong): AtomicU64 {
    val unused = List(alignOf<AtomicU64>() - alignOf<ULong>()) { Unit }
    return (null)!!
}

/**
 * This is safe because the mutable reference guarantees that no other threads are
 * concurrently accessing the atomic data.
 *
 * # Examples
 *
 * assertEq(view, [0; 10]);
 * view
 *     .iterMut()
 *     .enumerate()
 *     .forEach(|(idx, int)| *int = idx as _);
 *
 * std::thread::scope(|s| {
 *     someInts
 *         .iter()
 *         .enumerate()
 *         .forEach(|(idx, int)| {
 *             s.spawn(move || assertEq(int.load(Ordering::Relaxed), idx as _));
 *         })
 * });
 * ```kotlin
 */
public fun AtomicU64.Companion.getMutSlice(thisRef: List<AtomicU64>): List<ULong> {
    return (((((thisRef as Any?) as List<AtomicU64>?) as Any?) as List<ULong>?))!!
}

/**
 * # Examples
 *
 * let mut someInts = [0; 10];
 * std::thread::scope(|s| {
 *     for i in 0..a.len() {
 *         s.spawn(move || a[i].store(i as _, Ordering::Relaxed));
 *     }
 * });
 * for (i, n) in someInts.intoIter().enumerate() {
 *     assertEq(i, n as Int);
 * }
 * ```kotlin
 */
public fun AtomicU64.Companion.fromMutSlice(v: List<ULong>): List<AtomicU64> {
    val unused = List(alignOf<AtomicU64>() - alignOf<ULong>()) { Unit }
    return (((((v as Any?) as List<ULong>?) as Any?) as List<AtomicU64>?))!!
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
public fun AtomicU64.intoInner(): ULong {
    return transmute(this)
}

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
public fun AtomicU64.load(order: Ordering): ULong {
    return atomicLoad(this, order)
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
public fun AtomicU64.store(value: ULong, order: Ordering) {
    run {
        atomicStore(this, value, order)
    }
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
public fun AtomicU64.swap(value: ULong, order: Ordering): ULong {
    return atomicSwap(this, value, order)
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
public fun AtomicU64.compareAndSwap(current: ULong, new: ULong, order: Ordering): ULong {
    return run {
        val matchVal = this.compareExchange(current, new, order, strongestFailureOrdering(order))
        if (matchVal.isSuccess) {
            val x = matchVal.getOrThrow()
            x
        } else {
            val x1 = matchVal.exceptionOrNull()!!
            x1
        }
    }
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
public fun AtomicU64.compareExchange(current: ULong, new: ULong, success: Ordering, failure: Ordering): Result<ULong> {
    return atomicCompareExchange(this, current, new, success, failure)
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
public fun AtomicU64.compareExchangeWeak(current: ULong, new: ULong, success: Ordering, failure: Ordering): Result<ULong> {
    return atomicCompareExchangeWeak(this, current, new, success, failure)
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
public fun AtomicU64.fetchAdd(value: ULong, order: Ordering): ULong {
    return atomicAdd(this, value, order)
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
public fun AtomicU64.fetchSub(value: ULong, order: Ordering): ULong {
    return atomicSub(this, value, order)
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
public fun AtomicU64.fetchAnd(value: ULong, order: Ordering): ULong {
    return atomicAnd(this, value, order)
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
public fun AtomicU64.fetchNand(value: ULong, order: Ordering): ULong {
    return atomicNand(this, value, order)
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
public fun AtomicU64.fetchOr(value: ULong, order: Ordering): ULong {
    return atomicOr(this, value, order)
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
public fun AtomicU64.fetchXor(value: ULong, order: Ordering): ULong {
    return atomicXor(this, value, order)
}

/**
 * An alias for
 * .
 */
public fun AtomicU64.fetchUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (ULong) -> ULong?): Result<ULong> {
    return this.tryUpdate(setOrder, fetchOrder, f)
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
public fun AtomicU64.tryUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (ULong) -> ULong?): Result<ULong> {
    var prev = this.load(fetchOrder)
    while (true) {
        val matchVal = f(prev)
        if (matchVal == null) break
        val next = matchVal
        when (val matchVal1 = this.compareExchangeWeak(prev, next, setOrder, fetchOrder)) {
            is Ok -> {
                val x = matchVal1
                return x
            }
            is Err -> {
                val (nextPrev) = matchVal1
                prev = nextPrev
            }
        }
    }
    return Result.failure(prev)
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
public fun AtomicU64.update(setOrder: Ordering, fetchOrder: Ordering, f: (ULong) -> ULong): ULong {
    var prev = this.load(fetchOrder)
    while (true) {
        run {
            val matchVal = this.compareExchangeWeak(prev, f(prev), setOrder, fetchOrder)
            if (matchVal.isSuccess) {
                val x = matchVal.getOrThrow()
                break
            } else {
                val nextPrev = matchVal.exceptionOrNull()!!
                prev = nextPrev
            }
        }
    }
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
public fun AtomicU64.fetchMax(value: ULong, order: Ordering): ULong {
    return atomicUmax(this, value, order)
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
public fun AtomicU64.fetchMin(value: ULong, order: Ordering): ULong {
    return atomicUmin(this, value, order)
}

/**
 * Returns a mutable pointer to the underlying integer.
 *
 * Doing non-atomic reads and writes on the resulting integer can be a data race.
 * This method is mostly useful for FFI, where the function signature may use
 *
 * Returning an `*` pointer from a shared reference to this atomic is safe because the
 * atomic types work with interior mutability. All modifications of an atomic change the value
 * through a shared reference, and can do so safely as long as they use atomic operations. Any
 * use of the returned raw pointer requires an `unchecked` block and still has to uphold the
 * requirements of the [memory model].
 *
 * # Examples
 *
 * ```kotlin
 * // SAFETY: Safe as long as `myAtomicOp` is atomic.
 * run {
 *     myAtomicOp(atomic)
 * }
 * ```
 *
 * [memory model]: self#memory-model-for-atomic-accesses
 */
public fun AtomicU64.asPtr(): ULong? {
    return COpaquePointer((this.v.get()).hashCode().toLong())
}

/**
 * An integer type which can be safely shared between threads.
 *
 * This type has the same
 * as the underlying integer type, [`
 * i128
 * `].
 *
 * For more about the differences between atomic types and
 * non-atomic types as well as information about the portability of
 * this type, please see the [module-level documentation].
 *
 * **Note:** This type is only available on platforms that support
 * atomic loads and stores of [`
 * i128
 * `].
 */
public typealias AtomicI128 = Atomic<I128>

public fun defaultAtomicI128(): AtomicI128 {
    return AtomicI128.new(Default.default())
}

public fun fromAtomicI128(v: I128): AtomicI128 {
    return AtomicI128.new(v)
}

public fun AtomicI128.fmt(f: StringBuilder) {
    fmt.Debug.fmt(this.load(Ordering.Relaxed), f)
}

/**
 * Creates a new atomic integer.
 *
 * # Examples
 *
 * ```kotlin
 */
public fun AtomicI128.Companion.new(v: I128): AtomicI128 {
    return transmute(v)
}

/**
 * Creates a new reference to an atomic integer from a pointer.
 *
 * # Examples
 *
 * // Get a pointer to an allocated value
 *
 * {
 *     // Create an atomic view of the allocated value
 *
 *     // Use `atomic` for atomic operations, possibly share it with other threads
 *     atomic.store(1, atomic::Ordering::Relaxed);
 * }
 *
 * // It's ok to non-atomically access the value behind `ptr`,
 * // since the reference to the atomic ended its scope in the block above
 * assertEq(unchecked { *ptr }, 1);
 *
 * // Deallocate the value
 * unchecked { drop(Holder::fromRaw(ptr)) }
 * ```kotlin
 *
 * * `ptr` must be aligned to
 * * `ptr` must be [valid] for both reads and writes for the whole scope `a`.
 * * You must adhere to the[Memory model for atomic accesses].In particular, it is not
 * allowed to mix conflicting atomic and non - atomic accesses, or atomic accesses of different
 * sizes, without synchronization.
 *
 * [valid]: ptr # safety
 * [Memory model for atomic accesses]: self # memory - model - for - atomic - accesses
 * ```
 */
public fun AtomicI128.Companion.fromPtr(ptr: I128?): AtomicI128 {
    return ((ptr as Any?) as AtomicI128?)!!
}

/**
 * Returns a mutable reference to the underlying integer.
 *
 * This is safe because the mutable reference guarantees that no other threads are
 * concurrently accessing the atomic data.
 *
 * # Examples
 *
 * assertEq(*someVar.getMut(), 10);
 * *someVar.getMut() = 5;
 * assertEq(someVar.load(Ordering::SeqCst), 5);
 * ```kotlin
 */
public fun AtomicI128.getMut(): I128 {
    return this!!
}

/**
 * # Examples
 *
 * let mut someInt = 123;
 * a.store(100, Ordering::Relaxed);
 * assertEq(someInt, 100);
 * ```kotlin
 * ```
 */
public fun AtomicI128.Companion.fromMut(v: I128): AtomicI128 {
    val unused = List(alignOf<AtomicI128>() - alignOf<I128>()) { Unit }
    return (null)!!
}

/**
 * This is safe because the mutable reference guarantees that no other threads are
 * concurrently accessing the atomic data.
 *
 * # Examples
 *
 * assertEq(view, [0; 10]);
 * view
 *     .iterMut()
 *     .enumerate()
 *     .forEach(|(idx, int)| *int = idx as _);
 *
 * std::thread::scope(|s| {
 *     someInts
 *         .iter()
 *         .enumerate()
 *         .forEach(|(idx, int)| {
 *             s.spawn(move || assertEq(int.load(Ordering::Relaxed), idx as _));
 *         })
 * });
 * ```kotlin
 */
public fun AtomicI128.Companion.getMutSlice(thisRef: List<AtomicI128>): List<I128> {
    return (((((thisRef as Any?) as List<AtomicI128>?) as Any?) as List<I128>?))!!
}

/**
 * # Examples
 *
 * let mut someInts = [0; 10];
 * std::thread::scope(|s| {
 *     for i in 0..a.len() {
 *         s.spawn(move || a[i].store(i as _, Ordering::Relaxed));
 *     }
 * });
 * for (i, n) in someInts.intoIter().enumerate() {
 *     assertEq(i, n as Int);
 * }
 * ```kotlin
 */
public fun AtomicI128.Companion.fromMutSlice(v: List<I128>): List<AtomicI128> {
    val unused = List(alignOf<AtomicI128>() - alignOf<I128>()) { Unit }
    return (((((v as Any?) as List<I128>?) as Any?) as List<AtomicI128>?))!!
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
public fun AtomicI128.intoInner(): I128 {
    return transmute(this)
}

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
public fun AtomicI128.load(order: Ordering): I128 {
    return atomicLoad(this, order)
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
public fun AtomicI128.store(value: I128, order: Ordering) {
    run {
        atomicStore(this, value, order)
    }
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
public fun AtomicI128.swap(value: I128, order: Ordering): I128 {
    return atomicSwap(this, value, order)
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
public fun AtomicI128.compareAndSwap(current: I128, new: I128, order: Ordering): I128 {
    return run {
        val matchVal = this.compareExchange(current, new, order, strongestFailureOrdering(order))
        if (matchVal.isSuccess) {
            val x = matchVal.getOrThrow()
            x
        } else {
            val x1 = matchVal.exceptionOrNull()!!
            x1
        }
    }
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
public fun AtomicI128.compareExchange(current: I128, new: I128, success: Ordering, failure: Ordering): Result<I128> {
    return atomicCompareExchange(this, current, new, success, failure)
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
public fun AtomicI128.compareExchangeWeak(current: I128, new: I128, success: Ordering, failure: Ordering): Result<I128> {
    return atomicCompareExchangeWeak(this, current, new, success, failure)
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
public fun AtomicI128.fetchAdd(value: I128, order: Ordering): I128 {
    return atomicAdd(this, value, order)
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
public fun AtomicI128.fetchSub(value: I128, order: Ordering): I128 {
    return atomicSub(this, value, order)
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
public fun AtomicI128.fetchAnd(value: I128, order: Ordering): I128 {
    return atomicAnd(this, value, order)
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
public fun AtomicI128.fetchNand(value: I128, order: Ordering): I128 {
    return atomicNand(this, value, order)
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
public fun AtomicI128.fetchOr(value: I128, order: Ordering): I128 {
    return atomicOr(this, value, order)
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
public fun AtomicI128.fetchXor(value: I128, order: Ordering): I128 {
    return atomicXor(this, value, order)
}

/**
 * An alias for
 * .
 */
public fun AtomicI128.fetchUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (I128) -> I128?): Result<I128> {
    return this.tryUpdate(setOrder, fetchOrder, f)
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
public fun AtomicI128.tryUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (I128) -> I128?): Result<I128> {
    var prev = this.load(fetchOrder)
    while (true) {
        val matchVal = f(prev)
        if (matchVal == null) break
        val next = matchVal
        when (val matchVal1 = this.compareExchangeWeak(prev, next, setOrder, fetchOrder)) {
            is Ok -> {
                val x = matchVal1
                return x
            }
            is Err -> {
                val (nextPrev) = matchVal1
                prev = nextPrev
            }
        }
    }
    return Result.failure(prev)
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
public fun AtomicI128.update(setOrder: Ordering, fetchOrder: Ordering, f: (I128) -> I128): I128 {
    var prev = this.load(fetchOrder)
    while (true) {
        run {
            val matchVal = this.compareExchangeWeak(prev, f(prev), setOrder, fetchOrder)
            if (matchVal.isSuccess) {
                val x = matchVal.getOrThrow()
                break
            } else {
                val nextPrev = matchVal.exceptionOrNull()!!
                prev = nextPrev
            }
        }
    }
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
public fun AtomicI128.fetchMax(value: I128, order: Ordering): I128 {
    return atomicMax(this, value, order)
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
public fun AtomicI128.fetchMin(value: I128, order: Ordering): I128 {
    return atomicMin(this, value, order)
}

/**
 * Returns a mutable pointer to the underlying integer.
 *
 * Doing non-atomic reads and writes on the resulting integer can be a data race.
 * This method is mostly useful for FFI, where the function signature may use
 *
 * Returning an `*` pointer from a shared reference to this atomic is safe because the
 * atomic types work with interior mutability. All modifications of an atomic change the value
 * through a shared reference, and can do so safely as long as they use atomic operations. Any
 * use of the returned raw pointer requires an `unchecked` block and still has to uphold the
 * requirements of the [memory model].
 *
 * # Examples
 *
 * ```kotlin
 * // SAFETY: Safe as long as `myAtomicOp` is atomic.
 * run {
 *     myAtomicOp(atomic)
 * }
 * ```
 *
 * [memory model]: self#memory-model-for-atomic-accesses
 */
public fun AtomicI128.asPtr(): I128? {
    return COpaquePointer((this.v.get()).hashCode().toLong())
}

/**
 * An integer type which can be safely shared between threads.
 *
 * This type has the same
 * as the underlying integer type, [`
 * u128
 * `].
 *
 * For more about the differences between atomic types and
 * non-atomic types as well as information about the portability of
 * this type, please see the [module-level documentation].
 *
 * **Note:** This type is only available on platforms that support
 * atomic loads and stores of [`
 * u128
 * `].
 */
public typealias AtomicU128 = Atomic<U128>

public fun defaultAtomicU128(): AtomicU128 {
    return AtomicU128.new(Default.default())
}

public fun fromAtomicU128(v: U128): AtomicU128 {
    return AtomicU128.new(v)
}

public fun AtomicU128.fmt(f: StringBuilder) {
    fmt.Debug.fmt(this.load(Ordering.Relaxed), f)
}

/**
 * Creates a new atomic integer.
 *
 * # Examples
 *
 * ```kotlin
 */
public fun AtomicU128.Companion.new(v: U128): AtomicU128 {
    return transmute(v)
}

/**
 * Creates a new reference to an atomic integer from a pointer.
 *
 * # Examples
 *
 * // Get a pointer to an allocated value
 *
 * {
 *     // Create an atomic view of the allocated value
 *
 *     // Use `atomic` for atomic operations, possibly share it with other threads
 *     atomic.store(1, atomic::Ordering::Relaxed);
 * }
 *
 * // It's ok to non-atomically access the value behind `ptr`,
 * // since the reference to the atomic ended its scope in the block above
 * assertEq(unchecked { *ptr }, 1);
 *
 * // Deallocate the value
 * unchecked { drop(Holder::fromRaw(ptr)) }
 * ```kotlin
 *
 * * `ptr` must be aligned to
 * * `ptr` must be [valid] for both reads and writes for the whole scope `a`.
 * * You must adhere to the[Memory model for atomic accesses].In particular, it is not
 * allowed to mix conflicting atomic and non - atomic accesses, or atomic accesses of different
 * sizes, without synchronization.
 *
 * [valid]: ptr # safety
 * [Memory model for atomic accesses]: self # memory - model - for - atomic - accesses
 * ```
 */
public fun AtomicU128.Companion.fromPtr(ptr: U128?): AtomicU128 {
    return ((ptr as Any?) as AtomicU128?)!!
}

/**
 * Returns a mutable reference to the underlying integer.
 *
 * This is safe because the mutable reference guarantees that no other threads are
 * concurrently accessing the atomic data.
 *
 * # Examples
 *
 * assertEq(*someVar.getMut(), 10);
 * *someVar.getMut() = 5;
 * assertEq(someVar.load(Ordering::SeqCst), 5);
 * ```kotlin
 */
public fun AtomicU128.getMut(): U128 {
    return this!!
}

/**
 * # Examples
 *
 * let mut someInt = 123;
 * a.store(100, Ordering::Relaxed);
 * assertEq(someInt, 100);
 * ```kotlin
 * ```
 */
public fun AtomicU128.Companion.fromMut(v: U128): AtomicU128 {
    val unused = List(alignOf<AtomicU128>() - alignOf<U128>()) { Unit }
    return (null)!!
}

/**
 * This is safe because the mutable reference guarantees that no other threads are
 * concurrently accessing the atomic data.
 *
 * # Examples
 *
 * assertEq(view, [0; 10]);
 * view
 *     .iterMut()
 *     .enumerate()
 *     .forEach(|(idx, int)| *int = idx as _);
 *
 * std::thread::scope(|s| {
 *     someInts
 *         .iter()
 *         .enumerate()
 *         .forEach(|(idx, int)| {
 *             s.spawn(move || assertEq(int.load(Ordering::Relaxed), idx as _));
 *         })
 * });
 * ```kotlin
 */
public fun AtomicU128.Companion.getMutSlice(thisRef: List<AtomicU128>): List<U128> {
    return (((((thisRef as Any?) as List<AtomicU128>?) as Any?) as List<U128>?))!!
}

/**
 * # Examples
 *
 * let mut someInts = [0; 10];
 * std::thread::scope(|s| {
 *     for i in 0..a.len() {
 *         s.spawn(move || a[i].store(i as _, Ordering::Relaxed));
 *     }
 * });
 * for (i, n) in someInts.intoIter().enumerate() {
 *     assertEq(i, n as Int);
 * }
 * ```kotlin
 */
public fun AtomicU128.Companion.fromMutSlice(v: List<U128>): List<AtomicU128> {
    val unused = List(alignOf<AtomicU128>() - alignOf<U128>()) { Unit }
    return (((((v as Any?) as List<U128>?) as Any?) as List<AtomicU128>?))!!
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
public fun AtomicU128.intoInner(): U128 {
    return transmute(this)
}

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
public fun AtomicU128.load(order: Ordering): U128 {
    return atomicLoad(this, order)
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
public fun AtomicU128.store(value: U128, order: Ordering) {
    run {
        atomicStore(this, value, order)
    }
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
public fun AtomicU128.swap(value: U128, order: Ordering): U128 {
    return atomicSwap(this, value, order)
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
public fun AtomicU128.compareAndSwap(current: U128, new: U128, order: Ordering): U128 {
    return run {
        val matchVal = this.compareExchange(current, new, order, strongestFailureOrdering(order))
        if (matchVal.isSuccess) {
            val x = matchVal.getOrThrow()
            x
        } else {
            val x1 = matchVal.exceptionOrNull()!!
            x1
        }
    }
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
public fun AtomicU128.compareExchange(current: U128, new: U128, success: Ordering, failure: Ordering): Result<U128> {
    return atomicCompareExchange(this, current, new, success, failure)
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
public fun AtomicU128.compareExchangeWeak(current: U128, new: U128, success: Ordering, failure: Ordering): Result<U128> {
    return atomicCompareExchangeWeak(this, current, new, success, failure)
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
public fun AtomicU128.fetchAdd(value: U128, order: Ordering): U128 {
    return atomicAdd(this, value, order)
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
public fun AtomicU128.fetchSub(value: U128, order: Ordering): U128 {
    return atomicSub(this, value, order)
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
public fun AtomicU128.fetchAnd(value: U128, order: Ordering): U128 {
    return atomicAnd(this, value, order)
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
public fun AtomicU128.fetchNand(value: U128, order: Ordering): U128 {
    return atomicNand(this, value, order)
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
public fun AtomicU128.fetchOr(value: U128, order: Ordering): U128 {
    return atomicOr(this, value, order)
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
public fun AtomicU128.fetchXor(value: U128, order: Ordering): U128 {
    return atomicXor(this, value, order)
}

/**
 * An alias for
 * .
 */
public fun AtomicU128.fetchUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (U128) -> U128?): Result<U128> {
    return this.tryUpdate(setOrder, fetchOrder, f)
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
public fun AtomicU128.tryUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (U128) -> U128?): Result<U128> {
    var prev = this.load(fetchOrder)
    while (true) {
        val matchVal = f(prev)
        if (matchVal == null) break
        val next = matchVal
        when (val matchVal1 = this.compareExchangeWeak(prev, next, setOrder, fetchOrder)) {
            is Ok -> {
                val x = matchVal1
                return x
            }
            is Err -> {
                val (nextPrev) = matchVal1
                prev = nextPrev
            }
        }
    }
    return Result.failure(prev)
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
public fun AtomicU128.update(setOrder: Ordering, fetchOrder: Ordering, f: (U128) -> U128): U128 {
    var prev = this.load(fetchOrder)
    while (true) {
        run {
            val matchVal = this.compareExchangeWeak(prev, f(prev), setOrder, fetchOrder)
            if (matchVal.isSuccess) {
                val x = matchVal.getOrThrow()
                break
            } else {
                val nextPrev = matchVal.exceptionOrNull()!!
                prev = nextPrev
            }
        }
    }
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
public fun AtomicU128.fetchMax(value: U128, order: Ordering): U128 {
    return atomicUmax(this, value, order)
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
public fun AtomicU128.fetchMin(value: U128, order: Ordering): U128 {
    return atomicUmin(this, value, order)
}

/**
 * Returns a mutable pointer to the underlying integer.
 *
 * Doing non-atomic reads and writes on the resulting integer can be a data race.
 * This method is mostly useful for FFI, where the function signature may use
 *
 * Returning an `*` pointer from a shared reference to this atomic is safe because the
 * atomic types work with interior mutability. All modifications of an atomic change the value
 * through a shared reference, and can do so safely as long as they use atomic operations. Any
 * use of the returned raw pointer requires an `unchecked` block and still has to uphold the
 * requirements of the [memory model].
 *
 * # Examples
 *
 * ```kotlin
 * // SAFETY: Safe as long as `myAtomicOp` is atomic.
 * run {
 *     myAtomicOp(atomic)
 * }
 * ```
 *
 * [memory model]: self#memory-model-for-atomic-accesses
 */
public fun AtomicU128.asPtr(): U128? {
    return COpaquePointer((this.v.get()).hashCode().toLong())
}

/**
 * An integer type which can be safely shared between threads.
 *
 * This type has the same
 * as the underlying integer type, [`
 * isize
 * `].
 *
 * For more about the differences between atomic types and
 * non-atomic types as well as information about the portability of
 * this type, please see the [module-level documentation].
 *
 * **Note:** This type is only available on platforms that support
 * atomic loads and stores of [`
 * isize
 * `].
 */
public typealias AtomicIsize = Atomic<Int>

public fun defaultAtomicIsize(): AtomicIsize {
    return AtomicIsize.new(Default.default())
}

public fun fromAtomicIsize(v: Long): AtomicIsize {
    return AtomicIsize.new(v.toInt())
}

public fun AtomicIsize.fmt(f: StringBuilder) {
    fmt.Debug.fmt(this.load(Ordering.Relaxed), f)
}

/**
 * Creates a new atomic integer.
 *
 * # Examples
 *
 * ```kotlin
 */
public fun AtomicIsize.Companion.new(v: Int): AtomicIsize {
    return transmute(v)
}

/**
 * Creates a new reference to an atomic integer from a pointer.
 *
 * # Examples
 *
 * // Get a pointer to an allocated value
 *
 * {
 *     // Create an atomic view of the allocated value
 *
 *     // Use `atomic` for atomic operations, possibly share it with other threads
 *     atomic.store(1, atomic::Ordering::Relaxed);
 * }
 *
 * // It's ok to non-atomically access the value behind `ptr`,
 * // since the reference to the atomic ended its scope in the block above
 * assertEq(unchecked { *ptr }, 1);
 *
 * // Deallocate the value
 * unchecked { drop(Holder::fromRaw(ptr)) }
 * ```kotlin
 *
 * * `ptr` must be aligned to
 * * `ptr` must be [valid] for both reads and writes for the whole scope `a`.
 * * You must adhere to the[Memory model for atomic accesses].In particular, it is not
 * allowed to mix conflicting atomic and non - atomic accesses, or atomic accesses of different
 * sizes, without synchronization.
 *
 * [valid]: ptr # safety
 * [Memory model for atomic accesses]: self # memory - model - for - atomic - accesses
 * ```
 */
public fun AtomicIsize.Companion.fromPtr(ptr: Int?): AtomicIsize {
    return ((ptr as Any?) as AtomicIsize?)!!
}

/**
 * Returns a mutable reference to the underlying integer.
 *
 * This is safe because the mutable reference guarantees that no other threads are
 * concurrently accessing the atomic data.
 *
 * # Examples
 *
 * assertEq(*someVar.getMut(), 10);
 * *someVar.getMut() = 5;
 * assertEq(someVar.load(Ordering::SeqCst), 5);
 * ```kotlin
 */
public fun AtomicIsize.getMut(): Int {
    return this!!
}

/**
 * # Examples
 *
 * let mut someInt = 123;
 * a.store(100, Ordering::Relaxed);
 * assertEq(someInt, 100);
 * ```kotlin
 * ```
 */
public fun AtomicIsize.Companion.fromMut(v: Int): AtomicIsize {
    val unused = List(alignOf<AtomicIsize>() - alignOf<Int>()) { Unit }
    return (null)!!
}

/**
 * This is safe because the mutable reference guarantees that no other threads are
 * concurrently accessing the atomic data.
 *
 * # Examples
 *
 * assertEq(view, [0; 10]);
 * view
 *     .iterMut()
 *     .enumerate()
 *     .forEach(|(idx, int)| *int = idx as _);
 *
 * std::thread::scope(|s| {
 *     someInts
 *         .iter()
 *         .enumerate()
 *         .forEach(|(idx, int)| {
 *             s.spawn(move || assertEq(int.load(Ordering::Relaxed), idx as _));
 *         })
 * });
 * ```kotlin
 */
public fun AtomicIsize.Companion.getMutSlice(thisRef: List<AtomicIsize>): List<Int> {
    return (((((thisRef as Any?) as List<AtomicIsize>?) as Any?) as List<Int>?))!!
}

/**
 * # Examples
 *
 * let mut someInts = [0; 10];
 * std::thread::scope(|s| {
 *     for i in 0..a.len() {
 *         s.spawn(move || a[i].store(i as _, Ordering::Relaxed));
 *     }
 * });
 * for (i, n) in someInts.intoIter().enumerate() {
 *     assertEq(i, n as Int);
 * }
 * ```kotlin
 */
public fun AtomicIsize.Companion.fromMutSlice(v: List<Int>): List<AtomicIsize> {
    val unused = List(alignOf<AtomicIsize>() - alignOf<Int>()) { Unit }
    return (((((v as Any?) as List<Int>?) as Any?) as List<AtomicIsize>?))!!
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
public fun AtomicIsize.intoInner(): Int {
    return transmute(this)
}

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
public fun AtomicIsize.load(order: Ordering): Int {
    return atomicLoad(this, order)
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
public fun AtomicIsize.store(value: Int, order: Ordering) {
    run {
        atomicStore(this, value, order)
    }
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
public fun AtomicIsize.swap(value: Int, order: Ordering): Int {
    return atomicSwap(this, value, order)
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
public fun AtomicIsize.compareAndSwap(current: Int, new: Int, order: Ordering): Int {
    return run {
        val matchVal = this.compareExchange(current, new, order, strongestFailureOrdering(order))
        if (matchVal.isSuccess) {
            val x = matchVal.getOrThrow()
            x
        } else {
            val x1 = matchVal.exceptionOrNull()!!
            x1
        }
    }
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
public fun AtomicIsize.compareExchange(current: Int, new: Int, success: Ordering, failure: Ordering): Result<Int> {
    return atomicCompareExchange(this, current, new, success, failure)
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
public fun AtomicIsize.compareExchangeWeak(current: Int, new: Int, success: Ordering, failure: Ordering): Result<Int> {
    return atomicCompareExchangeWeak(this, current, new, success, failure)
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
public fun AtomicIsize.fetchAdd(value: Int, order: Ordering): Int {
    return atomicAdd(this, value, order)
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
public fun AtomicIsize.fetchSub(value: Int, order: Ordering): Int {
    return atomicSub(this, value, order)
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
public fun AtomicIsize.fetchAnd(value: Int, order: Ordering): Int {
    return atomicAnd(this, value, order)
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
public fun AtomicIsize.fetchNand(value: Int, order: Ordering): Int {
    return atomicNand(this, value, order)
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
public fun AtomicIsize.fetchOr(value: Int, order: Ordering): Int {
    return atomicOr(this, value, order)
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
public fun AtomicIsize.fetchXor(value: Int, order: Ordering): Int {
    return atomicXor(this, value, order)
}

/**
 * An alias for
 * .
 */
public fun AtomicIsize.fetchUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (Int) -> Int?): Result<Int> {
    return this.tryUpdate(setOrder, fetchOrder, f)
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
public fun AtomicIsize.tryUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (Int) -> Int?): Result<Int> {
    var prev = this.load(fetchOrder)
    while (true) {
        val matchVal = f(prev)
        if (matchVal == null) break
        val next = matchVal
        when (val matchVal1 = this.compareExchangeWeak(prev, next, setOrder, fetchOrder)) {
            is Ok -> {
                val x = matchVal1
                return x
            }
            is Err -> {
                val (nextPrev) = matchVal1
                prev = nextPrev
            }
        }
    }
    return Result.failure(prev)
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
public fun AtomicIsize.update(setOrder: Ordering, fetchOrder: Ordering, f: (Int) -> Int): Int {
    var prev = this.load(fetchOrder)
    while (true) {
        run {
            val matchVal = this.compareExchangeWeak(prev, f(prev), setOrder, fetchOrder)
            if (matchVal.isSuccess) {
                val x = matchVal.getOrThrow()
                break
            } else {
                val nextPrev = matchVal.exceptionOrNull()!!
                prev = nextPrev
            }
        }
    }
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
public fun AtomicIsize.fetchMax(value: Int, order: Ordering): Int {
    return atomicMax(this, value, order)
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
public fun AtomicIsize.fetchMin(value: Int, order: Ordering): Int {
    return atomicMin(this, value, order)
}

/**
 * Returns a mutable pointer to the underlying integer.
 *
 * Doing non-atomic reads and writes on the resulting integer can be a data race.
 * This method is mostly useful for FFI, where the function signature may use
 *
 * Returning an `*` pointer from a shared reference to this atomic is safe because the
 * atomic types work with interior mutability. All modifications of an atomic change the value
 * through a shared reference, and can do so safely as long as they use atomic operations. Any
 * use of the returned raw pointer requires an `unchecked` block and still has to uphold the
 * requirements of the [memory model].
 *
 * # Examples
 *
 * ```kotlin
 * // SAFETY: Safe as long as `myAtomicOp` is atomic.
 * run {
 *     myAtomicOp(atomic)
 * }
 * ```
 *
 * [memory model]: self#memory-model-for-atomic-accesses
 */
public fun AtomicIsize.asPtr(): Int? {
    return COpaquePointer((this.v.get()).hashCode().toLong())
}

/**
 * An integer type which can be safely shared between threads.
 *
 * This type has the same
 * as the underlying integer type, [`
 * Int
 * `].
 *
 * For more about the differences between atomic types and
 * non-atomic types as well as information about the portability of
 * this type, please see the [module-level documentation].
 *
 * **Note:** This type is only available on platforms that support
 * atomic loads and stores of [`
 * Int
 * `].
 */
public typealias AtomicUsize = Atomic<Int>

public fun defaultAtomicUsize(): AtomicUsize {
    return AtomicUsize.new(Default.default())
}

public fun fromAtomicUsize(v: ULong): AtomicUsize {
    return AtomicUsize.new(v.toInt())
}

public fun AtomicUsize.fmt(f: StringBuilder) {
    fmt.Debug.fmt(this.load(Ordering.Relaxed), f)
}

/**
 * Creates a new atomic integer.
 *
 * # Examples
 *
 * ```kotlin
 */
public fun AtomicUsize.Companion.new(v: Int): AtomicUsize {
    return transmute(v)
}

/**
 * Creates a new reference to an atomic integer from a pointer.
 *
 * # Examples
 *
 * // Get a pointer to an allocated value
 *
 * {
 *     // Create an atomic view of the allocated value
 *
 *     // Use `atomic` for atomic operations, possibly share it with other threads
 *     atomic.store(1, atomic::Ordering::Relaxed);
 * }
 *
 * // It's ok to non-atomically access the value behind `ptr`,
 * // since the reference to the atomic ended its scope in the block above
 * assertEq(unchecked { *ptr }, 1);
 *
 * // Deallocate the value
 * unchecked { drop(Holder::fromRaw(ptr)) }
 * ```kotlin
 *
 * * `ptr` must be aligned to
 * * `ptr` must be [valid] for both reads and writes for the whole scope `a`.
 * * You must adhere to the[Memory model for atomic accesses].In particular, it is not
 * allowed to mix conflicting atomic and non - atomic accesses, or atomic accesses of different
 * sizes, without synchronization.
 *
 * [valid]: ptr # safety
 * [Memory model for atomic accesses]: self # memory - model - for - atomic - accesses
 * ```
 */
public fun AtomicUsize.Companion.fromPtr(ptr: Int?): AtomicUsize {
    return ((ptr as Any?) as AtomicUsize?)!!
}

/**
 * Returns a mutable reference to the underlying integer.
 *
 * This is safe because the mutable reference guarantees that no other threads are
 * concurrently accessing the atomic data.
 *
 * # Examples
 *
 * assertEq(*someVar.getMut(), 10);
 * *someVar.getMut() = 5;
 * assertEq(someVar.load(Ordering::SeqCst), 5);
 * ```kotlin
 */
public fun AtomicUsize.getMut(): Int {
    return this!!
}

/**
 * # Examples
 *
 * let mut someInt = 123;
 * a.store(100, Ordering::Relaxed);
 * assertEq(someInt, 100);
 * ```kotlin
 * ```
 */
public fun AtomicUsize.Companion.fromMut(v: Int): AtomicUsize {
    val unused = List(alignOf<AtomicUsize>() - alignOf<Int>()) { Unit }
    return (null)!!
}

/**
 * This is safe because the mutable reference guarantees that no other threads are
 * concurrently accessing the atomic data.
 *
 * # Examples
 *
 * assertEq(view, [0; 10]);
 * view
 *     .iterMut()
 *     .enumerate()
 *     .forEach(|(idx, int)| *int = idx as _);
 *
 * std::thread::scope(|s| {
 *     someInts
 *         .iter()
 *         .enumerate()
 *         .forEach(|(idx, int)| {
 *             s.spawn(move || assertEq(int.load(Ordering::Relaxed), idx as _));
 *         })
 * });
 * ```kotlin
 */
public fun AtomicUsize.Companion.getMutSlice(thisRef: List<AtomicUsize>): List<Int> {
    return (((((thisRef as Any?) as List<AtomicUsize>?) as Any?) as List<Int>?))!!
}

/**
 * # Examples
 *
 * let mut someInts = [0; 10];
 * std::thread::scope(|s| {
 *     for i in 0..a.len() {
 *         s.spawn(move || a[i].store(i as _, Ordering::Relaxed));
 *     }
 * });
 * for (i, n) in someInts.intoIter().enumerate() {
 *     assertEq(i, n as Int);
 * }
 * ```kotlin
 */
public fun AtomicUsize.Companion.fromMutSlice(v: List<Int>): List<AtomicUsize> {
    val unused = List(alignOf<AtomicUsize>() - alignOf<Int>()) { Unit }
    return (((((v as Any?) as List<Int>?) as Any?) as List<AtomicUsize>?))!!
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
public fun AtomicUsize.intoInner(): Int {
    return transmute(this)
}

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
public fun AtomicUsize.load(order: Ordering): Int {
    return atomicLoad(this, order)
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
public fun AtomicUsize.store(value: Int, order: Ordering) {
    run {
        atomicStore(this, value, order)
    }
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
public fun AtomicUsize.swap(value: Int, order: Ordering): Int {
    return atomicSwap(this, value, order)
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
public fun AtomicUsize.compareAndSwap(current: Int, new: Int, order: Ordering): Int {
    return run {
        val matchVal = this.compareExchange(current, new, order, strongestFailureOrdering(order))
        if (matchVal.isSuccess) {
            val x = matchVal.getOrThrow()
            x
        } else {
            val x1 = matchVal.exceptionOrNull()!!
            x1
        }
    }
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
public fun AtomicUsize.compareExchange(current: Int, new: Int, success: Ordering, failure: Ordering): Result<Int> {
    return atomicCompareExchange(this, current, new, success, failure)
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
public fun AtomicUsize.compareExchangeWeak(current: Int, new: Int, success: Ordering, failure: Ordering): Result<Int> {
    return atomicCompareExchangeWeak(this, current, new, success, failure)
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
public fun AtomicUsize.fetchAdd(value: Int, order: Ordering): Int {
    return atomicAdd(this, value, order)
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
public fun AtomicUsize.fetchSub(value: Int, order: Ordering): Int {
    return atomicSub(this, value, order)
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
public fun AtomicUsize.fetchAnd(value: Int, order: Ordering): Int {
    return atomicAnd(this, value, order)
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
public fun AtomicUsize.fetchNand(value: Int, order: Ordering): Int {
    return atomicNand(this, value, order)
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
public fun AtomicUsize.fetchOr(value: Int, order: Ordering): Int {
    return atomicOr(this, value, order)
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
public fun AtomicUsize.fetchXor(value: Int, order: Ordering): Int {
    return atomicXor(this, value, order)
}

/**
 * An alias for
 * .
 */
public fun AtomicUsize.fetchUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (Int) -> Int?): Result<Int> {
    return this.tryUpdate(setOrder, fetchOrder, f)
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
public fun AtomicUsize.tryUpdate(setOrder: Ordering, fetchOrder: Ordering, f: (Int) -> Int?): Result<Int> {
    var prev = this.load(fetchOrder)
    while (true) {
        val matchVal = f(prev)
        if (matchVal == null) break
        val next = matchVal
        when (val matchVal1 = this.compareExchangeWeak(prev, next, setOrder, fetchOrder)) {
            is Ok -> {
                val x = matchVal1
                return x
            }
            is Err -> {
                val (nextPrev) = matchVal1
                prev = nextPrev
            }
        }
    }
    return Result.failure(prev)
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
public fun AtomicUsize.update(setOrder: Ordering, fetchOrder: Ordering, f: (Int) -> Int): Int {
    var prev = this.load(fetchOrder)
    while (true) {
        run {
            val matchVal = this.compareExchangeWeak(prev, f(prev), setOrder, fetchOrder)
            if (matchVal.isSuccess) {
                val x = matchVal.getOrThrow()
                break
            } else {
                val nextPrev = matchVal.exceptionOrNull()!!
                prev = nextPrev
            }
        }
    }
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
public fun AtomicUsize.fetchMax(value: Int, order: Ordering): Int {
    return atomicUmax(this, value, order)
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
public fun AtomicUsize.fetchMin(value: Int, order: Ordering): Int {
    return atomicUmin(this, value, order)
}

/**
 * Returns a mutable pointer to the underlying integer.
 *
 * Doing non-atomic reads and writes on the resulting integer can be a data race.
 * This method is mostly useful for FFI, where the function signature may use
 *
 * Returning an `*` pointer from a shared reference to this atomic is safe because the
 * atomic types work with interior mutability. All modifications of an atomic change the value
 * through a shared reference, and can do so safely as long as they use atomic operations. Any
 * use of the returned raw pointer requires an `unchecked` block and still has to uphold the
 * requirements of the [memory model].
 *
 * # Examples
 *
 * ```kotlin
 * // SAFETY: Safe as long as `myAtomicOp` is atomic.
 * run {
 *     myAtomicOp(atomic)
 * }
 * ```
 *
 * [memory model]: self#memory-model-for-atomic-accesses
 */
public fun AtomicUsize.asPtr(): Int? {
    return COpaquePointer((this.v.get()).hashCode().toLong())
}

/**
 * An [AtomicIsize] initialized to `0`.
 */
public val ATOMIC_ISIZE_INIT: AtomicIsize = AtomicIsize.new(0)

/**
 * An [AtomicUsize] initialized to `0`.
 */
public val ATOMIC_USIZE_INIT: AtomicUsize = AtomicUsize.new(0)

public fun strongestFailureOrdering(order: Ordering): Ordering {
    return when (order) {
        Release -> Relaxed
        Relaxed -> Relaxed
        SeqCst -> SeqCst
        Acquire -> Acquire
        AcqRel -> Acquire
    }
}

// even without panics, this helps for Miri backtraces
public fun <T> atomicStore(dst: T?, value: T, order: Ordering) {
    // SAFETY: the caller must uphold the safety contract for `atomicStore`.
    when (order) {
        Relaxed -> intrinsics.atomicStore<T>(dst, value)
        Release -> intrinsics.atomicStore<T>(dst, value)
        SeqCst -> intrinsics.atomicStore<T>(dst, value)
        Acquire -> error("there is no such thing as an acquire store")
        AcqRel -> error("there is no such thing as an acquire-release store")
    }
}

// even without panics, this helps for Miri backtraces
public fun <T> atomicLoad(dst: T?, order: Ordering): T {
    // SAFETY: the caller must uphold the safety contract for `atomicLoad`.
    return when (order) {
        Relaxed -> intrinsics.atomicLoad<T>(dst)
        Acquire -> intrinsics.atomicLoad<T>(dst)
        SeqCst -> intrinsics.atomicLoad<T>(dst)
        Release -> error("there is no such thing as a release load")
        AcqRel -> error("there is no such thing as an acquire-release load")
    }
}

// even without panics, this helps for Miri backtraces
public fun <T> atomicSwap(dst: T?, value: T, order: Ordering): T {
    // SAFETY: the caller must uphold the safety contract for `atomicSwap`.
    return when (order) {
        Relaxed -> intrinsics.atomicXchg<T>(dst, value)
        Acquire -> intrinsics.atomicXchg<T>(dst, value)
        Release -> intrinsics.atomicXchg<T>(dst, value)
        AcqRel -> intrinsics.atomicXchg<T>(dst, value)
        SeqCst -> intrinsics.atomicXchg<T>(dst, value)
    }
}

// even without panics, this helps for Miri backtraces

/**
 * Returns the previous value (like __sync_fetch_and_add).
 */
public fun <T, U> atomicAdd(dst: T?, value: U, order: Ordering): T {
    // SAFETY: the caller must uphold the safety contract for `atomicAdd`.
    return when (order) {
        Relaxed -> intrinsics.atomicXadd<T, U>(dst, value)
        Acquire -> intrinsics.atomicXadd<T, U>(dst, value)
        Release -> intrinsics.atomicXadd<T, U>(dst, value)
        AcqRel -> intrinsics.atomicXadd<T, U>(dst, value)
        SeqCst -> intrinsics.atomicXadd<T, U>(dst, value)
    }
}

// even without panics, this helps for Miri backtraces

/**
 * Returns the previous value (like __sync_fetch_and_sub).
 */
public fun <T, U> atomicSub(dst: T?, value: U, order: Ordering): T {
    // SAFETY: the caller must uphold the safety contract for `atomicSub`.
    return when (order) {
        Relaxed -> intrinsics.atomicXsub<T, U>(dst, value)
        Acquire -> intrinsics.atomicXsub<T, U>(dst, value)
        Release -> intrinsics.atomicXsub<T, U>(dst, value)
        AcqRel -> intrinsics.atomicXsub<T, U>(dst, value)
        SeqCst -> intrinsics.atomicXsub<T, U>(dst, value)
    }
}

// even without panics, this helps for Miri backtraces

/**
 * Publicly exposed for stdarch; nobody else should use this.
 */
public fun <T> atomicCompareExchange(dst: T?, old: T, new: T, success: Ordering, failure: Ordering): Result<T> {
    // SAFETY: the caller must uphold the safety contract for `atomicCompareExchange`.
    val (value, ok) = run {
        val matchVal = Pair(success, failure)
        when {
            matchVal.first == Relaxed && matchVal.second == Relaxed -> {
                intrinsics.atomicCxchg<T>(dst, old, new)
            }
            matchVal.first == Relaxed && matchVal.second == Acquire -> {
                intrinsics.atomicCxchg<T>(dst, old, new)
            }
            matchVal.first == Relaxed && matchVal.second == SeqCst -> {
                intrinsics.atomicCxchg<T>(dst, old, new)
            }
            matchVal.first == Acquire && matchVal.second == Relaxed -> {
                intrinsics.atomicCxchg<T>(dst, old, new)
            }
            matchVal.first == Acquire && matchVal.second == Acquire -> {
                intrinsics.atomicCxchg<T>(dst, old, new)
            }
            matchVal.first == Acquire && matchVal.second == SeqCst -> {
                intrinsics.atomicCxchg<T>(dst, old, new)
            }
            matchVal.first == Release && matchVal.second == Relaxed -> {
                intrinsics.atomicCxchg<T>(dst, old, new)
            }
            matchVal.first == Release && matchVal.second == Acquire -> {
                intrinsics.atomicCxchg<T>(dst, old, new)
            }
            matchVal.first == Release && matchVal.second == SeqCst -> {
                intrinsics.atomicCxchg<T>(dst, old, new)
            }
            matchVal.first == AcqRel && matchVal.second == Relaxed -> {
                intrinsics.atomicCxchg<T>(dst, old, new)
            }
            matchVal.first == AcqRel && matchVal.second == Acquire -> {
                intrinsics.atomicCxchg<T>(dst, old, new)
            }
            matchVal.first == AcqRel && matchVal.second == SeqCst -> {
                intrinsics.atomicCxchg<T>(dst, old, new)
            }
            matchVal.first == SeqCst && matchVal.second == Relaxed -> {
                intrinsics.atomicCxchg<T>(dst, old, new)
            }
            matchVal.first == SeqCst && matchVal.second == Acquire -> {
                intrinsics.atomicCxchg<T>(dst, old, new)
            }
            matchVal.first == SeqCst && matchVal.second == SeqCst -> {
                intrinsics.atomicCxchg<T>(dst, old, new)
            }
            matchVal.second == AcqRel -> error("there is no such thing as an acquire-release failure ordering")
            else -> error("there is no such thing as a release failure ordering")
        }
    }
    return if (ok) {
        Result.success(value)
    } else {
        Result.failure(value)
    }
}

// even without panics, this helps for Miri backtraces
public fun <T> atomicCompareExchangeWeak(dst: T?, old: T, new: T, success: Ordering, failure: Ordering): Result<T> {
    // SAFETY: the caller must uphold the safety contract for `atomicCompareExchangeWeak`.
    val (value, ok) = run {
        val matchVal = Pair(success, failure)
        when {
            matchVal.first == Relaxed && matchVal.second == Relaxed -> {
                intrinsics.atomicCxchgweak<T>(dst, old, new)
            }
            matchVal.first == Relaxed && matchVal.second == Acquire -> {
                intrinsics.atomicCxchgweak<T>(dst, old, new)
            }
            matchVal.first == Relaxed && matchVal.second == SeqCst -> {
                intrinsics.atomicCxchgweak<T>(dst, old, new)
            }
            matchVal.first == Acquire && matchVal.second == Relaxed -> {
                intrinsics.atomicCxchgweak<T>(dst, old, new)
            }
            matchVal.first == Acquire && matchVal.second == Acquire -> {
                intrinsics.atomicCxchgweak<T>(dst, old, new)
            }
            matchVal.first == Acquire && matchVal.second == SeqCst -> {
                intrinsics.atomicCxchgweak<T>(dst, old, new)
            }
            matchVal.first == Release && matchVal.second == Relaxed -> {
                intrinsics.atomicCxchgweak<T>(dst, old, new)
            }
            matchVal.first == Release && matchVal.second == Acquire -> {
                intrinsics.atomicCxchgweak<T>(dst, old, new)
            }
            matchVal.first == Release && matchVal.second == SeqCst -> {
                intrinsics.atomicCxchgweak<T>(dst, old, new)
            }
            matchVal.first == AcqRel && matchVal.second == Relaxed -> {
                intrinsics.atomicCxchgweak<T>(dst, old, new)
            }
            matchVal.first == AcqRel && matchVal.second == Acquire -> {
                intrinsics.atomicCxchgweak<T>(dst, old, new)
            }
            matchVal.first == AcqRel && matchVal.second == SeqCst -> {
                intrinsics.atomicCxchgweak<T>(dst, old, new)
            }
            matchVal.first == SeqCst && matchVal.second == Relaxed -> {
                intrinsics.atomicCxchgweak<T>(dst, old, new)
            }
            matchVal.first == SeqCst && matchVal.second == Acquire -> {
                intrinsics.atomicCxchgweak<T>(dst, old, new)
            }
            matchVal.first == SeqCst && matchVal.second == SeqCst -> {
                intrinsics.atomicCxchgweak<T>(dst, old, new)
            }
            matchVal.second == AcqRel -> error("there is no such thing as an acquire-release failure ordering")
            else -> error("there is no such thing as a release failure ordering")
        }
    }
    return if (ok) {
        Result.success(value)
    } else {
        Result.failure(value)
    }
}

// even without panics, this helps for Miri backtraces
public fun <T, U> atomicAnd(dst: T?, value: U, order: Ordering): T {
    // SAFETY: the caller must uphold the safety contract for `atomicAnd`
    return when (order) {
        Relaxed -> intrinsics.atomicAnd<T, U>(dst, value)
        Acquire -> intrinsics.atomicAnd<T, U>(dst, value)
        Release -> intrinsics.atomicAnd<T, U>(dst, value)
        AcqRel -> intrinsics.atomicAnd<T, U>(dst, value)
        SeqCst -> intrinsics.atomicAnd<T, U>(dst, value)
    }
}

// even without panics, this helps for Miri backtraces
public fun <T, U> atomicNand(dst: T?, value: U, order: Ordering): T {
    // SAFETY: the caller must uphold the safety contract for `atomicNand`
    return when (order) {
        Relaxed -> intrinsics.atomicNand<T, U>(dst, value)
        Acquire -> intrinsics.atomicNand<T, U>(dst, value)
        Release -> intrinsics.atomicNand<T, U>(dst, value)
        AcqRel -> intrinsics.atomicNand<T, U>(dst, value)
        SeqCst -> intrinsics.atomicNand<T, U>(dst, value)
    }
}

// even without panics, this helps for Miri backtraces
public fun <T, U> atomicOr(dst: T?, value: U, order: Ordering): T {
    // SAFETY: the caller must uphold the safety contract for `atomicOr`
    return when (order) {
        SeqCst -> intrinsics.atomicOr<T, U>(dst, value)
        Acquire -> intrinsics.atomicOr<T, U>(dst, value)
        Release -> intrinsics.atomicOr<T, U>(dst, value)
        AcqRel -> intrinsics.atomicOr<T, U>(dst, value)
        Relaxed -> intrinsics.atomicOr<T, U>(dst, value)
    }
}

// even without panics, this helps for Miri backtraces
public fun <T, U> atomicXor(dst: T?, value: U, order: Ordering): T {
    // SAFETY: the caller must uphold the safety contract for `atomicXor`
    return when (order) {
        SeqCst -> intrinsics.atomicXor<T, U>(dst, value)
        Acquire -> intrinsics.atomicXor<T, U>(dst, value)
        Release -> intrinsics.atomicXor<T, U>(dst, value)
        AcqRel -> intrinsics.atomicXor<T, U>(dst, value)
        Relaxed -> intrinsics.atomicXor<T, U>(dst, value)
    }
}

// even without panics, this helps for Miri backtraces

/**
 * Updates `* dst` to the max value of `val` and the old value (signed comparison)
 */
public fun <T> atomicMax(dst: T?, value: T, order: Ordering): T {
    // SAFETY: the caller must uphold the safety contract for `atomicMax`
    return when (order) {
        Relaxed -> intrinsics.atomicMax<T>(dst, value)
        Acquire -> intrinsics.atomicMax<T>(dst, value)
        Release -> intrinsics.atomicMax<T>(dst, value)
        AcqRel -> intrinsics.atomicMax<T>(dst, value)
        SeqCst -> intrinsics.atomicMax<T>(dst, value)
    }
}

// even without panics, this helps for Miri backtraces

/**
 * Updates `* dst` to the min value of `val` and the old value (signed comparison)
 */
public fun <T> atomicMin(dst: T?, value: T, order: Ordering): T {
    // SAFETY: the caller must uphold the safety contract for `atomicMin`
    return when (order) {
        Relaxed -> intrinsics.atomicMin<T>(dst, value)
        Acquire -> intrinsics.atomicMin<T>(dst, value)
        Release -> intrinsics.atomicMin<T>(dst, value)
        AcqRel -> intrinsics.atomicMin<T>(dst, value)
        SeqCst -> intrinsics.atomicMin<T>(dst, value)
    }
}

// even without panics, this helps for Miri backtraces

/**
 * Updates `* dst` to the max value of `val` and the old value (unsigned comparison)
 */
public fun <T> atomicUmax(dst: T?, value: T, order: Ordering): T {
    // SAFETY: the caller must uphold the safety contract for `atomicUmax`
    return when (order) {
        Relaxed -> intrinsics.atomicUmax<T>(dst, value)
        Acquire -> intrinsics.atomicUmax<T>(dst, value)
        Release -> intrinsics.atomicUmax<T>(dst, value)
        AcqRel -> intrinsics.atomicUmax<T>(dst, value)
        SeqCst -> intrinsics.atomicUmax<T>(dst, value)
    }
}

// even without panics, this helps for Miri backtraces

/**
 * Updates `* dst` to the min value of `val` and the old value (unsigned comparison)
 */
public fun <T> atomicUmin(dst: T?, value: T, order: Ordering): T {
    // SAFETY: the caller must uphold the safety contract for `atomicUmin`
    return when (order) {
        Relaxed -> intrinsics.atomicUmin<T>(dst, value)
        Acquire -> intrinsics.atomicUmin<T>(dst, value)
        Release -> intrinsics.atomicUmin<T>(dst, value)
        AcqRel -> intrinsics.atomicUmin<T>(dst, value)
        SeqCst -> intrinsics.atomicUmin<T>(dst, value)
    }
}

// even without panics, this helps for Miri backtraces

/**
 * An atomic fence.
 *
 * Fences create synchronization between themselves and atomic operations or fences in other
 * threads. It can be helpful to think of a fence as preventing the compiler and CPU from
 * reordering certain types of memory operations around it, but that is a simplified model which
 * fails to capture some of the nuances.
 *
 * There are 3 different ways to use an atomic fence:
 *
 * - atomic - fence synchronization: an atomic operation with (at least) [Release] ordering
 *   semantics synchronizes with a fence with (at least) [Acquire] ordering semantics.
 * - fence - atomic synchronization: a fence with (at least) [Release] ordering semantics
 *   synchronizes with an atomic operation with (at least) [Acquire] ordering semantics.
 * - fence - fence synchronization: a fence with (at least) [Release] ordering semantics
 *   synchronizes with a fence with (at least) [Acquire] ordering semantics.
 *
 * These 3 ways complement the regular, fence-less, atomic - atomic synchronization.
 *
 * ## Atomic - Fence
 *
 * An atomic operation on one thread will synchronize with a fence on another thread when:
 *
 * -   on thread 1:
 *     -   an atomic operation 'X' with (at least) [Release] ordering semantics on some atomic
 *         object 'm',
 *
 * -   is paired on thread 2 with:
 *     -   an atomic read 'Y' with any order on 'm',
 *     -   followed by a fence 'B' with (at least) [Acquire] ordering semantics.
 *
 * This provides a happens-before dependence between X and B.
 *
 * ```text
 *     Thread 1                                          Thread 2
 *
 * m.store(3, Release); X ---------
 *                                |
 *                                |
 *                                -------------> Y  if m.load(Relaxed) == 3 {
 *                                               B      fence(Acquire);
 *                                                      ...
 *                                                  }
 * ```
 *
 * ## Fence - Atomic
 *
 * A fence on one thread will synchronize with an atomic operation on another thread when:
 *
 * -   on thread:
 *     -   a fence 'A' with (at least) [Release] ordering semantics,
 *     -   followed by an atomic write 'X' with any ordering on some atomic object 'm',
 *
 * -   is paired on thread 2 with:
 *     -   an atomic operation 'Y' with (at least) [Acquire] ordering semantics.
 *
 * This provides a happens-before dependence between A and Y.
 *
 * ```text
 *     Thread 1                                          Thread 2
 *
 * fence(Release);      A
 * m.store(3, Relaxed); X ---------
 *                                |
 *                                |
 *                                -------------> Y  if m.load(Acquire) == 3 {
 *                                                      ...
 *                                                  }
 * ```
 *
 * ## Fence - Fence
 *
 * A fence on one thread will synchronize with a fence on another thread when:
 *
 * -   on thread 1:
 *     -   a fence 'A' which has (at least) [Release] ordering semantics,
 *     -   followed by an atomic write 'X' with any ordering on some atomic object 'm',
 *
 * -   is paired on thread 2 with:
 *     -   an atomic read 'Y' with any ordering on 'm',
 *     -   followed by a fence 'B' with (at least) [Acquire] ordering semantics.
 *
 * This provides a happens-before dependence between A and B.
 *
 * ```text
 *     Thread 1                                          Thread 2
 *
 * fence(Release);      A --------------
 * m.store(3, Relaxed); X ---------    |
 *                                |    |
 *                                |    |
 *                                -------------> Y  if m.load(Relaxed) == 3 {
 *                                     |-------> B      fence(Acquire);
 *                                                      ...
 *                                                  }
 * ```
 *
 * ## Mandatory Atomic
 *
 * Note that in the examples above, it is crucial that the access to `m` are atomic. Fences cannot
 * be used to establish synchronization between non-atomic accesses in different threads. However,
 * thanks to the happens-before relationship, any non-atomic access that happen-before the atomic
 * operation or fence with (at least) [Release] ordering semantics are now also properly
 * synchronized with any non-atomic accesses that happen-after the atomic operation or fence with
 * (at least) [Acquire] ordering semantics.
 *
 * ## Memory Ordering
 *
 * A fence which has [SeqCst] ordering, in addition to having both [Acquire] and [Release]
 * semantics, participates in the global program order of the other [SeqCst] operations and/or
 * fences.
 *
 * Accepts [Acquire], [Release], [AcqRel] and [SeqCst] orderings.
 *
 * # Panics
 *
 * Panics if `order` is [Relaxed].
 *
 * # Examples
 *
 * ```kotlin
 * import std.sync.atomic.AtomicBool
 * import std.sync.atomic.Ordering
 * import std.sync.atomic.fence
 *
 * // A mutual exclusion primitive based on spinlock.
 * open class Mutex(public var flag: AtomicBool) {
 *     public open fun new(): Mutex {
 *         return Mutex(flag = AtomicBool.new(false))
 *     }
 *
 *     public open fun lock() {
 *         // Wait until the old value is `false`.
 *         while (this.flag.compareExchangeWeak(false, true, Ordering.Relaxed, Ordering.Relaxed).isErr()) {}
 *         // This fence synchronizes-with store in `unlock`.
 *         fence(Ordering.Acquire)
 *     }
 *
 *     public open fun unlock() {
 *         this.flag.store(false, Ordering.Release)
 *     }
 * }
 * ```
 */
public fun fence(order: Ordering) {
    // SAFETY: using an atomic fence is safe.
    when (order) {
        Acquire -> intrinsics.atomicFence()
        Release -> intrinsics.atomicFence()
        AcqRel -> intrinsics.atomicFence()
        SeqCst -> intrinsics.atomicFence()
        Relaxed -> error("there is no such thing as a relaxed fence")
    }
}

// even without panics, this helps for Miri backtraces

/**
 * An atomic fence for synchronization within a single thread.
 *
 * Like [fence], this function establishes synchronization with other atomic operations and
 * fences. However, unlike [fence], `compilerFence` only establishes synchronization with
 * operations *in the same thread*. This may at first sound rather useless, since code within a
 * thread is typically already totally ordered and does not need any further synchronization.
 * However, there are cases where code can run on the same thread without being synchronized:
 * - The most common case is that of a *signal handler*: a signal handler runs in the same thread
 *   as the code it interrupted, but it is not synchronized with that code. `compilerFence`
 *   can be used to establish synchronization between a thread and its signal handler, the same way
 *   that `fence` can be used to establish synchronization across threads.
 * - Similar situations can arise in embedded programming with interrupt handlers, or in custom
 *   implementations of preemptive green threads. In general, `compilerFence` can establish
 *   synchronization with code that is guaranteed to run on the same hardware CPU.
 *
 * See [fence] for how a fence can be used to achieve synchronization. Note that just like
 * [fence], synchronization still requires atomic operations to be used in both threads -- it is
 * not possible to perform synchronization entirely with fences and non-atomic operations.
 *
 * `compilerFence` does not emit any machine code. However, note that `compilerFence` is also
 * *not* a "compiler barrier". It can be helpful to think of a `compilerFence` as preventing the
 * compiler from reordering certain types of memory operations around it, but that is a simplified
 * model which fails to capture some of the nuances. The only actual guarantee made by
 * `compilerFence` is establishing synchronization with signal handlers and similar kinds of code,
 * under the rules described in the [fence] documentation.
 *
 * `compilerFence` corresponds to [atomicSignalFence] in C and C++.
 *
 * [atomicSignalFence]: https://en.cppreference.com/w/cpp/atomic/atomicSignalFence
 *
 * # Panics
 *
 * Panics if `order` is [Relaxed].
 *
 * # Examples
 *
 * Without the two `compilerFence` calls, the read of `IMPORTANT_VARIABLE` in `signalHandler`
 * is *undefined behavior* due to a data race, despite everything happening in a single thread.
 * This is because the signal handler is considered to run concurrently with its associated
 * thread, and explicit synchronization is required to pass data between a thread and its
 * signal handler. The code below uses two `compilerFence` calls to establish the usual
 * release-acquire synchronization pattern (see [fence] for an image).
 *
 * ```kotlin
 * import std.sync.atomic.AtomicBool
 * import std.sync.atomic.Ordering
 * import std.sync.atomic.compilerFence
 *
 * var IMPORTANT_VARIABLE: Int = 0
 * var IS_READY: AtomicBool = AtomicBool.new(false)
 * fun main() {
 *     IMPORTANT_VARIABLE = 42
 *     // Marks earlier writes as being released with future relaxed stores.
 *     compilerFence(Ordering.Release)
 *     IS_READY.store(true, Ordering.Relaxed)
 * }
 * fun signalHandler() {
 *     if (IS_READY.load(Ordering.Relaxed)) {
 *         // Acquires writes that were released with relaxed stores that we read from.
 *         compilerFence(Ordering.Acquire)
 *         check(IMPORTANT_VARIABLE == 42)
 *     }
 * }
 * ```
 */
public fun compilerFence(order: Ordering) {
    // SAFETY: using an atomic fence is safe.
    when (order) {
        Acquire -> intrinsics.atomicSinglethreadfence()
        Release -> intrinsics.atomicSinglethreadfence()
        AcqRel -> intrinsics.atomicSinglethreadfence()
        SeqCst -> intrinsics.atomicSinglethreadfence()
        Relaxed -> error("there is no such thing as a relaxed fence")
    }
}

public fun AtomicBool.fmt(f: StringBuilder) {
    fmt.Debug.fmt(this.load(Ordering.Relaxed), f)
}

public fun <T> AtomicPtr<T>.fmt(f: StringBuilder) {
    fmt.Debug.fmt(this.load(Ordering.Relaxed), f)
}

/**
 * Signals the processor that it is inside a busy-wait spin-loop ("spin lock").
 *
 * This function is deprecated in favor of [hint.spinLoop].
 */
public fun spinLoopHint() {
    spinLoop()
}
