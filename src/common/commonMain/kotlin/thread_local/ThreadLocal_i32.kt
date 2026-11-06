package thread_local

import org.rustlang.core.iter.traits.collect.IntoIterator
 import org.rustlang.core.ops.drop.Drop
 import org.rustlang.core.option.Option_Refi32
 import org.rustlang.core.result.Result_Refi32_RefStr
 import org.rustlang.core.result.Result_Refi32_Unit
 import org.rustlang.core.result.Result_Unit_core_fmt_Error
 import org.rustlang.core.sync.atomic.Atomic_MutPtrthread_local_Entry_i32
 import org.rustlang.core.sync.atomic.Atomic_usize
 import org.rustlang.runtime.RustCopy
 import org.rustlang.runtime.RustDrop
 import threadlocal_jvm_probe.Closure_0528cb93781be652
 import threadlocal_jvm_probe.Closure_0f8c1a2c99f24853
 import threadlocal_jvm_probe.Closure_6d2b31d95fe29559
 import threadlocal_jvm_probe.Closure_a93d91db702c4b91
 import threadlocal_jvm_probe.Closure_d77686d0d7cb6b69
 import threadlocal_jvm_probe.Closure_f2877ad9a9eebfa3
 import threadlocal_jvm_probe.Closure_fac561dba6447bf5
 

class ThreadLocal_i32 (var1: Array<Atomic_MutPtrthread_local_Entry_i32?>?, var2: Atomic_usize) : RustDrop, org.rustlang.core.fmt.Debug, Drop, IntoIterator, RustCopy {
    var buckets: Array<Atomic_MutPtrthread_local_Entry_i32?>?
    var values: Atomic_usize
    
    init {
        this.buckets = var1
        this.values = var2
    }
    
    @Override override fun rustCopy(): Object {
        return thread_local.ThreadLocal_i32(
        org.rustlang.runtime.Pointer.copyManagedValue(this.buckets) as Array<Atomic_MutPtrthread_local_Entry_i32?>?, org.rustlang.runtime.Pointer.copyManagedValue(this.values) as Atomic_usize?
        )
    }
    
