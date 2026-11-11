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

#if !defined(KM_WASM_RUNTIME)
/* thread_local/src/thread_id.rs: lowest-first ID recycling with an OS TLS
 * destructor. A live thread owns its guard until the OS invokes destruction. */
#ifdef _WIN32
#ifndef _WIN32_WINNT
#define _WIN32_WINNT 0x0600
#endif
#include <windows.h>
#else
#include <pthread.h>
#endif

typedef struct { uint64_t id; } km_thread_guard;
static atomic_flag km_id_lock = ATOMIC_FLAG_INIT;
static uint64_t km_id_next;
static uint64_t* km_id_heap;
static size_t km_id_count;
static size_t km_id_capacity;
static void km_id_acquire(void) {
    while (atomic_flag_test_and_set_explicit(&km_id_lock, memory_order_acquire)) {}
}
static void km_id_release(void) {
    atomic_flag_clear_explicit(&km_id_lock, memory_order_release);
}
static void km_id_drop(void* value) {
    km_thread_guard* guard = (km_thread_guard*)value;
    if (!guard) return;
    km_id_acquire();
    size_t i = km_id_count++;
    while (i && km_id_heap[(i - 1) / 2] > guard->id) {
        km_id_heap[i] = km_id_heap[(i - 1) / 2];
        i = (i - 1) / 2;
    }
    km_id_heap[i] = guard->id;
    km_id_release();
    free(guard);
}
#ifdef _WIN32
static DWORD km_id_key = FLS_OUT_OF_INDEXES;
static INIT_ONCE km_id_once = INIT_ONCE_STATIC_INIT;
static VOID CALLBACK km_id_fls_drop(PVOID value) { km_id_drop(value); }
static BOOL CALLBACK km_id_init(PINIT_ONCE once, PVOID arg, PVOID* context) {
    (void)once; (void)arg; (void)context;
    km_id_key = FlsAlloc(km_id_fls_drop);
    return km_id_key != FLS_OUT_OF_INDEXES;
}
#else
static pthread_key_t km_id_key;
static pthread_once_t km_id_once = PTHREAD_ONCE_INIT;
static int km_id_init_error;
static void km_id_init(void) { km_id_init_error = pthread_key_create(&km_id_key, km_id_drop); }
#endif
uint64_t km_thread_id_get(void) {
#ifdef _WIN32
    if (!InitOnceExecuteOnce(&km_id_once, km_id_init, NULL, NULL)) return UINT64_MAX;
    km_thread_guard* guard = (km_thread_guard*)FlsGetValue(km_id_key);
#else
    if (pthread_once(&km_id_once, km_id_init) || km_id_init_error) return UINT64_MAX;
    km_thread_guard* guard = (km_thread_guard*)pthread_getspecific(km_id_key);
#endif
    if (guard) return guard->id;
    guard = (km_thread_guard*)malloc(sizeof(*guard));
    if (!guard) return UINT64_MAX;
    km_id_acquire();
    if (km_id_count) {
        guard->id = km_id_heap[0];
        const uint64_t last = km_id_heap[--km_id_count];
        size_t i = 0;
        while (i * 2 + 1 < km_id_count) {
            size_t child = i * 2 + 1;
            if (child + 1 < km_id_count && km_id_heap[child + 1] < km_id_heap[child]) ++child;
            if (km_id_heap[child] >= last) break;
            km_id_heap[i] = km_id_heap[child];
            i = child;
        }
        if (km_id_count) km_id_heap[i] = last;
    } else {
        if (km_id_next >= SIZE_MAX / sizeof(uint64_t)) {
            km_id_release(); free(guard); return UINT64_MAX;
        }
        if (km_id_next == km_id_capacity) {
            size_t capacity = km_id_capacity ? km_id_capacity * 2 : 16;
            if (capacity < km_id_capacity || capacity > SIZE_MAX / sizeof(uint64_t)) {
                km_id_release(); free(guard); return UINT64_MAX;
            }
            uint64_t* heap = (uint64_t*)realloc(km_id_heap, capacity * sizeof(uint64_t));
            if (!heap) { km_id_release(); free(guard); return UINT64_MAX; }
            km_id_heap = heap;
            km_id_capacity = capacity;
        }
        guard->id = km_id_next++;
    }
    km_id_release();
#ifdef _WIN32
    const int registered = FlsSetValue(km_id_key, guard) != 0;
#else
    const int registered = pthread_setspecific(km_id_key, guard) == 0;
#endif
    if (!registered) { km_id_drop(guard); return UINT64_MAX; }
    return guard->id;
}

#endif

