// port-lint: tests tmp/rust_core/sync/atomic.rs
package io.github.kotlinmania.threadlocal.atomics

import kotlin.test.Test
import kotlin.test.assertEquals

// Original atomic_int! documentation bodies, expanded for the source's i128/u128
// instantiations (lines 3850-3885). These test the portable ABI's behavior and do
// not claim that an unsupported target gained a native lock-free instruction.
public class Atomic128DocTests {
    @Test
    public fun i128Load() {
        val foo = AtomicI128(Atomic128Bits.unsigned(5uL))
        try {
            assertEquals(Atomic128Bits.unsigned(5uL), foo.load(Ordering.Relaxed))
        } finally {
            foo.close()
        }
    }

    @Test
    public fun i128Store() {
        val foo = AtomicI128(Atomic128Bits.unsigned(5uL))
        try {
            foo.store(Atomic128Bits.unsigned(10uL), Ordering.Relaxed)
            assertEquals(Atomic128Bits.unsigned(10uL), foo.load(Ordering.Relaxed))
        } finally {
            foo.close()
        }
    }

    @Test
    public fun i128Swap() {
        val foo = AtomicI128(Atomic128Bits.unsigned(5uL))
        try {
            assertEquals(Atomic128Bits.unsigned(5uL), foo.swap(Atomic128Bits.unsigned(10uL), Ordering.Relaxed))
        } finally {
            foo.close()
        }
    }

    @Test
    public fun i128FetchAdd() {
        val foo = AtomicI128(Atomic128Bits.unsigned(0uL))
        try {
            assertEquals(Atomic128Bits.unsigned(0uL), foo.fetchAdd(Atomic128Bits.unsigned(10uL), Ordering.SeqCst))
            assertEquals(Atomic128Bits.unsigned(10uL), foo.load(Ordering.SeqCst))
        } finally {
            foo.close()
        }
    }

    @Test
    public fun i128FetchSub() {
        val foo = AtomicI128(Atomic128Bits.unsigned(20uL))
        try {
            assertEquals(Atomic128Bits.unsigned(20uL), foo.fetchSub(Atomic128Bits.unsigned(10uL), Ordering.SeqCst))
            assertEquals(Atomic128Bits.unsigned(10uL), foo.load(Ordering.SeqCst))
        } finally {
            foo.close()
        }
    }

    @Test
    public fun i128FetchAnd() {
        val foo = AtomicI128(Atomic128Bits.unsigned(45uL))
        try {
            assertEquals(Atomic128Bits.unsigned(0b101101uL), foo.fetchAnd(Atomic128Bits.unsigned(0b110011uL), Ordering.SeqCst))
            assertEquals(Atomic128Bits.unsigned(0b100001uL), foo.load(Ordering.SeqCst))
        } finally {
            foo.close()
        }
    }

    @Test
    public fun i128FetchNand() {
        val foo = AtomicI128(Atomic128Bits.unsigned(19uL))
        try {
            assertEquals(Atomic128Bits.unsigned(0x13uL), foo.fetchNand(Atomic128Bits.unsigned(0x31uL), Ordering.SeqCst))
            assertEquals(Atomic128Bits((0x13uL and 0x31uL).inv(), ULong.MAX_VALUE), foo.load(Ordering.SeqCst))
        } finally {
            foo.close()
        }
    }

    @Test
    public fun i128FetchOr() {
        val foo = AtomicI128(Atomic128Bits.unsigned(45uL))
        try {
            assertEquals(Atomic128Bits.unsigned(0b101101uL), foo.fetchOr(Atomic128Bits.unsigned(0b110011uL), Ordering.SeqCst))
            assertEquals(Atomic128Bits.unsigned(0b111111uL), foo.load(Ordering.SeqCst))
        } finally {
            foo.close()
        }
    }

    @Test
    public fun i128FetchXor() {
        val foo = AtomicI128(Atomic128Bits.unsigned(45uL))
        try {
            assertEquals(Atomic128Bits.unsigned(0b101101uL), foo.fetchXor(Atomic128Bits.unsigned(0b110011uL), Ordering.SeqCst))
            assertEquals(Atomic128Bits.unsigned(0b011110uL), foo.load(Ordering.SeqCst))
        } finally {
            foo.close()
        }
    }

    @Test
    public fun i128FetchMax() {
        val foo = AtomicI128(Atomic128Bits.unsigned(23uL))
        try {
            assertEquals(Atomic128Bits.unsigned(23uL), foo.fetchMax(Atomic128Bits.unsigned(42uL), Ordering.SeqCst))
            assertEquals(Atomic128Bits.unsigned(42uL), foo.load(Ordering.SeqCst))
        } finally {
            foo.close()
        }
    }

    @Test
    public fun i128FetchMin() {
        val foo = AtomicI128(Atomic128Bits.unsigned(23uL))
        try {
            assertEquals(Atomic128Bits.unsigned(23uL), foo.fetchMin(Atomic128Bits.unsigned(42uL), Ordering.Relaxed))
            assertEquals(Atomic128Bits.unsigned(23uL), foo.load(Ordering.Relaxed))
            assertEquals(Atomic128Bits.unsigned(23uL), foo.fetchMin(Atomic128Bits.unsigned(22uL), Ordering.Relaxed))
            assertEquals(Atomic128Bits.unsigned(22uL), foo.load(Ordering.Relaxed))
        } finally {
            foo.close()
        }
    }

