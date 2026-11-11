@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package io.github.kotlinmania.threadlocal

internal actual fun platformThreadId(): ULong {
    val id = atomic.cinterop.km_thread_id_get()
    check(id != ULong.MAX_VALUE) { "Cannot allocate thread-local ID guard" }
    return id
}
