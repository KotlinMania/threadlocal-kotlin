#ifndef KM_ATOMIC_WRAPPER_H
#define KM_ATOMIC_WRAPPER_H

#include <stdatomic.h>
#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

/*
 * Atomic cell operations over C11 <stdatomic.h>, following the contract of
 * Rust core sync/atomic.rs. One surface consumed by three channels: the
 * Kotlin/Native cinterop definition, the JVM JNI shared library, and the
 * Node N-API addon.
 *
 * Each cell is caller-allocated memory of exactly
 * sizeof(volatile km_atomic_<t>_t) bytes; km_atomic_<t>_size reports that size and
 * km_atomic_<t>_init establishes the initial value. Allocation and release
 * are the caller's, through the workspace libc port. Alternatively, alloc(initial)
 * creates an initialized, correctly aligned owned C atomic object. It returns
 * NULL on allocation failure. Only that allocation's owner may call the matching
 * free(cell), after all borrowed views and concurrent accesses have ended.
 * free(NULL) is valid. Never free caller-supplied storage with this API.
 * 128-bit callers without a native __int128 ABI use alloc_bits(initial).
 *
 * The order parameters take the km_memory_order constants, whose values are
 * the C11 memory_order values. Accesses use volatile atomic lvalues: this
 * satisfies raw volatile operations and legally strengthens ordinary accesses.
 * Rust ordering validation happens before entering this ABI; load/store and
 * failure ordering combinations must already have been checked by the caller.
 */

typedef enum {
    km_memory_order_relaxed = 0,
    km_memory_order_consume = 1,
    km_memory_order_acquire = 2,
    km_memory_order_release = 3,
    km_memory_order_acq_rel = 4,
    km_memory_order_seq_cst = 5,
} km_memory_order;

/* The strongest ordering a failed compare-and-swap may use. */
int km_failure_order(int order);

/* Rust permits a failure order stronger than success; C11 does not. The
 * backend strengthens only the successful side to the least valid C11 order. */
int km_compare_exchange_success_order(int success, int failure);

/* Cross-thread and single-thread fences. */
void km_atomic_thread_fence(int order);
void km_atomic_signal_fence(int order);
void km_atomic_spin_loop(void);

#define KM_ATOMIC_CORE_DECLS(suffix, ctype)                                        \
    typedef struct { _Atomic ctype v; } km_atomic_##suffix##_t;                    \
    km_atomic_##suffix##_t* km_atomic_##suffix##_alloc(ctype initial);             \
    km_atomic_##suffix##_t* km_atomic_##suffix##_alloc_array(size_t count, ctype initial); \
    void km_atomic_##suffix##_free(km_atomic_##suffix##_t* cell);                  \
    size_t km_atomic_##suffix##_align(void);                                       \
    size_t km_atomic_##suffix##_size(void);                                        \
    void km_atomic_##suffix##_init(volatile km_atomic_##suffix##_t* cell,          \
                                   ctype initial);                                 \
    ctype km_atomic_##suffix##_load(const volatile km_atomic_##suffix##_t* cell,   \
                                    int order);                                    \
    void km_atomic_##suffix##_store(volatile km_atomic_##suffix##_t* cell,         \
                                    ctype value, int order);                       \
    ctype km_atomic_##suffix##_swap(volatile km_atomic_##suffix##_t* cell,         \
                                    ctype value, int order);                       \
    bool km_atomic_##suffix##_compare_exchange(                                    \
        volatile km_atomic_##suffix##_t* cell, ctype expected, ctype desired,      \
        int success, int failure, ctype* out_previous);                            \
    bool km_atomic_##suffix##_compare_exchange_weak(                               \
        volatile km_atomic_##suffix##_t* cell, ctype expected, ctype desired,      \
        int success, int failure, ctype* out_previous);

#define KM_ATOMIC_ARITH_DECL(suffix, op, ctype)                                    \
    ctype km_atomic_##suffix##_fetch_##op(volatile km_atomic_##suffix##_t* cell,   \
                                          ctype operand, int order);

#define KM_ATOMIC_INT_OPS_DECLS(suffix, ctype)                                     \
    KM_ATOMIC_CORE_DECLS(suffix, ctype)                                            \
    KM_ATOMIC_ARITH_DECL(suffix, add, ctype)                                       \
    KM_ATOMIC_ARITH_DECL(suffix, sub, ctype)                                       \
    KM_ATOMIC_ARITH_DECL(suffix, and, ctype)                                       \
    KM_ATOMIC_ARITH_DECL(suffix, or, ctype)                                        \
    KM_ATOMIC_ARITH_DECL(suffix, xor, ctype)                                       \
    KM_ATOMIC_ARITH_DECL(suffix, nand, ctype)

