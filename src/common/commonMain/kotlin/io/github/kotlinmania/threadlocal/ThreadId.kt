// port-lint: source src/thread_id.rs
package io.github.kotlinmania.threadlocal

/** Data unique to a running thread. Its ID can be reused after thread exit. */
internal data class Thread(
    val id: ULong,
    val bucket: Int,
    val bucketSize: ULong,
    val index: ULong,
) {
    companion object {
        fun new(id: ULong): Thread {
            require(id < (ULong.MAX_VALUE shr (ULong.SIZE_BITS - POINTER_WIDTH)))
            val bucket = 63 - (id + 1uL).countLeadingZeroBits()
            val bucketSize = 1uL shl bucket
            return Thread(id, bucket, bucketSize, id - (bucketSize - 1uL))
        }

        fun new(id: Int): Thread {
            require(id >= 0)
            return new(id.toULong())
        }
    }
}

private val currentThread =
    io.github.kotlinmania.threadlocal.internal.commonThreadLocal(
        io.github.kotlinmania.threadlocal.internal
            .Symbol("THREAD"),
    )

internal fun get(): Thread {
    val id = platformThreadId()
    val cached = currentThread.get()
    if (cached != null && cached.id == id) return cached
    return Thread.new(id).also { currentThread.set(it) }
}

internal expect fun platformThreadId(): ULong
