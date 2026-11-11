#include "atomic_wrapper.h"
#include <stdlib.h>

int km_failure_order(int order) {
    switch ((km_memory_order)order) {
        case km_memory_order_release:
            return (int)km_memory_order_relaxed;
        case km_memory_order_relaxed:
            return (int)km_memory_order_relaxed;
        case km_memory_order_seq_cst:
            return (int)km_memory_order_seq_cst;
        case km_memory_order_acquire:
            return (int)km_memory_order_acquire;
        case km_memory_order_acq_rel:
            return (int)km_memory_order_acquire;
        default:
            return (int)km_memory_order_seq_cst;
    }
}

/* coretests/tests/atomic.rs: atomic_compare_exchange permits all 15
 * success/failure pairs, including Relaxed/SeqCst and Release/Acquire.
 * Passing those pairs directly to C11 compare_exchange is undefined behavior.
 */
int km_compare_exchange_success_order(int success, int failure) {
    if (failure == km_memory_order_seq_cst) {
        return km_memory_order_seq_cst;
    }
    if (failure == km_memory_order_acquire || failure == km_memory_order_consume) {
        switch (success) {
            case km_memory_order_relaxed:
            case km_memory_order_consume:
                return km_memory_order_acquire;
            case km_memory_order_release:
                return km_memory_order_acq_rel;
            default:
                return success;
        }
    }
    return success;
}

void km_atomic_thread_fence(int order) {
    atomic_thread_fence((memory_order)order);
}

void km_atomic_signal_fence(int order) {
    atomic_signal_fence((memory_order)order);
}

/*
 * Read-modify-write operations without a C11 generic are synthesized with a
 * compare-and-swap loop, using the requested ordering for the success side
 * and the strongest valid failure ordering for the failure side.
 */
#define KM_CAS_LOOP(suffix, ctype, derive_next)                                    \
    ctype prev = atomic_load_explicit(&cell->v,                                    \
        (memory_order)km_failure_order(order));                                    \
    for (;;) {                                                                     \
        ctype witnessed = prev;                                                    \
        if (atomic_compare_exchange_weak_explicit(                                 \
                &cell->v, &witnessed, (derive_next), (memory_order)order,          \
                (memory_order)km_failure_order(order))) {                          \
            return prev;                                                           \
        }                                                                          \
        prev = witnessed;                                                          \
    }

/* Own the base allocation separately from its aligned atomic object. This also
 * covers 16-byte atomics on Apple ARM64, where max_align_t is only 8 bytes.
 * The prefix is private allocation metadata, outside the atomic's byte layout.
 * Borrowed views must not outlive the owner and must never be passed to free. */
static void* km_atomic_allocate_storage(size_t size, size_t alignment) {
    if (alignment < _Alignof(void*)) alignment = _Alignof(void*);
    size_t overhead = sizeof(void*) + alignment - 1;
    if (size > SIZE_MAX - overhead) return NULL;
    void* base = malloc(size + overhead);
    if (base == NULL) return NULL;
    uintptr_t start = (uintptr_t)base + sizeof(void*);
    uintptr_t address = (start + alignment - 1) & ~(uintptr_t)(alignment - 1);
    void* cell = (void*)address;
    ((void**)cell)[-1] = base;
    return cell;
}

static void km_atomic_release_storage(void* cell) {
    if (cell != NULL) free(((void**)cell)[-1]);
}

