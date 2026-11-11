@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.threadlocal.atomics

import io.github.kotlinmania.ordering.*
import io.github.kotlinmania.threadlocal.COpaquePointer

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

@kotlin.test.Test
public fun bool() {
    val a = AtomicBool.new(false)
    check(a.compareExchange(false, true, SeqCst, SeqCst) == Result.success(false))
    check(a.compareExchange(false, true, SeqCst, SeqCst) == Result.failure(true))
    a.store(false, SeqCst)
    check(a.compareExchange(false, true, SeqCst, SeqCst) == Result.success(false))
}

@kotlin.test.Test
public fun storeIllegalRtStoreAcquireOrdering() {
    val a = AtomicBool.new(false)
    val ord = Ordering.Acquire
    a.store(true, ord)
}

@kotlin.test.Test
public fun storeIllegalRtStoreAcqRelOrdering() {
    val a = AtomicBool.new(false)
    val ord = Ordering.AcqRel
    a.store(true, ord)
}

@kotlin.test.Test
public fun storeIllegalRtLoadReleaseOrdering() {
    val a = AtomicBool.new(false)
    val ord = Ordering.Release
    a.load(ord)
}

@kotlin.test.Test
public fun storeIllegalRtLoadAcqRelOrdering() {
    val a = AtomicBool.new(false)
    val ord = Ordering.AcqRel
    a.load(ord)
}

@kotlin.test.Test
public fun boolAnd() {
    val a = AtomicBool.new(true)
    check(a.fetchAnd(false, SeqCst) == true)
    check(a.load(SeqCst) == false)
}

@kotlin.test.Test
public fun boolNand() {
    val a = AtomicBool.new(false)
    check(a.fetchNand(false, SeqCst) == false)
    check(a.load(SeqCst) == true)
    check(a.fetchNand(false, SeqCst) == true)
    check(a.load(SeqCst) == true)
    check(a.fetchNand(true, SeqCst) == true)
    check(a.load(SeqCst) == false)
    check(a.fetchNand(true, SeqCst) == false)
    check(a.load(SeqCst) == true)
}

@kotlin.test.Test
public fun uintAnd() {
    val x = AtomicUsize.new(0xf731)
    check(x.fetchAnd(0x137f, SeqCst) == 0xf731)
    check(x.load(SeqCst) == 0xf731 and 0x137f)
}

@kotlin.test.Test
public fun uintNand() {
    val x = AtomicUsize.new(0xf731)
    check(x.fetchNand(0x137f, SeqCst) == 0xf731)
    check(x.load(SeqCst) == (0xf731 and 0x137f).inv())
}

@kotlin.test.Test
public fun uintOr() {
    val x = AtomicUsize.new(0xf731)
    check(x.fetchOr(0x137f, SeqCst) == 0xf731)
    check(x.load(SeqCst) == 0xf731 or 0x137f)
}

@kotlin.test.Test
public fun uintXor() {
    val x = AtomicUsize.new(0xf731)
    check(x.fetchXor(0x137f, SeqCst) == 0xf731)
    check(x.load(SeqCst) == 0xf731 xor 0x137f)
}

// Missing intrinsic in compiler-builtins
@kotlin.test.Test
public fun uintMin() {
    val x = AtomicUsize.new(0xf731)
    check(x.fetchMin(0x137f, SeqCst) == 0xf731)
    check(x.load(SeqCst) == 0x137f)
    check(x.fetchMin(0xf731, SeqCst) == 0x137f)
    check(x.load(SeqCst) == 0x137f)
}

// Missing intrinsic in compiler-builtins
@kotlin.test.Test
public fun uintMax() {
    val x = AtomicUsize.new(0x137f)
    check(x.fetchMax(0xf731, SeqCst) == 0x137f)
    check(x.load(SeqCst) == 0xf731)
    check(x.fetchMax(0x137f, SeqCst) == 0xf731)
    check(x.load(SeqCst) == 0xf731)
}

@kotlin.test.Test
public fun intAnd() {
    val x = AtomicIsize.new(0xf731)
    check(x.fetchAnd(0x137f, SeqCst) == 0xf731)
    check(x.load(SeqCst) == 0xf731 and 0x137f)
}

@kotlin.test.Test
public fun intNand() {
    val x = AtomicIsize.new(0xf731)
    check(x.fetchNand(0x137f, SeqCst) == 0xf731)
    check(x.load(SeqCst) == (0xf731 and 0x137f).inv())
}

