package io.github.kotlinmania.threadlocal.atomics

internal object AtomicNativeLibrary {
    init {
        System.loadLibrary("atomic_jni")
    }
    fun load() = Unit
}