#define KM_ATOMIC_CORE_OPS(suffix, ctype)                                          \
    km_atomic_##suffix##_t* km_atomic_##suffix##_alloc_array(size_t count, ctype initial) { \
        if (count > SIZE_MAX / sizeof(km_atomic_##suffix##_t)) return NULL;       \
        km_atomic_##suffix##_t* cell = km_atomic_allocate_storage(               \
            count * sizeof(*cell), _Alignof(km_atomic_##suffix##_t));            \
        if (cell != NULL) {                                                     \
            for (size_t i = 0; i < count; ++i) atomic_init(&cell[i].v, initial); \
        }                                                                       \
        return cell;                                                            \
    }                                                                           \
    km_atomic_##suffix##_t* km_atomic_##suffix##_alloc(ctype initial) {          \
        return km_atomic_##suffix##_alloc_array(1, initial);                     \
    }                                                                           \
    void km_atomic_##suffix##_free(km_atomic_##suffix##_t* cell) {                  \
        km_atomic_release_storage(cell);                                                               \
    }                                                                             \
    size_t km_atomic_##suffix##_align(void) {                                      \
        return _Alignof(km_atomic_##suffix##_t);                                   \
    }                                                                              \
    size_t km_atomic_##suffix##_size(void) {                                       \
        return sizeof(km_atomic_##suffix##_t);                                     \
    }                                                                              \
    void km_atomic_##suffix##_init(volatile km_atomic_##suffix##_t* cell,          \
                                   ctype initial) {                                \
        atomic_init(&cell->v, initial);                                            \
    }                                                                              \
    ctype km_atomic_##suffix##_load(const volatile km_atomic_##suffix##_t* cell,   \
                                    int order) {                                   \
        return atomic_load_explicit(&cell->v, (memory_order)order);                \
    }                                                                              \
    void km_atomic_##suffix##_store(volatile km_atomic_##suffix##_t* cell,         \
                                    ctype value, int order) {                      \
        atomic_store_explicit(&cell->v, value, (memory_order)order);               \
    }                                                                              \
    ctype km_atomic_##suffix##_swap(volatile km_atomic_##suffix##_t* cell,         \
                                    ctype value, int order) {                      \
        return atomic_exchange_explicit(&cell->v, value, (memory_order)order);     \
    }                                                                              \
    bool km_atomic_##suffix##_compare_exchange(                                    \
        volatile km_atomic_##suffix##_t* cell, ctype expected, ctype desired,      \
        int success, int failure, ctype* out_previous) {                           \
        ctype witnessed = expected;                                                \
        bool stored = atomic_compare_exchange_strong_explicit(                     \
            &cell->v, &witnessed, desired,                                         \
            (memory_order)km_compare_exchange_success_order(success, failure),     \
            (memory_order)failure);                                                \
        *out_previous = witnessed;                                                 \
        return stored;                                                             \
    }                                                                              \
    bool km_atomic_##suffix##_compare_exchange_weak(                               \
        volatile km_atomic_##suffix##_t* cell, ctype expected, ctype desired,      \
        int success, int failure, ctype* out_previous) {                           \
        ctype witnessed = expected;                                                \
        bool stored = atomic_compare_exchange_weak_explicit(                       \
            &cell->v, &witnessed, desired,                                         \
            (memory_order)km_compare_exchange_success_order(success, failure),     \
            (memory_order)failure);                                                \
        *out_previous = witnessed;                                                 \
        return stored;                                                             \
    }

KM_ATOMIC_CORE_OPS(bool, bool)
bool km_atomic_bool_fetch_and(volatile km_atomic_bool_t* cell, bool operand, int order) {
    return atomic_fetch_and_explicit(&cell->v, operand, (memory_order)order);
}
bool km_atomic_bool_fetch_or(volatile km_atomic_bool_t* cell, bool operand, int order) {
    return atomic_fetch_or_explicit(&cell->v, operand, (memory_order)order);
}
bool km_atomic_bool_fetch_xor(volatile km_atomic_bool_t* cell, bool operand, int order) {
    return atomic_fetch_xor_explicit(&cell->v, operand, (memory_order)order);
}
/*
 * The boolean negated-and uses the xor/swap composition rather than a
 * compare-and-swap loop, because an eight-bit nand would leave the cell
 * holding values other than zero and one.
 */
bool km_atomic_bool_fetch_nand(volatile km_atomic_bool_t* cell, bool operand, int order) {
    if (operand) {
        return km_atomic_bool_fetch_xor(cell, true, order);
    }
    return km_atomic_bool_swap(cell, true, order);
}

#define KM_ATOMIC_FETCH_OP(suffix, op, ctype, derive_next)                         \
    ctype km_atomic_##suffix##_fetch_##op(volatile km_atomic_##suffix##_t* cell,   \
                                          ctype operand, int order) {              \
        (void)operand;                                                             \
        KM_CAS_LOOP(suffix, ctype, derive_next)                                    \
    }

