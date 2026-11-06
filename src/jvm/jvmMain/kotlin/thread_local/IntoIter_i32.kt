package thread_local

import org.rustlang.alloc.vec.Vec_i32_alloc_alloc_Global
 import org.rustlang.core.Tuple_u64_org_rustlang_core_option_Option_usize
 import org.rustlang.core.iter.traits.collect.IntoIterator
 import org.rustlang.core.iter.traits.iterator._rj_c_4974657261746f72
 import org.rustlang.core.option.Option_i32
 import org.rustlang.runtime.RustCopy
 import org.rustlang.runtime.RustDrop
 

class IntoIter_i32 (var1: thread_local.ThreadLocal_i32, var2: thread_local.RawIter) : RustDrop, _rj_c_4974657261746f72, IntoIterator, RustCopy {
    var thread_local: thread_local.ThreadLocal_i32
    var raw: thread_local.RawIter
    
    init {
        this.thread_local = var1
        this.raw = var2
    }
    
    @Override override fun rustCopy(): Object {
        return thread_local.IntoIter_i32(org.rustlang.runtime.Pointer.copyManagedValue(this.thread_local) as thread_local.ThreadLocal_i32?, org.rustlang.runtime.Pointer.copyManagedValue(this.raw) as thread_local.RawIter?)
    }
    
    @Override override fun size_hint(): Tuple_u64_org_rustlang_core_option_Option_usize {
        return thread_local.mono.Mono_177.`size_hint$177f3976fa4daa09$relative`(
        org.rustlang.runtime.Pointer.receiverCellAligned(this, 544, "thread_local/PointerCodec_thread_local_IntoIter_of_i32_544bytes_956ff529f9", 8), 0L, 0L
        )
    }
    
    @Override override fun rustDrop() {
        val var5: thread_local.ThreadLocal_i32? = this.thread_local
        val var1: String = "thread_local/ThreadLocal_i32"
        val var2: String = "drop"
        val var3: String = "(Lthread_local/ThreadLocal_i32;)V"
        val var4: String = "_rust_drop_fields"
        org.rustlang.runtime.Pointer.dropAdtWithCleanup(var5, var1, var2, var3, var4)
    }
    
    fun `collect$b635ce6b4b4f1722`(): Vec_i32_alloc_alloc_Global? {
        return org.rustlang.core.mono.Mono_b5e.`collect$b5e6e272b0032c9d`(this)
    }
    
    fun next(): Option_i32? {
        return thread_local.mono.Mono_660.`next$660cd2a81887648d$relative`(
        org.rustlang.runtime.Pointer.receiverCellAligned(this, 544, "thread_local/PointerCodec_thread_local_IntoIter_of_i32_544bytes_956ff529f9", 8), 0L, 0L
        )
    }
    
    fun into_iter(): thread_local.IntoIter_i32 {
        return org.rustlang.core.mono.Mono_b98.`into_iter$b98b46827d4f5262`(this)
    }
    
    fun eq(var1: thread_local.IntoIter_i32): kotlin.Boolean {
        return this.thread_local.eq(var1.thread_local) && this.raw.eq(var1.raw)
    }
    companion object {
        fun size_hint(var0: thread_local.IntoIter_i32): Tuple_u64_org_rustlang_core_option_Option_usize {
            return var0.size_hint()
        }
        
        fun rustDrop(var0: thread_local.IntoIter_i32) {
            var0.rustDrop()
        }
        
        fun `collect$b635ce6b4b4f1722`(var0: thread_local.IntoIter_i32): Vec_i32_alloc_alloc_Global? {
            return var0.`collect$b635ce6b4b4f1722`()
        }
        
        fun next(var0: thread_local.IntoIter_i32): Option_i32? {
            return var0.next()
        }
        
        fun into_iter(var0: thread_local.IntoIter_i32): thread_local.IntoIter_i32 {
            return var0.into_iter()
        }
        
    }}
