// port-lint: source src/lib.rs (allocate_bucket and deallocate_bucket)
package io.github.kotlinmania.threadlocal

// Kotlin arrays use Int indices. Segment the private Rust bucket representation
// so that a target-width usize index is never truncated to Int. Every entry is
// allocated before publication, preserving with_capacity's allocation guarantee.
internal class Bucket<T>(
    val size: ULong,
) {
    private val pages = HashMap<ULong, Array<Entry<T>>>()

    init {
        var remaining = size
        var page = 0uL
        while (remaining != 0uL) {
            val count = minOf(remaining, PAGE_SIZE).toInt()
            pages[page++] = Array(count) { Entry<T>() }
            remaining -= count.toULong()
        }
    }

    operator fun get(index: ULong): Entry<T> {
        require(index < size)
        return pages.getValue(index / PAGE_SIZE)[(index % PAGE_SIZE).toInt()]
    }

    private companion object {
        const val PAGE_SIZE: ULong = 256uL
    }
}

internal fun <T> allocateBucket(size: ULong): Bucket<T> = Bucket(size)

internal fun <T> deallocateBucket(bucket: Bucket<T>) {
    var index = 0uL
    try {
        while (index < bucket.size) bucket[index++].drop()
    } finally {
        while (index < bucket.size) bucket[index++].drop()
    }
}