#define KM_ATOMIC_INT_OPS(suffix, ctype)                                           \
    KM_ATOMIC_CORE_OPS(suffix, ctype)                                              \
    ctype km_atomic_##suffix##_fetch_add(volatile km_atomic_##suffix##_t* cell,    \
                                         ctype operand, int order) {               \
        return atomic_fetch_add_explicit(&cell->v, operand, (memory_order)order);  \
    }                                                                              \
    ctype km_atomic_##suffix##_fetch_sub(volatile km_atomic_##suffix##_t* cell,    \
                                         ctype operand, int order) {               \
        return atomic_fetch_sub_explicit(&cell->v, operand, (memory_order)order);  \
    }                                                                              \
    ctype km_atomic_##suffix##_fetch_and(volatile km_atomic_##suffix##_t* cell,    \
                                         ctype operand, int order) {               \
        return atomic_fetch_and_explicit(&cell->v, operand, (memory_order)order);  \
    }                                                                              \
    ctype km_atomic_##suffix##_fetch_or(volatile km_atomic_##suffix##_t* cell,     \
                                        ctype operand, int order) {                \
        return atomic_fetch_or_explicit(&cell->v, operand, (memory_order)order);   \
    }                                                                              \
    ctype km_atomic_##suffix##_fetch_xor(volatile km_atomic_##suffix##_t* cell,    \
                                         ctype operand, int order) {               \
        return atomic_fetch_xor_explicit(&cell->v, operand, (memory_order)order);  \
    }                                                                              \
    KM_ATOMIC_FETCH_OP(suffix, nand, ctype,                                        \
                       (ctype)~(prev & operand))

KM_ATOMIC_INT_OPS(i8, int8_t)
KM_ATOMIC_INT_OPS(u8, uint8_t)
KM_ATOMIC_INT_OPS(i16, int16_t)
KM_ATOMIC_INT_OPS(u16, uint16_t)
KM_ATOMIC_INT_OPS(i32, int32_t)
KM_ATOMIC_INT_OPS(u32, uint32_t)
KM_ATOMIC_INT_OPS(i64, int64_t)
KM_ATOMIC_INT_OPS(u64, uint64_t)
KM_ATOMIC_INT_OPS(isize, intptr_t)
KM_ATOMIC_INT_OPS(usize, uintptr_t)

#if defined(__SIZEOF_INT128__) && defined(__GCC_HAVE_SYNC_COMPARE_AND_SWAP_16)
_Static_assert(__atomic_always_lock_free(16, 0),
    "Rust 128-bit atomics require native lock-free 16-byte operations");
KM_ATOMIC_INT_OPS(i128, km_i128_value_t)
KM_ATOMIC_INT_OPS(u128, km_u128_value_t)
KM_ATOMIC_FETCH_OP(i128, max, km_i128_value_t, (prev > operand ? prev : operand))
KM_ATOMIC_FETCH_OP(i128, min, km_i128_value_t, (prev < operand ? prev : operand))
KM_ATOMIC_FETCH_OP(u128, umax, km_u128_value_t, (prev > operand ? prev : operand))
KM_ATOMIC_FETCH_OP(u128, umin, km_u128_value_t, (prev < operand ? prev : operand))

