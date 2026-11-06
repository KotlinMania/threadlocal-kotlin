package thread_local

import org.rustlang.core.Tuple_u64_org_rustlang_core_option_Option_usize
 import org.rustlang.core.iter.traits.exact_size.ExactSizeIterator
 import org.rustlang.core.iter.traits.iterator._rj_c_4974657261746f72
 import org.rustlang.core.mono.Mono_7ad
 import org.rustlang.core.option.Option_MutRefi32
 import org.rustlang.runtime.RustCopy
 

class IterMut_i32 : ExactSizeIterator, _rj_c_4974657261746f72, RustCopy {
    var thread_local: org.rustlang.runtime.Pointer
     // $VF: synthetic field
    var `thread_local$rcj$elementOffset`: kotlin.Long = 0
     // $VF: synthetic field
    var `thread_local$rcj$byteOffset`: kotlin.Long = 0
    var raw: thread_local.RawIter
    
    constructor(var1: org.rustlang.runtime.Pointer, var2: thread_local.RawIter) {
        this.thread_local = var1
        this.raw = var2
    }
    
     // $VF: synthetic method
    constructor(var1: org.rustlang.runtime.Pointer, var2: kotlin.Long, var4: kotlin.Long, var6: thread_local.RawIter) {
        this.thread_local = var1
        this.`thread_local$rcj$elementOffset` = var2
        this.`thread_local$rcj$byteOffset` = var4
        this.raw = var6
    }
    
    @Override override fun rustCopy(): Object {
        return thread_local.IterMut_i32(
        org.rustlang.runtime.Pointer.materializeRelative(this.thread_local, this.`thread_local$rcj$elementOffset`, this.`thread_local$rcj$byteOffset`), 
        org.rustlang.runtime.Pointer.copyManagedValue(this.raw) as thread_local.RawIter?
        )
    }
    
    @Override override fun size_hint(): Tuple_u64_org_rustlang_core_option_Option_usize {
        return thread_local.mono.Mono_683.`size_hint$683931d8c61c6d6e$relative`(
        org.rustlang.runtime.Pointer.receiverCellAligned(this, 40, "thread_local/PointerCodec_thread_local_IterMut_of_i32_40bytes_8373888953", 8), 0L, 0L
        )
    }
    
    @Override override fun len(): kotlin.Long {
        return Mono_7ad.`len$7ad9264dca675a8f$relative`(
        org.rustlang.runtime.Pointer.receiverCellAligned(this, 40, "thread_local/PointerCodec_thread_local_IterMut_of_i32_40bytes_8373888953", 8), 0L, 0L
        )
    }
    
    fun next(): Option_MutRefi32? {
        return thread_local.mono.Mono_611.`next$6115c36bbed499d1$relative`(
        org.rustlang.runtime.Pointer.receiverCellAligned(this, 40, "thread_local/PointerCodec_thread_local_IterMut_of_i32_40bytes_8373888953", 8), 0L, 0L
        )
    }
    
    fun eq(var1: thread_local.IterMut_i32): kotlin.Boolean {
        return this.thread_local.sameAddress(var1.thread_local) && this.raw.eq(var1.raw)
    }
    companion object {
        fun size_hint(var0: thread_local.IterMut_i32): Tuple_u64_org_rustlang_core_option_Option_usize {
            return var0.size_hint()
        }
        
        fun len(var0: thread_local.IterMut_i32): kotlin.Long {
            return var0.len()
        }
        
        fun next(var0: thread_local.IterMut_i32): Option_MutRefi32? {
            return var0.next()
        }
        
    }}
