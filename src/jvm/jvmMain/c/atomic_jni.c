#include <jni.h>
#include <stdatomic.h>

JNIEXPORT void JNICALL
Java_io_github_kotlinmania_threadlocal_atomics_AtomicFenceJni_fence(
    JNIEnv* env, jclass clazz, jint order) {
    (void)env;
    (void)clazz;
    switch (order) {
        case 2: atomic_thread_fence(memory_order_acquire); break;
        case 3: atomic_thread_fence(memory_order_release); break;
        case 4: atomic_thread_fence(memory_order_acq_rel); break;
        case 5: atomic_thread_fence(memory_order_seq_cst); break;
        default: break; /* Relaxed is rejected before reaching JNI. */
    }
}

JNIEXPORT void JNICALL
Java_io_github_kotlinmania_threadlocal_atomics_AtomicFenceJni_spinLoop(
    JNIEnv* env, jclass clazz) {
    (void)env;
    (void)clazz;
#if defined(__aarch64__)
    __asm__ __volatile__("yield");
#elif defined(__x86_64__)
    __asm__ __volatile__("pause");
#endif
}

/* JNI and Native execute the same C11 implementation, not duplicated atomic
 * algorithms. The JNI build compiles this translation unit as its payload. */
#include "../../../native/interop/cinterop/atomic_wrapper.c"

#define KM_JNI_CELL(suffix, address) \
    ((volatile km_atomic_##suffix##_t*)(uintptr_t)(address))

/* Paste the suffix here, before stdbool can expand bool to _Bool. */
#define KM_JNI_MEMORY(suffix, ctype, jtype)                                    \
    JNIEXPORT jlong JNICALL                                                   \
    Java_io_github_kotlinmania_threadlocal_atomics_AtomicMemoryJni_##suffix##Alloc( \
        JNIEnv* env, jclass clazz, jtype value) {                              \
        (void)env; (void)clazz;                                                \
        return (jlong)(uintptr_t)km_atomic_##suffix##_alloc((ctype)value);       \
    }                                                                         \
    JNIEXPORT void JNICALL                                                    \
    Java_io_github_kotlinmania_threadlocal_atomics_AtomicMemoryJni_##suffix##Free( \
        JNIEnv* env, jclass clazz, jlong address) {                            \
        (void)env; (void)clazz;                                                \
        km_atomic_##suffix##_free((km_atomic_##suffix##_t*)(uintptr_t)address); \
    }                                                                         \
    JNIEXPORT jlong JNICALL                                                   \
    Java_io_github_kotlinmania_threadlocal_atomics_AtomicMemoryJni_##suffix##Size( \
        JNIEnv* env, jclass clazz) {                                           \
        (void)env; (void)clazz; return (jlong)km_atomic_##suffix##_size();        \
    }                                                                         \
    JNIEXPORT jlong JNICALL                                                   \
    Java_io_github_kotlinmania_threadlocal_atomics_AtomicMemoryJni_##suffix##Align( \
        JNIEnv* env, jclass clazz) {                                           \
        (void)env; (void)clazz; return (jlong)km_atomic_##suffix##_align();       \
    }                                                                         \
    JNIEXPORT void JNICALL                                                    \
    Java_io_github_kotlinmania_threadlocal_atomics_AtomicMemoryJni_##suffix##Init( \
        JNIEnv* env, jclass clazz, jlong address, jtype value) {                 \
        (void)env; (void)clazz;                                                \
        km_atomic_##suffix##_init(((volatile km_atomic_##suffix##_t*)(uintptr_t)(address)), (ctype)value);  \
    }                                                                         \
    JNIEXPORT jtype JNICALL                                                   \
    Java_io_github_kotlinmania_threadlocal_atomics_AtomicMemoryJni_##suffix##Load( \
        JNIEnv* env, jclass clazz, jlong address, jint order, jobject owner) {                 \
        (void)env; (void)clazz; (void)owner;                                                \
        return (jtype)km_atomic_##suffix##_load(((volatile km_atomic_##suffix##_t*)(uintptr_t)(address)), order); \
    }                                                                         \
    JNIEXPORT void JNICALL                                                    \
    Java_io_github_kotlinmania_threadlocal_atomics_AtomicMemoryJni_##suffix##Store( \
        JNIEnv* env, jclass clazz, jlong address, jtype value, jint order, jobject owner) {     \
        (void)env; (void)clazz; (void)owner;                                                \
        km_atomic_##suffix##_store(((volatile km_atomic_##suffix##_t*)(uintptr_t)(address)), (ctype)value, order); \
    }                                                                         \
    JNIEXPORT jtype JNICALL                                                   \
    Java_io_github_kotlinmania_threadlocal_atomics_AtomicMemoryJni_##suffix##Swap( \
        JNIEnv* env, jclass clazz, jlong address, jtype value, jint order) {     \
        (void)env; (void)clazz;                                                \
        return (jtype)km_atomic_##suffix##_swap(((volatile km_atomic_##suffix##_t*)(uintptr_t)(address)), (ctype)value, order); \
    }                                                                         \
    JNIEXPORT jlongArray JNICALL                                              \
    Java_io_github_kotlinmania_threadlocal_atomics_AtomicMemoryJni_##suffix##CompareExchange( \
        JNIEnv* env, jclass clazz, jlong address, jtype expected, jtype desired, \
        jint success, jint failure, jboolean weak, jobject owner) {                           \
        (void)clazz; (void)owner;                                                          \
        ctype previous;                                                       \
        bool stored = weak                                                    \
            ? km_atomic_##suffix##_compare_exchange_weak(((volatile km_atomic_##suffix##_t*)(uintptr_t)(address)), (ctype)expected, (ctype)desired, success, failure, &previous) \
            : km_atomic_##suffix##_compare_exchange(((volatile km_atomic_##suffix##_t*)(uintptr_t)(address)), (ctype)expected, (ctype)desired, success, failure, &previous); \
        jlong values[2] = { (jlong)previous, stored ? 1 : 0 };                   \
        jlongArray result = (*env)->NewLongArray(env, 2);                       \
        if (result != NULL) (*env)->SetLongArrayRegion(env, result, 0, 2, values); \
        return result;                                                        \
    }

