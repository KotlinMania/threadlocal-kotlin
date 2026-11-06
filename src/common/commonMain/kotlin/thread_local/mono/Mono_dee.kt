package thread_local.mono

import org.rustlang.core.marker.PhantomData_RefStr
 import org.rustlang.core.mono.Mono_a0e
 import org.rustlang.core.mono.Mono_d7d
 import org.rustlang.core.option.Option_Refi32
 import org.rustlang.core.panic.location.Location
 import org.rustlang.core.ptr.non_null.NonNull_Str
 import org.rustlang.core.sync._rj_c_61746f6d6963
 import org.rustlang.runtime.SliceView
 import org.rustlang.runtime.Utf8View
 

object Mono_dee {
     // $VF: synthetic method
    private fun _constant_factory_ac0a89cb49853937_0(): Location {
        return Location(
        NonNull_Str(
        Utf8View.fromJavaString(
        "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/lib.rs"
        )
        ), 
        217, 
        22, 
        PhantomData_RefStr()
        )
    }
    
     // $VF: synthetic method
    private fun _constant_factory_34050324b413337e_1(): org.rustlang.runtime.Pointer? {
        return org.rustlang.runtime.Pointer.constantCell(
        "threadlocal_jvm_probe::constant::cd387f5f4f5d5632", 
        thread_local.mono.Mono_dee._constant_factory_ac0a89cb49853937_0(), 
        24L, 
        "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71", 
        8L
        )
    }
    
     // $VF: synthetic method
    private fun _constant_shared_34050324b413337e_2(): org.rustlang.runtime.Pointer? {
        return org.rustlang.runtime.Pointer.sharedConstant("thread_local/mono/Mono_dee#34050324b413337e", "_constant_factory_34050324b413337e_1") as org.rustlang.runtime.Pointer?
    }
    
