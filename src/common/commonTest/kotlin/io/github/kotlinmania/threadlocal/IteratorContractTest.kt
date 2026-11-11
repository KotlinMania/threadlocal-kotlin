package io.github.kotlinmania.threadlocal

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class IteratorContractTest {
    private fun localWithGaps(): ThreadLocal<Int> {
        val local = ThreadLocal<Int>()
        local.insert(Thread.new(2), 11)
        local.insert(Thread.new(9), 23)
        return local
    }

    @Test
    fun repeatedPeeksPreserveValuesAndSizeHint() {
        val iterator = Iter(localWithGaps())
        repeat(3) { assertTrue(iterator.hasNext()) }
        assertEquals(2uL, iterator.sizeHint().lower)
        assertEquals(11, iterator.next())
        repeat(3) { assertTrue(iterator.hasNext()) }
        assertEquals(1uL, iterator.sizeHint().lower)
        assertEquals(23, iterator.next())
        repeat(3) { assertFalse(iterator.hasNext()) }
        assertEquals(0uL, iterator.sizeHint().lower)
        assertFailsWith<NoSuchElementException> { iterator.next() }
    }

    @Test
    fun nextWithoutPeekPreservesValuesAndExhaustion() {
        val iterator = localWithGaps().iter()
        assertEquals(11, iterator.next())
        assertEquals(23, iterator.next())
        assertFailsWith<NoSuchElementException> { iterator.next() }
        assertFalse(iterator.hasNext())
        assertFailsWith<NoSuchElementException> { iterator.next() }
    }

    @Test
    fun emptyIteratorIsExhausted() {
        val iterator = ThreadLocal<Int>().iter()
        repeat(3) { assertFalse(iterator.hasNext()) }
        assertFailsWith<NoSuchElementException> { iterator.next() }
    }

    @Test
    fun mutableIteratorWithGapsCountsPendingValues() {
        val iterator = IterMut(localWithGaps())
        for (value in listOf(11, 23)) {
            val remaining = if (value == 11) 2 else 1
            repeat(3) {
                assertTrue(iterator.hasNext())
                assertEquals(SizeHint(remaining.toULong(), remaining.toULong()), iterator.sizeHint())
            }
            assertEquals(value, iterator.next())
            assertEquals(SizeHint((remaining - 1).toULong(), (remaining - 1).toULong()), iterator.sizeHint())
        }
        assertFalse(iterator.hasNext())
        assertFailsWith<NoSuchElementException> { iterator.next() }
        assertEquals(SizeHint(0uL, 0uL), iterator.sizeHint())
    }

    @Test
    fun consumingIteratorWithGapsCountsPendingValues() {
        val local = localWithGaps()
        val iterator = IntoIter(local)
        assertEquals(0uL, local.values.load())
        local.insert(Thread.new(1234), 99)
        for (value in listOf(11, 23)) {
            val remaining = if (value == 11) 2 else 1
            repeat(3) {
                assertTrue(iterator.hasNext())
                assertEquals(SizeHint(remaining.toULong(), remaining.toULong()), iterator.sizeHint())
            }
            assertEquals(value, iterator.next())
            assertEquals(SizeHint((remaining - 1).toULong(), (remaining - 1).toULong()), iterator.sizeHint())
        }
        assertFalse(iterator.hasNext())
        assertFailsWith<NoSuchElementException> { iterator.next() }
        assertEquals(SizeHint(0uL, 0uL), iterator.sizeHint())
        assertEquals(listOf(99), local.intoIter().asSequence().toList())
    }
}