#define KM_JNI_FETCH(suffix, ctype, jtype, op, name)                           \
    JNIEXPORT jtype JNICALL                                                   \
    Java_io_github_kotlinmania_threadlocal_atomics_AtomicMemoryJni_##suffix##Fetch##name( \
        JNIEnv* env, jclass clazz, jlong address, jtype value, jint order) {     \
        (void)env; (void)clazz;                                                \
        return (jtype)km_atomic_##suffix##_fetch_##op(((volatile km_atomic_##suffix##_t*)(uintptr_t)(address)), (ctype)value, order); \
    }

#define KM_JNI_INTEGER(suffix, ctype, jtype, maxop, minop)                     \
    KM_JNI_MEMORY(suffix, ctype, jtype)                                        \
    KM_JNI_FETCH(suffix, ctype, jtype, add, Add)                                \
    KM_JNI_FETCH(suffix, ctype, jtype, sub, Sub)                                \
    KM_JNI_FETCH(suffix, ctype, jtype, and, And)                                \
    KM_JNI_FETCH(suffix, ctype, jtype, or, Or)                                  \
    KM_JNI_FETCH(suffix, ctype, jtype, xor, Xor)                                \
    KM_JNI_FETCH(suffix, ctype, jtype, nand, Nand)                              \
    KM_JNI_FETCH(suffix, ctype, jtype, maxop, Max)                              \
    KM_JNI_FETCH(suffix, ctype, jtype, minop, Min)

KM_JNI_INTEGER(i8, int8_t, jbyte, max, min)
KM_JNI_INTEGER(u8, uint8_t, jbyte, umax, umin)
KM_JNI_INTEGER(i16, int16_t, jshort, max, min)
KM_JNI_INTEGER(u16, uint16_t, jshort, umax, umin)
KM_JNI_INTEGER(i32, int32_t, jint, max, min)
KM_JNI_INTEGER(u32, uint32_t, jint, umax, umin)
KM_JNI_INTEGER(i64, int64_t, jlong, max, min)
KM_JNI_INTEGER(u64, uint64_t, jlong, umax, umin)
KM_JNI_INTEGER(isize, intptr_t, jlong, max, min)
KM_JNI_INTEGER(usize, uintptr_t, jlong, umax, umin)
KM_JNI_MEMORY(bool, bool, jboolean)
KM_JNI_FETCH(bool, bool, jboolean, and, And)
KM_JNI_FETCH(bool, bool, jboolean, or, Or)
KM_JNI_FETCH(bool, bool, jboolean, xor, Xor)
KM_JNI_FETCH(bool, bool, jboolean, nand, Nand)

