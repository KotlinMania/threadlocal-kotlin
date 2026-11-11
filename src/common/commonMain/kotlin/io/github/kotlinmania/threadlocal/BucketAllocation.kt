package io.github.kotlinmania.threadlocal

internal fun <T> allocateBucket(size: ULong): Array<Entry<T>> {
    require(size <= Int.MAX_VALUE.toULong())
    return Array(size.toInt()) { Entry<T>() }
}

internal fun <T> deallocateBucket(bucket: Array<Entry<T>>) {
    var index = 0
    try {
        while (index < bucket.size) bucket[index++].drop()
    } finally {
        while (index < bucket.size) bucket[index++].drop()
    }
}
