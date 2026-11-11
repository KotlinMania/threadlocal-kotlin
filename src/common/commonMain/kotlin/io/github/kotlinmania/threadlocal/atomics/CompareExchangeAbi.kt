package io.github.kotlinmania.threadlocal.atomics

import org.rustlang.core.result.Result

/** Translate the actual C compare-exchange status and old bits to the Rust enum. */
internal fun <T> atomicResult(value: T, stored: Boolean): Result<T, T> = if (stored) Result.Ok(value) else Result.Err(value)
