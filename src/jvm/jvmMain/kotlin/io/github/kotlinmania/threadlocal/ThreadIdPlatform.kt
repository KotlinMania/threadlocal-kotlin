package io.github.kotlinmania.threadlocal

import io.github.kotlinmania.threadlocal.atomics.AtomicNativeLibrary

internal actual fun platformThreadId(): ULong {
    AtomicNativeLibrary.load()
    return ThreadIdJni.current().toULong()
}

internal object ThreadIdJni {
    @JvmStatic external fun current(): Long
}
