#include <node_api.h>
#include <stdint.h>
#include "../../../native/interop/cinterop/atomic_wrapper.h"

#undef bool
typedef _Bool bool;

/* Addresses and integer bit patterns cross JavaScript as BigInt, never Number.
 * A borrowed address must remain allocated and aligned until its last access.
 * Free is exclusive and only accepts this backend's owned allocations. */
#define CHECK(call) do { if ((call) != napi_ok) { napi_throw_type_error(env, NULL, "Invalid atomic argument"); return NULL; } } while (0)
#define ARGS(n) napi_value args[(n) + 1]; size_t count = (n) + 1; CHECK(napi_get_cb_info(env, info, &count, args, NULL, NULL)); if (count != n) { napi_throw_type_error(env, NULL, "Wrong atomic argument count"); return NULL; }
#define ORDER(index, variable, kind) int32_t variable; double variable##_number; CHECK(napi_get_value_double(env, args[index], &variable##_number)); CHECK(napi_get_value_int32(env, args[index], &variable)); if ((double)variable != variable##_number || !valid_order(variable, kind)) { napi_throw_range_error(env, NULL, "Invalid atomic ordering"); return NULL; }
#define BITS(index, variable) uint64_t variable; bool variable##_exact; CHECK(napi_get_value_bigint_uint64(env, args[index], &variable, &variable##_exact));
#define CELL(suffix) BITS(0, address); if (!address_exact || !address || address % km_atomic_##suffix##_align()) { napi_throw_range_error(env, NULL, "Invalid atomic address"); return NULL; } volatile km_atomic_##suffix##_t* cell = (volatile km_atomic_##suffix##_t*)(uintptr_t)address;
#define RETURN_BITS(value) napi_value result; CHECK(napi_create_bigint_uint64(env, (uint64_t)(value), &result)); return result;
#define RETURN_VOID() napi_value result; CHECK(napi_get_undefined(env, &result)); return result;

/* kind: RMW=0, load=1, store=2, failure=3, fence=4. */
static bool valid_order(int order, int kind) {
    if (order != 0 && order != 2 && order != 3 && order != 4 && order != 5) return false;
    if (kind == 1 || kind == 3) return order != 3 && order != 4;
    if (kind == 2) return order != 2 && order != 4;
    if (kind == 4) return order != 0;
    return true;
}

