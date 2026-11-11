// port-lint: tests ../rust_lang/library/coretests/tests/atomic.rs
package io.github.kotlinmania.threadlocal.atomics

import io.github.kotlinmania.threadlocal.atomics.Ordering.SeqCst
import org.rustlang.core.result.Result
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

// Direct repairs of rust-kotlin's translated Rust coretests, not replacement
// simulations. Rust's should_panic attributes require explicit Kotlin asserts.

public class CoreAtomicBoolTests {
    @Test
    public fun bool() {
        val a = AtomicBool.new(false)
        check(a.compareExchange(false, true, SeqCst, SeqCst) == Result.Ok<Boolean, Boolean>(false))
        check(a.compareExchange(false, true, SeqCst, SeqCst) == Result.Err<Boolean, Boolean>(true))
        a.store(false, SeqCst)
        check(a.compareExchange(false, true, SeqCst, SeqCst) == Result.Ok<Boolean, Boolean>(false))
    }

    @Test
    public fun storeIllegalRtStoreAcquireOrdering() {
        val failure =
            assertFailsWith<IllegalStateException> {
                val a = AtomicBool.new(false)
                val ord = Ordering.Acquire
                a.store(true, ord)
            }
        assertTrue(failure.message.orEmpty().contains("there is no such thing as an acquire store"))
    }

    @Test
    public fun storeIllegalRtStoreAcqRelOrdering() {
        val failure =
            assertFailsWith<IllegalStateException> {
                val a = AtomicBool.new(false)
                val ord = Ordering.AcqRel
                a.store(true, ord)
            }
        assertTrue(failure.message.orEmpty().contains("there is no such thing as an acquire-release store"))
    }

    @Test
    public fun storeIllegalRtLoadReleaseOrdering() {
        val failure =
            assertFailsWith<IllegalStateException> {
                val a = AtomicBool.new(false)
                val ord = Ordering.Release
                a.load(ord)
            }
        assertTrue(failure.message.orEmpty().contains("there is no such thing as a release load"))
    }

    @Test
    public fun storeIllegalRtLoadAcqRelOrdering() {
        val failure =
            assertFailsWith<IllegalStateException> {
                val a = AtomicBool.new(false)
                val ord = Ordering.AcqRel
                a.load(ord)
            }
        assertTrue(failure.message.orEmpty().contains("there is no such thing as an acquire-release load"))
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

    @Test
    public fun atomicAccessBool() {
        val atom = AtomicBool.new(false)
        check(!atom.getMut().value)
        atom.store(true, SeqCst)
        check(atom.getMut().value)
        atom.fetchOr(false, SeqCst)
        check(atom.getMut().value)
        atom.fetchAnd(false, SeqCst)
        check(!atom.getMut().value)
        atom.fetchNand(true, SeqCst)
        check(atom.getMut().value)
        atom.fetchXor(true, SeqCst)
        check(!atom.getMut().value)
    }
}