    fun `get_or_try$8923577d3206467c`(var1: thread_local.Closure_442c63082686f80c?): Result_Refi32_Unit? {
        return thread_local.mono.Mono_1f1.`get_or_try$1f1debabe7d5a5cb$relative`(
        org.rustlang.runtime.Pointer.receiverCellAligned(this, 512, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc", 8), 0L, 0L, var1
        )
    }
    
    fun `get_or$5ecb4d85cd350902`(var1: Closure_a93d91db702c4b91?): org.rustlang.runtime.Pointer? {
        return thread_local.mono.Mono_0dc.`get_or$0dcd205b05ae8334$relative`(
        org.rustlang.runtime.Pointer.receiverCellAligned(this, 512, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc", 8), 0L, 0L, var1
        )
    }
    
    @Override override fun rustDrop() {
        val var1: String = "thread_local/ThreadLocal_i32"
        val var2: String = "drop"
        val var3: String = "(Lthread_local/ThreadLocal_i32;)V"
        val var4: String = "_rust_drop_fields"
        org.rustlang.runtime.Pointer.dropAdtWithCleanup(this, var1, var2, var3, var4)
    }
    
    fun `get_or_try$06066371e6cb58a3`(var1: thread_local.Closure_b3ae6de6e859fd10?): Result_Refi32_Unit? {
        return thread_local.mono.Mono_c9a.`get_or_try$c9a58c29864aa788$relative`(
        org.rustlang.runtime.Pointer.receiverCellAligned(this, 512, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc", 8), 0L, 0L, var1
        )
    }
    
    fun `get_or_try$a90f371fe1e7fe37`(var1: thread_local.Closure_a7ee33d39c48864b?): Result_Refi32_Unit? {
        return thread_local.mono.Mono_ded.`get_or_try$ded45a1603b24ff0$relative`(
        org.rustlang.runtime.Pointer.receiverCellAligned(this, 512, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc", 8), 0L, 0L, var1
        )
    }
    
    fun `get_or_try$57feeec52f63f817`(var1: Closure_d77686d0d7cb6b69?): Result_Refi32_RefStr? {
        return thread_local.mono.Mono_aef.`get_or_try$aefaf6f76488cac5$relative`(
        org.rustlang.runtime.Pointer.receiverCellAligned(this, 512, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc", 8), 0L, 0L, var1
        )
    }
    
    fun iter(): thread_local.Iter_i32 {
        return thread_local.mono.Mono_3fa.`iter$3fa1352d063bdd82$relative`(
        org.rustlang.runtime.Pointer.receiverCellAligned(this, 512, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc", 8), 0L, 0L
        )
    }
    
    fun `get_or$aa155c6e54964ae1`(var1: Closure_f2877ad9a9eebfa3?): org.rustlang.runtime.Pointer? {
        return thread_local.mono.Mono_358.`get_or$358333352c4ac464$relative`(
        org.rustlang.runtime.Pointer.receiverCellAligned(this, 512, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc", 8), 0L, 0L, var1
        )
    }
    
    fun iter_mut(): thread_local.IterMut_i32 {
        return thread_local.mono.Mono_97a.`iter_mut$97a3aed9ea8876ca$relative`(
        org.rustlang.runtime.Pointer.receiverCellAligned(this, 512, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc", 8), 0L, 0L
        )
    }
    
    fun get_or_default(): org.rustlang.runtime.Pointer? {
        return thread_local.mono.Mono_311.`get_or_default$311576e6b87bd0f5$relative`(
        org.rustlang.runtime.Pointer.receiverCellAligned(this, 512, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc", 8), 0L, 0L
        )
    }
    
    fun `get_or$391bc0b4bc257e58`(var1: Closure_6d2b31d95fe29559?): org.rustlang.runtime.Pointer? {
        return thread_local.mono.Mono_650.`get_or$650c4793ff7887ca$relative`(
        org.rustlang.runtime.Pointer.receiverCellAligned(this, 512, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc", 8), 0L, 0L, var1
        )
    }
    
    fun get(): Option_Refi32? {
        return thread_local.mono.Mono_d5c.`get$d5c2989ec7628894$relative`(
        org.rustlang.runtime.Pointer.receiverCellAligned(this, 512, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc", 8), 0L, 0L
        )
    }
    
    fun `get_or_try$4803849a43feff83`(var1: thread_local.Closure_725caa66ec67483c?): Result_Refi32_Unit? {
        return thread_local.mono.Mono_ec5.`get_or_try$ec55b9aab7b8653e$relative`(
        org.rustlang.runtime.Pointer.receiverCellAligned(this, 512, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc", 8), 0L, 0L, var1
        )
    }
    
    fun `get_or$7d279f07c855d3fc`(var1: Closure_0f8c1a2c99f24853?): org.rustlang.runtime.Pointer? {
        return thread_local.mono.Mono_5aa.`get_or$5aa1bceb17247e59$relative`(
        org.rustlang.runtime.Pointer.receiverCellAligned(this, 512, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc", 8), 0L, 0L, var1
        )
    }
    
    fun insert(var1: thread_local.thread_id.Thread, var2: kotlin.Int): org.rustlang.runtime.Pointer? {
        return thread_local.mono.Mono_d8d.`insert$d8d61639eb4ad4ba$relative`(
        org.rustlang.runtime.Pointer.receiverCellAligned(this, 512, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc", 8), 0L, 0L, var1, var2
        )
    }
    
    @Override override fun drop() {
        thread_local.mono.Mono_9b8.`drop$9b84d6cd92dcc863$relative`(
        org.rustlang.runtime.Pointer.receiverCellAligned(this, 512, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc", 8), 0L, 0L
        )
    }
    
    fun into_iter(): thread_local.IntoIter_i32 {
        return thread_local.mono.Mono_da5.`into_iter$da59ff0fd065c41b`(this)
    }
    
    fun `get_or_try$e5a0b365bf34d85b`(var1: Closure_fac561dba6447bf5?): Result_Refi32_RefStr? {
        return thread_local.mono.Mono_e6b.`get_or_try$e6b3bae3956ed04e$relative`(
        org.rustlang.runtime.Pointer.receiverCellAligned(this, 512, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc", 8), 0L, 0L, var1
        )
    }
    
    fun _rust_drop_fields() {
    }
    
    fun get_inner(var1: thread_local.thread_id.Thread): Option_Refi32? {
        return thread_local.mono.Mono_dee.`get_inner$deee656b5ea6e8b5$relative`(
        org.rustlang.runtime.Pointer.receiverCellAligned(this, 512, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc", 8), 0L, 0L, var1
        )
    }
    
    fun `get_or$a5661e064ce5e94b`(var1: Closure_0528cb93781be652?): org.rustlang.runtime.Pointer? {
        return thread_local.mono.Mono_408.`get_or$408fe4b147b90125$relative`(
        org.rustlang.runtime.Pointer.receiverCellAligned(this, 512, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc", 8), 0L, 0L, var1
        )
    }
    
    @Override override fun fmt(var1: org.rustlang.runtime.Pointer?): Result_Unit_core_fmt_Error? {
        return thread_local.mono.Mono_795.`fmt$795c5838b61c123c$relative`(
        org.rustlang.runtime.Pointer.receiverCellAligned(this, 512, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc", 8), 0L, 0L, var1, 0L, 0L
        )
    }
    
    fun `get_or_try$c55d3524db75f1e6`(var1: thread_local.Closure_ba0f57d9a9284cf5?): Result_Refi32_Unit? {
        return thread_local.mono.Mono_e39.`get_or_try$e399e93e55200ed6$relative`(
        org.rustlang.runtime.Pointer.receiverCellAligned(this, 512, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc", 8), 0L, 0L, var1
        )
    }
    
    fun clear() {
        thread_local.mono.Mono_0d7.`clear$0d795785de6b9a3b$relative`(
        org.rustlang.runtime.Pointer.receiverCellAligned(this, 512, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc", 8), 0L, 0L
        )
    }
    
    fun `get_or_try$784e9f2d6cadaca2`(var1: thread_local.Closure_1396aaac4f34b104?): Result_Refi32_Unit? {
        return thread_local.mono.Mono_41e.`get_or_try$41e00b207ad7e726$relative`(
        org.rustlang.runtime.Pointer.receiverCellAligned(this, 512, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc", 8), 0L, 0L, var1
        )
    }
    
    fun eq(var1: thread_local.ThreadLocal_i32): kotlin.Boolean {
        return this.buckets == var1.buckets && this.values.eq(var1.values)
    }
    
    fun `get_or$7b2c0eef0d3e25c2`(): org.rustlang.runtime.Pointer? {
        return thread_local.mono.Mono_5ef.`get_or$5ef977f5c7fc3cbb$relative`(
        org.rustlang.runtime.Pointer.receiverCellAligned(this, 512, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc", 8), 0L, 0L
        )
    }
    
    companion object {
        fun `get_or_try$8923577d3206467c`(var0: thread_local.ThreadLocal_i32, var1: thread_local.Closure_442c63082686f80c?): Result_Refi32_Unit? {
            return var0.`get_or_try$8923577d3206467c`(var1)
        }
        
        fun `get_or$5ecb4d85cd350902`(var0: thread_local.ThreadLocal_i32, var1: Closure_a93d91db702c4b91?): org.rustlang.runtime.Pointer? {
            return var0.`get_or$5ecb4d85cd350902`(var1)
        }
        
        fun rustDrop(var0: thread_local.ThreadLocal_i32) {
            var0.rustDrop()
        }
        
        fun `get_or_try$06066371e6cb58a3`(var0: thread_local.ThreadLocal_i32, var1: thread_local.Closure_b3ae6de6e859fd10?): Result_Refi32_Unit? {
            return var0.`get_or_try$06066371e6cb58a3`(var1)
        }
        
        fun `get_or_try$a90f371fe1e7fe37`(var0: thread_local.ThreadLocal_i32, var1: thread_local.Closure_a7ee33d39c48864b?): Result_Refi32_Unit? {
            return var0.`get_or_try$a90f371fe1e7fe37`(var1)
        }
        
        fun `get_or_try$57feeec52f63f817`(var0: thread_local.ThreadLocal_i32, var1: Closure_d77686d0d7cb6b69?): Result_Refi32_RefStr? {
            return var0.`get_or_try$57feeec52f63f817`(var1)
        }
        
        fun iter(var0: thread_local.ThreadLocal_i32): thread_local.Iter_i32 {
            return var0.iter()
        }
        
        fun `get_or$aa155c6e54964ae1`(var0: thread_local.ThreadLocal_i32, var1: Closure_f2877ad9a9eebfa3?): org.rustlang.runtime.Pointer? {
            return var0.`get_or$aa155c6e54964ae1`(var1)
        }
        
        fun iter_mut(var0: thread_local.ThreadLocal_i32): thread_local.IterMut_i32 {
            return var0.iter_mut()
        }
        
        fun get_or_default(var0: thread_local.ThreadLocal_i32): org.rustlang.runtime.Pointer? {
            return var0.get_or_default()
        }
        
        fun `get_or$391bc0b4bc257e58`(var0: thread_local.ThreadLocal_i32, var1: Closure_6d2b31d95fe29559?): org.rustlang.runtime.Pointer? {
            return var0.`get_or$391bc0b4bc257e58`(var1)
        }
        
        fun get(var0: thread_local.ThreadLocal_i32): Option_Refi32? {
            return var0.get()
        }
        
        fun `get_or_try$4803849a43feff83`(var0: thread_local.ThreadLocal_i32, var1: thread_local.Closure_725caa66ec67483c?): Result_Refi32_Unit? {
            return var0.`get_or_try$4803849a43feff83`(var1)
        }
        
        fun `get_or$7d279f07c855d3fc`(var0: thread_local.ThreadLocal_i32, var1: Closure_0f8c1a2c99f24853?): org.rustlang.runtime.Pointer? {
            return var0.`get_or$7d279f07c855d3fc`(var1)
        }
        
        fun insert(var0: thread_local.ThreadLocal_i32, var1: thread_local.thread_id.Thread, var2: kotlin.Int): org.rustlang.runtime.Pointer? {
            return var0.insert(var1, var2)
        }
        
        fun drop(var0: thread_local.ThreadLocal_i32) {
            var0.drop()
        }
        
        fun with_capacity(var0: kotlin.Long): thread_local.ThreadLocal_i32 {
            return thread_local.mono.Mono_de1.`with_capacity$de1b5fda7a6c5347`(var0)
        }
        
        fun into_iter(var0: thread_local.ThreadLocal_i32): thread_local.IntoIter_i32 {
            return var0.into_iter()
        }
        
        fun `get_or_try$e5a0b365bf34d85b`(var0: thread_local.ThreadLocal_i32, var1: Closure_fac561dba6447bf5?): Result_Refi32_RefStr? {
            return var0.`get_or_try$e5a0b365bf34d85b`(var1)
        }
        
        fun _rust_drop_fields(var0: thread_local.ThreadLocal_i32) {
            var0._rust_drop_fields()
        }
        
        fun get_inner(var0: thread_local.ThreadLocal_i32, var1: thread_local.thread_id.Thread): Option_Refi32? {
            return var0.get_inner(var1)
        }
        
        fun `get_or$a5661e064ce5e94b`(var0: thread_local.ThreadLocal_i32, var1: Closure_0528cb93781be652?): org.rustlang.runtime.Pointer? {
            return var0.`get_or$a5661e064ce5e94b`(var1)
        }
        
        fun fmt(var0: thread_local.ThreadLocal_i32, var1: org.rustlang.runtime.Pointer?): Result_Unit_core_fmt_Error? {
            return var0.fmt(var1)
        }
        
        fun `get_or_try$c55d3524db75f1e6`(var0: thread_local.ThreadLocal_i32, var1: thread_local.Closure_ba0f57d9a9284cf5?): Result_Refi32_Unit? {
            return var0.`get_or_try$c55d3524db75f1e6`(var1)
        }
        
        fun clear(var0: thread_local.ThreadLocal_i32) {
            var0.clear()
        }
        
        fun `get_or_try$784e9f2d6cadaca2`(var0: thread_local.ThreadLocal_i32, var1: thread_local.Closure_1396aaac4f34b104?): Result_Refi32_Unit? {
            return var0.`get_or_try$784e9f2d6cadaca2`(var1)
        }
        
        fun _rj_m_6e6577(): thread_local.ThreadLocal_i32 {
            return thread_local.mono.Mono_a23.`new$a23c7d19b8e6075f`()
        }
        
        fun `get_or$7b2c0eef0d3e25c2`(var0: thread_local.ThreadLocal_i32): org.rustlang.runtime.Pointer? {
            return var0.`get_or$7b2c0eef0d3e25c2`()
        }
    }}