#if !defined(__SIZEOF_INT128__) || !defined(__GCC_HAVE_SYNC_COMPARE_AND_SWAP_16)
/* A real aligned C cell when CAS16 is unavailable. The separate capability
 * query below still reports that these operations are not native lock-free. */
typedef struct { _Alignas(16) volatile uint64_t low; volatile uint64_t high; } km_portable_wide_cell;
_Static_assert(sizeof(km_portable_wide_cell) == 16, "wide payload size");
_Static_assert(_Alignof(km_portable_wide_cell) == 16, "wide payload alignment");
static atomic_flag km_portable_wide_lock = ATOMIC_FLAG_INIT;
static void km_wide_acquire(void) {
    while (atomic_flag_test_and_set_explicit(&km_portable_wide_lock, memory_order_seq_cst)) {}
}
static void km_wide_release(void) { atomic_flag_clear_explicit(&km_portable_wide_lock, memory_order_seq_cst); }
static km_atomic_128_bits_t km_wide_read(const km_portable_wide_cell* cell) {
    km_atomic_128_bits_t bits = { cell->low, cell->high }; return bits;
}
static void km_wide_write(km_portable_wide_cell* cell, km_atomic_128_bits_t bits) { cell->low = bits.low; cell->high = bits.high; }
#endif

