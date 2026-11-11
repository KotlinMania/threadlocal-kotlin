#include "atomic_wrapper.h"
#include <stdlib.h>
uintptr_t km_wasm_allocate(int kind, uint64_t initial) {
    switch (kind) {
        case 0: return (uintptr_t)km_atomic_i8_alloc((int8_t)initial);
        case 1: return (uintptr_t)km_atomic_u8_alloc((uint8_t)initial);
        case 2: return (uintptr_t)km_atomic_i16_alloc((int16_t)initial);
        case 3: return (uintptr_t)km_atomic_u16_alloc((uint16_t)initial);
        case 4: return (uintptr_t)km_atomic_i32_alloc((int32_t)initial);
        case 5: return (uintptr_t)km_atomic_u32_alloc((uint32_t)initial);
        case 6: return (uintptr_t)km_atomic_i64_alloc((int64_t)initial);
        case 7: return (uintptr_t)km_atomic_u64_alloc((uint64_t)initial);
        case 8: return (uintptr_t)km_atomic_isize_alloc((intptr_t)initial);
        case 9: return (uintptr_t)km_atomic_usize_alloc((uintptr_t)initial);
        case 10: return (uintptr_t)km_atomic_bool_alloc((bool)initial);
        case 11: return (uintptr_t)km_atomic_ptr_alloc((km_atomic_ptr_value_t)initial);
        default: abort();
    }
}
uint64_t km_wasm_load(int kind, uintptr_t address) {
    switch (kind) {
        case 0: return (uint64_t)km_atomic_i8_load((km_atomic_i8_t*)address, 5);
        case 1: return (uint64_t)km_atomic_u8_load((km_atomic_u8_t*)address, 5);
        case 2: return (uint64_t)km_atomic_i16_load((km_atomic_i16_t*)address, 5);
        case 3: return (uint64_t)km_atomic_u16_load((km_atomic_u16_t*)address, 5);
        case 4: return (uint64_t)km_atomic_i32_load((km_atomic_i32_t*)address, 5);
        case 5: return (uint64_t)km_atomic_u32_load((km_atomic_u32_t*)address, 5);
        case 6: return (uint64_t)km_atomic_i64_load((km_atomic_i64_t*)address, 5);
        case 7: return (uint64_t)km_atomic_u64_load((km_atomic_u64_t*)address, 5);
        case 8: return (uint64_t)km_atomic_isize_load((km_atomic_isize_t*)address, 5);
        case 9: return (uint64_t)km_atomic_usize_load((km_atomic_usize_t*)address, 5);
        case 10: return (uint64_t)km_atomic_bool_load((km_atomic_bool_t*)address, 5);
        case 11: return (uint64_t)km_atomic_ptr_load((km_atomic_ptr_t*)address, 5);
        default: abort();
    }
}
void km_wasm_store(int kind, uintptr_t address, uint64_t value) {
    switch (kind) {
        case 0: km_atomic_i8_store((km_atomic_i8_t*)address, (int8_t)value, 5); return;
        case 1: km_atomic_u8_store((km_atomic_u8_t*)address, (uint8_t)value, 5); return;
        case 2: km_atomic_i16_store((km_atomic_i16_t*)address, (int16_t)value, 5); return;
        case 3: km_atomic_u16_store((km_atomic_u16_t*)address, (uint16_t)value, 5); return;
        case 4: km_atomic_i32_store((km_atomic_i32_t*)address, (int32_t)value, 5); return;
        case 5: km_atomic_u32_store((km_atomic_u32_t*)address, (uint32_t)value, 5); return;
        case 6: km_atomic_i64_store((km_atomic_i64_t*)address, (int64_t)value, 5); return;
        case 7: km_atomic_u64_store((km_atomic_u64_t*)address, (uint64_t)value, 5); return;
        case 8: km_atomic_isize_store((km_atomic_isize_t*)address, (intptr_t)value, 5); return;
        case 9: km_atomic_usize_store((km_atomic_usize_t*)address, (uintptr_t)value, 5); return;
        case 10: km_atomic_bool_store((km_atomic_bool_t*)address, (bool)value, 5); return;
        case 11: km_atomic_ptr_store((km_atomic_ptr_t*)address, (km_atomic_ptr_value_t)value, 5); return;
        default: abort();
    }
}
void km_wasm_release(int kind, uintptr_t address) {
    switch (kind) {
        case 0: km_atomic_i8_free((km_atomic_i8_t*)address); return;
        case 1: km_atomic_u8_free((km_atomic_u8_t*)address); return;
        case 2: km_atomic_i16_free((km_atomic_i16_t*)address); return;
        case 3: km_atomic_u16_free((km_atomic_u16_t*)address); return;
        case 4: km_atomic_i32_free((km_atomic_i32_t*)address); return;
        case 5: km_atomic_u32_free((km_atomic_u32_t*)address); return;
        case 6: km_atomic_i64_free((km_atomic_i64_t*)address); return;
        case 7: km_atomic_u64_free((km_atomic_u64_t*)address); return;
        case 8: km_atomic_isize_free((km_atomic_isize_t*)address); return;
        case 9: km_atomic_usize_free((km_atomic_usize_t*)address); return;
        case 10: km_atomic_bool_free((km_atomic_bool_t*)address); return;
        case 11: km_atomic_ptr_free((km_atomic_ptr_t*)address); return;
        default: abort();
    }
}
uint64_t km_wasm_compare(int kind, uintptr_t address, uint64_t expected, uint64_t desired) {
    switch(kind) {
        case 0: { int8_t previous = (int8_t)expected; km_atomic_i8_compare_exchange((km_atomic_i8_t*)address, previous, (int8_t)desired, 5, 5, &previous); return (uint64_t)previous; }
        case 1: { uint8_t previous = (uint8_t)expected; km_atomic_u8_compare_exchange((km_atomic_u8_t*)address, previous, (uint8_t)desired, 5, 5, &previous); return (uint64_t)previous; }
        case 2: { int16_t previous = (int16_t)expected; km_atomic_i16_compare_exchange((km_atomic_i16_t*)address, previous, (int16_t)desired, 5, 5, &previous); return (uint64_t)previous; }
        case 3: { uint16_t previous = (uint16_t)expected; km_atomic_u16_compare_exchange((km_atomic_u16_t*)address, previous, (uint16_t)desired, 5, 5, &previous); return (uint64_t)previous; }
        case 4: { int32_t previous = (int32_t)expected; km_atomic_i32_compare_exchange((km_atomic_i32_t*)address, previous, (int32_t)desired, 5, 5, &previous); return (uint64_t)previous; }
        case 5: { uint32_t previous = (uint32_t)expected; km_atomic_u32_compare_exchange((km_atomic_u32_t*)address, previous, (uint32_t)desired, 5, 5, &previous); return (uint64_t)previous; }
        case 6: { int64_t previous = (int64_t)expected; km_atomic_i64_compare_exchange((km_atomic_i64_t*)address, previous, (int64_t)desired, 5, 5, &previous); return (uint64_t)previous; }
        case 7: { uint64_t previous = (uint64_t)expected; km_atomic_u64_compare_exchange((km_atomic_u64_t*)address, previous, (uint64_t)desired, 5, 5, &previous); return (uint64_t)previous; }
        case 8: { intptr_t previous = (intptr_t)expected; km_atomic_isize_compare_exchange((km_atomic_isize_t*)address, previous, (intptr_t)desired, 5, 5, &previous); return (uint64_t)previous; }
        case 9: { uintptr_t previous = (uintptr_t)expected; km_atomic_usize_compare_exchange((km_atomic_usize_t*)address, previous, (uintptr_t)desired, 5, 5, &previous); return (uint64_t)previous; }
        case 10: { bool previous = (bool)expected; km_atomic_bool_compare_exchange((km_atomic_bool_t*)address, previous, (bool)desired, 5, 5, &previous); return (uint64_t)previous; }
        case 11: { km_atomic_ptr_value_t previous = (km_atomic_ptr_value_t)expected; km_atomic_ptr_compare_exchange((km_atomic_ptr_t*)address, previous, (km_atomic_ptr_value_t)desired, 5, 5, &previous); return (uint64_t)previous; }
        default: abort();
    }
}
/* Wasm has no CAS16 instruction. This portable ABI explicitly uses a C11
 * shared-memory lock for 128-bit atomicity; it does not claim lock-freedom. */