#define CORE(suffix, ctype) \
static napi_value suffix##Alloc(napi_env env, napi_callback_info info) { \
    ARGS(1); BITS(0, initial); \
    km_atomic_##suffix##_t* cell = km_atomic_##suffix##_alloc((ctype)(uintptr_t)initial); \
    if (!cell) { napi_throw_error(env, NULL, "Atomic allocation failed"); return NULL; } \
    RETURN_BITS((uintptr_t)cell); \
} \
static napi_value suffix##Free(napi_env env, napi_callback_info info) { \
    ARGS(1); BITS(0, address); if (!address_exact || (address && address % km_atomic_##suffix##_align())) { napi_throw_range_error(env, NULL, "Invalid owned atomic address"); return NULL; } \
    km_atomic_##suffix##_free((km_atomic_##suffix##_t*)(uintptr_t)address); RETURN_VOID(); \
} \
static napi_value suffix##Size(napi_env env, napi_callback_info info) { (void)info; RETURN_BITS(km_atomic_##suffix##_size()); } \
static napi_value suffix##Align(napi_env env, napi_callback_info info) { (void)info; RETURN_BITS(km_atomic_##suffix##_align()); } \
static napi_value suffix##Init(napi_env env, napi_callback_info info) { ARGS(2); CELL(suffix); BITS(1, value); km_atomic_##suffix##_init(cell, (ctype)(uintptr_t)value); RETURN_VOID(); } \
static napi_value suffix##Load(napi_env env, napi_callback_info info) { ARGS(2); CELL(suffix); ORDER(1, order, 1); RETURN_BITS((uintptr_t)km_atomic_##suffix##_load(cell, order)); } \
static napi_value suffix##Store(napi_env env, napi_callback_info info) { ARGS(3); CELL(suffix); BITS(1, value); ORDER(2, order, 2); km_atomic_##suffix##_store(cell, (ctype)(uintptr_t)value, order); RETURN_VOID(); } \
static napi_value suffix##Swap(napi_env env, napi_callback_info info) { ARGS(3); CELL(suffix); BITS(1, value); ORDER(2, order, 0); RETURN_BITS((uintptr_t)km_atomic_##suffix##_swap(cell, (ctype)(uintptr_t)value, order)); } \
static napi_value suffix##CompareExchange(napi_env env, napi_callback_info info) { \
    ARGS(6); CELL(suffix); BITS(1, expected); BITS(2, desired); ORDER(3, success, 0); ORDER(4, failure, 3); bool weak; CHECK(napi_get_value_bool(env, args[5], &weak)); \
    ctype previous; bool stored = weak ? km_atomic_##suffix##_compare_exchange_weak(cell, (ctype)(uintptr_t)expected, (ctype)(uintptr_t)desired, success, failure, &previous) : km_atomic_##suffix##_compare_exchange(cell, (ctype)(uintptr_t)expected, (ctype)(uintptr_t)desired, success, failure, &previous); \
    napi_value result, value, ok; CHECK(napi_create_array_with_length(env, 2, &result)); CHECK(napi_create_bigint_uint64(env, (uint64_t)(uintptr_t)previous, &value)); CHECK(napi_get_boolean(env, stored, &ok)); CHECK(napi_set_element(env, result, 0, value)); CHECK(napi_set_element(env, result, 1, ok)); return result; \
}
#define FETCH(suffix, ctype, op, name) \
static napi_value suffix##Fetch##name(napi_env env, napi_callback_info info) { ARGS(3); CELL(suffix); BITS(1, value); ORDER(2, order, 0); RETURN_BITS((uintptr_t)km_atomic_##suffix##_fetch_##op(cell, (ctype)value, order)); }
#define INTEGER(suffix, ctype, maxop, minop) \
CORE(suffix, ctype) \
FETCH(suffix, ctype, add, Add) FETCH(suffix, ctype, sub, Sub) \
FETCH(suffix, ctype, and, And) FETCH(suffix, ctype, or, Or) \
FETCH(suffix, ctype, xor, Xor) FETCH(suffix, ctype, nand, Nand) \
FETCH(suffix, ctype, maxop, Max) FETCH(suffix, ctype, minop, Min)
INTEGER(i8, int8_t, max, min)
INTEGER(u8, uint8_t, umax, umin)
INTEGER(i16, int16_t, max, min)
INTEGER(u16, uint16_t, umax, umin)
INTEGER(i32, int32_t, max, min)
INTEGER(u32, uint32_t, umax, umin)
INTEGER(i64, int64_t, max, min)
INTEGER(u64, uint64_t, umax, umin)
INTEGER(isize, intptr_t, max, min)
INTEGER(usize, uintptr_t, umax, umin)
/* bool is a typedef here so nested macros preserve the ABI suffix. */
CORE(bool, bool)
FETCH(bool, bool, and, And) FETCH(bool, bool, or, Or)
FETCH(bool, bool, xor, Xor) FETCH(bool, bool, nand, Nand)
CORE(ptr, void*)
FETCH(ptr, uintptr_t, byte_add, ByteAdd) FETCH(ptr, uintptr_t, byte_sub, ByteSub)
FETCH(ptr, uintptr_t, and, And) FETCH(ptr, uintptr_t, or, Or) FETCH(ptr, uintptr_t, xor, Xor)
#define ELEMENT(op, name) \
static napi_value ptrFetch##name(napi_env env, napi_callback_info info) { ARGS(4); CELL(ptr); BITS(1, value); BITS(2, size); if (!size_exact) { napi_throw_range_error(env, NULL, "Invalid pointee size"); return NULL; } ORDER(3, order, 0); RETURN_BITS((uintptr_t)km_atomic_ptr_fetch_ptr_##op(cell, (uintptr_t)value, (size_t)size, order)); }
ELEMENT(add, PtrAdd) ELEMENT(sub, PtrSub)

static napi_value raw16Alloc(napi_env env, napi_callback_info info) {
    ARGS(2); BITS(0, low); BITS(1, high); RETURN_BITS((uintptr_t)km_raw16_alloc(low, high));
}
static napi_value raw16Free(napi_env env, napi_callback_info info) {
    ARGS(1); BITS(0, address); km_raw16_free((void*)(uintptr_t)address); RETURN_VOID();
}

static napi_value threadFence(napi_env env, napi_callback_info info) { ARGS(1); ORDER(0, order, 4); km_atomic_thread_fence(order); RETURN_VOID(); }
static napi_value signalFence(napi_env env, napi_callback_info info) { ARGS(1); ORDER(0, order, 4); km_atomic_signal_fence(order); RETURN_VOID(); }
static napi_value spinLoop(napi_env env, napi_callback_info info) { (void)info; km_atomic_spin_loop(); RETURN_VOID(); }

