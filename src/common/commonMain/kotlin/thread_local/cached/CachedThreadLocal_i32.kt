package thread_local.cached

import org.rustlang.core.iter.traits.collect.IntoIterator
 import org.rustlang.core.option.Option_Refi32
 import org.rustlang.core.result.Result_Refi32_RefStr
 import org.rustlang.core.result.Result_Unit_core_fmt_Error
 import org.rustlang.runtime.RustCopy
 import org.rustlang.runtime.RustDrop
 import threadlocal_jvm_probe.Closure_f2877ad9a9eebfa3
 import threadlocal_jvm_probe.Closure_fac561dba6447bf5
 

class CachedThreadLocal_i32 (var1: thread_local.ThreadLocal_i32) : RustDrop, org.rustlang.core.fmt.Debug, IntoIterator, RustCopy {
    var inner: thread_local.ThreadLocal_i32
    
    init {
        this.inner = var1
    }
    
    @Override override fun rustCopy(): Object {
        return thread_local.cached.CachedThreadLocal_i32(org.rustlang.runtime.Pointer.copyManagedValue(this.inner) as thread_local.ThreadLocal_i32?)
    }
    
    fun `get_or$8410acef5a5ac5bc`(): org.rustlang.runtime.Pointer? {
        return thread_local.mono.Mono_a22.`get_or$a225181ddc273ad1$relative`(
        org.rustlang.runtime.Pointer.receiverCellAligned(this, 512, "thread_local/cached/PointerCodec_thread_local_cached_CachedThreadLocal_of_i32_512bytes_24af8535e2", 8), 0L, 0L
        )
    }
    
    fun clear() {
        thread_local.mono.Mono_f85.`clear$f8574cee548ed0af$relative`(
        org.rustlang.runtime.Pointer.receiverCellAligned(this, 512, "thread_local/cached/PointerCodec_thread_local_cached_CachedThreadLocal_of_i32_512bytes_24af8535e2", 8), 0L, 0L
        )
    }
    
    @Override override fun rustDrop() {
        val var5: thread_local.ThreadLocal_i32? = this.inner
        val var1: String = "thread_local/ThreadLocal_i32"
        val var2: String = "drop"
        val var3: String = "(Lthread_local/ThreadLocal_i32;)V"
        val var4: String = "_rust_drop_fields"
        org.rustlang.runtime.Pointer.dropAdtWithCleanup(var5, var1, var2, var3, var4)
    }
    
    fun `get_or$8f2daf3bb3f8333d`(var1: Closure_f2877ad9a9eebfa3?): org.rustlang.runtime.Pointer? {
        return thread_local.mono.Mono_27a.`get_or$27a6104b285fbbb9$relative`(
        org.rustlang.runtime.Pointer.receiverCellAligned(this, 512, "thread_local/cached/PointerCodec_thread_local_cached_CachedThreadLocal_of_i32_512bytes_24af8535e2", 8), 
        0L, 
        0L, 
        var1
        )
    }
    
    fun `get_or_try$8c24173d94399f34`(var1: Closure_fac561dba6447bf5?): Result_Refi32_RefStr? {
        return thread_local.mono.Mono_fea.`get_or_try$feafc0e293cbbad6$relative`(
        org.rustlang.runtime.Pointer.receiverCellAligned(this, 512, "thread_local/cached/PointerCodec_thread_local_cached_CachedThreadLocal_of_i32_512bytes_24af8535e2", 8), 
        0L, 
        0L, 
        var1
        )
    }
    
    fun eq(var1: thread_local.cached.CachedThreadLocal_i32): kotlin.Boolean {
        return this.inner.eq(var1.inner)
    }
    
