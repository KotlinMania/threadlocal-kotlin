package io.github.kotlinmania.threadlocal.atomics

internal actual fun atomicAlignmentPairs(): List<Pair<Long, Long>> =
    buildList {
        add(
            nativeAtomicAddon
                .i8Align()
                .toString()
                .unsafeCast<String>()
                .toLong() to
                nativeAtomicAddon
                    .i8Size()
                    .toString()
                    .unsafeCast<String>()
                    .toLong(),
        )
        add(
            nativeAtomicAddon
                .u8Align()
                .toString()
                .unsafeCast<String>()
                .toLong() to
                nativeAtomicAddon
                    .u8Size()
                    .toString()
                    .unsafeCast<String>()
                    .toLong(),
        )
        add(
            nativeAtomicAddon
                .i16Align()
                .toString()
                .unsafeCast<String>()
                .toLong() to
                nativeAtomicAddon
                    .i16Size()
                    .toString()
                    .unsafeCast<String>()
                    .toLong(),
        )
        add(
            nativeAtomicAddon
                .u16Align()
                .toString()
                .unsafeCast<String>()
                .toLong() to
                nativeAtomicAddon
                    .u16Size()
                    .toString()
                    .unsafeCast<String>()
                    .toLong(),
        )
        add(
            nativeAtomicAddon
                .i32Align()
                .toString()
                .unsafeCast<String>()
                .toLong() to
                nativeAtomicAddon
                    .i32Size()
                    .toString()
                    .unsafeCast<String>()
                    .toLong(),
        )
        add(
            nativeAtomicAddon
                .u32Align()
                .toString()
                .unsafeCast<String>()
                .toLong() to
                nativeAtomicAddon
                    .u32Size()
                    .toString()
                    .unsafeCast<String>()
                    .toLong(),
        )
        add(
            nativeAtomicAddon
                .i64Align()
                .toString()
                .unsafeCast<String>()
                .toLong() to
                nativeAtomicAddon
                    .i64Size()
                    .toString()
                    .unsafeCast<String>()
                    .toLong(),
        )
        add(
            nativeAtomicAddon
                .u64Align()
                .toString()
                .unsafeCast<String>()
                .toLong() to
                nativeAtomicAddon
                    .u64Size()
                    .toString()
                    .unsafeCast<String>()
                    .toLong(),
        )
        add(
            nativeAtomicAddon
                .isizeAlign()
                .toString()
                .unsafeCast<String>()
                .toLong() to
                nativeAtomicAddon
                    .isizeSize()
                    .toString()
                    .unsafeCast<String>()
                    .toLong(),
        )
        add(
            nativeAtomicAddon
                .usizeAlign()
                .toString()
                .unsafeCast<String>()
                .toLong() to
                nativeAtomicAddon
                    .usizeSize()
                    .toString()
                    .unsafeCast<String>()
                    .toLong(),
        )
        add(
            nativeAtomicAddon
                .boolAlign()
                .toString()
                .unsafeCast<String>()
                .toLong() to
                nativeAtomicAddon
                    .boolSize()
                    .toString()
                    .unsafeCast<String>()
                    .toLong(),
        )
        add(
            nativeAtomicAddon
                .ptrAlign()
                .toString()
                .unsafeCast<String>()
                .toLong() to
                nativeAtomicAddon
                    .ptrSize()
                    .toString()
                    .unsafeCast<String>()
                    .toLong(),
        )
        if (nativeAtomicAddon.native128LockFree().unsafeCast<Boolean>()) {
            add(
                nativeAtomicAddon
                    .u128Align()
                    .toString()
                    .unsafeCast<String>()
                    .toLong() to
                    nativeAtomicAddon
                        .u128Size()
                        .toString()
                        .unsafeCast<String>()
                        .toLong(),
            )
            add(
                nativeAtomicAddon
                    .i128Align()
                    .toString()
                    .unsafeCast<String>()
                    .toLong() to
                    nativeAtomicAddon
                        .i128Size()
                        .toString()
                        .unsafeCast<String>()
                        .toLong(),
            )
        }
    }
