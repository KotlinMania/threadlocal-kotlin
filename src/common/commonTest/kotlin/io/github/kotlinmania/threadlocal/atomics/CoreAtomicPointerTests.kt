// port-lint: tests ../rust_lang/library/coretests/tests/atomic.rs
package io.github.kotlinmania.threadlocal.atomics

import io.github.kotlinmania.threadlocal.atomics.Ordering.SeqCst
import kotlin.test.Test

public class CoreAtomicPointerTests {
    @Test
    public fun ptrAddNull() {
        val atom = AtomicPtr.new<Long>(null)
        check(atom.fetchPtrAdd(1uL, 8uL, SeqCst) == null)
        check(atom.load(SeqCst)?.address == 8L)
        check(atom.fetchByteAdd(1uL, SeqCst)?.address == 8L)
        check(atom.load(SeqCst)?.address == 9L)
        check(atom.fetchPtrSub(1uL, 8uL, SeqCst)?.address == 9L)
        check(atom.load(SeqCst)?.address == 1L)
        check(atom.fetchByteSub(1uL, SeqCst)?.address == 1L)
        check(atom.load(SeqCst) == null)
    }

    @Test
    public fun ptrBitops() {
        val atom = AtomicPtr.new<Long>(null)
        check(atom.fetchOr(0x7uL, SeqCst) == null)
        check(atom.load(SeqCst)?.address == 0x7L)
        check(atom.fetchAnd(0xDuL, SeqCst)?.address == 0x7L)
        check(atom.load(SeqCst)?.address == 0x5L)
        check(atom.fetchXor(0xFuL, SeqCst)?.address == 0x5L)
        check(atom.load(SeqCst)?.address == 0xAL)
    }
}

// ptr_bitops_tagging requires an address-bearing 16-byte-aligned user-defined struct layout.
