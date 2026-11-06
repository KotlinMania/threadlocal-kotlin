// port-lint: source tmp/rust_core/sync/atomic.rs
package io.github.kotlinmania.threadlocal.atomics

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
