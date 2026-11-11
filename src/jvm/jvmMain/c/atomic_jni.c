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
