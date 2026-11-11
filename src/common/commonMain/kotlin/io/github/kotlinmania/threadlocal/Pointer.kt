package io.github.kotlinmania.threadlocal

internal val POINTER_WIDTH: Int
    get() = io.github.kotlinmania.threadlocal.atomics.atomicPointerBitWidth

internal val BUCKETS: Int get() = POINTER_WIDTH - 1