    @Override override fun fmt(var1: org.rustlang.runtime.Pointer?): Result_Unit_core_fmt_Error? {
        return thread_local.mono.Mono_cb9.`fmt$cb90ab1cbccf359b$relative`(
        org.rustlang.runtime.Pointer.receiverCellAligned(this, 512, "thread_local/cached/PointerCodec_thread_local_cached_CachedThreadLocal_of_i32_512bytes_24af8535e2", 8), 
        0L, 
        0L, 
        var1, 
        0L, 
        0L
        )
    }
    
    fun iter_mut(): thread_local.cached.CachedIterMut_i32 {
        return thread_local.mono.Mono_cd6.`iter_mut$cd6f40a8479f17b4$relative`(
        org.rustlang.runtime.Pointer.receiverCellAligned(this, 512, "thread_local/cached/PointerCodec_thread_local_cached_CachedThreadLocal_of_i32_512bytes_24af8535e2", 8), 0L, 0L
        )
    }
    
    fun get_or_default(): org.rustlang.runtime.Pointer? {
        return thread_local.mono.Mono_ab3.`get_or_default$ab34643c012fd504$relative`(
        org.rustlang.runtime.Pointer.receiverCellAligned(this, 512, "thread_local/cached/PointerCodec_thread_local_cached_CachedThreadLocal_of_i32_512bytes_24af8535e2", 8), 0L, 0L
        )
    }
    
    fun into_iter(): thread_local.cached.CachedIntoIter_i32 {
        return thread_local.mono.Mono_e2d.`into_iter$e2d8492cac267d2d`(this)
    }
    
    fun get(): Option_Refi32? {
        return thread_local.mono.Mono_132.`get$132510163cb0f5fd$relative`(
        org.rustlang.runtime.Pointer.receiverCellAligned(this, 512, "thread_local/cached/PointerCodec_thread_local_cached_CachedThreadLocal_of_i32_512bytes_24af8535e2", 8), 0L, 0L
        )
    }
    
    companion object {
        fun `get_or$8410acef5a5ac5bc`(var0: thread_local.cached.CachedThreadLocal_i32): org.rustlang.runtime.Pointer? {
            return var0.`get_or$8410acef5a5ac5bc`()
        }
        
        fun clear(var0: thread_local.cached.CachedThreadLocal_i32) {
            var0.clear()
        }
        
        fun rustDrop(var0: thread_local.cached.CachedThreadLocal_i32) {
            var0.rustDrop()
        }
        
        fun `get_or$8f2daf3bb3f8333d`(var0: thread_local.cached.CachedThreadLocal_i32, var1: Closure_f2877ad9a9eebfa3?): org.rustlang.runtime.Pointer? {
            return var0.`get_or$8f2daf3bb3f8333d`(var1)
        }
        
        fun `get_or_try$8c24173d94399f34`(var0: thread_local.cached.CachedThreadLocal_i32, var1: Closure_fac561dba6447bf5?): Result_Refi32_RefStr? {
            return var0.`get_or_try$8c24173d94399f34`(var1)
        }
        
        fun fmt(var0: thread_local.cached.CachedThreadLocal_i32, var1: org.rustlang.runtime.Pointer?): Result_Unit_core_fmt_Error? {
            return var0.fmt(var1)
        }
        
        fun iter_mut(var0: thread_local.cached.CachedThreadLocal_i32): thread_local.cached.CachedIterMut_i32 {
            return var0.iter_mut()
        }
        
        fun _rj_m_6e6577(): thread_local.cached.CachedThreadLocal_i32 {
            return thread_local.mono.Mono_d54.`new$d547bc1a25056af9`()
        }
        
        fun get_or_default(var0: thread_local.cached.CachedThreadLocal_i32): org.rustlang.runtime.Pointer? {
            return var0.get_or_default()
        }
        
        fun into_iter(var0: thread_local.cached.CachedThreadLocal_i32): thread_local.cached.CachedIntoIter_i32 {
            return var0.into_iter()
        }
        
        fun get(var0: thread_local.cached.CachedThreadLocal_i32): Option_Refi32? {
            return var0.get()
        }
    }}