/* 128-bit values use two explicit 64-bit words, preserving all BigInt bits. */
static napi_status read128(napi_env env, napi_value value, km_atomic_128_bits_t* bits) {
    int sign; size_t count = 2; uint64_t words[2] = {0, 0};
    napi_status status = napi_get_value_bigint_words(env, value, &sign, &count, words);
    if (status != napi_ok) return status;
    if (count > 2) return napi_invalid_arg;
    if (sign) { words[0] = ~words[0] + 1; words[1] = ~words[1] + (words[0] == 0); }
    bits->low = words[0]; bits->high = words[1]; return napi_ok;
}
static napi_status write128(napi_env env, km_atomic_128_bits_t bits, napi_value* result) {
    uint64_t words[2] = {bits.low, bits.high};
    return napi_create_bigint_words(env, 0, 2, words, result);
}
#define VALUE128(index, name) km_atomic_128_bits_t name; CHECK(read128(env, args[index], &name));
#define RETURN128(expression) napi_value result; CHECK(write128(env, expression, &result)); return result;
#define WIDE_CELL() BITS(0, address); if (!address_exact || !address || address % km_atomic_wide_align()) { napi_throw_range_error(env, NULL, "Invalid atomic address"); return NULL; } void* cell = (void*)(uintptr_t)address;
static napi_value native128LockFree(napi_env env, napi_callback_info info) { (void)info; napi_value value; CHECK(napi_get_boolean(env, km_atomic_has_128() != 0, &value)); return value; }
static napi_value i128Alloc(napi_env env, napi_callback_info info) { ARGS(1); VALUE128(0, value); void* cell = km_atomic_wide_alloc(1, value); if (!cell) { napi_throw_error(env, NULL, "Atomic allocation failed"); return NULL; } RETURN_BITS((uintptr_t)cell); }
static napi_value i128Free(napi_env env, napi_callback_info info) { ARGS(1); BITS(0, address); if (!address_exact || (address && address % km_atomic_wide_align())) { napi_throw_range_error(env, NULL, "Invalid owned atomic address"); return NULL; } km_atomic_wide_free(1, (void*)(uintptr_t)address); RETURN_VOID(); }
static napi_value i128Size(napi_env env, napi_callback_info info) { (void)info; RETURN_BITS(km_atomic_wide_size()); }
static napi_value i128Align(napi_env env, napi_callback_info info) { (void)info; RETURN_BITS(km_atomic_wide_align()); }
static napi_value i128Init(napi_env env, napi_callback_info info) { ARGS(2); WIDE_CELL(); VALUE128(1, value); km_atomic_wide_store(1, cell, value); RETURN_VOID(); }
static napi_value i128Load(napi_env env, napi_callback_info info) { ARGS(2); WIDE_CELL(); ORDER(1, order, 1); (void)order; RETURN128(km_atomic_wide_load(1, cell)); }
static napi_value i128Store(napi_env env, napi_callback_info info) { ARGS(3); WIDE_CELL(); VALUE128(1, value); ORDER(2, order, 2); (void)order; km_atomic_wide_store(1, cell, value); RETURN_VOID(); }
static napi_value i128Swap(napi_env env, napi_callback_info info) { ARGS(3); WIDE_CELL(); VALUE128(1, value); ORDER(2, order, 0); (void)order; km_atomic_128_bits_t previous = km_atomic_wide_load(1, cell), observed; while (!km_atomic_wide_compare_exchange(1, cell, previous, value, &observed)) previous = observed; RETURN128(previous); }
static napi_value i128CompareExchange(napi_env env, napi_callback_info info) { ARGS(6); WIDE_CELL(); VALUE128(1, expected); VALUE128(2, desired); ORDER(3, success, 0); ORDER(4, failure, 3); bool weak; CHECK(napi_get_value_bool(env, args[5], &weak)); (void)success; (void)failure; (void)weak; km_atomic_128_bits_t previous; bool stored = km_atomic_wide_compare_exchange(1, cell, expected, desired, &previous); napi_value result, value, ok; CHECK(napi_create_array_with_length(env, 2, &result)); CHECK(write128(env, previous, &value)); CHECK(napi_get_boolean(env, stored, &ok)); CHECK(napi_set_element(env, result, 0, value)); CHECK(napi_set_element(env, result, 1, ok)); return result; }
static napi_value i128FetchAdd(napi_env env, napi_callback_info info) { ARGS(3); WIDE_CELL(); VALUE128(1, value); ORDER(2, order, 0); (void)order; RETURN128(km_atomic_wide_fetch(1, cell, 0, value)); }
static napi_value i128FetchSub(napi_env env, napi_callback_info info) { ARGS(3); WIDE_CELL(); VALUE128(1, value); ORDER(2, order, 0); (void)order; RETURN128(km_atomic_wide_fetch(1, cell, 1, value)); }
static napi_value i128FetchAnd(napi_env env, napi_callback_info info) { ARGS(3); WIDE_CELL(); VALUE128(1, value); ORDER(2, order, 0); (void)order; RETURN128(km_atomic_wide_fetch(1, cell, 2, value)); }
static napi_value i128FetchOr(napi_env env, napi_callback_info info) { ARGS(3); WIDE_CELL(); VALUE128(1, value); ORDER(2, order, 0); (void)order; RETURN128(km_atomic_wide_fetch(1, cell, 3, value)); }
static napi_value i128FetchXor(napi_env env, napi_callback_info info) { ARGS(3); WIDE_CELL(); VALUE128(1, value); ORDER(2, order, 0); (void)order; RETURN128(km_atomic_wide_fetch(1, cell, 4, value)); }
static napi_value i128FetchNand(napi_env env, napi_callback_info info) { ARGS(3); WIDE_CELL(); VALUE128(1, value); ORDER(2, order, 0); (void)order; RETURN128(km_atomic_wide_fetch(1, cell, 5, value)); }
static napi_value i128FetchMax(napi_env env, napi_callback_info info) { ARGS(3); WIDE_CELL(); VALUE128(1, value); ORDER(2, order, 0); (void)order; RETURN128(km_atomic_wide_fetch(1, cell, 6, value)); }
static napi_value i128FetchMin(napi_env env, napi_callback_info info) { ARGS(3); WIDE_CELL(); VALUE128(1, value); ORDER(2, order, 0); (void)order; RETURN128(km_atomic_wide_fetch(1, cell, 7, value)); }
static napi_value u128Alloc(napi_env env, napi_callback_info info) { ARGS(1); VALUE128(0, value); void* cell = km_atomic_wide_alloc(0, value); if (!cell) { napi_throw_error(env, NULL, "Atomic allocation failed"); return NULL; } RETURN_BITS((uintptr_t)cell); }
static napi_value u128Free(napi_env env, napi_callback_info info) { ARGS(1); BITS(0, address); if (!address_exact || (address && address % km_atomic_wide_align())) { napi_throw_range_error(env, NULL, "Invalid owned atomic address"); return NULL; } km_atomic_wide_free(0, (void*)(uintptr_t)address); RETURN_VOID(); }
static napi_value u128Size(napi_env env, napi_callback_info info) { (void)info; RETURN_BITS(km_atomic_wide_size()); }
static napi_value u128Align(napi_env env, napi_callback_info info) { (void)info; RETURN_BITS(km_atomic_wide_align()); }
static napi_value u128Init(napi_env env, napi_callback_info info) { ARGS(2); WIDE_CELL(); VALUE128(1, value); km_atomic_wide_store(0, cell, value); RETURN_VOID(); }
static napi_value u128Load(napi_env env, napi_callback_info info) { ARGS(2); WIDE_CELL(); ORDER(1, order, 1); (void)order; RETURN128(km_atomic_wide_load(0, cell)); }
static napi_value u128Store(napi_env env, napi_callback_info info) { ARGS(3); WIDE_CELL(); VALUE128(1, value); ORDER(2, order, 2); (void)order; km_atomic_wide_store(0, cell, value); RETURN_VOID(); }
static napi_value u128Swap(napi_env env, napi_callback_info info) { ARGS(3); WIDE_CELL(); VALUE128(1, value); ORDER(2, order, 0); (void)order; km_atomic_128_bits_t previous = km_atomic_wide_load(0, cell), observed; while (!km_atomic_wide_compare_exchange(0, cell, previous, value, &observed)) previous = observed; RETURN128(previous); }
static napi_value u128CompareExchange(napi_env env, napi_callback_info info) { ARGS(6); WIDE_CELL(); VALUE128(1, expected); VALUE128(2, desired); ORDER(3, success, 0); ORDER(4, failure, 3); bool weak; CHECK(napi_get_value_bool(env, args[5], &weak)); (void)success; (void)failure; (void)weak; km_atomic_128_bits_t previous; bool stored = km_atomic_wide_compare_exchange(0, cell, expected, desired, &previous); napi_value result, value, ok; CHECK(napi_create_array_with_length(env, 2, &result)); CHECK(write128(env, previous, &value)); CHECK(napi_get_boolean(env, stored, &ok)); CHECK(napi_set_element(env, result, 0, value)); CHECK(napi_set_element(env, result, 1, ok)); return result; }
static napi_value u128FetchAdd(napi_env env, napi_callback_info info) { ARGS(3); WIDE_CELL(); VALUE128(1, value); ORDER(2, order, 0); (void)order; RETURN128(km_atomic_wide_fetch(0, cell, 0, value)); }
static napi_value u128FetchSub(napi_env env, napi_callback_info info) { ARGS(3); WIDE_CELL(); VALUE128(1, value); ORDER(2, order, 0); (void)order; RETURN128(km_atomic_wide_fetch(0, cell, 1, value)); }
static napi_value u128FetchAnd(napi_env env, napi_callback_info info) { ARGS(3); WIDE_CELL(); VALUE128(1, value); ORDER(2, order, 0); (void)order; RETURN128(km_atomic_wide_fetch(0, cell, 2, value)); }
static napi_value u128FetchOr(napi_env env, napi_callback_info info) { ARGS(3); WIDE_CELL(); VALUE128(1, value); ORDER(2, order, 0); (void)order; RETURN128(km_atomic_wide_fetch(0, cell, 3, value)); }
static napi_value u128FetchXor(napi_env env, napi_callback_info info) { ARGS(3); WIDE_CELL(); VALUE128(1, value); ORDER(2, order, 0); (void)order; RETURN128(km_atomic_wide_fetch(0, cell, 4, value)); }
static napi_value u128FetchNand(napi_env env, napi_callback_info info) { ARGS(3); WIDE_CELL(); VALUE128(1, value); ORDER(2, order, 0); (void)order; RETURN128(km_atomic_wide_fetch(0, cell, 5, value)); }
static napi_value u128FetchMax(napi_env env, napi_callback_info info) { ARGS(3); WIDE_CELL(); VALUE128(1, value); ORDER(2, order, 0); (void)order; RETURN128(km_atomic_wide_fetch(0, cell, 6, value)); }
static napi_value u128FetchMin(napi_env env, napi_callback_info info) { ARGS(3); WIDE_CELL(); VALUE128(1, value); ORDER(2, order, 0); (void)order; RETURN128(km_atomic_wide_fetch(0, cell, 7, value)); }

