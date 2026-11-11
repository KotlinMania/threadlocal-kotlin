// Copyright 2017 Amanieu d'Antras
//
// Licensed under the Apache License, Version 2.0, <LICENSE-APACHE or
// http://apache.org/licenses/LICENSE-2.0> or the MIT license <LICENSE-MIT or
// http://opensource.org/licenses/MIT>, at your option. This file may not be
// copied, modified, or distributed except according to those terms.

// port-lint: source src/unreachable.rs
package io.github.kotlinmania.threadlocal.unreachable

/**
 * An extension trait for `Option<T>` providing unchecked unwrapping methods.
 */
public interface UncheckedOptionExt<T> {
    /**
     * Get the value out of this Option without checking for None.
     */
    public fun uncheckedUnwrap(): T

    /**
     * Assert that this Option is a None to the optimizer.
     */
    public fun uncheckedUnwrapNone()
}

/**
 * An extension trait for `Result<T, E>` providing unchecked unwrapping methods.
 */
public interface UncheckedResultExt<T, E> {
    /**
     * Get the value out of this Result without checking for Err.
     */
    public fun uncheckedUnwrapOk(): T

    /**
     * Get the error out of this Result without checking for Ok.
     */
    public fun uncheckedUnwrapErr(): E
}

public fun <T> T?.uncheckedUnwrap(): T =
    when (this) {
        null -> unreachableUnchecked()
        else -> {
            val x = this
            x
        }
    }

public fun <T> T?.uncheckedUnwrapNone() {
    if (this != null) {
        unreachableUnchecked()
    }
}

public fun <T> Result<T>.uncheckedUnwrapOk(): T =
    if (this.isSuccess) {
        val x = this.getOrThrow()
        x
    } else {
        unreachableUnchecked()
    }

public fun <T> Result<T>.uncheckedUnwrapErr(): Throwable =
    if (this.isSuccess) {
        unreachableUnchecked()
    } else {
        val e = this.exceptionOrNull()!!
        e
    }

private fun unreachableUnchecked(): Nothing = error("Unreachable state")
