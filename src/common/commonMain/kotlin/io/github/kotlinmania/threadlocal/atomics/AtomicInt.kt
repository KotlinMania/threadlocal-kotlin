// port-lint: source tmp/rust_core/sync/atomic.rs
package io.github.kotlinmania.threadlocal.atomics

import io.github.kotlinmania.threadlocal.compat.CPointer
import io.github.kotlinmania.threadlocal.compat.Copy
import io.github.kotlinmania.threadlocal.compat.transmute
import io.github.kotlinmania.threadlocal.compat.Sized
import io.github.kotlinmania.threadlocal.compat.AtomicPrimitive
import io.github.kotlinmania.threadlocal.compat.AO

// slice: source lines 2570-2583

}




// slice: source lines 3959-3968
fun strongestFailureOrdering(order: Ordering): Ordering {
    when order {
        Release -> Relaxed
        Relaxed -> Relaxed
        SeqCst -> SeqCst
        Acquire -> Acquire
        AcqRel -> Acquire
    }
