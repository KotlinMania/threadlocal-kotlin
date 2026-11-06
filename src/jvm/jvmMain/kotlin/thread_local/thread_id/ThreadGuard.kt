package thread_local.thread_id

import org.rustlang.core.cell.Cell_usize
 import org.rustlang.core.ops.drop.Drop
 import org.rustlang.runtime.RustCopy
 import org.rustlang.runtime.RustDrop
 

class ThreadGuard (var1: Cell_usize) : RustDrop, Drop, RustCopy {
    var id: Cell_usize
    
    init {
        this.id = var1
    }
    
    @Override override fun rustCopy(): Object {
        return thread_local.thread_id.ThreadGuard(org.rustlang.runtime.Pointer.copyManagedValue(this.id) as Cell_usize?)
    }
    
    @Override override fun rustDrop() {
        val var1: String = "thread_local/thread_id/ThreadGuard"
        val var2: String = "drop"
        val var3: String = "(Lthread_local/thread_id/ThreadGuard;)V"
        val var4: String = "_rust_drop_fields"
        org.rustlang.runtime.Pointer.dropAdtWithCleanup(this, var1, var2, var3, var4)
    }
    
    @Override override fun drop() {
        thread_local._rj_c_7468726561645f6964.`drop$a66a2d97788e8f25$relative`(
        org.rustlang.runtime.Pointer.receiverCellAligned(this, 8, "thread_local/thread_id/PointerCodec_thread_local_thread_id_ThreadGuard_8bytes_85de592606", 8), 0L, 0L
        )
    }
    
    fun _rust_drop_fields() {
    }
    
    fun eq(var1: thread_local.thread_id.ThreadGuard): kotlin.Boolean {
        return this.id.eq(var1.id)
    }
    companion object {
        fun rustDrop(var0: thread_local.thread_id.ThreadGuard) {
            var0.rustDrop()
        }
        
        fun drop(var0: thread_local.thread_id.ThreadGuard) {
            var0.drop()
        }
        
        fun _rust_drop_fields(var0: thread_local.thread_id.ThreadGuard) {
            var0._rust_drop_fields()
        }
        
    }}