KM_ATOMIC_CORE_DECLS(bool, bool)
KM_ATOMIC_ARITH_DECL(bool, and, bool)
KM_ATOMIC_ARITH_DECL(bool, or, bool)
KM_ATOMIC_ARITH_DECL(bool, xor, bool)
KM_ATOMIC_ARITH_DECL(bool, nand, bool)

KM_ATOMIC_INT_OPS_DECLS(i8, int8_t)
KM_ATOMIC_INT_OPS_DECLS(u8, uint8_t)
KM_ATOMIC_INT_OPS_DECLS(i16, int16_t)
KM_ATOMIC_INT_OPS_DECLS(u16, uint16_t)
KM_ATOMIC_INT_OPS_DECLS(i32, int32_t)
KM_ATOMIC_INT_OPS_DECLS(u32, uint32_t)
KM_ATOMIC_INT_OPS_DECLS(i64, int64_t)
KM_ATOMIC_INT_OPS_DECLS(u64, uint64_t)
KM_ATOMIC_INT_OPS_DECLS(isize, intptr_t)
KM_ATOMIC_INT_OPS_DECLS(usize, uintptr_t)

typedef struct { uint64_t low; uint64_t high; } km_atomic_128_bits_t;
/* Rust only exposes 128-bit atomics where target_has_atomic = "128".
 * Require native 16-byte CAS, not merely an emulated __int128 arithmetic type.
 * These are target capability conditions, never a lock-based substitute. */
#if defined(__SIZEOF_INT128__) && defined(__GCC_HAVE_SYNC_COMPARE_AND_SWAP_16)
typedef __int128 km_i128_value_t;
typedef unsigned __int128 km_u128_value_t;
/* Portable FFI carrier: neither JNI nor Kotlin/Native needs a C __int128
 * parameter or return convention. Word order is explicit, independent of the
 * machine's byte order. */

KM_ATOMIC_INT_OPS_DECLS(i128, km_i128_value_t)
KM_ATOMIC_INT_OPS_DECLS(u128, km_u128_value_t)
KM_ATOMIC_ARITH_DECL(i128, max, km_i128_value_t)
KM_ATOMIC_ARITH_DECL(i128, min, km_i128_value_t)
KM_ATOMIC_ARITH_DECL(u128, umax, km_u128_value_t)
KM_ATOMIC_ARITH_DECL(u128, umin, km_u128_value_t)

#define KM_ATOMIC_128_BITS_CORE_DECLS(suffix)                                  \
    km_atomic_##suffix##_t* km_atomic_##suffix##_alloc_bits(km_atomic_128_bits_t value); \
    void km_atomic_##suffix##_init_bits(volatile km_atomic_##suffix##_t* cell, km_atomic_128_bits_t value); \
    km_atomic_128_bits_t km_atomic_##suffix##_load_bits(const volatile km_atomic_##suffix##_t* cell, int order); \
    void km_atomic_##suffix##_store_bits(volatile km_atomic_##suffix##_t* cell, km_atomic_128_bits_t value, int order); \
    km_atomic_128_bits_t km_atomic_##suffix##_swap_bits(volatile km_atomic_##suffix##_t* cell, km_atomic_128_bits_t value, int order); \
    bool km_atomic_##suffix##_compare_exchange_bits(volatile km_atomic_##suffix##_t* cell, km_atomic_128_bits_t expected, km_atomic_128_bits_t desired, int success, int failure, km_atomic_128_bits_t* previous); \
    bool km_atomic_##suffix##_compare_exchange_weak_bits(volatile km_atomic_##suffix##_t* cell, km_atomic_128_bits_t expected, km_atomic_128_bits_t desired, int success, int failure, km_atomic_128_bits_t* previous);
#define KM_ATOMIC_128_BITS_FETCH_DECL(suffix, op)                              \
    km_atomic_128_bits_t km_atomic_##suffix##_fetch_##op##_bits(volatile km_atomic_##suffix##_t* cell, km_atomic_128_bits_t value, int order);
#define KM_ATOMIC_128_BITS_DECLS(suffix, maxop, minop)                          \
    KM_ATOMIC_128_BITS_CORE_DECLS(suffix)                                      \
    KM_ATOMIC_128_BITS_FETCH_DECL(suffix, add)                                 \
    KM_ATOMIC_128_BITS_FETCH_DECL(suffix, sub)                                 \
    KM_ATOMIC_128_BITS_FETCH_DECL(suffix, and)                                 \
    KM_ATOMIC_128_BITS_FETCH_DECL(suffix, or)                                  \
    KM_ATOMIC_128_BITS_FETCH_DECL(suffix, xor)                                 \
    KM_ATOMIC_128_BITS_FETCH_DECL(suffix, nand)                               \
    KM_ATOMIC_128_BITS_FETCH_DECL(suffix, maxop)                               \
    KM_ATOMIC_128_BITS_FETCH_DECL(suffix, minop)