#define EXPORT(name) { #name, NULL, name, NULL, NULL, NULL, napi_default, NULL }
#define EXPORT_CORE(suffix) EXPORT(suffix##Alloc), EXPORT(suffix##Free), EXPORT(suffix##Size), EXPORT(suffix##Align), EXPORT(suffix##Init), EXPORT(suffix##Load), EXPORT(suffix##Store), EXPORT(suffix##Swap), EXPORT(suffix##CompareExchange)
#define EXPORT_FETCH(suffix, name) EXPORT(suffix##Fetch##name)
#define EXPORT_INTEGER(suffix) EXPORT_CORE(suffix), EXPORT_FETCH(suffix, Add), EXPORT_FETCH(suffix, Sub), EXPORT_FETCH(suffix, And), EXPORT_FETCH(suffix, Or), EXPORT_FETCH(suffix, Xor), EXPORT_FETCH(suffix, Nand), EXPORT_FETCH(suffix, Max), EXPORT_FETCH(suffix, Min)
static napi_value initialize(napi_env env, napi_value exports) {
    napi_property_descriptor properties[] = {
        EXPORT_INTEGER(i8), EXPORT_INTEGER(u8), EXPORT_INTEGER(i16), EXPORT_INTEGER(u16),
        EXPORT_INTEGER(i32), EXPORT_INTEGER(u32), EXPORT_INTEGER(i64), EXPORT_INTEGER(u64),
        EXPORT_INTEGER(isize), EXPORT_INTEGER(usize), EXPORT_CORE(bool),
        EXPORT_INTEGER(i128), EXPORT_INTEGER(u128),
        EXPORT_FETCH(bool, And), EXPORT_FETCH(bool, Or), EXPORT_FETCH(bool, Xor), EXPORT_FETCH(bool, Nand),
        EXPORT_CORE(ptr), EXPORT_FETCH(ptr, ByteAdd), EXPORT_FETCH(ptr, ByteSub), EXPORT_FETCH(ptr, PtrAdd), EXPORT_FETCH(ptr, PtrSub),
        EXPORT_FETCH(ptr, And), EXPORT_FETCH(ptr, Or), EXPORT_FETCH(ptr, Xor),
        EXPORT(native128LockFree), EXPORT(raw16Alloc), EXPORT(raw16Free), EXPORT(threadFence), EXPORT(signalFence), EXPORT(spinLoop)
    };
    CHECK(napi_define_properties(env, exports, sizeof(properties) / sizeof(properties[0]), properties));
    return exports;
}
NAPI_MODULE(NODE_GYP_MODULE_NAME, initialize)
