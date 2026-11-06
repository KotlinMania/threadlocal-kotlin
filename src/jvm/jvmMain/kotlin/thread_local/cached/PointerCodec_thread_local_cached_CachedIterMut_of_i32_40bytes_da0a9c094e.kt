package thread_local.cached

import org.rustlang.runtime.MemoryBytes
 import org.rustlang.runtime.RustCopy
 

class PointerCodec_thread_local_cached_CachedIterMut_of_i32_40bytes_da0a9c094e : RustCopy {
    @Override override fun rustCopy(): Object {
        return thread_local.cached.PointerCodec_thread_local_cached_CachedIterMut_of_i32_40bytes_da0a9c094e()
    }
    
    companion object {
        fun decode(var0: kotlin.ByteArray?): thread_local.cached.CachedIterMut_i32 {
            val var10000: Array<Object?> = kotlin.arrayOfNulls<Object>(40)
            var var1: kotlin.Long = MemoryBytes.read(var0, 0, 8)
            val var3: String = "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc"
            val var4: String = "@raw-pointer\n512\nthread_local/ThreadLocal_i32\nthread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc"
            val var14: org.rustlang.runtime.Pointer? = org.rustlang.runtime.Pointer.fromEncodedAddress(var1, 512L, var3, var4)
            var1 = MemoryBytes.read(var0, 8, 8)
            val var5: kotlin.Long = MemoryBytes.read(var0, 16, 8)
            val var7: kotlin.Long = MemoryBytes.read(var0, 24, 8)
            val var9: kotlin.Long = MemoryBytes.read(var0, 32, 8)
            val var11: thread_local.RawIter = thread_local.RawIter(var1, var5, var7, var9)
            val var12: thread_local.IterMut_i32 = thread_local.IterMut_i32(var14, var11)
            return thread_local.cached.CachedIterMut_i32(var12)
        }
        
        fun encode(var0: thread_local.cached.CachedIterMut_i32): kotlin.ByteArray {
            val var1: kotlin.ByteArray = kotlin.ByteArray(40)
            val var10000: Array<Object?> = kotlin.arrayOfNulls<Object>(40)
            val var7: thread_local.IterMut_i32 = var0.inner
            val var2: org.rustlang.runtime.Pointer? = org.rustlang.runtime.Pointer.materializeRelative(var7.thread_local, var7.`thread_local$rcj$elementOffset`, var7.`thread_local$rcj$byteOffset`)
            val var3: String = "@raw-pointer\n512\nthread_local/ThreadLocal_i32\nthread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc"
            val var4: kotlin.ByteArray = var1
            var var5: kotlin.Long = org.rustlang.runtime.Pointer.encodedAddress(var2, var4, 0, 8, var3)
            MemoryBytes.write(var1, 0, 8, var5)
            val var8: thread_local.RawIter = var7.raw
            var5 = var8.yielded
            MemoryBytes.write(var1, 8, 8, var5)
            var5 = var8.bucket
            MemoryBytes.write(var1, 16, 8, var5)
            var5 = var8.bucket_size
            MemoryBytes.write(var1, 24, 8, var5)
            var5 = var8.index
            MemoryBytes.write(var1, 32, 8, var5)
            return var1
        }
        
        fun `bind$relative`(var0: org.rustlang.runtime.Pointer, var1: kotlin.Long, var3: kotlin.Long, var5: thread_local.cached.CachedIterMut_i32) {
            var var0: org.rustlang.runtime.Pointer = var0
            var0 = org.rustlang.runtime.Pointer.materializeRelative(var0, var1, var3)
            val var9: thread_local.IterMut_i32? = var5.inner
            var0 = var0
            val var6: String = "thread_local/PointerCodec_thread_local_IterMut_of_i32_40bytes_8373888953"
            val var10: thread_local.IterMut_i32? = var9
            var0.bindNestedMemoryView(var10, 0L, 40L, var6)
        }
        
        fun bind(var0: org.rustlang.runtime.Pointer, var1: thread_local.cached.CachedIterMut_i32) {
            thread_local.cached.PointerCodec_thread_local_cached_CachedIterMut_of_i32_40bytes_da0a9c094e.Companion.`bind$relative`(var0, 0L, 0L, var1)
        }
    }}