JNIEXPORT jlong JNICALL
Java_io_github_kotlinmania_threadlocal_atomics_AtomicMemoryJni_ptrSize(JNIEnv* env, jclass clazz) {
    (void)env; (void)clazz; return (jlong)km_atomic_ptr_size();
}
JNIEXPORT jlong JNICALL
Java_io_github_kotlinmania_threadlocal_atomics_AtomicMemoryJni_ptrAlign(JNIEnv* env, jclass clazz) {
    (void)env; (void)clazz; return (jlong)km_atomic_ptr_align();
}
JNIEXPORT void JNICALL
Java_io_github_kotlinmania_threadlocal_atomics_AtomicMemoryJni_ptrInit(
    JNIEnv* env, jclass clazz, jlong address, jlong value) {
    (void)env; (void)clazz;
    km_atomic_ptr_init(KM_JNI_CELL(ptr, address), (void*)(uintptr_t)value);
}
JNIEXPORT jlong JNICALL
Java_io_github_kotlinmania_threadlocal_atomics_AtomicMemoryJni_ptrLoad(
    JNIEnv* env, jclass clazz, jlong address, jint order, jobject owner) {
    (void)env; (void)clazz; (void)owner;
    return (jlong)(uintptr_t)km_atomic_ptr_load(KM_JNI_CELL(ptr, address), order);
}
JNIEXPORT void JNICALL
Java_io_github_kotlinmania_threadlocal_atomics_AtomicMemoryJni_ptrStore(
    JNIEnv* env, jclass clazz, jlong address, jlong value, jint order, jobject owner) {
    (void)env; (void)clazz; (void)owner;
    km_atomic_ptr_store(KM_JNI_CELL(ptr, address), (void*)(uintptr_t)value, order);
}
JNIEXPORT jlong JNICALL
Java_io_github_kotlinmania_threadlocal_atomics_AtomicMemoryJni_ptrSwap(
    JNIEnv* env, jclass clazz, jlong address, jlong value, jint order) {
    (void)env; (void)clazz;
    return (jlong)(uintptr_t)km_atomic_ptr_swap(KM_JNI_CELL(ptr, address), (void*)(uintptr_t)value, order);
}
JNIEXPORT jlongArray JNICALL
Java_io_github_kotlinmania_threadlocal_atomics_AtomicMemoryJni_ptrCompareExchange(
    JNIEnv* env, jclass clazz, jlong address, jlong expected, jlong desired,
    jint success, jint failure, jboolean weak, jobject owner) {
    (void)clazz; (void)owner;
    void* previous;
    bool stored = weak
        ? km_atomic_ptr_compare_exchange_weak(KM_JNI_CELL(ptr, address), (void*)(uintptr_t)expected, (void*)(uintptr_t)desired, success, failure, &previous)
        : km_atomic_ptr_compare_exchange(KM_JNI_CELL(ptr, address), (void*)(uintptr_t)expected, (void*)(uintptr_t)desired, success, failure, &previous);
    jlong values[2] = { (jlong)(uintptr_t)previous, stored ? 1 : 0 };
    jlongArray result = (*env)->NewLongArray(env, 2);
    if (result != NULL) (*env)->SetLongArrayRegion(env, result, 0, 2, values);
    return result;
}

#define KM_JNI_PTR_FETCH(op, name)                                            \
    JNIEXPORT jlong JNICALL                                                   \
    Java_io_github_kotlinmania_threadlocal_atomics_AtomicMemoryJni_ptrFetch##name( \
        JNIEnv* env, jclass clazz, jlong address, jlong operand, jint order) {   \
        (void)env; (void)clazz;                                                \
        return (jlong)(uintptr_t)km_atomic_ptr_fetch_##op(                      \
            KM_JNI_CELL(ptr, address), (uintptr_t)operand, order);              \
    }
KM_JNI_PTR_FETCH(byte_add, ByteAdd)
KM_JNI_PTR_FETCH(byte_sub, ByteSub)
KM_JNI_PTR_FETCH(and, And)
KM_JNI_PTR_FETCH(or, Or)
KM_JNI_PTR_FETCH(xor, Xor)