KM_ATOMIC_128_BITS_DECLS(i128, max, min)
KM_ATOMIC_128_BITS_DECLS(u128, umax, umin)
#endif

KM_ATOMIC_ARITH_DECL(i8, max, int8_t)
KM_ATOMIC_ARITH_DECL(i8, min, int8_t)
KM_ATOMIC_ARITH_DECL(i16, max, int16_t)
KM_ATOMIC_ARITH_DECL(i16, min, int16_t)
KM_ATOMIC_ARITH_DECL(i32, max, int32_t)
KM_ATOMIC_ARITH_DECL(i32, min, int32_t)
KM_ATOMIC_ARITH_DECL(i64, max, int64_t)
KM_ATOMIC_ARITH_DECL(i64, min, int64_t)
KM_ATOMIC_ARITH_DECL(isize, max, intptr_t)
KM_ATOMIC_ARITH_DECL(isize, min, intptr_t)

KM_ATOMIC_ARITH_DECL(u8, umax, uint8_t)
KM_ATOMIC_ARITH_DECL(u8, umin, uint8_t)
KM_ATOMIC_ARITH_DECL(u16, umax, uint16_t)
KM_ATOMIC_ARITH_DECL(u16, umin, uint16_t)
KM_ATOMIC_ARITH_DECL(u32, umax, uint32_t)
KM_ATOMIC_ARITH_DECL(u32, umin, uint32_t)
KM_ATOMIC_ARITH_DECL(u64, umax, uint64_t)
KM_ATOMIC_ARITH_DECL(u64, umin, uint64_t)
KM_ATOMIC_ARITH_DECL(usize, umax, uintptr_t)
KM_ATOMIC_ARITH_DECL(usize, umin, uintptr_t)

typedef void* km_atomic_ptr_value_t;
KM_ATOMIC_CORE_DECLS(ptr, km_atomic_ptr_value_t)

/* Rust AtomicPtr RMW: byte arithmetic wraps at target uintptr_t width.
 * Element arithmetic multiplies by the explicit Rust pointee size, including
 * zero-sized types. C sizeof(void) and host-language generic guesses are never
 * used. Every operation returns the old pointer and retains pointer atomic
 * storage throughout the CAS loop. */
km_atomic_ptr_value_t km_atomic_ptr_fetch_byte_add(volatile km_atomic_ptr_t* cell, uintptr_t operand, int order);
km_atomic_ptr_value_t km_atomic_ptr_fetch_byte_sub(volatile km_atomic_ptr_t* cell, uintptr_t operand, int order);
km_atomic_ptr_value_t km_atomic_ptr_fetch_ptr_add(volatile km_atomic_ptr_t* cell, uintptr_t operand, size_t element_size, int order);
km_atomic_ptr_value_t km_atomic_ptr_fetch_ptr_sub(volatile km_atomic_ptr_t* cell, uintptr_t operand, size_t element_size, int order);
km_atomic_ptr_value_t km_atomic_ptr_fetch_and(volatile km_atomic_ptr_t* cell, uintptr_t operand, int order);
km_atomic_ptr_value_t km_atomic_ptr_fetch_or(volatile km_atomic_ptr_t* cell, uintptr_t operand, int order);
km_atomic_ptr_value_t km_atomic_ptr_fetch_xor(volatile km_atomic_ptr_t* cell, uintptr_t operand, int order);

/* Returns UINT64_MAX if allocating or registering the thread guard fails. */
uint64_t km_thread_id_get(void);

/* Native lock-free CAS16 capability. The wide ABI below is always available,
 * using an explicitly lock-backed, real aligned cell when this returns 0. */
int km_atomic_has_128(void);
void* km_atomic_wide_alloc(int is_signed, km_atomic_128_bits_t value);
void* km_atomic_wide_alloc_array(int is_signed, size_t count, km_atomic_128_bits_t value);
void km_atomic_wide_free(int is_signed, void* cell);
km_atomic_128_bits_t km_atomic_wide_load(int is_signed, void* cell);
void km_atomic_wide_store(int is_signed, void* cell, km_atomic_128_bits_t value);
bool km_atomic_wide_compare_exchange(int is_signed, void* cell, km_atomic_128_bits_t expected, km_atomic_128_bits_t desired, km_atomic_128_bits_t* previous);
km_atomic_128_bits_t km_atomic_wide_fetch(int is_signed, void* cell, int operation, km_atomic_128_bits_t operand);

size_t km_atomic_wide_size(void);
size_t km_atomic_wide_align(void);
/* Ordinary repr(align(16)) storage is available independently of atomic CAS16. */
void* km_raw16_alloc(uint64_t low, uint64_t high);
void km_raw16_free(void* pointer);
#endif
