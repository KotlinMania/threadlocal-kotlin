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

    @Test
    public fun atomicAlignment() {
        check(AtomicMemoryJni.boolAlign() == AtomicMemoryJni.boolSize())
        check(AtomicMemoryJni.ptrAlign() == AtomicMemoryJni.ptrSize())
        check(AtomicMemoryJni.u8Align() == AtomicMemoryJni.u8Size())
        check(AtomicMemoryJni.i8Align() == AtomicMemoryJni.i8Size())
        check(AtomicMemoryJni.u16Align() == AtomicMemoryJni.u16Size())
        check(AtomicMemoryJni.i16Align() == AtomicMemoryJni.i16Size())
        check(AtomicMemoryJni.u32Align() == AtomicMemoryJni.u32Size())
        check(AtomicMemoryJni.i32Align() == AtomicMemoryJni.i32Size())
        check(AtomicMemoryJni.u64Align() == AtomicMemoryJni.u64Size())
        check(AtomicMemoryJni.i64Align() == AtomicMemoryJni.i64Size())
        check(AtomicMemoryJni.usizeAlign() == AtomicMemoryJni.usizeSize())
        check(AtomicMemoryJni.isizeAlign() == AtomicMemoryJni.isizeSize())
        if (AtomicWideJni.supported()) check(AtomicWideJni.align() == AtomicWideJni.size())
    }
}