#define KM_JNI_PTR_ELEMENT_FETCH(op, name)                                    \
    JNIEXPORT jlong JNICALL                                                   \
    Java_io_github_kotlinmania_threadlocal_atomics_AtomicMemoryJni_ptrFetch##name( \
        JNIEnv* env, jclass clazz, jlong address, jlong operand, jlong element_size, jint order) { \
        (void)env; (void)clazz;                                                \
        return (jlong)(uintptr_t)km_atomic_ptr_fetch_ptr_##op(                  \
            KM_JNI_CELL(ptr, address), (uintptr_t)operand, (size_t)element_size, order); \
    }
KM_JNI_PTR_ELEMENT_FETCH(add, PtrAdd)
KM_JNI_PTR_ELEMENT_FETCH(sub, PtrSub)

JNIEXPORT jlong JNICALL
Java_io_github_kotlinmania_threadlocal_atomics_AtomicMemoryJni_ptrAlloc(
    JNIEnv* env, jclass clazz, jlong value) {
    (void)env; (void)clazz;
    return (jlong)(uintptr_t)km_atomic_ptr_alloc((void*)(uintptr_t)value);
}
JNIEXPORT void JNICALL
Java_io_github_kotlinmania_threadlocal_atomics_AtomicMemoryJni_ptrFree(
    JNIEnv* env, jclass clazz, jlong address) {
    (void)env; (void)clazz;
    km_atomic_ptr_free((km_atomic_ptr_t*)(uintptr_t)address);
}

