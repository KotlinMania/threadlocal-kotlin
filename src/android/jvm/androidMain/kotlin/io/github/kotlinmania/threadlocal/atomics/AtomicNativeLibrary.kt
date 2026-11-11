package io.github.kotlinmania.threadlocal.atomics

internal object AtomicNativeLibrary {
    @JvmStatic private external fun pin()

    init {
        System.loadLibrary("atomic_jni")
        pin()
    }
    fun load() = Unit
}
