package thread_local.thread_id

import org.rustlang.runtime.MemoryBytes
 import org.rustlang.runtime.RustCopy
 

class PointerCodec_thread_local_thread_id_Thread_32bytes_68081f0212 : RustCopy {
    @Override override fun rustCopy(): Object {
        return thread_local.thread_id.PointerCodec_thread_local_thread_id_Thread_32bytes_68081f0212()
    }
    
    companion object {
        fun decode(var0: kotlin.ByteArray?): thread_local.thread_id.Thread {
            return thread_local.thread_id.PointerCodec_thread_local_thread_id_Thread_32bytes_68081f0212.Companion.decodeAt(var0, 0)
        }
        
        fun encode(var0: thread_local.thread_id.Thread): kotlin.ByteArray {
            val var1: kotlin.ByteArray = kotlin.ByteArray(32)
            org.rustlang.runtime.Pointer.emptyUnionObjectStorage()
            var var2: kotlin.Long = var0.id
            MemoryBytes.write(var1, 0, 8, var2)
            var2 = var0.bucket
            MemoryBytes.write(var1, 8, 8, var2)
            var2 = var0.bucket_size
            MemoryBytes.write(var1, 16, 8, var2)
            var2 = var0.index
            MemoryBytes.write(var1, 24, 8, var2)
            return var1
        }
        
        fun decodeAt(var0: kotlin.ByteArray?, var1: kotlin.Int): thread_local.thread_id.Thread {
            var var1: kotlin.Int = var1
            org.rustlang.runtime.Pointer.emptyUnionObjectStorage()
            val var2: kotlin.Long = MemoryBytes.read(var0, var1, 8)
            var var4: kotlin.Int = var1 + 8
            val var5: kotlin.Long = MemoryBytes.read(var0, var4, 8)
            var4 = var1 + 16
            val var7: kotlin.Long = MemoryBytes.read(var0, var4, 8)
            var1 += 24
            val var9: kotlin.Long = MemoryBytes.read(var0, var1, 8)
            return thread_local.thread_id.Thread(var2, var5, var7, var9)
        }
    }}
