package thread_local.cached

import org.rustlang.core.Tuple_u64_org_rustlang_core_option_Option_usize
 import org.rustlang.core.iter.traits.exact_size.ExactSizeIterator
 import org.rustlang.core.iter.traits.iterator._rj_c_4974657261746f72
 import org.rustlang.core.mono.Mono_be7
 import org.rustlang.core.option.Option_MutRefi32
 import org.rustlang.runtime.RustCopy
 

class CachedIterMut_i32 (var1: thread_local.IterMut_i32) : ExactSizeIterator, _rj_c_4974657261746f72, RustCopy {
    var inner: thread_local.IterMut_i32
    
    init {
        this.inner = var1
    }
    
    @Override override fun rustCopy(): Object {
        return thread_local.cached.CachedIterMut_i32(org.rustlang.runtime.Pointer.copyManagedValue(this.inner) as thread_local.IterMut_i32?)
    }
    
    @Override override fun size_hint(): Tuple_u64_org_rustlang_core_option_Option_usize {
        return thread_local.mono.Mono_10e.`size_hint$10e2be5a525af971$relative`(
        org.rustlang.runtime.Pointer.receiverCellAligned(this, 40, "thread_local/cached/PointerCodec_thread_local_cached_CachedIterMut_of_i32_40bytes_da0a9c094e", 8), 0L, 0L
        )
    }
    
    @Override override fun len(): kotlin.Long {
        return Mono_be7.`len$be7a74484fbc7beb$relative`(
        org.rustlang.runtime.Pointer.receiverCellAligned(this, 40, "thread_local/cached/PointerCodec_thread_local_cached_CachedIterMut_of_i32_40bytes_da0a9c094e", 8), 0L, 0L
        )
    }
    
    fun next(): Option_MutRefi32? {
        return thread_local.mono.Mono_d94.`next$d94f880a067a2500$relative`(
        org.rustlang.runtime.Pointer.receiverCellAligned(this, 40, "thread_local/cached/PointerCodec_thread_local_cached_CachedIterMut_of_i32_40bytes_da0a9c094e", 8), 0L, 0L
        )
    }
    
    fun eq(var1: thread_local.cached.CachedIterMut_i32): kotlin.Boolean {
        return this.inner.eq(var1.inner)
    }
    companion object {
        fun size_hint(var0: thread_local.cached.CachedIterMut_i32): Tuple_u64_org_rustlang_core_option_Option_usize {
            return var0.size_hint()
        }
        
        fun len(var0: thread_local.cached.CachedIterMut_i32): kotlin.Long {
            return var0.len()
        }
        
        fun next(var0: thread_local.cached.CachedIterMut_i32): Option_MutRefi32? {
            return var0.next()
        }
        
    }}
