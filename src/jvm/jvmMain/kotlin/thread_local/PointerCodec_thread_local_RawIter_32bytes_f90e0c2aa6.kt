package thread_local

import org.rustlang.runtime.MemoryBytes
 import org.rustlang.runtime.RustCopy
 

class PointerCodec_thread_local_RawIter_32bytes_f90e0c2aa6 : RustCopy {
    @Override override fun rustCopy(): Object {
        return thread_local.PointerCodec_thread_local_RawIter_32bytes_f90e0c2aa6()
    }
    
    companion object {
        fun decode(var0: kotlin.ByteArray?): thread_local.RawIter {
            return thread_local.PointerCodec_thread_local_RawIter_32bytes_f90e0c2aa6.Companion.decodeAt(var0, 0)
        }
        
        fun encode(var0: thread_local.RawIter): kotlin.ByteArray {
            val var1: kotlin.ByteArray = kotlin.ByteArray(32)
            org.rustlang.runtime.Pointer.emptyUnionObjectStorage()
            var var2: kotlin.Long = var0.yielded
            MemoryBytes.write(var1, 0, 8, var2)
            var2 = var0.bucket
            MemoryBytes.write(var1, 8, 8, var2)
            var2 = var0.bucket_size
            MemoryBytes.write(var1, 16, 8, var2)
            var2 = var0.index
            MemoryBytes.write(var1, 24, 8, var2)
            return var1
        }
        
        fun decodeAt(var0: kotlin.ByteArray?, var1: kotlin.Int): thread_local.RawIter {
            var var1: kotlin.Int = var1
            org.rustlang.runtime.Pointer.emptyUnionObjectStorage()
            val var2: kotlin.Long = MemoryBytes.read(var0, var1, 8)
            var var4: kotlin.Int = var1 + 8
            val var5: kotlin.Long = MemoryBytes.read(var0, var4, 8)
            var4 = var1 + 16
            val var7: kotlin.Long = MemoryBytes.read(var0, var4, 8)
            var1 += 24
            val var9: kotlin.Long = MemoryBytes.read(var0, var1, 8)
            return thread_local.RawIter(var2, var5, var7, var9)
        }
    }}
