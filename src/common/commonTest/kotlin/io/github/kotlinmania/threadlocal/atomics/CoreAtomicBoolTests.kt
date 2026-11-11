// port-lint: tests ../rust_lang/library/coretests/tests/atomic.rs
package io.github.kotlinmania.threadlocal.atomics

import io.github.kotlinmania.threadlocal.atomics.Ordering.SeqCst
import kotlin.test.Test
import kotlin.test.assertFailsWith

// Direct repairs of rust-kotlin's translated Rust coretests, not replacement
// simulations. Rust's should_panic attributes require explicit Kotlin asserts.
@Test
public fun bool() {
    val a = AtomicBool.new(false)
    check(a.compareExchange(false, true, SeqCst, SeqCst) == AtomicResult(false, true))
    check(a.compareExchange(false, true, SeqCst, SeqCst) == AtomicResult(true, false))
    a.store(false, SeqCst)
    check(a.compareExchange(false, true, SeqCst, SeqCst) == AtomicResult(false, true))
}

@Test
public fun storeIllegalRtStoreAcquireOrdering() {
    assertFailsWith<IllegalStateException> {
        val a = AtomicBool.new(false)
        val ord = Ordering.Acquire
        a.store(true, ord)
    }
}

@Test
public fun storeIllegalRtStoreAcqRelOrdering() {
    assertFailsWith<IllegalStateException> {
        val a = AtomicBool.new(false)
        val ord = Ordering.AcqRel
        a.store(true, ord)
    }
}

@Test
public fun storeIllegalRtLoadReleaseOrdering() {
    assertFailsWith<IllegalStateException> {
        val a = AtomicBool.new(false)
        val ord = Ordering.Release
        a.load(ord)
    }
}

@Test
public fun storeIllegalRtLoadAcqRelOrdering() {
    assertFailsWith<IllegalStateException> {
        val a = AtomicBool.new(false)
        val ord = Ordering.AcqRel
        a.load(ord)
    }
}

@Test
public fun boolAnd() {
    val a = AtomicBool.new(true)
    check(a.fetchAnd(false, SeqCst) == true)
    check(a.load(SeqCst) == false)
}

@Test
public fun boolNand() {
    val a = AtomicBool.new(false)
    check(a.fetchNand(false, SeqCst) == false)
    check(a.load(SeqCst) == true)
    check(a.fetchNand(false, SeqCst) == true)
    check(a.load(SeqCst) == true)
    check(a.fetchNand(true, SeqCst) == true)
    check(a.load(SeqCst) == false)
    check(a.fetchNand(true, SeqCst) == false)
    check(a.load(SeqCst) == true)
}
