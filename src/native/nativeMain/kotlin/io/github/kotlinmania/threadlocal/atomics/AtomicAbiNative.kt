@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package io.github.kotlinmania.threadlocal.atomics

import atomic.cinterop.*

internal actual fun atomicAlignmentPairs(): List<Pair<Long, Long>> =
    buildList {
        add(km_atomic_i8_align().toLong() to km_atomic_i8_size().toLong())
        add(km_atomic_u8_align().toLong() to km_atomic_u8_size().toLong())
        add(km_atomic_i16_align().toLong() to km_atomic_i16_size().toLong())
        add(km_atomic_u16_align().toLong() to km_atomic_u16_size().toLong())
        add(km_atomic_i32_align().toLong() to km_atomic_i32_size().toLong())
        add(km_atomic_u32_align().toLong() to km_atomic_u32_size().toLong())
        add(km_atomic_i64_align().toLong() to km_atomic_i64_size().toLong())
        add(km_atomic_u64_align().toLong() to km_atomic_u64_size().toLong())
        add(km_atomic_isize_align().toLong() to km_atomic_isize_size().toLong())
        add(km_atomic_usize_align().toLong() to km_atomic_usize_size().toLong())
        add(km_atomic_bool_align().toLong() to km_atomic_bool_size().toLong())
        add(km_atomic_ptr_align().toLong() to km_atomic_ptr_size().toLong())
        if (km_atomic_has_128() != 0) {
            add(km_atomic_wide_align().toLong() to km_atomic_wide_size().toLong())
            add(km_atomic_wide_align().toLong() to km_atomic_wide_size().toLong())
        }
    }
