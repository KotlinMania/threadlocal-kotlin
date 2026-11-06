package thread_local

import org.rustlang.core.Tuple_u64_org_rustlang_core_option_Option_usize
 import org.rustlang.core.option.Option_MutRefthread_local_Entry_i32
 import org.rustlang.core.option.Option_Refi32
 import org.rustlang.runtime.RustCopy
 

class RawIter (var1: kotlin.Long, var3: kotlin.Long, var5: kotlin.Long, var7: kotlin.Long) : RustCopy {
    var yielded: kotlin.Long
    var bucket: kotlin.Long
    var bucket_size: kotlin.Long
    var index: kotlin.Long
    
    init {
        this.yielded = var1
        this.bucket = var3
        this.bucket_size = var5
        this.index = var7
    }
    
    @Override override fun rustCopy(): Object {
        return thread_local.RawIter(this.yielded, this.bucket, this.bucket_size, this.index)
    }
    
    fun `size_hint$35660d1c100e3ec9`(var1: org.rustlang.runtime.Pointer?): Tuple_u64_org_rustlang_core_option_Option_usize {
        return thread_local.mono.Mono_356.`size_hint$35660d1c100e3ec9$relative`(
        org.rustlang.runtime.Pointer.receiverCellAligned(this, 32, "thread_local/PointerCodec_thread_local_RawIter_32bytes_f90e0c2aa6", 8), 0L, 0L, var1, 0L, 0L
        )
    }
    
    fun `next$22d8c19d887ff660`(var1: org.rustlang.runtime.Pointer?): Option_Refi32? {
        return thread_local.mono.Mono_22d.`next$22d8c19d887ff660$relative`(
        org.rustlang.runtime.Pointer.receiverCellAligned(this, 32, "thread_local/PointerCodec_thread_local_RawIter_32bytes_f90e0c2aa6", 8), 0L, 0L, var1, 0L, 0L
        )
    }
    
    fun `next_mut$7c6fe8fa3b86e509`(var1: org.rustlang.runtime.Pointer?): Option_MutRefthread_local_Entry_i32? {
        return thread_local.mono.Mono_7c6.`next_mut$7c6fe8fa3b86e509$relative`(
        org.rustlang.runtime.Pointer.receiverCellAligned(this, 32, "thread_local/PointerCodec_thread_local_RawIter_32bytes_f90e0c2aa6", 8), 0L, 0L, var1, 0L, 0L
        )
    }
    
    fun `size_hint_frozen$7d03b7d937a08307`(var1: org.rustlang.runtime.Pointer?): Tuple_u64_org_rustlang_core_option_Option_usize {
        return thread_local.mono.Mono_7d0.`size_hint_frozen$7d03b7d937a08307$relative`(
        org.rustlang.runtime.Pointer.receiverCellAligned(this, 32, "thread_local/PointerCodec_thread_local_RawIter_32bytes_f90e0c2aa6", 8), 0L, 0L, var1, 0L, 0L
        )
    }
    
    fun next_bucket() {
        thread_local.thread_local.`next_bucket$15cee23e2554cd31$relative`(
        org.rustlang.runtime.Pointer.receiverCellAligned(this, 32, "thread_local/PointerCodec_thread_local_RawIter_32bytes_f90e0c2aa6", 8), 0L, 0L
        )
    }
    
    fun eq(var1: thread_local.RawIter): kotlin.Boolean {
        return this.yielded == var1.yielded && this.bucket == var1.bucket && this.bucket_size == var1.bucket_size && this.index == var1.index
    }
    companion object {
        fun `size_hint$35660d1c100e3ec9`(var0: thread_local.RawIter, var1: org.rustlang.runtime.Pointer?): Tuple_u64_org_rustlang_core_option_Option_usize {
            return var0.`size_hint$35660d1c100e3ec9`(var1)
        }
        
        fun `next$22d8c19d887ff660`(var0: thread_local.RawIter, var1: org.rustlang.runtime.Pointer?): Option_Refi32? {
            return var0.`next$22d8c19d887ff660`(var1)
        }
        
        fun `next_mut$7c6fe8fa3b86e509`(var0: thread_local.RawIter, var1: org.rustlang.runtime.Pointer?): Option_MutRefthread_local_Entry_i32? {
            return var0.`next_mut$7c6fe8fa3b86e509`(var1)
        }
        
        fun _rj_m_6e6577(): thread_local.RawIter {
            return thread_local.thread_local.`new$76da5e3022d0afa1`()
        }
        
        fun `size_hint_frozen$7d03b7d937a08307`(var0: thread_local.RawIter, var1: org.rustlang.runtime.Pointer?): Tuple_u64_org_rustlang_core_option_Option_usize {
            return var0.`size_hint_frozen$7d03b7d937a08307`(var1)
        }
        
        fun next_bucket(var0: thread_local.RawIter) {
            var0.next_bucket()
        }
        
    }}