@kotlin.test.Test
public fun intOr() {
    val x = AtomicIsize.new(0xf731)
    check(x.fetchOr(0x137f, SeqCst) == 0xf731)
    check(x.load(SeqCst) == 0xf731 or 0x137f)
}

@kotlin.test.Test
public fun intXor() {
    val x = AtomicIsize.new(0xf731)
    check(x.fetchXor(0x137f, SeqCst) == 0xf731)
    check(x.load(SeqCst) == 0xf731 xor 0x137f)
}

// Missing intrinsic in compiler-builtins
@kotlin.test.Test
public fun intMin() {
    val x = AtomicIsize.new(0xf731)
    check(x.fetchMin(0x137f, SeqCst) == 0xf731)
    check(x.load(SeqCst) == 0x137f)
    check(x.fetchMin(0xf731, SeqCst) == 0x137f)
    check(x.load(SeqCst) == 0x137f)
}

// Missing intrinsic in compiler-builtins
@kotlin.test.Test
public fun intMax() {
    val x = AtomicIsize.new(0x137f)
    check(x.fetchMax(0xf731, SeqCst) == 0x137f)
    check(x.load(SeqCst) == 0xf731)
    check(x.fetchMax(0x137f, SeqCst) == 0xf731)
    check(x.load(SeqCst) == 0xf731)
}

// Missing intrinsic in compiler-builtins
@kotlin.test.Test
public fun ptrAddNull() {
    val atom = AtomicPtr.new(null)
    check(atom.fetchPtrAdd(1, SeqCst).addr() == 0)
    check(atom.load(SeqCst).addr() == 8)
    check(atom.fetchByteAdd(1, SeqCst).addr() == 8)
    check(atom.load(SeqCst).addr() == 9)
    check(atom.fetchPtrSub(1, SeqCst).addr() == 9)
    check(atom.load(SeqCst).addr() == 1)
    check(atom.fetchByteSub(1, SeqCst).addr() == 1)
    check(atom.load(SeqCst).addr() == 0)
}

// Missing intrinsic in compiler-builtins
@kotlin.test.Test
public fun ptrAddData() {
    val num = 0L
    val n = ((num.toLong() as Any?) as COpaquePointer?)
    val atom = AtomicPtr.new(n)
    check(atom.fetchPtrAdd(1, SeqCst) == n)
    check(atom.load(SeqCst) == (n)?.let { COpaquePointer(it.rawValue + 1.toLong()) })
    check(atom.fetchPtrSub(1, SeqCst) == (n)?.let { COpaquePointer(it.rawValue + 1.toLong()) })
    check(atom.load(SeqCst) == n)
    val bytesFromN = { b -> (n)?.let { COpaquePointer(it.rawValue + b.toLong()) } }
    check(atom.fetchByteAdd(1, SeqCst) == n)
    check(atom.load(SeqCst) == bytesFromN(1))
    check(atom.fetchByteAdd(5, SeqCst) == bytesFromN(1))
    check(atom.load(SeqCst) == bytesFromN(6))
    check(atom.fetchByteSub(1, SeqCst) == bytesFromN(6))
    check(atom.load(SeqCst) == bytesFromN(5))
    check(atom.fetchByteSub(5, SeqCst) == bytesFromN(5))
    check(atom.load(SeqCst) == n)
}

// Missing intrinsic in compiler-builtins
@kotlin.test.Test
public fun ptrBitops() {
    val atom = AtomicPtr.new(null)
    check(atom.fetchOr(0x7, SeqCst).addr() == 0)
    check(atom.load(SeqCst).addr() == 0x7)
    check(atom.fetchAnd(0xD, SeqCst).addr() == 0x7)
    check(atom.load(SeqCst).addr() == 0x5)
    check(atom.fetchXor(0xF, SeqCst).addr() == 0x5)
    check(atom.load(SeqCst).addr() == 0xA)
}

// Missing intrinsic in compiler-builtins
@kotlin.test.Test
public fun ptrBitopsTagging() {
    open class Tagme(public var value: U128) {
        public var field0: U128
            get() = value
            set(v) {
                value = v
            }
    }
    val MASK_TAG: Int = 0xF
    val MASK_PTR: Int = MASK_TAG.inv()
    val tagme = Tagme(1000)
    val ptr = ((((tagme as Any?) as Tagme?) as Any?) as Tagme?)
    val atom: AtomicPtr<Tagme> = AtomicPtr.new(ptr)
    check(ptr.addr() and MASK_TAG == 0)
    check(atom.fetchOr(0x7, SeqCst) == ptr)
    check(atom.load(SeqCst) == ptr.mapAddr({ a -> a or 0x7 }))
    check(atom.fetchAnd(MASK_PTR or 0x2, SeqCst) == ptr.mapAddr({ a -> a or 0x7 }))
    check(atom.load(SeqCst) == ptr.mapAddr({ a -> a or 0x2 }))
    check(atom.fetchXor(0xB, SeqCst) == ptr.mapAddr({ a -> a or 0x2 }))
    check(atom.load(SeqCst) == ptr.mapAddr({ a -> a or 0x9 }))
    check(atom.fetchAnd(MASK_PTR, SeqCst) == ptr.mapAddr({ a -> a or 0x9 }))
    check(atom.load(SeqCst) == ptr)
}

