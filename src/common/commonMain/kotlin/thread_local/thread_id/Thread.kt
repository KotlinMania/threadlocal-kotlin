package thread_local.thread_id

import org.rustlang.runtime.RustCopy
 

class Thread (var1: kotlin.Long, var3: kotlin.Long, var5: kotlin.Long, var7: kotlin.Long) : RustCopy {
    var id: kotlin.Long
    var bucket: kotlin.Long
    var bucket_size: kotlin.Long
    var index: kotlin.Long
    
    init {
        this.id = var1
        this.bucket = var3
        this.bucket_size = var5
        this.index = var7
    }
    
    @Override override fun rustCopy(): Object {
        return thread_local.thread_id.Thread(this.id, this.bucket, this.bucket_size, this.index)
    }
    
    fun eq(var1: thread_local.thread_id.Thread): kotlin.Boolean {
        return this.id == var1.id && this.bucket == var1.bucket && this.bucket_size == var1.bucket_size && this.index == var1.index
    }
    companion object {
        fun _rj_m_6e6577(var0: kotlin.Long): thread_local.thread_id.Thread {
            return thread_local._rj_c_7468726561645f6964.`new$8743d761975e57b3`(var0)
        }
        
    }}