#if defined(__SIZEOF_INT128__) && defined(__GCC_HAVE_SYNC_COMPARE_AND_SWAP_16)
static jlongArray km_jni_128_result(JNIEnv* env, km_atomic_128_bits_t bits, bool compare, bool stored) {
    jlong values[3] = { (jlong)bits.low, (jlong)bits.high, stored ? 1 : 0 };
    jsize length = compare ? 3 : 2;
    jlongArray result = (*env)->NewLongArray(env, length);
    if (result != NULL) (*env)->SetLongArrayRegion(env, result, 0, length, values);
    return result;
}
#define KM_JNI_128_CORE(suffix) \
JNIEXPORT jlong JNICALL Java_io_github_kotlinmania_threadlocal_atomics_AtomicMemoryJni_##suffix##Alloc(JNIEnv* env, jclass clazz, jlong low, jlong high) { \
    (void)env; (void)clazz; km_atomic_128_bits_t value = { (uint64_t)low, (uint64_t)high }; return (jlong)(uintptr_t)km_atomic_##suffix##_alloc_bits(value); \
} \
JNIEXPORT void JNICALL Java_io_github_kotlinmania_threadlocal_atomics_AtomicMemoryJni_##suffix##Free(JNIEnv* env, jclass clazz, jlong address) { \
    (void)env; (void)clazz; km_atomic_##suffix##_free((km_atomic_##suffix##_t*)(uintptr_t)address); \
} \
JNIEXPORT jlong JNICALL Java_io_github_kotlinmania_threadlocal_atomics_AtomicMemoryJni_##suffix##Size(JNIEnv* env, jclass clazz) { (void)env; (void)clazz; return (jlong)km_atomic_##suffix##_size(); } \
JNIEXPORT jlong JNICALL Java_io_github_kotlinmania_threadlocal_atomics_AtomicMemoryJni_##suffix##Align(JNIEnv* env, jclass clazz) { (void)env; (void)clazz; return (jlong)km_atomic_##suffix##_align(); } \
JNIEXPORT void JNICALL Java_io_github_kotlinmania_threadlocal_atomics_AtomicMemoryJni_##suffix##Init(JNIEnv* env, jclass clazz, jlong address, jlong low, jlong high) { \
    (void)env; (void)clazz; km_atomic_128_bits_t value = { (uint64_t)low, (uint64_t)high }; km_atomic_##suffix##_init_bits(KM_JNI_CELL(suffix, address), value); \
} \
JNIEXPORT jlongArray JNICALL Java_io_github_kotlinmania_threadlocal_atomics_AtomicMemoryJni_##suffix##Load(JNIEnv* env, jclass clazz, jlong address, jint order) { \
    (void)clazz; return km_jni_128_result(env, km_atomic_##suffix##_load_bits(KM_JNI_CELL(suffix, address), order), false, false); \
} \
JNIEXPORT void JNICALL Java_io_github_kotlinmania_threadlocal_atomics_AtomicMemoryJni_##suffix##Store(JNIEnv* env, jclass clazz, jlong address, jlong low, jlong high, jint order) { \
    (void)env; (void)clazz; km_atomic_128_bits_t value = { (uint64_t)low, (uint64_t)high }; km_atomic_##suffix##_store_bits(KM_JNI_CELL(suffix, address), value, order); \
} \
JNIEXPORT jlongArray JNICALL Java_io_github_kotlinmania_threadlocal_atomics_AtomicMemoryJni_##suffix##Swap(JNIEnv* env, jclass clazz, jlong address, jlong low, jlong high, jint order) { \
    (void)clazz; km_atomic_128_bits_t value = { (uint64_t)low, (uint64_t)high }; return km_jni_128_result(env, km_atomic_##suffix##_swap_bits(KM_JNI_CELL(suffix, address), value, order), false, false); \
} \
JNIEXPORT jlongArray JNICALL Java_io_github_kotlinmania_threadlocal_atomics_AtomicMemoryJni_##suffix##CompareExchange(JNIEnv* env, jclass clazz, jlong address, jlong expectedLow, jlong expectedHigh, jlong desiredLow, jlong desiredHigh, jint success, jint failure, jboolean weak) { \
    (void)clazz; km_atomic_128_bits_t expected = { (uint64_t)expectedLow, (uint64_t)expectedHigh }; km_atomic_128_bits_t desired = { (uint64_t)desiredLow, (uint64_t)desiredHigh }; km_atomic_128_bits_t previous; \
    bool stored = weak ? km_atomic_##suffix##_compare_exchange_weak_bits(KM_JNI_CELL(suffix, address), expected, desired, success, failure, &previous) : km_atomic_##suffix##_compare_exchange_bits(KM_JNI_CELL(suffix, address), expected, desired, success, failure, &previous); \
    return km_jni_128_result(env, previous, true, stored); \
}
#define KM_JNI_128_FETCH(suffix, op, name) \
JNIEXPORT jlongArray JNICALL Java_io_github_kotlinmania_threadlocal_atomics_AtomicMemoryJni_##suffix##Fetch##name(JNIEnv* env, jclass clazz, jlong address, jlong low, jlong high, jint order) { \
    (void)clazz; km_atomic_128_bits_t value = { (uint64_t)low, (uint64_t)high }; return km_jni_128_result(env, km_atomic_##suffix##_fetch_##op##_bits(KM_JNI_CELL(suffix, address), value, order), false, false); \
}
#define KM_JNI_128_INTEGER(suffix, maxop, minop) \
KM_JNI_128_CORE(suffix) \
KM_JNI_128_FETCH(suffix, add, Add) KM_JNI_128_FETCH(suffix, sub, Sub) \
KM_JNI_128_FETCH(suffix, and, And) KM_JNI_128_FETCH(suffix, or, Or) \
KM_JNI_128_FETCH(suffix, xor, Xor) KM_JNI_128_FETCH(suffix, nand, Nand) \
KM_JNI_128_FETCH(suffix, maxop, Max) KM_JNI_128_FETCH(suffix, minop, Min)
KM_JNI_128_INTEGER(i128, max, min)
KM_JNI_128_INTEGER(u128, umax, umin)
#endif

JNIEXPORT jlong JNICALL
Java_io_github_kotlinmania_threadlocal_ThreadIdJni_current(JNIEnv* env, jclass clazz) {
    (void)clazz;
    const uint64_t id = km_thread_id_get();
    if (id == UINT64_MAX) {
        jclass error = (*env)->FindClass(env, "java/lang/OutOfMemoryError");
        if (error) (*env)->ThrowNew(env, error, "Cannot allocate thread-local ID guard");
    }
    return (jlong)id;
}

