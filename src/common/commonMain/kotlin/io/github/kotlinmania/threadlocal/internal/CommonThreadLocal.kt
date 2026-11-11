package io.github.kotlinmania.threadlocal.internal

import io.github.kotlinmania.threadlocal.Thread

internal expect class CommonThreadLocal(
    name: Symbol,
) {
    fun get(): Thread?
    fun set(value: Thread?)
}

internal expect fun commonThreadLocal(name: Symbol): CommonThreadLocal
