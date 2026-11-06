package thread_local

import org.rustlang.core.cell.UnsafeCell_core_mem_maybe_uninit_MaybeUninit_i32
 import org.rustlang.core.cell.UnsafeCell_core_sync_atomic_private_Align1_u8
 import org.rustlang.core.mem.maybe_uninit.MaybeUninit_i32
 import org.rustlang.core.sync.atomic.Atomic_bool
 import org.rustlang.core.sync.atomic._rj_p_70726976617465.Align1_u8
 import org.rustlang.runtime.MemoryBytes
 import org.rustlang.runtime.RustCopy
 

class PointerCodec_thread_local_Entry_of_i32_8bytes_4629db784a : RustCopy {
    @Override override fun rustCopy(): Object {
        return thread_local.PointerCodec_thread_local_Entry_of_i32_8bytes_4629db784a()
    }
    
    companion object {
        fun decode(var0: kotlin.ByteArray?): thread_local.Entry_i32 {
            return thread_local.PointerCodec_thread_local_Entry_of_i32_8bytes_4629db784a.Companion.decodeAt(var0, 0)
        }
        
        fun encode(var0: thread_local.Entry_i32): kotlin.ByteArray {
            val var1: kotlin.ByteArray = kotlin.ByteArray(8)
            val var2: Array<Object?>? = org.rustlang.runtime.Pointer.emptyUnionObjectStorage()
            val var3: kotlin.Long = (var0.present.v.value._rj_f_30.toInt() and 0xFF and 0xFF).toLong()
            MemoryBytes.write(var1, 4, 1, var3)
            val var6: MaybeUninit_i32 = var0.value.value
            val var5: kotlin.ByteArray? = var6._bytes
            val var7: Array<Object?>? = var6._objects
            org.rustlang.runtime.Pointer.copyUnionStorage(var5, var7, 0, var1, var2, 0, 4)
            return var1
        }
        
        fun decodeAt(var0: kotlin.ByteArray?, var1: kotlin.Int): thread_local.Entry_i32 {
            val var2: Array<Object?>? = org.rustlang.runtime.Pointer.emptyUnionObjectStorage()
            var var3: kotlin.Int = var1 + 4
            var3 = MemoryBytes.read(var0, var3, 1).toByte().toInt() and 255
            val var4: Align1_u8 = Align1_u8(var3.toByte())
            val var8: UnsafeCell_core_sync_atomic_private_Align1_u8 = UnsafeCell_core_sync_atomic_private_Align1_u8(var4)
            val var9: Atomic_bool = Atomic_bool(var8)
            val var5: kotlin.ByteArray = kotlin.ByteArray(4)
            val var6: Array<Object?>? = org.rustlang.runtime.Pointer.emptyUnionObjectStorage()
            org.rustlang.runtime.Pointer.copyUnionStorage(var0, var2, var1, var5, var6, 0, 4)
            val var10: MaybeUninit_i32 = MaybeUninit_i32(var5, var6)
            val var11: UnsafeCell_core_mem_maybe_uninit_MaybeUninit_i32 = UnsafeCell_core_mem_maybe_uninit_MaybeUninit_i32(var10)
            return thread_local.Entry_i32(var9, var11)
        }
        
        fun `bind$relative`(var0: org.rustlang.runtime.Pointer, var1: kotlin.Long, var3: kotlin.Long, var5: thread_local.Entry_i32) {
            var var0: org.rustlang.runtime.Pointer = var0
            var0 = org.rustlang.runtime.Pointer.materializeRelative(var0, var1, var3)
            var var6: Atomic_bool? = var5.present
            val var7: org.rustlang.runtime.Pointer = var0
            val var8: String = "org/rustlang/core/sync/atomic/PointerCodec_core_sync_atomic_Atomic_of_bool_1bytes_b305b4c3a1"
            var6 = var6
            var7.bindNestedMemoryView(var6, 4L, 1L, var8)
            val var11: UnsafeCell_core_mem_maybe_uninit_MaybeUninit_i32? = var5.value
            var0 = var0
            val var14: String = "org/rustlang/core/cell/PointerCodec_core_cell_UnsafeCell_of_core_mem_maybe_uninit_MaybeUninit_of_i32_4bytes_cd7fc00014"
            val var12: UnsafeCell_core_mem_maybe_uninit_MaybeUninit_i32? = var11
            var0.bindNestedMemoryView(var12, 0L, 4L, var14)
        }
        
        fun bind(var0: org.rustlang.runtime.Pointer, var1: thread_local.Entry_i32) {
            thread_local.PointerCodec_thread_local_Entry_of_i32_8bytes_4629db784a.Companion.`bind$relative`(var0, 0L, 0L, var1)
        }
    }}
