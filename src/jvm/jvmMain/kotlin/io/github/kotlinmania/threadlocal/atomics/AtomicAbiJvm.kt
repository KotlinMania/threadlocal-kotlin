package io.github.kotlinmania.threadlocal.atomics

internal actual fun atomicAlignmentPairs(): List<Pair<Long, Long>> =
    buildList {
        add(AtomicMemoryJni.i8Align() to AtomicMemoryJni.i8Size())
        add(AtomicMemoryJni.u8Align() to AtomicMemoryJni.u8Size())
        add(AtomicMemoryJni.i16Align() to AtomicMemoryJni.i16Size())
        add(AtomicMemoryJni.u16Align() to AtomicMemoryJni.u16Size())
        add(AtomicMemoryJni.i32Align() to AtomicMemoryJni.i32Size())
        add(AtomicMemoryJni.u32Align() to AtomicMemoryJni.u32Size())
        add(AtomicMemoryJni.i64Align() to AtomicMemoryJni.i64Size())
        add(AtomicMemoryJni.u64Align() to AtomicMemoryJni.u64Size())
        add(AtomicMemoryJni.isizeAlign() to AtomicMemoryJni.isizeSize())
        add(AtomicMemoryJni.usizeAlign() to AtomicMemoryJni.usizeSize())
        add(AtomicMemoryJni.boolAlign() to AtomicMemoryJni.boolSize())
        add(AtomicMemoryJni.ptrAlign() to AtomicMemoryJni.ptrSize())
        if (AtomicWideJni.supported()) {
            add(AtomicWideJni.align() to AtomicWideJni.size())
            add(AtomicWideJni.align() to AtomicWideJni.size())
        }
    }
