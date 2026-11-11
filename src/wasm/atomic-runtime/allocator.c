/* Freestanding allocator for the C11 atomic module's actual linear memory.
 * All allocator metadata and the lock live in shared memory, not host handles. */
#include <stddef.h>
#include <stdint.h>
#include <stdatomic.h>
#include <stdlib.h>
extern unsigned char __heap_base;
typedef struct block { size_t size; struct block* next; } block;
static block* free_blocks;
static uintptr_t heap_end;
static atomic_flag allocator_lock = ATOMIC_FLAG_INIT;
static void acquire(void) { while (atomic_flag_test_and_set_explicit(&allocator_lock, memory_order_acquire)) {} }
static void release(void) { atomic_flag_clear_explicit(&allocator_lock, memory_order_release); }
void* malloc(size_t size) {
    if (size > SIZE_MAX - sizeof(block) - 7) return NULL;
    size = (size + 7) & ~(size_t)7;
    if (!size) size = 8;
    acquire();
    block** link = &free_blocks;
    while (*link) {
        block* candidate = *link;
        if (candidate->size >= size) {
            *link = candidate->next;
            release();
            return candidate + 1;
        }
        link = &candidate->next;
    }
    if (!heap_end) heap_end = ((uintptr_t)&__heap_base + 7) & ~(uintptr_t)7;
    size_t total = sizeof(block) + size;
    if (heap_end > SIZE_MAX - total) { release(); return NULL; }
    uintptr_t end = heap_end + total;
    size_t pages = __builtin_wasm_memory_size(0);
    size_t needed = end / 65536 + (end % 65536 != 0);
    if (needed > pages && __builtin_wasm_memory_grow(0, needed - pages) == (size_t)-1) {
        release(); return NULL;
    }
    block* result = (block*)heap_end;
    result->size = size;
    result->next = NULL;
    heap_end = end;
    release();
    return result + 1;
}
void free(void* pointer) {
    if (!pointer) return;
    block* released = (block*)pointer - 1;
    acquire();
    /* Address ordering allows adjacent free blocks to coalesce. */
    block** link = &free_blocks;
    while (*link && (uintptr_t)*link < (uintptr_t)released) link = &(*link)->next;
    released->next = *link;
    *link = released;
    for (block* current = free_blocks; current && current->next;) {
        if ((uintptr_t)(current + 1) + current->size == (uintptr_t)current->next) {
            current->size += sizeof(block) + current->next->size;
            current->next = current->next->next;
        } else current = current->next;
    }
    release();
}
void* realloc(void* pointer, size_t size) {
    if (!pointer) return malloc(size);
    if (!size) { free(pointer); return NULL; }
    size_t old_size = ((block*)pointer - 1)->size;
    if (size <= old_size) return pointer;
    void* replacement = malloc(size);
    if (!replacement) return NULL;
    for (size_t i = 0; i < old_size; ++i) ((unsigned char*)replacement)[i] = ((unsigned char*)pointer)[i];
    free(pointer);
    return replacement;
}
_Noreturn void abort(void) { __builtin_trap(); }