static km_u128_value_t km_atomic_128_join(km_atomic_128_bits_t bits) {
    return ((km_u128_value_t)bits.high << 64) | (km_u128_value_t)bits.low;
}
static km_atomic_128_bits_t km_atomic_128_split(km_u128_value_t value) {
    km_atomic_128_bits_t bits = { (uint64_t)value, (uint64_t)(value >> 64) };
    return bits;
}
#define KM_ATOMIC_128_BITS_CORE_OPS(suffix, ctype)                             \
    km_atomic_##suffix##_t* km_atomic_##suffix##_alloc_bits(km_atomic_128_bits_t value) { \
        return km_atomic_##suffix##_alloc((ctype)km_atomic_128_join(value));    \
    }                                                                         \
    void km_atomic_##suffix##_init_bits(volatile km_atomic_##suffix##_t* cell, km_atomic_128_bits_t value) { \
        km_atomic_##suffix##_init(cell, (ctype)km_atomic_128_join(value));      \
    }                                                                         \
    km_atomic_128_bits_t km_atomic_##suffix##_load_bits(const volatile km_atomic_##suffix##_t* cell, int order) { \
        return km_atomic_128_split((km_u128_value_t)km_atomic_##suffix##_load(cell, order)); \
    }                                                                         \
    void km_atomic_##suffix##_store_bits(volatile km_atomic_##suffix##_t* cell, km_atomic_128_bits_t value, int order) { \
        km_atomic_##suffix##_store(cell, (ctype)km_atomic_128_join(value), order); \
    }                                                                         \
    km_atomic_128_bits_t km_atomic_##suffix##_swap_bits(volatile km_atomic_##suffix##_t* cell, km_atomic_128_bits_t value, int order) { \
        return km_atomic_128_split((km_u128_value_t)km_atomic_##suffix##_swap(cell, (ctype)km_atomic_128_join(value), order)); \
    }                                                                         \
    bool km_atomic_##suffix##_compare_exchange_bits(volatile km_atomic_##suffix##_t* cell, km_atomic_128_bits_t expected, km_atomic_128_bits_t desired, int success, int failure, km_atomic_128_bits_t* previous) { \
        ctype witness;                                                        \
        bool stored = km_atomic_##suffix##_compare_exchange(cell, (ctype)km_atomic_128_join(expected), (ctype)km_atomic_128_join(desired), success, failure, &witness); \
        *previous = km_atomic_128_split((km_u128_value_t)witness);              \
        return stored;                                                        \
    }                                                                         \
    bool km_atomic_##suffix##_compare_exchange_weak_bits(volatile km_atomic_##suffix##_t* cell, km_atomic_128_bits_t expected, km_atomic_128_bits_t desired, int success, int failure, km_atomic_128_bits_t* previous) { \
        ctype witness;                                                        \
        bool stored = km_atomic_##suffix##_compare_exchange_weak(cell, (ctype)km_atomic_128_join(expected), (ctype)km_atomic_128_join(desired), success, failure, &witness); \
        *previous = km_atomic_128_split((km_u128_value_t)witness);              \
        return stored;                                                        \
    }
#define KM_ATOMIC_128_BITS_FETCH_OP(suffix, ctype, op)                         \
    km_atomic_128_bits_t km_atomic_##suffix##_fetch_##op##_bits(volatile km_atomic_##suffix##_t* cell, km_atomic_128_bits_t value, int order) { \
        return km_atomic_128_split((km_u128_value_t)km_atomic_##suffix##_fetch_##op(cell, (ctype)km_atomic_128_join(value), order)); \
    }
#define KM_ATOMIC_128_BITS_OPS(suffix, ctype, maxop, minop)                     \
    KM_ATOMIC_128_BITS_CORE_OPS(suffix, ctype)                                  \
    KM_ATOMIC_128_BITS_FETCH_OP(suffix, ctype, add)                             \
    KM_ATOMIC_128_BITS_FETCH_OP(suffix, ctype, sub)                             \
    KM_ATOMIC_128_BITS_FETCH_OP(suffix, ctype, and)                             \
    KM_ATOMIC_128_BITS_FETCH_OP(suffix, ctype, or)                              \
    KM_ATOMIC_128_BITS_FETCH_OP(suffix, ctype, xor)                             \
    KM_ATOMIC_128_BITS_FETCH_OP(suffix, ctype, nand)                           \
    KM_ATOMIC_128_BITS_FETCH_OP(suffix, ctype, maxop)                           \
    KM_ATOMIC_128_BITS_FETCH_OP(suffix, ctype, minop)
KM_ATOMIC_128_BITS_OPS(i128, km_i128_value_t, max, min)
KM_ATOMIC_128_BITS_OPS(u128, km_u128_value_t, umax, umin)
#endif