    @Test
    public fun u128Load() {
        val foo = AtomicU128(Atomic128Bits.unsigned(5uL))
        try {
            assertEquals(Atomic128Bits.unsigned(5uL), foo.load(Ordering.Relaxed))
        } finally {
            foo.close()
        }
    }

    @Test
    public fun u128Store() {
        val foo = AtomicU128(Atomic128Bits.unsigned(5uL))
        try {
            foo.store(Atomic128Bits.unsigned(10uL), Ordering.Relaxed)
            assertEquals(Atomic128Bits.unsigned(10uL), foo.load(Ordering.Relaxed))
        } finally {
            foo.close()
        }
    }

    @Test
    public fun u128Swap() {
        val foo = AtomicU128(Atomic128Bits.unsigned(5uL))
        try {
            assertEquals(Atomic128Bits.unsigned(5uL), foo.swap(Atomic128Bits.unsigned(10uL), Ordering.Relaxed))
        } finally {
            foo.close()
        }
    }

    @Test
    public fun u128FetchAdd() {
        val foo = AtomicU128(Atomic128Bits.unsigned(0uL))
        try {
            assertEquals(Atomic128Bits.unsigned(0uL), foo.fetchAdd(Atomic128Bits.unsigned(10uL), Ordering.SeqCst))
            assertEquals(Atomic128Bits.unsigned(10uL), foo.load(Ordering.SeqCst))
        } finally {
            foo.close()
        }
    }

    @Test
    public fun u128FetchSub() {
        val foo = AtomicU128(Atomic128Bits.unsigned(20uL))
        try {
            assertEquals(Atomic128Bits.unsigned(20uL), foo.fetchSub(Atomic128Bits.unsigned(10uL), Ordering.SeqCst))
            assertEquals(Atomic128Bits.unsigned(10uL), foo.load(Ordering.SeqCst))
        } finally {
            foo.close()
        }
    }

    @Test
    public fun u128FetchAnd() {
        val foo = AtomicU128(Atomic128Bits.unsigned(45uL))
        try {
            assertEquals(Atomic128Bits.unsigned(0b101101uL), foo.fetchAnd(Atomic128Bits.unsigned(0b110011uL), Ordering.SeqCst))
            assertEquals(Atomic128Bits.unsigned(0b100001uL), foo.load(Ordering.SeqCst))
        } finally {
            foo.close()
        }
    }

    @Test
    public fun u128FetchNand() {
        val foo = AtomicU128(Atomic128Bits.unsigned(19uL))
        try {
            assertEquals(Atomic128Bits.unsigned(0x13uL), foo.fetchNand(Atomic128Bits.unsigned(0x31uL), Ordering.SeqCst))
            assertEquals(Atomic128Bits((0x13uL and 0x31uL).inv(), ULong.MAX_VALUE), foo.load(Ordering.SeqCst))
        } finally {
            foo.close()
        }
    }

    @Test
    public fun u128FetchOr() {
        val foo = AtomicU128(Atomic128Bits.unsigned(45uL))
        try {
            assertEquals(Atomic128Bits.unsigned(0b101101uL), foo.fetchOr(Atomic128Bits.unsigned(0b110011uL), Ordering.SeqCst))
            assertEquals(Atomic128Bits.unsigned(0b111111uL), foo.load(Ordering.SeqCst))
        } finally {
            foo.close()
        }
    }

    @Test
    public fun u128FetchXor() {
        val foo = AtomicU128(Atomic128Bits.unsigned(45uL))
        try {
            assertEquals(Atomic128Bits.unsigned(0b101101uL), foo.fetchXor(Atomic128Bits.unsigned(0b110011uL), Ordering.SeqCst))
            assertEquals(Atomic128Bits.unsigned(0b011110uL), foo.load(Ordering.SeqCst))
        } finally {
            foo.close()
        }
    }

    @Test
    public fun u128FetchMax() {
        val foo = AtomicU128(Atomic128Bits.unsigned(23uL))
        try {
            assertEquals(Atomic128Bits.unsigned(23uL), foo.fetchMax(Atomic128Bits.unsigned(42uL), Ordering.SeqCst))
            assertEquals(Atomic128Bits.unsigned(42uL), foo.load(Ordering.SeqCst))
        } finally {
            foo.close()
        }
    }

    @Test
    public fun u128FetchMin() {
        val foo = AtomicU128(Atomic128Bits.unsigned(23uL))
        try {
            assertEquals(Atomic128Bits.unsigned(23uL), foo.fetchMin(Atomic128Bits.unsigned(42uL), Ordering.Relaxed))
            assertEquals(Atomic128Bits.unsigned(23uL), foo.load(Ordering.Relaxed))
            assertEquals(Atomic128Bits.unsigned(23uL), foo.fetchMin(Atomic128Bits.unsigned(22uL), Ordering.Relaxed))
            assertEquals(Atomic128Bits.unsigned(22uL), foo.load(Ordering.Relaxed))
        } finally {
            foo.close()
        }
    }
}