public var S_FALSE: AtomicBool = AtomicBool.new(false)

public var S_TRUE: AtomicBool = AtomicBool.new(true)

public var S_INT: AtomicIsize = AtomicIsize.new(0)

public var S_UINT: AtomicUsize = AtomicUsize.new(0)

@kotlin.test.Test
public fun staticInit() {
    // Note that we're not really testing the mutability here but it's important
    // on Android at the moment (#49775)
    check(!S_FALSE.swap(true, SeqCst))
    check(S_TRUE.swap(false, SeqCst))
    check(S_INT.fetchAdd(1, SeqCst) == 0)
    check(S_UINT.fetchAdd(1, SeqCst) == 0)
}

@kotlin.test.Test
public fun atomicAccessBool() {
    var atom = AtomicBool.new(false)
    check(atom.getMut() == false)
    atom.store(true, SeqCst)
    check(atom.getMut() == true)
    atom.fetchOr(false, SeqCst)
    check(atom.getMut() == true)
    atom.fetchAnd(false, SeqCst)
    check(atom.getMut() == false)
    atom.fetchNand(true, SeqCst)
    check(atom.getMut() == true)
    atom.fetchXor(true, SeqCst)
    check(atom.getMut() == false)
}

@kotlin.test.Test
public fun atomicAlignment() {
    check(alignOf<AtomicBool>() == sizeOf<AtomicBool>())
    check(alignOf<AtomicPtr<UByte>>() == sizeOf<AtomicPtr<UByte>>())
    check(alignOf<AtomicU8>() == sizeOf<AtomicU8>())
    check(alignOf<AtomicI8>() == sizeOf<AtomicI8>())
    check(alignOf<AtomicU16>() == sizeOf<AtomicU16>())
    check(alignOf<AtomicI16>() == sizeOf<AtomicI16>())
    check(alignOf<AtomicU32>() == sizeOf<AtomicU32>())
    check(alignOf<AtomicI32>() == sizeOf<AtomicI32>())
    check(alignOf<AtomicU64>() == sizeOf<AtomicU64>())
    check(alignOf<AtomicI64>() == sizeOf<AtomicI64>())
    check(alignOf<AtomicU128>() == sizeOf<AtomicU128>())
    check(alignOf<AtomicI128>() == sizeOf<AtomicI128>())
    check(alignOf<AtomicUsize>() == sizeOf<AtomicUsize>())
    check(alignOf<AtomicIsize>() == sizeOf<AtomicIsize>())
}

