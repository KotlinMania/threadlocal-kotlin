package io.github.kotlinmania.threadlocal

/**
 * Shared per-iteration state used by [Iter], [IterMut], and
 * [IntoIter].
 */
internal class RawIter private constructor(
    var yielded: Int,
    var bucket: Int,
    var bucketSize: Int,
    var index: Int,
) {
    companion object {
        fun new(): RawIter =
            RawIter(
                yielded = 0,
                bucket = 0,
                bucketSize = 1,
                index = 0,
            )
    }

    fun <T : Any> hasNext(threadLocal: ThreadLocal<T>): Boolean {
        var nextBucket = bucket
        var nextBucketSize = bucketSize
        var nextIndex = index
        while (nextBucket < BUCKETS) {
            val entries = threadLocal.buckets[nextBucket].ref.value
            if (entries != null) {
                while (nextIndex < nextBucketSize) {
                    if (entries[nextIndex].present.value) return true
                    nextIndex += 1
                }
            }
            nextBucketSize = nextBucketSize shl 1
            nextBucket += 1
            nextIndex = 0
        }
        return false
    }

    fun <T : Any> next(threadLocal: ThreadLocal<T>): T? {
        while (bucket < BUCKETS) {
            val bucketArr = threadLocal.buckets[bucket].ref.value
            if (bucketArr != null) {
                while (index < bucketSize) {
                    val entry = bucketArr[index]
                    index += 1
                    if (entry.present.value) {
                        yielded += 1
                        return entry.value.value
                    }
                }
            }
            nextBucket()
        }
        return null
    }

    fun <T : Any> nextMut(threadLocal: ThreadLocal<T>): Entry<T>? {
        if (threadLocal.values.value == yielded) return null
        while (bucket < BUCKETS) {
            val bucketArr = threadLocal.buckets[bucket].ref.value
            if (bucketArr != null) {
                while (index < bucketSize) {
                    val entry = bucketArr[index]
                    index += 1
                    if (entry.present.value) {
                        yielded += 1
                        return entry
                    }
                }
            }
            nextBucket()
        }
        return null
    }

    fun <T : Any> nextEntry(threadLocal: ThreadLocal<T>): Entry<T>? = nextMut(threadLocal)

    private fun nextBucket() {
        bucketSize = bucketSize shl 1
        bucket += 1
        index = 0
    }

    fun <T : Any> sizeHint(threadLocal: ThreadLocal<T>): Pair<Int, Int?> {
        val total = threadLocal.values.value
        return Pair(total - yielded, null)
    }

    fun <T : Any> sizeHintFrozen(threadLocal: ThreadLocal<T>): Pair<Int, Int?> {
        val total = threadLocal.values.value
        val remaining = total - yielded
        return Pair(remaining, remaining)
    }

    override fun toString(): String =
        "RawIter { yielded: $yielded, bucket: $bucket, " +
            "bucket_size: $bucketSize, index: $index }"
}
