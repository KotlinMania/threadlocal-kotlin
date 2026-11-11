// port-lint: tests ../rust_lang/library/coretests/tests/atomic.rs
package io.github.kotlinmania.threadlocal.atomics

import io.github.kotlinmania.threadlocal.atomics.Ordering.*
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

// Repairs of the generated Rust coretests. Rust function-local statics are
// represented by private per-test declarations, not copied managed values.
private val atomicCompareExchangeCell: AtomicIsize = AtomicIsize.new((0).toLong())

private val atomicCompareExchangeIllegalAcqRelCell: AtomicIsize = AtomicIsize.new((0).toLong())

private val atomicCompareExchangeIllegalReleaseCell: AtomicIsize = AtomicIsize.new((0).toLong())

private val atomicCompareExchangeWeakIllegalAcqRelCell: AtomicIsize = AtomicIsize.new((0).toLong())

private val atomicCompareExchangeWeakIllegalReleaseCell: AtomicIsize = AtomicIsize.new((0).toLong())

private val atomicSwapCell: AtomicBool = AtomicBool.new(false)

private val atomicAddCell: AtomicU8 = AtomicU8.new((0).toUByte())

private val atomicSubCell: AtomicU8 = AtomicU8.new((5).toUByte())

private val atomicAndOrCell: AtomicBool = AtomicBool.new(false)

private val atomicNandCell: AtomicU8 = AtomicU8.new((0x13).toUByte())

private val atomicXorCell: AtomicBool = AtomicBool.new(false)

private val atomicMaxCell: AtomicI8 = AtomicI8.new((0).toByte())

private val atomicUmaxCell: AtomicU8 = AtomicU8.new((0).toUByte())

private val atomicMinCell: AtomicI8 = AtomicI8.new((5).toByte())

private val atomicUminCell: AtomicU8 = AtomicU8.new((5).toUByte())

public class CoreAtomicOrderingTests {
    @Test
    public fun atomicCompareExchange() {
        atomicCompareExchangeCell.compareExchange((0).toLong(), (1).toLong(), Relaxed, Relaxed).ok()
        atomicCompareExchangeCell.compareExchange((0).toLong(), (1).toLong(), Relaxed, Acquire).ok()
        atomicCompareExchangeCell.compareExchange((0).toLong(), (1).toLong(), Relaxed, SeqCst).ok()
        atomicCompareExchangeCell.compareExchange((0).toLong(), (1).toLong(), Acquire, Relaxed).ok()
        atomicCompareExchangeCell.compareExchange((0).toLong(), (1).toLong(), Acquire, Acquire).ok()
        atomicCompareExchangeCell.compareExchange((0).toLong(), (1).toLong(), Acquire, SeqCst).ok()
        atomicCompareExchangeCell.compareExchange((0).toLong(), (1).toLong(), Release, Relaxed).ok()
        atomicCompareExchangeCell.compareExchange((0).toLong(), (1).toLong(), Release, Acquire).ok()
        atomicCompareExchangeCell.compareExchange((0).toLong(), (1).toLong(), Release, SeqCst).ok()
        atomicCompareExchangeCell.compareExchange((0).toLong(), (1).toLong(), AcqRel, Relaxed).ok()
        atomicCompareExchangeCell.compareExchange((0).toLong(), (1).toLong(), AcqRel, Acquire).ok()
        atomicCompareExchangeCell.compareExchange((0).toLong(), (1).toLong(), AcqRel, SeqCst).ok()
        atomicCompareExchangeCell.compareExchange((0).toLong(), (1).toLong(), SeqCst, Relaxed).ok()
        atomicCompareExchangeCell.compareExchange((0).toLong(), (1).toLong(), SeqCst, Acquire).ok()
        atomicCompareExchangeCell.compareExchange((0).toLong(), (1).toLong(), SeqCst, SeqCst).ok()
        atomicCompareExchangeCell.compareExchangeWeak((0).toLong(), (1).toLong(), Relaxed, Relaxed).ok()
        atomicCompareExchangeCell.compareExchangeWeak((0).toLong(), (1).toLong(), Relaxed, Acquire).ok()
        atomicCompareExchangeCell.compareExchangeWeak((0).toLong(), (1).toLong(), Relaxed, SeqCst).ok()
        atomicCompareExchangeCell.compareExchangeWeak((0).toLong(), (1).toLong(), Acquire, Relaxed).ok()
        atomicCompareExchangeCell.compareExchangeWeak((0).toLong(), (1).toLong(), Acquire, Acquire).ok()
        atomicCompareExchangeCell.compareExchangeWeak((0).toLong(), (1).toLong(), Acquire, SeqCst).ok()
        atomicCompareExchangeCell.compareExchangeWeak((0).toLong(), (1).toLong(), Release, Relaxed).ok()
        atomicCompareExchangeCell.compareExchangeWeak((0).toLong(), (1).toLong(), Release, Acquire).ok()
        atomicCompareExchangeCell.compareExchangeWeak((0).toLong(), (1).toLong(), Release, SeqCst).ok()
        atomicCompareExchangeCell.compareExchangeWeak((0).toLong(), (1).toLong(), AcqRel, Relaxed).ok()
        atomicCompareExchangeCell.compareExchangeWeak((0).toLong(), (1).toLong(), AcqRel, Acquire).ok()
        atomicCompareExchangeCell.compareExchangeWeak((0).toLong(), (1).toLong(), AcqRel, SeqCst).ok()
        atomicCompareExchangeCell.compareExchangeWeak((0).toLong(), (1).toLong(), SeqCst, Relaxed).ok()
        atomicCompareExchangeCell.compareExchangeWeak((0).toLong(), (1).toLong(), SeqCst, Acquire).ok()
        atomicCompareExchangeCell.compareExchangeWeak((0).toLong(), (1).toLong(), SeqCst, SeqCst).ok()
    }

