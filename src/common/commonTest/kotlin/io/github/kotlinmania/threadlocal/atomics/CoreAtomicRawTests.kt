// port-lint: tests ../rust_lang/library/coretests/tests/atomic.rs
package io.github.kotlinmania.threadlocal.atomics

import io.github.kotlinmania.threadlocal.atomics.Ordering.Relaxed
import io.github.kotlinmania.threadlocal.atomics.Ordering.SeqCst
import io.github.kotlinmania.threadlocal.compat.CPointer
import kotlin.test.Test

public class CoreAtomicRawTests {
    @Test
    public fun ptrAddData() {
        val num = AtomicI64.new(0L)
        val n = num.asPtr()
        val atom = AtomicPtr.new(n)
        check(atom.fetchPtrAdd(1uL, 8uL, SeqCst) == n)
        check(atom.load(SeqCst) == CPointer<Long>(n.address + 8))
        check(atom.fetchPtrSub(1uL, 8uL, SeqCst) == CPointer<Long>(n.address + 8))
        check(atom.load(SeqCst) == n)
        fun bytesFromN(bytes: Long): CPointer<Long> = CPointer(n.address + bytes)
        check(atom.fetchByteAdd(1uL, SeqCst) == n)
        check(atom.load(SeqCst) == bytesFromN(1))
        check(atom.fetchByteAdd(5uL, SeqCst) == bytesFromN(1))
        check(atom.load(SeqCst) == bytesFromN(6))
        check(atom.fetchByteSub(1uL, SeqCst) == bytesFromN(6))
        check(atom.load(SeqCst) == bytesFromN(5))
        check(atom.fetchByteSub(5uL, SeqCst) == bytesFromN(5))
        check(atom.load(SeqCst) == n)
        atom.close()
        num.close()
    }

    @Test
    public fun ptrBitopsTagging() {
        // Rust Tagme is repr(align(16)) over u128: size and alignment are both 16.
        data class Tagme(
            val value: Atomic128Bits,
        )
        val layout = AtomicWideLayout<Tagme>(false, { it.value }, { Tagme(it) })
        val tagme = AlignedValue16(Tagme(Atomic128Bits.unsigned(1000uL)), layout)
        val ptr = tagme.asPtr()
        val atom = AtomicPtr.new(ptr)
        val maskTag = 0b1111uL
        val maskPtr = maskTag.inv()
        fun tagged(bits: ULong): CPointer<Tagme> = CPointer((ptr.address.toULong() or bits).toLong())
        check(ptr.address.toULong() and maskTag == 0uL)
        check(atom.fetchOr(0b0111uL, SeqCst) == ptr)
        check(atom.load(SeqCst) == tagged(0b111uL))
        check(atom.fetchAnd(maskPtr or 0b0010uL, SeqCst) == tagged(0b111uL))
        check(atom.load(SeqCst) == tagged(0b0010uL))
        check(atom.fetchXor(0b1011uL, SeqCst) == tagged(0b0010uL))
        check(atom.load(SeqCst) == tagged(0b1001uL))
        check(atom.fetchAnd(maskPtr, SeqCst) == tagged(0b1001uL))
        check(atom.load(SeqCst) == ptr)
        atom.close()
        tagme.close()
    }

    @Test
    public fun atomicVolatile() {
        val b = AtomicBool.new(true)
        val atomic = AtomicBool.fromPtrRaw(b.asPtr())
        check(atomic.loadVolatile(Relaxed))
        atomic.storeVolatile(false, Relaxed)
        check(!b.getMut().value)
        val pointer = AtomicPtr.new<Int>(null)
        val atomicPointer = AtomicPtr.fromPtrRaw(pointer.asPtr())
        check(atomicPointer.loadVolatile(Relaxed) == null)
        atomicPointer.storeVolatile(CPointer(16L), Relaxed)
        check(pointer.getMut().value?.address == 16L)
        val int = AtomicI32.new(0)
        val atomicInt = AtomicI32.fromPtrRaw(int.asPtr())
        check(atomicInt.loadVolatile(Relaxed) == 0)
        atomicInt.storeVolatile(16, Relaxed)
        check(int.getMut().value == 16)
        b.close()
        pointer.close()
        int.close()
    }
}