static atomic_flag wide_lock = ATOMIC_FLAG_INIT;
uintptr_t km_wasm_wide_action(uintptr_t address, int operation, int is_signed,
    uint64_t low, uint64_t high, uint64_t expected_low, uint64_t expected_high) {
    uint64_t* result = malloc(3 * sizeof(uint64_t));
    if (!result) return 0;
    while (atomic_flag_test_and_set_explicit(&wide_lock, memory_order_seq_cst)) {}
    uint64_t* cell = (uint64_t*)address;
    uint64_t old_low = cell[0], old_high = cell[1];
    uint64_t next_low = low, next_high = high;
    bool update = true;
    switch (operation) {
        case 0: update = false; break;
        case 1: break;
        case 2: update = old_low == expected_low && old_high == expected_high; break;
        case 3: next_low = old_low + low; next_high = old_high + high + (next_low < old_low); break;
        case 4: next_low = old_low - low; next_high = old_high - high - (old_low < low); break;
        case 5: next_low = old_low & low; next_high = old_high & high; break;
        case 6: next_low = old_low | low; next_high = old_high | high; break;
        case 7: next_low = old_low ^ low; next_high = old_high ^ high; break;
        case 8: next_low = ~(old_low & low); next_high = ~(old_high & high); break;
        case 9: case 10: {
            int compare = old_high == high ? (old_low > low) - (old_low < low) :
                is_signed ? ((int64_t)old_high > (int64_t)high) - ((int64_t)old_high < (int64_t)high) :
                (old_high > high) - (old_high < high);
            update = operation == 9 ? compare < 0 : compare > 0;
            break;
        }
        default: abort();
    }
    if (update) { cell[0] = next_low; cell[1] = next_high; }
    result[0] = old_low; result[1] = old_high; result[2] = update;
    atomic_flag_clear_explicit(&wide_lock, memory_order_seq_cst);
    return (uintptr_t)result;
}
uint64_t km_wasm_result_word(uintptr_t pointer, int index) { return ((uint64_t*)pointer)[index]; }
void km_wasm_result_free(uintptr_t pointer) { free((void*)pointer); }
size_t km_wasm_size(int kind) {
    switch (kind) {
        case 0: return km_atomic_i8_size();
        case 1: return km_atomic_u8_size();
        case 2: return km_atomic_i16_size();
        case 3: return km_atomic_u16_size();
        case 4: return km_atomic_i32_size();
        case 5: return km_atomic_u32_size();
        case 6: return km_atomic_i64_size();
        case 7: return km_atomic_u64_size();
        case 8: return km_atomic_isize_size();
        case 9: return km_atomic_usize_size();
        case 10: return km_atomic_bool_size();
        case 11: return km_atomic_ptr_size();
        default: abort();
    }
}
size_t km_wasm_align(int kind) {
    switch (kind) {
        case 0: return km_atomic_i8_align();
        case 1: return km_atomic_u8_align();
        case 2: return km_atomic_i16_align();
        case 3: return km_atomic_u16_align();
        case 4: return km_atomic_i32_align();
        case 5: return km_atomic_u32_align();
        case 6: return km_atomic_i64_align();
        case 7: return km_atomic_u64_align();
        case 8: return km_atomic_isize_align();
        case 9: return km_atomic_usize_align();
        case 10: return km_atomic_bool_align();
        case 11: return km_atomic_ptr_align();
        default: abort();
    }
}
