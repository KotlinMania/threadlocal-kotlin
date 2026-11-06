package thread_local

import org.rustlang.core.Tuple_u64_org_rustlang_core_option_Option_usize
 import org.rustlang.core.iter.adapters.copied.Copied_thread_local_Iter_i32
 import org.rustlang.core.iter.traits.iterator._rj_c_4974657261746f72
 import org.rustlang.core.option.Option_Refi32
 import org.rustlang.runtime.RustCopy
 

class Iter_i32 : _rj_c_4974657261746f72, RustCopy {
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
        return thread_local.Iter_i32(
        org.rustlang.runtime.Pointer.materializeRelative(this.thread_local, this.`thread_local$rcj$elementOffset`, this.`thread_local$rcj$byteOffset`), 
        org.rustlang.runtime.Pointer.copyManagedValue(this.raw) as thread_local.RawIter?
        )
    }
    
    fun `copied$2e98fff80120fc30`(): Copied_thread_local_Iter_i32 {
        return org.rustlang.core.mono.Mono_fdc.`copied$fdc4940db0aa4c85`(this)
    }
    
    @Override override fun size_hint(): Tuple_u64_org_rustlang_core_option_Option_usize {
        return thread_local.mono.Mono_2b6.`size_hint$2b642d6f7b847324$relative`(
        org.rustlang.runtime.Pointer.receiverCellAligned(this, 40, "thread_local/PointerCodec_thread_local_Iter_of_i32_40bytes_e9d323f860", 8), 0L, 0L
        )
    }
    
    fun next(): Option_Refi32? {
        return thread_local.mono.Mono_bb2.`next$bb2d5cedd3a3adca$relative`(
        org.rustlang.runtime.Pointer.receiverCellAligned(this, 40, "thread_local/PointerCodec_thread_local_Iter_of_i32_40bytes_e9d323f860", 8), 0L, 0L
        )
    }
    
    fun eq(var1: thread_local.Iter_i32): kotlin.Boolean {
        return this.thread_local.sameAddress(var1.thread_local) && this.raw.eq(var1.raw)
    }
    companion object {
        fun `copied$2e98fff80120fc30`(var0: thread_local.Iter_i32): Copied_thread_local_Iter_i32 {
            return var0.`copied$2e98fff80120fc30`()
        }
        
        fun size_hint(var0: thread_local.Iter_i32): Tuple_u64_org_rustlang_core_option_Option_usize {
            return var0.size_hint()
        }
        
        fun next(var0: thread_local.Iter_i32): Option_Refi32? {
            return var0.next()
        }
        
    }}
