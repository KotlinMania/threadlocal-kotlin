@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

// port-lint: tests ../rust_lang/library/coretests/tests/atomic.rs

package io.github.kotlinmania.threadlocal.atomics

import atomic.cinterop.*
import kotlin.test.Test

public class CoreAtomicLayoutTests {
    @Test
    public fun atomicAlignment() {
        check(km_atomic_bool_align() == km_atomic_bool_size())
        check(km_atomic_ptr_align() == km_atomic_ptr_size())
        check(km_atomic_u8_align() == km_atomic_u8_size())
        check(km_atomic_i8_align() == km_atomic_i8_size())
        check(km_atomic_u16_align() == km_atomic_u16_size())
        check(km_atomic_i16_align() == km_atomic_i16_size())
        check(km_atomic_u32_align() == km_atomic_u32_size())
        check(km_atomic_i32_align() == km_atomic_i32_size())
        check(km_atomic_u64_align() == km_atomic_u64_size())
        check(km_atomic_i64_align() == km_atomic_i64_size())
        check(km_atomic_usize_align() == km_atomic_usize_size())
        check(km_atomic_isize_align() == km_atomic_isize_size())
        if (km_atomic_has_128() != 0) check(km_atomic_wide_align() == km_atomic_wide_size())
    }
}