int km_atomic_has_128(void) {
#if defined(__SIZEOF_INT128__) && defined(__GCC_HAVE_SYNC_COMPARE_AND_SWAP_16)
    return 1;
#else
    return 0;
#endif
}
void* km_atomic_wide_alloc_array(int is_signed, size_t count, km_atomic_128_bits_t value) {
    size_t stride = km_atomic_wide_size();
    if (count > SIZE_MAX / stride) return NULL;
    void* storage = km_atomic_allocate_storage(count * stride, km_atomic_wide_align());
    if (!storage) return NULL;
#if defined(__SIZEOF_INT128__) && defined(__GCC_HAVE_SYNC_COMPARE_AND_SWAP_16)
    for (size_t i = 0; i < count; ++i) {
        if (is_signed) km_atomic_i128_init_bits(&((km_atomic_i128_t*)storage)[i], value);
        else km_atomic_u128_init_bits(&((km_atomic_u128_t*)storage)[i], value);
    }
#else
    (void)is_signed;
    for (size_t i = 0; i < count; ++i) km_wide_write(&((km_portable_wide_cell*)storage)[i], value);
#endif
    return storage;
}
void* km_atomic_wide_alloc(int is_signed, km_atomic_128_bits_t value) { return km_atomic_wide_alloc_array(is_signed, 1, value); }
void km_atomic_wide_free(int is_signed, void* cell) {
#if defined(__SIZEOF_INT128__) && defined(__GCC_HAVE_SYNC_COMPARE_AND_SWAP_16)
    if (is_signed) km_atomic_i128_free((km_atomic_i128_t*)cell);
    else km_atomic_u128_free((km_atomic_u128_t*)cell);
#else
    (void)is_signed; km_atomic_release_storage(cell);
#endif
}
km_atomic_128_bits_t km_atomic_wide_load(int is_signed, void* cell) {
#if defined(__SIZEOF_INT128__) && defined(__GCC_HAVE_SYNC_COMPARE_AND_SWAP_16)
    if (is_signed) return km_atomic_i128_load_bits((km_atomic_i128_t*)cell, memory_order_seq_cst);
    return km_atomic_u128_load_bits((km_atomic_u128_t*)cell, memory_order_seq_cst);
#else
    (void)is_signed;
    km_wide_acquire();
    km_atomic_128_bits_t value = km_wide_read(cell);
    km_wide_release();
    return value;
#endif
}
void km_atomic_wide_store(int is_signed, void* cell, km_atomic_128_bits_t value) {
#if defined(__SIZEOF_INT128__) && defined(__GCC_HAVE_SYNC_COMPARE_AND_SWAP_16)
    if (is_signed) km_atomic_i128_store_bits((km_atomic_i128_t*)cell, value, memory_order_seq_cst);
    else km_atomic_u128_store_bits((km_atomic_u128_t*)cell, value, memory_order_seq_cst);
#else
    (void)is_signed; km_wide_acquire(); km_wide_write(cell, value); km_wide_release();
#endif
}
bool km_atomic_wide_compare_exchange(int is_signed, void* cell, km_atomic_128_bits_t expected, km_atomic_128_bits_t desired, km_atomic_128_bits_t* previous) {
#if defined(__SIZEOF_INT128__) && defined(__GCC_HAVE_SYNC_COMPARE_AND_SWAP_16)
    if (is_signed) return km_atomic_i128_compare_exchange_bits((km_atomic_i128_t*)cell, expected, desired, memory_order_seq_cst, memory_order_seq_cst, previous);
    return km_atomic_u128_compare_exchange_bits((km_atomic_u128_t*)cell, expected, desired, memory_order_seq_cst, memory_order_seq_cst, previous);
#else
    (void)is_signed;
    km_wide_acquire();
    *previous = km_wide_read(cell);
    bool stored = previous->low == expected.low && previous->high == expected.high;
    if (stored) km_wide_write(cell, desired);
    km_wide_release();
    return stored;
#endif
}
km_atomic_128_bits_t km_atomic_wide_fetch(int is_signed, void* cell, int operation, km_atomic_128_bits_t operand) {
#if defined(__SIZEOF_INT128__) && defined(__GCC_HAVE_SYNC_COMPARE_AND_SWAP_16)
#define KM_WIDE_FETCH_CASE(code, op) case code: if (is_signed) return km_atomic_i128_fetch_##op##_bits((km_atomic_i128_t*)cell, operand, memory_order_seq_cst); else return km_atomic_u128_fetch_##op##_bits((km_atomic_u128_t*)cell, operand, memory_order_seq_cst);
    switch (operation) {
        KM_WIDE_FETCH_CASE(0, add)
        KM_WIDE_FETCH_CASE(1, sub)
        KM_WIDE_FETCH_CASE(2, and)
        KM_WIDE_FETCH_CASE(3, or)
        KM_WIDE_FETCH_CASE(4, xor)
        KM_WIDE_FETCH_CASE(5, nand)
        case 6: if (is_signed) return km_atomic_i128_fetch_max_bits((km_atomic_i128_t*)cell, operand, memory_order_seq_cst); else return km_atomic_u128_fetch_umax_bits((km_atomic_u128_t*)cell, operand, memory_order_seq_cst);
        case 7: if (is_signed) return km_atomic_i128_fetch_min_bits((km_atomic_i128_t*)cell, operand, memory_order_seq_cst); else return km_atomic_u128_fetch_umin_bits((km_atomic_u128_t*)cell, operand, memory_order_seq_cst);
        default: abort();
    }
#undef KM_WIDE_FETCH_CASE
#else
    km_wide_acquire();
    km_atomic_128_bits_t old = km_wide_read(cell), next = operand;
    switch (operation) {
        case 0: next.low = old.low + operand.low; next.high = old.high + operand.high + (next.low < old.low); break;
        case 1: next.low = old.low - operand.low; next.high = old.high - operand.high - (old.low < operand.low); break;
        case 2: next.low = old.low & operand.low; next.high = old.high & operand.high; break;
        case 3: next.low = old.low | operand.low; next.high = old.high | operand.high; break;
        case 4: next.low = old.low ^ operand.low; next.high = old.high ^ operand.high; break;
        case 5: next.low = ~(old.low & operand.low); next.high = ~(old.high & operand.high); break;
        case 6: case 7: {
            int compare = old.high == operand.high ? (old.low > operand.low) - (old.low < operand.low) :
                is_signed ? ((int64_t)old.high > (int64_t)operand.high) - ((int64_t)old.high < (int64_t)operand.high) :
                (old.high > operand.high) - (old.high < operand.high);
            if (!(operation == 6 ? compare < 0 : compare > 0)) next = old;
            break;
        }
        default: abort();
    }
    km_wide_write(cell, next);
    km_wide_release();
    return old;
#endif
}

size_t km_atomic_wide_size(void) {
#if defined(__SIZEOF_INT128__) && defined(__GCC_HAVE_SYNC_COMPARE_AND_SWAP_16)
    return km_atomic_u128_size();
#else
    return sizeof(km_portable_wide_cell);
#endif
}
size_t km_atomic_wide_align(void) {
#if defined(__SIZEOF_INT128__) && defined(__GCC_HAVE_SYNC_COMPARE_AND_SWAP_16)
    return km_atomic_u128_align();
#else
    return _Alignof(km_portable_wide_cell);
#endif
}

void* km_raw16_alloc(uint64_t low, uint64_t high) {
    /* Establish the same effective C type used by borrowed wide views. This
     * initializer does not need CAS16: the portable cell is also a real 16-byte
     * object. Ordinary aligned values therefore remain available on every ABI. */
    km_atomic_128_bits_t value = { low, high };
    return km_atomic_wide_alloc(0, value);
}
void km_raw16_free(void* pointer) { km_atomic_wide_free(0, pointer); }
