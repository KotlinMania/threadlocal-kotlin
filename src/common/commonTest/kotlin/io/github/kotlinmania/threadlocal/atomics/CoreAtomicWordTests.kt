// port-lint: tests ../rust_lang/library/coretests/tests/atomic.rs
package io.github.kotlinmania.threadlocal.atomics

import io.github.kotlinmania.threadlocal.atomics.Ordering.SeqCst
import kotlin.test.Test

// Generated Rust uint_*/int_* tests repaired for target-word carriers.
// Literal widening and target-width inversion preserve Rust type inference.

























// Rust static_init: exercise actual module-level atomic initialization.
private val staticFalse = AtomicBool.new(false)
private val staticTrue = AtomicBool.new(true)
private val staticInt = AtomicIsize.new(0L)
private val staticUint = AtomicUsize.new(0uL)



// Original ptrAddNull is unported: null pointers still require pointee size metadata.
// Original ptrAddData is unported: it requires actual allocation and provenance-preserving typed pointers.
// Original ptrBitops is unported: it requires typed raw pointer construction over real storage.
// Original ptrBitopsTagging is unported: tagged raw views must retain the allocation's provenance.
// Original atomicAccessBool is unported: getMut must return an aliased unique view, not a copied Boolean.
// Original atomicAlignment is unported: it checks Rust raw ABI alignment, not Kotlin object layout.
// Original atomicVolatile is unported: volatile and non-atomic access must alias the same raw storage.
// Original atomicConstFrom is inside an upstream FIXME block comment, not an active test.

public class CoreAtomicWordTests {
    @Test
    public fun uintAnd() {
        val x = AtomicUsize.new(0xf731uL)
        check(x.fetchAnd(0x137fuL, SeqCst) == 0xf731uL)
        check(x.load(SeqCst) == (0xf731uL and 0x137fuL))
    }

    @Test
    public fun uintNand() {
        val x = AtomicUsize.new(0xf731uL)
        check(x.fetchNand(0x137fuL, SeqCst) == 0xf731uL)
        check(x.load(SeqCst) == normalizeAtomicUsize((0xf731uL and 0x137fuL).inv()))
    }

    @Test
    public fun uintOr() {
        val x = AtomicUsize.new(0xf731uL)
        check(x.fetchOr(0x137fuL, SeqCst) == 0xf731uL)
        check(x.load(SeqCst) == (0xf731uL or 0x137fuL))
    }

    @Test
    public fun uintXor() {
        val x = AtomicUsize.new(0xf731uL)
        check(x.fetchXor(0x137fuL, SeqCst) == 0xf731uL)
        check(x.load(SeqCst) == (0xf731uL xor 0x137fuL))
    }

    @Test
    public fun uintMin() {
        val x = AtomicUsize.new(0xf731uL)
        check(x.fetchMin(0x137fuL, SeqCst) == 0xf731uL)
        check(x.load(SeqCst) == 0x137fuL)
        check(x.fetchMin(0xf731uL, SeqCst) == 0x137fuL)
        check(x.load(SeqCst) == 0x137fuL)
    }

    @Test
    public fun uintMax() {
        val x = AtomicUsize.new(0x137fuL)
        check(x.fetchMax(0xf731uL, SeqCst) == 0x137fuL)
        check(x.load(SeqCst) == 0xf731uL)
        check(x.fetchMax(0x137fuL, SeqCst) == 0xf731uL)
        check(x.load(SeqCst) == 0xf731uL)
    }

    @Test
    public fun intAnd() {
        val x = AtomicIsize.new(0xf731L)
        check(x.fetchAnd(0x137fL, SeqCst) == 0xf731L)
        check(x.load(SeqCst) == (0xf731L and 0x137fL))
    }

    @Test
    public fun intNand() {
        val x = AtomicIsize.new(0xf731L)
        check(x.fetchNand(0x137fL, SeqCst) == 0xf731L)
        check(x.load(SeqCst) == normalizeAtomicIsize((0xf731L and 0x137fL).inv()))
    }

    @Test
    public fun intOr() {
        val x = AtomicIsize.new(0xf731L)
        check(x.fetchOr(0x137fL, SeqCst) == 0xf731L)
        check(x.load(SeqCst) == (0xf731L or 0x137fL))
    }

    @Test
    public fun intXor() {
        val x = AtomicIsize.new(0xf731L)
        check(x.fetchXor(0x137fL, SeqCst) == 0xf731L)
        check(x.load(SeqCst) == (0xf731L xor 0x137fL))
    }

    @Test
    public fun intMin() {
        val x = AtomicIsize.new(0xf731L)
        check(x.fetchMin(0x137fL, SeqCst) == 0xf731L)
        check(x.load(SeqCst) == 0x137fL)
        check(x.fetchMin(0xf731L, SeqCst) == 0x137fL)
        check(x.load(SeqCst) == 0x137fL)
    }

    @Test
    public fun intMax() {
        val x = AtomicIsize.new(0x137fL)
        check(x.fetchMax(0xf731L, SeqCst) == 0x137fL)
        check(x.load(SeqCst) == 0xf731L)
        check(x.fetchMax(0x137fL, SeqCst) == 0xf731L)
        check(x.load(SeqCst) == 0xf731L)
    }

    @Test
    public fun staticInit() {
        // Note that we're not really testing the mutability here but it's important
        // on Android at the moment (#49775).
        check(!staticFalse.swap(true, SeqCst))
        check(staticTrue.swap(false, SeqCst))
        check(staticInt.fetchAdd(1L, SeqCst) == 0L)
        check(staticUint.fetchAdd(1uL, SeqCst) == 0uL)
    }
}
