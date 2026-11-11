#include "atomic_wrapper.h"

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
#define KM_CAS_LOOP(suffix, ctype, derive_next)                                \
    ctype prev = atomic_load_explicit(&cell->v,                               \
        (memory_order)km_failure_order(order));                                \
    for (;;) {                                                                  \
        ctype witnessed = prev;                                                 \
        if (atomic_compare_exchange_weak_explicit(                               \
                &cell->v, &witnessed, (derive_next), (memory_order)order,        \
                (memory_order)km_failure_order(order))) {                        \
            return prev;                                                         \
        }                                                                        \
        prev = witnessed;                                                        \
    }

#define KM_ATOMIC_CORE_OPS(suffix, ctype)                                       \
    size_t km_atomic_##suffix##_size(void) {                                     \
        return sizeof(km_atomic_##suffix##_t);                                   \
    }                                                                            \
    void km_atomic_##suffix##_init(km_atomic_##suffix##_t* cell,                 \
                                   ctype initial) {                             \
        atomic_init(&cell->v, initial);                                          \
    }                                                                            \
    ctype km_atomic_##suffix##_load(const km_atomic_##suffix##_t* cell,          \
                                    int order) {                                \
        return atomic_load_explicit(&cell->v, (memory_order)order);              \
    }                                                                            \
    void km_atomic_##suffix##_store(km_atomic_##suffix##_t* cell,                \
                                    ctype value, int order) {                    \
        atomic_store_explicit(&cell->v, value, (memory_order)order);             \
    }                                                                            \
    ctype km_atomic_##suffix##_swap(km_atomic_##suffix##_t* cell,                 \
                                    ctype value, int order) {                    \
        return atomic_exchange_explicit(&cell->v, value, (memory_order)order);    \
    }                                                                            \
    bool km_atomic_##suffix##_compare_exchange(                                 \
        km_atomic_##suffix##_t* cell, ctype expected, ctype desired,            \
        int success, int failure, ctype* out_previous) {                         \
        ctype witnessed = expected;                                             \
        bool stored = atomic_compare_exchange_strong_explicit(                  \
            &cell->v, &witnessed, desired, (memory_order)success,                \
            (memory_order)failure);                                             \
        *out_previous = witnessed;                                              \
        return stored;                                                           \
    }                                                                            \
    bool km_atomic_##suffix##_compare_exchange_weak(                            \
        km_atomic_##suffix##_t* cell, ctype expected, ctype desired,            \
        int success, int failure, ctype* out_previous) {                         \
        ctype witnessed = expected;                                             \
        bool stored = atomic_compare_exchange_weak_explicit(                     \
            &cell->v, &witnessed, desired, (memory_order)success,                \
            (memory_order)failure);                                             \
        *out_previous = witnessed;                                              \
        return stored;                                                           \
    }

KM_ATOMIC_CORE_OPS(bool, bool)
bool km_atomic_bool_fetch_and(km_atomic_bool_t* cell, bool operand, int order) {
    return atomic_fetch_and_explicit(&cell->v, operand, (memory_order)order);
}
bool km_atomic_bool_fetch_or(km_atomic_bool_t* cell, bool operand, int order) {
    return atomic_fetch_or_explicit(&cell->v, operand, (memory_order)order);
}
bool km_atomic_bool_fetch_xor(km_atomic_bool_t* cell, bool operand, int order) {
    return atomic_fetch_xor_explicit(&cell->v, operand, (memory_order)order);
}
/*
 * The boolean negated-and uses the xor/swap composition rather than a
 * compare-and-swap loop, because an eight-bit nand would leave the cell
 * holding values other than zero and one.
 */
bool km_atomic_bool_fetch_nand(km_atomic_bool_t* cell, bool operand, int order) {
    if (operand) {
        return km_atomic_bool_fetch_xor(cell, true, order);
    }
    return km_atomic_bool_swap(cell, true, order);
}

#define KM_ATOMIC_FETCH_OP(suffix, op, ctype, derive_next)                     \
    ctype km_atomic_##suffix##_fetch_##op(km_atomic_##suffix##_t* cell,          \
                                          ctype operand, int order) {          \
        (void)operand;                                                          \
        KM_CAS_LOOP(suffix, ctype, derive_next)                                 \
    }

#define KM_ATOMIC_INT_OPS(suffix, ctype)                                       \
    KM_ATOMIC_CORE_OPS(suffix, ctype)                                          \
    ctype km_atomic_##suffix##_fetch_add(km_atomic_##suffix##_t* cell,          \
                                         ctype operand, int order) {           \
        return atomic_fetch_add_explicit(&cell->v, operand, (memory_order)order); \
    }                                                                           \
    ctype km_atomic_##suffix##_fetch_sub(km_atomic_##suffix##_t* cell,          \
                                         ctype operand, int order) {           \
        return atomic_fetch_sub_explicit(&cell->v, operand, (memory_order)order); \
    }                                                                           \
    ctype km_atomic_##suffix##_fetch_and(km_atomic_##suffix##_t* cell,          \
                                         ctype operand, int order) {           \
        return atomic_fetch_and_explicit(&cell->v, operand, (memory_order)order); \
    }                                                                           \
    ctype km_atomic_##suffix##_fetch_or(km_atomic_##suffix##_t* cell,           \
                                        ctype operand, int order) {            \
        return atomic_fetch_or_explicit(&cell->v, operand, (memory_order)order); \
    }                                                                           \
    ctype km_atomic_##suffix##_fetch_xor(km_atomic_##suffix##_t* cell,          \
                                         ctype operand, int order) {           \
        return atomic_fetch_xor_explicit(&cell->v, operand, (memory_order)order); \
    }                                                                           \
    KM_ATOMIC_FETCH_OP(suffix, nand, ctype,                                    \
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
/* Rust core::hint::spin_loop architecture hints; a hint, never synchronization. */
void km_atomic_spin_loop(void) {
#if defined(__aarch64__)
    __asm__ __volatile__("yield");
#elif defined(__x86_64__)
    __asm__ __volatile__("pause");
#endif
}