@kotlin.test.Test
public fun atomicCompareExchange() {
    var ATOMIC: AtomicIsize = AtomicIsize.new(0)
    ATOMIC.compareExchange(0, 1, Relaxed, Relaxed).ok()
    ATOMIC.compareExchange(0, 1, Relaxed, Acquire).ok()
    ATOMIC.compareExchange(0, 1, Relaxed, SeqCst).ok()
    ATOMIC.compareExchange(0, 1, Acquire, Relaxed).ok()
    ATOMIC.compareExchange(0, 1, Acquire, Acquire).ok()
    ATOMIC.compareExchange(0, 1, Acquire, SeqCst).ok()
    ATOMIC.compareExchange(0, 1, Release, Relaxed).ok()
    ATOMIC.compareExchange(0, 1, Release, Acquire).ok()
    ATOMIC.compareExchange(0, 1, Release, SeqCst).ok()
    ATOMIC.compareExchange(0, 1, AcqRel, Relaxed).ok()
    ATOMIC.compareExchange(0, 1, AcqRel, Acquire).ok()
    ATOMIC.compareExchange(0, 1, AcqRel, SeqCst).ok()
    ATOMIC.compareExchange(0, 1, SeqCst, Relaxed).ok()
    ATOMIC.compareExchange(0, 1, SeqCst, Acquire).ok()
    ATOMIC.compareExchange(0, 1, SeqCst, SeqCst).ok()
    ATOMIC.compareExchangeWeak(0, 1, Relaxed, Relaxed).ok()
    ATOMIC.compareExchangeWeak(0, 1, Relaxed, Acquire).ok()
    ATOMIC.compareExchangeWeak(0, 1, Relaxed, SeqCst).ok()
    ATOMIC.compareExchangeWeak(0, 1, Acquire, Relaxed).ok()
    ATOMIC.compareExchangeWeak(0, 1, Acquire, Acquire).ok()
    ATOMIC.compareExchangeWeak(0, 1, Acquire, SeqCst).ok()
    ATOMIC.compareExchangeWeak(0, 1, Release, Relaxed).ok()
    ATOMIC.compareExchangeWeak(0, 1, Release, Acquire).ok()
    ATOMIC.compareExchangeWeak(0, 1, Release, SeqCst).ok()
    ATOMIC.compareExchangeWeak(0, 1, AcqRel, Relaxed).ok()
    ATOMIC.compareExchangeWeak(0, 1, AcqRel, Acquire).ok()
    ATOMIC.compareExchangeWeak(0, 1, AcqRel, SeqCst).ok()
    ATOMIC.compareExchangeWeak(0, 1, SeqCst, Relaxed).ok()
    ATOMIC.compareExchangeWeak(0, 1, SeqCst, Acquire).ok()
    ATOMIC.compareExchangeWeak(0, 1, SeqCst, SeqCst).ok()
}

@kotlin.test.Test
public fun atomicCompareExchangeIllegalAcqRel() {
    var ATOMIC: AtomicIsize = AtomicIsize.new(0)
    val failure = AcqRel
    ATOMIC.compareExchange(0, 1, Relaxed, failure).ok()
}

@kotlin.test.Test
public fun atomicCompareExchangeIllegalRelease() {
    var ATOMIC: AtomicIsize = AtomicIsize.new(0)
    val failure = Release
    ATOMIC.compareExchange(0, 1, Relaxed, failure).ok()
}

@kotlin.test.Test
public fun atomicCompareExchangeWeakIllegalAcqRel() {
    var ATOMIC: AtomicIsize = AtomicIsize.new(0)
    val failure = AcqRel
    ATOMIC.compareExchangeWeak(0, 1, Relaxed, failure).ok()
}

@kotlin.test.Test
public fun atomicCompareExchangeWeakIllegalRelease() {
    var ATOMIC: AtomicIsize = AtomicIsize.new(0)
    val failure = Release
    ATOMIC.compareExchangeWeak(0, 1, Relaxed, failure).ok()
}

@kotlin.test.Test
public fun atomicSwap() {
    var ATOMIC: AtomicBool = AtomicBool.new(false)
    check(ATOMIC.swap(true, Relaxed) == false)
    check(ATOMIC.swap(false, Acquire) == true)
    check(ATOMIC.swap(true, Release) == false)
    check(ATOMIC.swap(false, AcqRel) == true)
    check(ATOMIC.swap(true, SeqCst) == false)
}

@kotlin.test.Test
public fun atomicAdd() {
    var ATOMIC: AtomicU8 = AtomicU8.new(0)
    check(ATOMIC.fetchAdd(1, Relaxed) == 0)
    check(ATOMIC.fetchAdd(1, Acquire) == 1)
    check(ATOMIC.fetchAdd(1, Release) == 2)
    check(ATOMIC.fetchAdd(1, AcqRel) == 3)
    check(ATOMIC.fetchAdd(1, SeqCst) == 4)
    check(ATOMIC.load(Relaxed) == 5)
}

@kotlin.test.Test
public fun atomicSub() {
    var ATOMIC: AtomicU8 = AtomicU8.new(5)
    check(ATOMIC.fetchSub(1, Relaxed) == 5)
    check(ATOMIC.fetchSub(1, Acquire) == 4)
    check(ATOMIC.fetchSub(1, Release) == 3)
    check(ATOMIC.fetchSub(1, AcqRel) == 2)
    check(ATOMIC.fetchSub(1, SeqCst) == 1)
    check(ATOMIC.load(Relaxed) == 0)
}

