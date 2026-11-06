package thread_local.cached

import org.rustlang.alloc.vec.Vec_i32_alloc_alloc_Global
 import org.rustlang.core.Tuple_u64_org_rustlang_core_option_Option_usize
 import org.rustlang.core.iter.traits.collect.IntoIterator
 import org.rustlang.core.iter.traits.iterator._rj_c_4974657261746f72
 import org.rustlang.core.option.Option_i32
 import org.rustlang.runtime.RustCopy
 import org.rustlang.runtime.RustDrop
 

class CachedIntoIter_i32 (var1: thread_local.IntoIter_i32) : RustDrop, IntoIterator, _rj_c_4974657261746f72, RustCopy {
    var inner: thread_local.IntoIter_i32
    
    init {
        this.inner = var1
    }
    
    @Override override fun rustCopy(): Object {
        return thread_local.cached.CachedIntoIter_i32(org.rustlang.runtime.Pointer.copyManagedValue(this.inner) as thread_local.IntoIter_i32?)
    }
    
    @Override override fun size_hint(): Tuple_u64_org_rustlang_core_option_Option_usize {
        return thread_local.mono.Mono_011.`size_hint$01110f0f45978904$relative`(
        org.rustlang.runtime.Pointer.receiverCellAligned(this, 544, "thread_local/cached/PointerCodec_thread_local_cached_CachedIntoIter_of_i32_544bytes_64982065d1", 8), 0L, 0L
        )
    }
    
    @Override override fun rustDrop() {
        val var5: thread_local.ThreadLocal_i32? = this.inner.thread_local
        val var1: String = "thread_local/ThreadLocal_i32"
        val var2: String = "drop"
        val var3: String = "(Lthread_local/ThreadLocal_i32;)V"
        val var4: String = "_rust_drop_fields"
        org.rustlang.runtime.Pointer.dropAdtWithCleanup(var5, var1, var2, var3, var4)
    }
    
    fun `collect$b635ce6b4b4f1722`(): Vec_i32_alloc_alloc_Global? {
        return org.rustlang.core.mono.Mono_6a7.`collect$6a74964b8618f4d1`(this)
    }
    
    fun next(): Option_i32? {
        return thread_local.mono.Mono_e69.`next$e69969933e54fd94$relative`(
        org.rustlang.runtime.Pointer.receiverCellAligned(this, 544, "thread_local/cached/PointerCodec_thread_local_cached_CachedIntoIter_of_i32_544bytes_64982065d1", 8), 0L, 0L
        )
    }
    
    fun into_iter(): thread_local.cached.CachedIntoIter_i32 {
        return org.rustlang.core.mono.Mono_4fb.`into_iter$4fb17baa2a716e0e`(this)
    }
    
    fun eq(var1: thread_local.cached.CachedIntoIter_i32): kotlin.Boolean {
        return this.inner.eq(var1.inner)
    }
    companion object {
        fun size_hint(var0: thread_local.cached.CachedIntoIter_i32): Tuple_u64_org_rustlang_core_option_Option_usize {
            return var0.size_hint()
        }
        
        fun rustDrop(var0: thread_local.cached.CachedIntoIter_i32) {
            var0.rustDrop()
        }
        
        fun `collect$b635ce6b4b4f1722`(var0: thread_local.cached.CachedIntoIter_i32): Vec_i32_alloc_alloc_Global? {
            return var0.`collect$b635ce6b4b4f1722`()
        }
        
        fun next(var0: thread_local.cached.CachedIntoIter_i32): Option_i32? {
            return var0.next()
        }
        
        fun into_iter(var0: thread_local.cached.CachedIntoIter_i32): thread_local.cached.CachedIntoIter_i32 {
            return var0.into_iter()
        }
        
    }}