    fun `get_inner$deee656b5ea6e8b5$relative`(var0: org.rustlang.runtime.Pointer, var1: kotlin.Long, var3: kotlin.Long, var5: thread_local.thread_id.Thread): Option_Refi32 {
        var var0: org.rustlang.runtime.Pointer = var0
        var var5: thread_local.thread_id.Thread = var5
        var0 = org.rustlang.runtime.Pointer.materializeRelative(var0, var1, var3)
        var0 = var0.projectStructField(
        "thread_local/ThreadLocal_i32", 
        "buckets", 
        0L, 
        504L, 
        "org/rustlang/core/PointerCodec_Array63_of_core_sync_atomic_Atomic_of_MutPtr_to_thread_local_Entry_of_i32_504bytes_7bcf98f08f"
        )
        val var6: String = "org/rustlang/core/sync/atomic/PointerCodec_core_sync_atomic_Atomic_of_MutPtr_to_thread_local_Entry_of_i32_8bytes_0ae79391a6"
        val var72: org.rustlang.runtime.Pointer? = org.rustlang.runtime.Pointer.retype(var0, 8L, var6)
        val var73: org.rustlang.runtime.Pointer? = var72
        val var74: SliceView = SliceView(var73, 0, 63L)
        val var75: SliceView = var74
        val var7: kotlin.Int = var75.length
        val var19: SliceView = var75
        var var20: SliceView? = var19.array as SliceView?
        val var76: SliceView = var75
        val var8: kotlin.Int = var76.offset
        var20 = SliceView(var20, var8, var7)
        var20 = var20
        var var9: kotlin.Long = var5.bucket
        val var77: org.rustlang.runtime.Pointer? = thread_local.mono.Mono_dee._constant_shared_34050324b413337e_2()
        val var78: org.rustlang.runtime.Pointer? = Mono_a0e.`get_unchecked$a0ef3c9948713653`(var20, var9, var77)
        val var23: org.rustlang.core.sync.atomic.Ordering.Acquire = org.rustlang.core.sync.atomic.Ordering.Acquire()
        val var24: org.rustlang.core.sync.atomic.Ordering = var23
        val var79: org.rustlang.runtime.Pointer? = var78
        val var80: org.rustlang.runtime.Pointer = org.rustlang.core.mono.Mono_527.`load$52790acf7ab5121f`(var79, var24)
        val var25: org.rustlang.runtime.Pointer? = var80
        var var86: kotlin.Boolean = org.rustlang.runtime.Pointer.is_null(var25)
        val var12: Option_Refi32
        if (var86) {
            val var40: Option_Refi32.None = Option_Refi32.None()
            val var41: Option_Refi32 = var40
            val var42: Option_Refi32 = var41
            var12 = var42
        } else {
            var5 = var5
            var9 = var5.index
            val var81: org.rustlang.runtime.Pointer = var80
            val var82: org.rustlang.runtime.Pointer = org.rustlang.runtime.Pointer.add(var81, var9)
            val var44: org.rustlang.runtime.Pointer = var82
            val var45: org.rustlang.runtime.Pointer = var44
            val var46: org.rustlang.runtime.Pointer? = var45.retype(0L, null)
            var9 = org.rustlang.runtime.Pointer.addr(var46)
            var9 = var9 and 3L
            var86 = Long.compareUnsigned(var9, 0L) === 0
            var86 = var86
            if (!var86) {
                val var70: String = "MisalignedPointerDereference (required: const <thread_local::Entry<T> as std::mem::SizedTypeProperties>::ALIGN, found: copy _32)"
                val var71: RuntimeException = RuntimeException(var70)
                throw var71
            }
            
            val var47: org.rustlang.runtime.Pointer = var82
            val var48: org.rustlang.runtime.Pointer = var47
            val var49: org.rustlang.runtime.Pointer? = var48.retype(0L, null)
            var9 = org.rustlang.runtime.Pointer.addr(var49)
            var86 = Long.compareUnsigned(var9, 0L) === 0
            var86 = var86 and true
            var86 = var86 xor true
            var86 = var86
            if (!var86) {
                val var68: String = "NullReferenceConstructed"
                val var69: RuntimeException = RuntimeException(var68)
                throw var69
            }
            
            val entryx: org.rustlang.runtime.Pointer = var82
            val var50: org.rustlang.runtime.Pointer = entryx
            val var26: String = "thread_local/Entry_i32"
            var var11: String = "present"
            val var122: String = "org/rustlang/core/sync/atomic/PointerCodec_core_sync_atomic_Atomic_of_bool_1bytes_b305b4c3a1"
            val var123: org.rustlang.runtime.Pointer? = var50.projectStructField(var26, var11, 4L, 1L, var122)
            val var116: org.rustlang.core.sync.atomic.Ordering.Relaxed = org.rustlang.core.sync.atomic.Ordering.Relaxed()
            val var117: org.rustlang.core.sync.atomic.Ordering = var116
            var86 = _rj_c_61746f6d6963.`load$08fdb5e1d00f4180`(var123, var117)
            if (var86) {
                val var84: org.rustlang.runtime.Pointer = entryx
                val var85: org.rustlang.runtime.Pointer = var84
                var11 = "thread_local/Entry_i32"
                val var27: String = "value"
                val var51: String = "org/rustlang/core/cell/PointerCodec_core_cell_UnsafeCell_of_core_mem_maybe_uninit_MaybeUninit_of_i32_4bytes_cd7fc00014"
                val var52: org.rustlang.runtime.Pointer? = var85.projectStructField(var11, var27, 0L, 4L, var51)
                val var53: org.rustlang.runtime.Pointer = org.rustlang.core.mono.Mono_5d8.`get$5d807bea8679399c`(var52)
                val var28: org.rustlang.runtime.Pointer = var53
                val var29: org.rustlang.runtime.Pointer = var28
                val var30: org.rustlang.runtime.Pointer? = var29.retype(0L, null)
                var9 = org.rustlang.runtime.Pointer.addr(var30)
                var9 = var9 and 3L
                var86 = Long.compareUnsigned(var9, 0L) === 0
                var86 = var86
                if (!var86) {
                    val var66: String = "MisalignedPointerDereference (required: const <std::mem::MaybeUninit<T> as std::mem::SizedTypeProperties>::ALIGN, found: copy _27)"
                    val var67: RuntimeException = RuntimeException(var66)
                    throw var67
                }
                
                val var31: org.rustlang.runtime.Pointer = var53
                val var32: org.rustlang.runtime.Pointer = var31
                val var33: org.rustlang.runtime.Pointer? = var32.retype(0L, null)
                var9 = org.rustlang.runtime.Pointer.addr(var33)
                var86 = Long.compareUnsigned(var9, 0L) === 0
                var86 = var86 and true
                var86 = var86 xor true
                var86 = var86
                if (!var86) {
                    val var64: String = "NullReferenceConstructed"
                    val var65: RuntimeException = RuntimeException(var64)
                    throw var65
                }
                
                val var54: org.rustlang.runtime.Pointer = var53
                val var55: org.rustlang.runtime.Pointer = Mono_d7d.`as_ptr$d7d94733bfac9df3`(var54)
                val var34: org.rustlang.runtime.Pointer = var55
                val var35: org.rustlang.runtime.Pointer = var34
                val var36: org.rustlang.runtime.Pointer? = var35.retype(0L, null)
                var9 = org.rustlang.runtime.Pointer.addr(var36)
                var9 = var9 and 3L
                var86 = Long.compareUnsigned(var9, 0L) === 0
                var86 = var86
                if (!var86) {
                    val var62: String = "MisalignedPointerDereference (required: const <T as std::mem::SizedTypeProperties>::ALIGN, found: copy _22)"
                    val var63: RuntimeException = RuntimeException(var62)
                    throw var63
                }
                
                val var37: org.rustlang.runtime.Pointer = var55
                val var38: org.rustlang.runtime.Pointer = var37
                val var39: org.rustlang.runtime.Pointer? = var38.retype(0L, null)
                var9 = org.rustlang.runtime.Pointer.addr(var39)
                var86 = Long.compareUnsigned(var9, 0L) === 0
                var86 = var86 and true
                var86 = var86 xor true
                var86 = var86
                if (!var86) {
                    val var60: String = "NullReferenceConstructed"
                    val var61: RuntimeException = RuntimeException(var60)
                    throw var61
                }
                
                val var56: org.rustlang.runtime.Pointer = var55
                val var57: Option_Refi32.Some = Option_Refi32.Some(var56)
                val var58: Option_Refi32 = var57
                val var59: Option_Refi32 = var58
                var12 = var59
            } else {
                val var119: Option_Refi32.None = Option_Refi32.None()
                val var120: Option_Refi32 = var119
                val var121: Option_Refi32 = var120
                var12 = var121
            }
        }
        
        return var12
    }
    
    fun `get_inner$deee656b5ea6e8b5`(var0: org.rustlang.runtime.Pointer, var1: thread_local.thread_id.Thread): Option_Refi32 {
        return thread_local.mono.Mono_dee.`get_inner$deee656b5ea6e8b5$relative`(var0, 0L, 0L, var1)
    }
}