    @Test
    public fun atomicCompareExchangeIllegalAcqRel() {
        val failure =
            assertFailsWith<IllegalStateException> {
                val failure = AcqRel
                atomicCompareExchangeIllegalAcqRelCell.compareExchange((0).toLong(), (1).toLong(), Relaxed, failure).ok()
            }
        assertTrue(failure.message.orEmpty().contains("there is no such thing as an acquire-release failure ordering"))
    }

    @Test
    public fun atomicCompareExchangeIllegalRelease() {
        val failure =
            assertFailsWith<IllegalStateException> {
                val failure = Release
                atomicCompareExchangeIllegalReleaseCell.compareExchange((0).toLong(), (1).toLong(), Relaxed, failure).ok()
            }
        assertTrue(failure.message.orEmpty().contains("there is no such thing as a release failure ordering"))
    }

    @Test
    public fun atomicCompareExchangeWeakIllegalAcqRel() {
        val failure =
            assertFailsWith<IllegalStateException> {
                val failure = AcqRel
                atomicCompareExchangeWeakIllegalAcqRelCell.compareExchangeWeak((0).toLong(), (1).toLong(), Relaxed, failure).ok()
            }
        assertTrue(failure.message.orEmpty().contains("there is no such thing as an acquire-release failure ordering"))
    }

    @Test
    public fun atomicCompareExchangeWeakIllegalRelease() {
        val failure =
            assertFailsWith<IllegalStateException> {
                val failure = Release
                atomicCompareExchangeWeakIllegalReleaseCell.compareExchangeWeak((0).toLong(), (1).toLong(), Relaxed, failure).ok()
            }
        assertTrue(failure.message.orEmpty().contains("there is no such thing as a release failure ordering"))
    }

    @Test
    public fun atomicSwap() {
        check(atomicSwapCell.swap(true, Relaxed) == false)
        check(atomicSwapCell.swap(false, Acquire) == true)
        check(atomicSwapCell.swap(true, Release) == false)
        check(atomicSwapCell.swap(false, AcqRel) == true)
        check(atomicSwapCell.swap(true, SeqCst) == false)
    }

    @Test
    public fun atomicAdd() {
        check(atomicAddCell.fetchAdd((1).toUByte(), Relaxed) == (0).toUByte())
        check(atomicAddCell.fetchAdd((1).toUByte(), Acquire) == (1).toUByte())
        check(atomicAddCell.fetchAdd((1).toUByte(), Release) == (2).toUByte())
        check(atomicAddCell.fetchAdd((1).toUByte(), AcqRel) == (3).toUByte())
        check(atomicAddCell.fetchAdd((1).toUByte(), SeqCst) == (4).toUByte())
        check(atomicAddCell.load(Relaxed) == (5).toUByte())
    }

    @Test
    public fun atomicSub() {
        check(atomicSubCell.fetchSub((1).toUByte(), Relaxed) == (5).toUByte())
        check(atomicSubCell.fetchSub((1).toUByte(), Acquire) == (4).toUByte())
        check(atomicSubCell.fetchSub((1).toUByte(), Release) == (3).toUByte())
        check(atomicSubCell.fetchSub((1).toUByte(), AcqRel) == (2).toUByte())
        check(atomicSubCell.fetchSub((1).toUByte(), SeqCst) == (1).toUByte())
        check(atomicSubCell.load(Relaxed) == (0).toUByte())
    }

