// port-lint: tests ../rust_lang/library/coretests/tests/atomic.rs
package io.github.kotlinmania.threadlocal.atomics

import kotlin.test.Test

public class CoreAtomicLayoutTests {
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