static jlongArray km_jni_wide_result(JNIEnv* env, km_atomic_128_bits_t bits, bool stored) {
    jlong data[3] = { (jlong)bits.low, (jlong)bits.high, stored ? 1 : 0 };
    jlongArray result = (*env)->NewLongArray(env, 3);
    if (result) (*env)->SetLongArrayRegion(env, result, 0, 3, data);
    return result;
}
JNIEXPORT jboolean JNICALL Java_io_github_kotlinmania_threadlocal_atomics_AtomicWideJni_supported(JNIEnv* env, jclass cls) { (void)env; (void)cls; return km_atomic_has_128() ? JNI_TRUE : JNI_FALSE; }
JNIEXPORT jlong JNICALL Java_io_github_kotlinmania_threadlocal_atomics_AtomicWideJni_alloc(JNIEnv* env, jclass cls, jboolean sign, jlong low, jlong high) { (void)env; (void)cls; km_atomic_128_bits_t bits = { (uint64_t)low, (uint64_t)high }; return (jlong)(uintptr_t)km_atomic_wide_alloc(sign, bits); }
JNIEXPORT void JNICALL Java_io_github_kotlinmania_threadlocal_atomics_AtomicWideJni_free(JNIEnv* env, jclass cls, jboolean sign, jlong address) { (void)env; (void)cls; km_atomic_wide_free(sign, (void*)(uintptr_t)address); }
JNIEXPORT jlongArray JNICALL Java_io_github_kotlinmania_threadlocal_atomics_AtomicWideJni_load(JNIEnv* env, jclass cls, jboolean sign, jlong address, jobject owner) { (void)cls; (void)owner; return km_jni_wide_result(env, km_atomic_wide_load(sign, (void*)(uintptr_t)address), false); }
JNIEXPORT void JNICALL Java_io_github_kotlinmania_threadlocal_atomics_AtomicWideJni_store(JNIEnv* env, jclass cls, jboolean sign, jlong address, jlong low, jlong high, jobject owner) { (void)env; (void)cls; (void)owner; km_atomic_128_bits_t bits = { (uint64_t)low, (uint64_t)high }; km_atomic_wide_store(sign, (void*)(uintptr_t)address, bits); }
JNIEXPORT jlongArray JNICALL Java_io_github_kotlinmania_threadlocal_atomics_AtomicWideJni_compare(JNIEnv* env, jclass cls, jboolean sign, jlong address, jlong low, jlong high, jlong new_low, jlong new_high, jobject owner) { (void)cls; (void)owner; km_atomic_128_bits_t expected = { (uint64_t)low, (uint64_t)high }, desired = { (uint64_t)new_low, (uint64_t)new_high }, previous; bool stored = km_atomic_wide_compare_exchange(sign, (void*)(uintptr_t)address, expected, desired, &previous); return km_jni_wide_result(env, previous, stored); }
JNIEXPORT jlongArray JNICALL Java_io_github_kotlinmania_threadlocal_atomics_AtomicWideJni_fetch(JNIEnv* env, jclass cls, jboolean sign, jlong address, jint operation, jlong low, jlong high, jobject owner) { (void)cls; (void)owner; km_atomic_128_bits_t bits = { (uint64_t)low, (uint64_t)high }; return km_jni_wide_result(env, km_atomic_wide_fetch(sign, (void*)(uintptr_t)address, operation, bits), false); }

JNIEXPORT jlong JNICALL Java_io_github_kotlinmania_threadlocal_atomics_AtomicWideJni_size(JNIEnv* env, jclass cls) { (void)env; (void)cls; return (jlong)km_atomic_wide_size(); }
JNIEXPORT jlong JNICALL Java_io_github_kotlinmania_threadlocal_atomics_AtomicWideJni_align(JNIEnv* env, jclass cls) { (void)env; (void)cls; return (jlong)km_atomic_wide_align(); }

/* pthread/FLS destructor code must remain loaded while a JVM OS thread owns
 * a guard, including when an application drops its last class-loader reference. */
static jclass km_atomic_library_owner;
JNIEXPORT void JNICALL
Java_io_github_kotlinmania_threadlocal_atomics_AtomicNativeLibrary_pin(JNIEnv* env, jclass owner) {
    if (km_atomic_library_owner == NULL) km_atomic_library_owner = (jclass)(*env)->NewGlobalRef(env, owner);
}

JNIEXPORT jlong JNICALL Java_io_github_kotlinmania_threadlocal_atomics_AtomicMemoryJni_raw16Alloc(JNIEnv* env, jclass clazz, jlong low, jlong high) {
    (void)env; (void)clazz; return (jlong)(uintptr_t)km_raw16_alloc((uint64_t)low, (uint64_t)high);
}
JNIEXPORT void JNICALL Java_io_github_kotlinmania_threadlocal_atomics_AtomicMemoryJni_raw16Free(JNIEnv* env, jclass clazz, jlong address) {
    (void)env; (void)clazz; km_raw16_free((void*)(uintptr_t)address);
}
