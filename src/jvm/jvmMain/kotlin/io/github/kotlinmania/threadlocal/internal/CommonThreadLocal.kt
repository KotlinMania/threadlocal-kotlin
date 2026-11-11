package io.github.kotlinmania.threadlocal.internal

import io.github.kotlinmania.threadlocal.Thread as ThreadRecord

// JVM/Android actual for CommonThreadLocal.
// ThreadLocal is a Kotlin default import on JVM-bytecode targets
// (resolves to the platform's ThreadLocal primitive without an
// explicit java.lang import). Each CommonThreadLocal wraps a single
// platform thread-local; reads and writes only ever touch the
// calling thread's slot.
internal actual class CommonThreadLocal actual constructor(
    name: Symbol,
) {
    private val backing =
        object : ThreadLocal<ThreadRecord?>() {
            override fun initialValue(): ThreadRecord? = null
        }

    actual fun get(): ThreadRecord? = backing.get()

    actual fun set(value: ThreadRecord?) {
        if (value == null) {
            backing.remove()
        } else {
            backing.set(value)
        }
    }
}

internal actual fun commonThreadLocal(name: Symbol): CommonThreadLocal =
    CommonThreadLocal(name)