    @Test
    public fun atomicAndOr() {
        check(atomicAndOrCell.fetchOr(true, Relaxed) == false)
        check(atomicAndOrCell.fetchAnd(false, Relaxed) == true)
        check(atomicAndOrCell.fetchOr(true, Acquire) == false)
        check(atomicAndOrCell.fetchAnd(false, Acquire) == true)
        check(atomicAndOrCell.fetchOr(true, Release) == false)
        check(atomicAndOrCell.fetchAnd(false, Release) == true)
        check(atomicAndOrCell.fetchOr(true, AcqRel) == false)
        check(atomicAndOrCell.fetchAnd(false, AcqRel) == true)
        check(atomicAndOrCell.fetchOr(true, SeqCst) == false)
        check(atomicAndOrCell.fetchAnd(false, SeqCst) == true)
        check(atomicAndOrCell.load(Relaxed) == false)
    }

    @Test
    public fun atomicNand() {
        check(atomicNandCell.fetchNand((0x13).toUByte(), Relaxed) == (0x13).toUByte())
        check(atomicNandCell.fetchNand((0xec).toUByte(), Acquire) == (0xec).toUByte())
        check(atomicNandCell.fetchNand((0x13).toUByte(), Release) == (0x13).toUByte())
        check(atomicNandCell.fetchNand((0xec).toUByte(), AcqRel) == (0xec).toUByte())
        check(atomicNandCell.fetchNand((0x13).toUByte(), SeqCst) == (0x13).toUByte())
        check(atomicNandCell.load(Relaxed) == (0xec).toUByte())
    }

    @Test
    public fun atomicXor() {
        check(atomicXorCell.fetchXor(true, Relaxed) == false)
        check(atomicXorCell.fetchXor(true, Acquire) == true)
        check(atomicXorCell.fetchXor(true, Release) == false)
        check(atomicXorCell.fetchXor(true, AcqRel) == true)
        check(atomicXorCell.fetchXor(true, SeqCst) == false)
        check(atomicXorCell.load(Relaxed) == true)
    }

    @Test
    public fun atomicMax() {
        check(atomicMaxCell.fetchMax((1).toByte(), Relaxed) == (0).toByte())
        check(atomicMaxCell.fetchMax((2).toByte(), Acquire) == (1).toByte())
        check(atomicMaxCell.fetchMax((3).toByte(), Release) == (2).toByte())
        check(atomicMaxCell.fetchMax((4).toByte(), AcqRel) == (3).toByte())
        check(atomicMaxCell.fetchMax((5).toByte(), SeqCst) == (4).toByte())
        check(atomicMaxCell.load(Relaxed) == (5).toByte())
    }

    @Test
    public fun atomicUmax() {
        check(atomicUmaxCell.fetchMax((1).toUByte(), Relaxed) == (0).toUByte())
        check(atomicUmaxCell.fetchMax((2).toUByte(), Acquire) == (1).toUByte())
        check(atomicUmaxCell.fetchMax((3).toUByte(), Release) == (2).toUByte())
        check(atomicUmaxCell.fetchMax((4).toUByte(), AcqRel) == (3).toUByte())
        check(atomicUmaxCell.fetchMax((5).toUByte(), SeqCst) == (4).toUByte())
        check(atomicUmaxCell.load(Relaxed) == (5).toUByte())
    }

    @Test
    public fun atomicMin() {
        check(atomicMinCell.fetchMin((4).toByte(), Relaxed) == (5).toByte())
        check(atomicMinCell.fetchMin((3).toByte(), Acquire) == (4).toByte())
        check(atomicMinCell.fetchMin((2).toByte(), Release) == (3).toByte())
        check(atomicMinCell.fetchMin((1).toByte(), AcqRel) == (2).toByte())
        check(atomicMinCell.fetchMin((0).toByte(), SeqCst) == (1).toByte())
        check(atomicMinCell.load(Relaxed) == (0).toByte())
    }

    @Test
    public fun atomicUmin() {
        check(atomicUminCell.fetchMin((4).toUByte(), Relaxed) == (5).toUByte())
        check(atomicUminCell.fetchMin((3).toUByte(), Acquire) == (4).toUByte())
        check(atomicUminCell.fetchMin((2).toUByte(), Release) == (3).toUByte())
        check(atomicUminCell.fetchMin((1).toUByte(), AcqRel) == (2).toUByte())
        check(atomicUminCell.fetchMin((0).toUByte(), SeqCst) == (1).toUByte())
        check(atomicUminCell.load(Relaxed) == (0).toUByte())
    }
}
