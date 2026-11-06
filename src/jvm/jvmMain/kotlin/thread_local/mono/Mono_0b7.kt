package thread_local.mono

import org.rustlang.core.Tuple_Ptrthread_local_Entry_i32
 import org.rustlang.core.marker.PhantomData_RefStr
 import org.rustlang.core.mem.maybe_uninit.MaybeUninit_i32
 import org.rustlang.core.panic.location.Location
 import org.rustlang.core.ptr.non_null.NonNull_Str
 import org.rustlang.core.sync._rj_c_61746f6d6963
 import org.rustlang.runtime.Utf8View
 

object Mono_0b7 {
     // $VF: synthetic method
    private fun _constant_factory_51213bb39d16eadb_0(): Location {
        return Location(
        NonNull_Str(
        Utf8View.fromJavaString(
        "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/lib.rs"
        )
        ), 
        497, 
        17, 
        PhantomData_RefStr()
        )
    }
    
     // $VF: synthetic method
    private fun _constant_factory_798e0eaa5a1ef07b_1(): org.rustlang.runtime.Pointer? {
        return org.rustlang.runtime.Pointer.constantCell(
        "threadlocal_jvm_probe::constant::209cb010ce929ad6", 
        thread_local.mono.Mono_0b7._constant_factory_51213bb39d16eadb_0(), 
        24L, 
        "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71", 
        8L
        )
    }
    
     // $VF: synthetic method
    private fun _constant_shared_798e0eaa5a1ef07b_2(): org.rustlang.runtime.Pointer? {
        return org.rustlang.runtime.Pointer.sharedConstant("thread_local/mono/Mono_0b7#798e0eaa5a1ef07b", "_constant_factory_798e0eaa5a1ef07b_1") as org.rustlang.runtime.Pointer?
    }
    
    fun Closure_2743e0ba66dc2141(var0: Tuple_Ptrthread_local_Entry_i32): kotlin.Int {
        val var10: org.rustlang.runtime.Pointer = org.rustlang.runtime.Pointer.materializeRelative(var0.field0, var0.`field0$rcj$elementOffset`, var0.`field0$rcj$byteOffset`)
        val var1: org.rustlang.runtime.Pointer = var10
        var var2: String = "thread_local/Entry_i32"
        var var3: String = "present"
        var var4: String = "org/rustlang/core/sync/atomic/PointerCodec_core_sync_atomic_Atomic_of_bool_1bytes_b305b4c3a1"
        val var34: org.rustlang.runtime.Pointer? = var1.projectStructField(var2, var3, 4L, 1L, var4)
        val var35: org.rustlang.runtime.Pointer = _rj_c_61746f6d6963.`get_mut$1fae68cc10e00c77`(var34)
        val var36: org.rustlang.runtime.Pointer = var35
        var36.set(false)
        val var11: org.rustlang.runtime.Pointer? = var10
        val var12: org.rustlang.runtime.Pointer? = var11
        var4 = "thread_local/Entry_i32"
        var3 = "value"
        var2 = "org/rustlang/core/cell/PointerCodec_core_cell_UnsafeCell_of_core_mem_maybe_uninit_MaybeUninit_of_i32_4bytes_cd7fc00014"
        val var14: org.rustlang.runtime.Pointer? = var12.projectStructField(var4, var3, 0L, 4L, var2)
        val var15: org.rustlang.runtime.Pointer = org.rustlang.core.mono.Mono_5d8.`get$5d807bea8679399c`(var14)
        val var24: org.rustlang.runtime.Pointer = var15
        val var25: org.rustlang.runtime.Pointer = var24
        val var26: org.rustlang.runtime.Pointer? = var25.retype(0L, null)
        var var5: kotlin.Long = org.rustlang.runtime.Pointer.addr(var26)
        var5 = var5 and 3L
        var var7: kotlin.Boolean = Long.compareUnsigned(var5, 0L) === 0
        var7 = var7
        if (!var7) {
            var2 = "MisalignedPointerDereference (required: const <std::mem::MaybeUninit<T> as std::mem::SizedTypeProperties>::ALIGN, found: copy _11)"
            val var22: RuntimeException = RuntimeException(var2)
            throw var22
        } else {
            val var27: org.rustlang.runtime.Pointer = var15
            val var28: org.rustlang.runtime.Pointer = var27
            val var29: org.rustlang.runtime.Pointer? = var28.retype(0L, null)
            var5 = org.rustlang.runtime.Pointer.addr(var29)
            var7 = Long.compareUnsigned(var5, 0L) === 0
            var7 = var7 and true
            var7 = var7 xor true
            var7 = var7
            if (!var7) {
                var2 = "NullReferenceConstructed"
                val var20: RuntimeException = RuntimeException(var2)
                throw var20
            } else {
                val var16: org.rustlang.runtime.Pointer = var15
                val var30: MaybeUninit_i32 = org.rustlang.core.mono.Mono_ea4.`uninit$ea4195ee9043af34`()
                val var17: org.rustlang.runtime.Pointer = var16
                val var31: MaybeUninit_i32 = var30
                val var32: MaybeUninit_i32? = org.rustlang.core.mono.Mono_cd1.`replace$cd1b8fe2e050a5b4`(var17, var31)
                val var33: MaybeUninit_i32? = var32
                val var18: org.rustlang.runtime.Pointer? = thread_local.mono.Mono_0b7._constant_shared_798e0eaa5a1ef07b_2()
                return org.rustlang.core.mono.Mono_d10.`assume_init$d1012087e6374782`(var33, var18)
            }
        }
    }
}