KM_ATOMIC_FETCH_OP(i8, max, int8_t, (prev > operand ? prev : operand))
KM_ATOMIC_FETCH_OP(i8, min, int8_t, (prev < operand ? prev : operand))
KM_ATOMIC_FETCH_OP(i16, max, int16_t, (prev > operand ? prev : operand))
KM_ATOMIC_FETCH_OP(i16, min, int16_t, (prev < operand ? prev : operand))
KM_ATOMIC_FETCH_OP(i32, max, int32_t, (prev > operand ? prev : operand))
KM_ATOMIC_FETCH_OP(i32, min, int32_t, (prev < operand ? prev : operand))
KM_ATOMIC_FETCH_OP(i64, max, int64_t, (prev > operand ? prev : operand))
KM_ATOMIC_FETCH_OP(i64, min, int64_t, (prev < operand ? prev : operand))
KM_ATOMIC_FETCH_OP(isize, max, intptr_t, (prev > operand ? prev : operand))
KM_ATOMIC_FETCH_OP(isize, min, intptr_t, (prev < operand ? prev : operand))

KM_ATOMIC_FETCH_OP(u8, umax, uint8_t, (prev > operand ? prev : operand))
KM_ATOMIC_FETCH_OP(u8, umin, uint8_t, (prev < operand ? prev : operand))
KM_ATOMIC_FETCH_OP(u16, umax, uint16_t, (prev > operand ? prev : operand))
KM_ATOMIC_FETCH_OP(u16, umin, uint16_t, (prev < operand ? prev : operand))
KM_ATOMIC_FETCH_OP(u32, umax, uint32_t, (prev > operand ? prev : operand))
KM_ATOMIC_FETCH_OP(u32, umin, uint32_t, (prev < operand ? prev : operand))
KM_ATOMIC_FETCH_OP(u64, umax, uint64_t, (prev > operand ? prev : operand))
KM_ATOMIC_FETCH_OP(u64, umin, uint64_t, (prev < operand ? prev : operand))
KM_ATOMIC_FETCH_OP(usize, umax, uintptr_t, (prev > operand ? prev : operand))
KM_ATOMIC_FETCH_OP(usize, umin, uintptr_t, (prev < operand ? prev : operand))

KM_ATOMIC_CORE_OPS(ptr, km_atomic_ptr_value_t)

/* Do not reinterpret an _Atomic(void*) object as _Atomic(uintptr_t): the
 * pointed-to object remains a pointer atomic, avoiding C effective-type
 * aliasing violations. The supported native targets use flat uintptr_t
 * pointer representations, matching Rust's address arithmetic on those targets.
 */
#define KM_ATOMIC_PTR_FETCH_OP(op, address_expression)                             \
    km_atomic_ptr_value_t km_atomic_ptr_fetch_##op(                                \
        volatile km_atomic_ptr_t* cell, uintptr_t operand, int order) {            \
        KM_CAS_LOOP(ptr, km_atomic_ptr_value_t,                                    \
            (volatile km_atomic_ptr_value_t)(uintptr_t)(address_expression))       \
    }

KM_ATOMIC_PTR_FETCH_OP(byte_add, (uintptr_t)prev + operand)
KM_ATOMIC_PTR_FETCH_OP(byte_sub, (uintptr_t)prev - operand)
KM_ATOMIC_PTR_FETCH_OP(and, (uintptr_t)prev & operand)
KM_ATOMIC_PTR_FETCH_OP(or, (uintptr_t)prev | operand)
KM_ATOMIC_PTR_FETCH_OP(xor, (uintptr_t)prev ^ operand)

km_atomic_ptr_value_t km_atomic_ptr_fetch_ptr_add(
    volatile km_atomic_ptr_t* cell, uintptr_t operand, size_t element_size, int order) {
    return km_atomic_ptr_fetch_byte_add(cell, operand * (uintptr_t)element_size, order);
}

km_atomic_ptr_value_t km_atomic_ptr_fetch_ptr_sub(
    volatile km_atomic_ptr_t* cell, uintptr_t operand, size_t element_size, int order) {
    return km_atomic_ptr_fetch_byte_sub(cell, operand * (uintptr_t)element_size, order);
}
/* Rust core::hint::spin_loop architecture hints; a hint, never synchronization. */
void km_atomic_spin_loop(void) {
#if defined(__aarch64__)
    __asm__ __volatile__("yield");
#elif defined(__x86_64__)
    __asm__ __volatile__("pause");
#endif
}
