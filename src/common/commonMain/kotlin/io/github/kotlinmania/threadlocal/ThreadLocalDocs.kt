// Copyright 2017 Amanieu d'Antras
//
// Licensed under the Apache License, Version 2.0, <LICENSE-APACHE or
// http://apache.org/licenses/LICENSE-2.0> or the MIT license <LICENSE-MIT or
// http://opensource.org/licenses/MIT>, at your option. This file may not be
// copied, modified, or distributed except according to those terms.


package io.github.kotlinmania.threadlocal

// Per-object thread-local storage
//
// This library provides the `ThreadLocal` type which allows a separate copy of
// an object to be used for each thread. This allows for per-object
// thread-local storage, unlike the standard library's `threadLocal !` macro
// which only allows static thread-local storage.
//
// Per-thread objects are not destroyed when a thread exits. Instead, objects
// are only destroyed when the `ThreadLocal` containing them is destroyed.
//
// You can also iterate over the thread-local values of all thread in a
// `ThreadLocal` object using the `iterMut` and `intoIter` methods. This can
// only be done if you have mutable access to the `ThreadLocal` object, which
// guarantees that you are the only thread currently accessing it.
//
// Note that since thread IDs are recycled when a thread exits, it is possible
// for one thread to retrieve the object of another thread. Since this can only
// occur after a thread has exited this does not lead to any race conditions.
//
// # Examples
//
// Basic usage of `ThreadLocal`:
//
// ```kotlin
// val tls: ThreadLocal<UInt> = ThreadLocal.new()
// check(tls.get() == null)
// check(tls.getOr({ 5 }) == 5)
// check(tls.get() == 5)
// ```
//
// Combining thread-local values into a single result:
//
// ```kotlin
// val tls = ThreadLocal.new()
// // Create a bunch of threads to do stuff
// for (unused in 0 until 5) {
//     val tls2 = tls.clone()
//     thread.spawn({
//         // Increment a counter to count some event...
//         val cell = tls2.getOr({ Cell.new(0) })
//         cell.set(cell.get() + 1)
//     }).join().unwrap()
// }
// // Once all threads are done, collect the counter values and return the
// // sum of all thread-local counter values.
// val tls1 = Arc.tryUnwrap(tls).unwrap()
// val total = tls1.intoIter().fold(0, { x, y -> x + y.get() })
// check(total == 5)
// ```