@kotlin.test.Test
public fun atomicAndOr() {
    var ATOMIC: AtomicBool = AtomicBool.new(false)
    check(ATOMIC.fetchOr(true, Relaxed) == false)
    check(ATOMIC.fetchAnd(false, Relaxed) == true)
    check(ATOMIC.fetchOr(true, Acquire) == false)
    check(ATOMIC.fetchAnd(false, Acquire) == true)
    check(ATOMIC.fetchOr(true, Release) == false)
    check(ATOMIC.fetchAnd(false, Release) == true)
    check(ATOMIC.fetchOr(true, AcqRel) == false)
    check(ATOMIC.fetchAnd(false, AcqRel) == true)
    check(ATOMIC.fetchOr(true, SeqCst) == false)
    check(ATOMIC.fetchAnd(false, SeqCst) == true)
    check(ATOMIC.load(Relaxed) == false)
}

@kotlin.test.Test
public fun atomicNand() {
    var ATOMIC: AtomicU8 = AtomicU8.new(0x13)
    check(ATOMIC.fetchNand(0x13, Relaxed) == 0x13)
    check(ATOMIC.fetchNand(0xec, Acquire) == 0xec)
    check(ATOMIC.fetchNand(0x13, Release) == 0x13)
    check(ATOMIC.fetchNand(0xec, AcqRel) == 0xec)
    check(ATOMIC.fetchNand(0x13, SeqCst) == 0x13)
    check(ATOMIC.load(Relaxed) == 0xec)
}

@kotlin.test.Test
public fun atomicXor() {
    var ATOMIC: AtomicBool = AtomicBool.new(false)
    check(ATOMIC.fetchXor(true, Relaxed) == false)
    check(ATOMIC.fetchXor(true, Acquire) == true)
    check(ATOMIC.fetchXor(true, Release) == false)
    check(ATOMIC.fetchXor(true, AcqRel) == true)
    check(ATOMIC.fetchXor(true, SeqCst) == false)
    check(ATOMIC.load(Relaxed) == true)
}

@kotlin.test.Test
public fun atomicMax() {
    var ATOMIC: AtomicI8 = AtomicI8.new(0)
    check(ATOMIC.fetchMax(1, Relaxed) == 0)
    check(ATOMIC.fetchMax(2, Acquire) == 1)
    check(ATOMIC.fetchMax(3, Release) == 2)
    check(ATOMIC.fetchMax(4, AcqRel) == 3)
    check(ATOMIC.fetchMax(5, SeqCst) == 4)
    check(ATOMIC.load(Relaxed) == 5)
}

@kotlin.test.Test
public fun atomicUmax() {
    var ATOMIC: AtomicU8 = AtomicU8.new(0)
    check(ATOMIC.fetchMax(1, Relaxed) == 0)
    check(ATOMIC.fetchMax(2, Acquire) == 1)
    check(ATOMIC.fetchMax(3, Release) == 2)
    check(ATOMIC.fetchMax(4, AcqRel) == 3)
    check(ATOMIC.fetchMax(5, SeqCst) == 4)
    check(ATOMIC.load(Relaxed) == 5)
}

@kotlin.test.Test
public fun atomicMin() {
    var ATOMIC: AtomicI8 = AtomicI8.new(5)
    check(ATOMIC.fetchMin(4, Relaxed) == 5)
    check(ATOMIC.fetchMin(3, Acquire) == 4)
    check(ATOMIC.fetchMin(2, Release) == 3)
    check(ATOMIC.fetchMin(1, AcqRel) == 2)
    check(ATOMIC.fetchMin(0, SeqCst) == 1)
    check(ATOMIC.load(Relaxed) == 0)
}

@kotlin.test.Test
public fun atomicUmin() {
    var ATOMIC: AtomicU8 = AtomicU8.new(5)
    check(ATOMIC.fetchMin(4, Relaxed) == 5)
    check(ATOMIC.fetchMin(3, Acquire) == 4)
    check(ATOMIC.fetchMin(2, Release) == 3)
    check(ATOMIC.fetchMin(1, AcqRel) == 2)
    check(ATOMIC.fetchMin(0, SeqCst) == 1)
    check(ATOMIC.load(Relaxed) == 0)
}

@kotlin.test.Test
public fun atomicVolatile() {
    var b = true
    val atomic = AtomicBool.fromPtrRaw(b)
    check(atomic.loadVolatile(Relaxed))
    atomic.storeVolatile(false, Relaxed)
    check(!b)
    var ptr = null
    val atomic1 = AtomicPtr.fromPtrRaw(ptr)
    check((atomic1.loadVolatile(Relaxed) == null))
    atomic1.storeVolatile(withoutProvenanceMut(16), Relaxed)
    check(ptr.addr() == 16)
    var int = 0
    val atomic2 = AtomicI32.fromPtrRaw(int)
    check(atomic2.loadVolatile(Relaxed) == 0)
    atomic2.storeVolatile(16, Relaxed)
    check(int == 16)
}
