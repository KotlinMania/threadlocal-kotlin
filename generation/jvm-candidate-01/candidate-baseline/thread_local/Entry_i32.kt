package thread_local

import org.rustlang.core.cell.UnsafeCell_core_mem_maybe_uninit_MaybeUninit_i32
 import org.rustlang.core.ops.drop.Drop
 import org.rustlang.core.sync.atomic.Atomic_bool
 import org.rustlang.runtime.RustCopy
 import org.rustlang.runtime.RustDrop
 

class Entry_i32 (var1: Atomic_bool, var2: UnsafeCell_core_mem_maybe_uninit_MaybeUninit_i32) : RustDrop, Drop, RustCopy {
    var present: Atomic_bool
    var value: UnsafeCell_core_mem_maybe_uninit_MaybeUninit_i32
    
    init {
        this.present = var1
        this.value = var2
    }
    
    @Override override fun rustCopy(): Object {
        return thread_local.Entry_i32(
        org.rustlang.runtime.Pointer.copyManagedValue(this.present) as Atomic_bool?, org.rustlang.runtime.Pointer.copyManagedValue(this.value) as UnsafeCell_core_mem_maybe_uninit_MaybeUninit_i32?
        )
    }
    
    @Override override fun rustDrop() {
        val var1: String = "thread_local/Entry_i32"
        val var2: String = "drop"
        val var3: String = "(Lthread_local/Entry_i32;)V"
        val var4: String = "_rust_drop_fields"
        org.rustlang.runtime.Pointer.dropAdtWithCleanup(this, var1, var2, var3, var4)
    }
    
    @Override override fun drop() {
        thread_local.mono.Mono_397.`drop$3971486a5e41e0b1$relative`(
        org.rustlang.runtime.Pointer.receiverCellAligned(this, 8, "thread_local/PointerCodec_thread_local_Entry_of_i32_8bytes_4629db784a", 4), 0L, 0L
        )
    }
    
    fun _rust_drop_fields() {
    }
    
    fun eq(var1: thread_local.Entry_i32): kotlin.Boolean {
        return this.present.eq(var1.present) && this.value.eq(var1.value)
    }
    companion object {
        fun rustDrop(var0: thread_local.Entry_i32) {
            var0.rustDrop()
        }
        
        fun drop(var0: thread_local.Entry_i32) {
            var0.drop()
        }
        
        fun _rust_drop_fields(var0: thread_local.Entry_i32) {
            var0._rust_drop_fields()
        }
        
    }}
