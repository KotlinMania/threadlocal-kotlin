package thread_local.mono

import org.rustlang.core.marker.PhantomData_RefStr
 import org.rustlang.core.mem.maybe_uninit.MaybeUninit_i32
 import org.rustlang.core.mono.Mono_a0e
 import org.rustlang.core.mono.Mono_d7d
 import org.rustlang.core.panic.location.Location
 import org.rustlang.core.ptr.non_null.NonNull_Str
 import org.rustlang.core.result.Result_MutPtrthread_local_Entry_i32_MutPtrthread_local_Entry_i32
 import org.rustlang.core.sync._rj_c_61746f6d6963
 import org.rustlang.runtime.SliceView
 import org.rustlang.runtime.Utf8View
 

object Mono_d8d {
     // $VF: synthetic method
    private fun _constant_factory_eef146f5ee6ba683_0(): Location {
        return Location(
        NonNull_Str(
        Utf8View.fromJavaString(
        "/Volumes/stuff/Projects/kotlinmania/automation-artifacts/rust-jvm-j2k-experiment-20261024-task5/threadlocal-jvm-01/source/thread_local-1.1.9/src/lib.rs"
        )
        ), 
        233, 
        42, 
        PhantomData_RefStr()
        )
    }
    
     // $VF: synthetic method
    private fun _constant_factory_9d9341fc5b0c2137_1(): org.rustlang.runtime.Pointer? {
        return org.rustlang.runtime.Pointer.constantCell(
        "threadlocal_jvm_probe::constant::56456f8eb070717e", 
        thread_local.mono.Mono_d8d._constant_factory_eef146f5ee6ba683_0(), 
        24L, 
        "org/rustlang/core/panic/location/PointerCodec_core_panic_location_Location_24bytes_064a235d71", 
        8L
        )
    }
    
     // $VF: synthetic method
    private fun _constant_shared_9d9341fc5b0c2137_2(): org.rustlang.runtime.Pointer? {
        return org.rustlang.runtime.Pointer.sharedConstant("thread_local/mono/Mono_d8d#9d9341fc5b0c2137", "_constant_factory_9d9341fc5b0c2137_1") as org.rustlang.runtime.Pointer?
    }
    
     // $VF: Could not inline inconsistent finally blocks
 // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    fun `insert$d8d61639eb4ad4ba$relative`(var0: org.rustlang.runtime.Pointer, var1: kotlin.Long, var3: kotlin.Long, var5: thread_local.thread_id.Thread, var6: kotlin.Int): org.rustlang.runtime.Pointer {
        var var0: org.rustlang.runtime.Pointer = var0
        var var5: thread_local.thread_id.Thread = var5
        var0 = org.rustlang.runtime.Pointer.materializeRelative(var0, var1, var3)
        val var7: org.rustlang.runtime.Pointer = var0.projectStructField(
        "thread_local/ThreadLocal_i32", 
        "buckets", 
        0L, 
        504L, 
        "org/rustlang/core/PointerCodec_Array63_of_core_sync_atomic_Atomic_of_MutPtr_to_thread_local_Entry_of_i32_504bytes_7bcf98f08f"
        )
        var var8: String = "org/rustlang/core/sync/atomic/PointerCodec_core_sync_atomic_Atomic_of_MutPtr_to_thread_local_Entry_of_i32_8bytes_0ae79391a6"
        val var735: org.rustlang.runtime.Pointer? = org.rustlang.runtime.Pointer.retype(var7, 8L, var8)
        val var736: org.rustlang.runtime.Pointer? = var735
        val var737: SliceView = SliceView(var736, 0, 63L)
        val var738: SliceView = var737
        val var9: kotlin.Int = var738.length
        val var719: SliceView = var738
        var var720: MaybeUninit_i32 = var719.array as MaybeUninit_i32
        val var739: SliceView = var738
        val var10: kotlin.Int = var739.offset
        var720 = SliceView(var720, var10, var9)
        var720 = var720
        var var11: kotlin.Long = var5.bucket
        var var771: kotlin.Boolean = true
        
        label3884@ {
            try {
                var740 = thread_local.mono.Mono_d8d._constant_shared_9d9341fc5b0c2137_2()
            }catch (var681: Throwable) {
                break@label3884 
            }
            
            var771 = true
            
            try {
                var741 = Mono_a0e.`get_unchecked$a0ef3c9948713653`(var720, var11, var740)
            }finally {
                break@label3884 
            }
            
            var720 = org.rustlang.core.sync.atomic.Ordering.Acquire()
            var720 = var720
            var771 = true
            
            val var13: org.rustlang.runtime.Pointer
            try {
                var13 = var741
            }finally {
                break@label3884 
            }
            
            var771 = true
            
            try {
                var720 = var720
            }finally {
                break@label3884 
            }
            
            var771 = true
            
            try {
                var720 = org.rustlang.core.mono.Mono_527.`load$52790acf7ab5121f`(var13, var720)
            }finally {
                break@label3884 
            }
            
            var720 = var720
            var720 = var720
            val var785: String = "thread_local/PointerCodec_thread_local_Entry_of_i32_8bytes_4629db784a"
            var13 = var720.retype(8L, var785)
            var771 = true
            
            try {
                var764 = org.rustlang.runtime.Pointer.is_null(var13)
            }finally {
                break@label3884 
            }
            
            val var729: thread_local.thread_id.Thread = var5
            val var16: org.rustlang.runtime.Pointer
            val var17: thread_local.thread_id.Thread
            val var18: org.rustlang.runtime.Pointer
            if (var764) {
                val var15: thread_local.thread_id.Thread = var5
                var11 = var15.bucket_size
                var771 = true
                
                try {
                    var800 = thread_local.mono.Mono_ca0.`allocate_bucket$ca00b263774e031f`(var11)
                }finally {
                    break@label3884 
                }
                
                var771 = true
                
                val var14: org.rustlang.runtime.Pointer
                try {
                    var14 = org.rustlang.runtime.Pointer.nullPointer(8L)
                }finally {
                    break@label3884 
                }
                
                val var787: org.rustlang.core.sync.atomic.Ordering.AcqRel = org.rustlang.core.sync.atomic.Ordering.AcqRel()
                val var788: org.rustlang.core.sync.atomic.Ordering? = var787
                var var19: org.rustlang.core.sync.atomic.Ordering? = org.rustlang.core.sync.atomic.Ordering.Acquire()
                var19 = var19
                var771 = true
                
                try {
                    var742 = var741
                }finally {
                    break@label3884 
                }
                
                var771 = true
                
                try {
                    var14 = var14
                }finally {
                    break@label3884 
                }
                
                var771 = true
                
                val var20: org.rustlang.runtime.Pointer
                try {
                    var20 = var800
                }finally {
                    break@label3884 
                }
                
                var771 = true
                
                try {
                    var789 = var788
                }finally {
                    break@label3884 
                }
                
                var771 = true
                
                try {
                    var19 = var19
                }finally {
                    break@label3884 
                }
                
                var771 = true
                
                try {
                    var824 = org.rustlang.core.mono.Mono_e09.`compare_exchange$e0961e9b061f68a9`(var742, var14, var20, var789, var19)
                }finally {
                    break@label3884 
                }
                
                val var790: Result_MutPtrthread_local_Entry_i32_MutPtrthread_local_Entry_i32? = var824
                var11 = Result_MutPtrthread_local_Entry_i32_MutPtrthread_local_Entry_i32._unionDiscriminant(var790)
                val var743: org.rustlang.runtime.Pointer
                if (var11 != 0L) {
                    if (var11 != 1L) {
                        val var684: String = "Unreachable code reached"
                        val var685: RuntimeException = RuntimeException(var684)
                        throw var685
                    }
                    
                    val var825: Result_MutPtrthread_local_Entry_i32_MutPtrthread_local_Entry_i32? = var824
                    val var826: Result_MutPtrthread_local_Entry_i32_MutPtrthread_local_Entry_i32.Err = var825 as Result_MutPtrthread_local_Entry_i32_MutPtrthread_local_Entry_i32.Err
                    val bucket_ptrx: org.rustlang.runtime.Pointer = org.rustlang.runtime.Pointer.materializeRelative(var826.value, var826.`value$rcj$elementOffset`, var826.`value$rcj$byteOffset`)
                    var5 = var5
                    var11 = var5.bucket_size
                    var771 = true
                    
                    try {
                        var801 = var800
                    }finally {
                        break@label3884 
                    }
                    
                    var771 = true
                    
                    try {
                        thread_local.mono.Mono_efe.`deallocate_bucket$efe7474d7c64195b`(var801, var11)
                    }finally {
                        break@label3884 
                    }
                    
                    val var828: org.rustlang.runtime.Pointer = bucket_ptrx
                    val var829: org.rustlang.runtime.Pointer = var828
                    var0 = var0
                    var14 = var829
                    var743 = var0
                } else {
                    var13 = var800
                    var13 = var13
                    var20 = var0
                    var14 = var13
                    var743 = var20
                }
                
                var14 = var14
                var14 = var14
                val var686: String = "thread_local/PointerCodec_thread_local_Entry_of_i32_8bytes_4629db784a"
                var0 = var14.retype(8L, var686)
                var0 = var0
                var16 = var0
                var18 = var743
                var17 = var729
            } else {
                var13 = var13
                var13 = var13
                val var799: thread_local.thread_id.Thread = var5
                val var802: org.rustlang.runtime.Pointer = var0
                var16 = var13
                var18 = var802
                var17 = var799
            }
            
            var16 = var16
            var17 = var17
            var11 = var17.index
            var771 = true
            
            try {
                var16 = org.rustlang.runtime.Pointer.add(var16, var11)
            }finally {
                break@label3884 
            }
            
            val var809: org.rustlang.runtime.Pointer = var16
            val var810: org.rustlang.runtime.Pointer = var809
            val var811: org.rustlang.runtime.Pointer? = var810.retype(0L, null)
            var11 = org.rustlang.runtime.Pointer.addr(var811)
            var11 = var11 and 3L
            var var765: kotlin.Boolean = Long.compareUnsigned(var11, 0L) === 0
            var765 = var765
            if (!var765) {
                val var704: String = "MisalignedPointerDereference (required: const <thread_local::Entry<T> as std::mem::SizedTypeProperties>::ALIGN, found: copy _53)"
                val var705: RuntimeException = RuntimeException(var704)
                throw var705
            }
            
            val var812: org.rustlang.runtime.Pointer = var16
            val var813: org.rustlang.runtime.Pointer = var812
            val var814: org.rustlang.runtime.Pointer? = var813.retype(0L, null)
            var11 = org.rustlang.runtime.Pointer.addr(var814)
            var765 = Long.compareUnsigned(var11, 0L) === 0
            var765 = var765 and true
            var765 = var765 xor true
            var765 = var765
            if (!var765) {
                val var702: String = "NullReferenceConstructed"
                val var703: RuntimeException = RuntimeException(var702)
                throw var703
            }
            
            var16 = var16
            val var815: org.rustlang.runtime.Pointer = var16
            var8 = "thread_local/Entry_i32"
            val var730: String = "value"
            val var689: String = "org/rustlang/core/cell/PointerCodec_core_cell_UnsafeCell_of_core_mem_maybe_uninit_MaybeUninit_of_i32_4bytes_cd7fc00014"
            var0 = var815.projectStructField(var8, var730, 0L, 4L, var689)
            var771 = true
            
            try {
                var0 = org.rustlang.core.mono.Mono_5d8.`get$5d807bea8679399c`(var0)
            }finally {
                break@label3884 
            }
            
            var771 = false
            
            try {
                var720 = org.rustlang.core.mono.Mono_dd5.`new$dd50d1059ee8d7e4`(var6)
            }finally {
                break@label3884 
            }
            
            var771 = false
            
            try {
                var745 = var0
            }finally {
                break@label3884 
            }
            
            val var746: org.rustlang.runtime.Pointer = var745
            var771 = false
            
            try {
                var720 = var720
            }finally {
                break@label3884 
            }
            
            var720 = var720
            var771 = false
            
            try {
                var746.set(var720)
            }finally {
                break@label3884 
            }
            
            var16 = var16
            var16 = var16
            val var734: String = "thread_local/Entry_i32"
            var8 = "present"
            val var816: String = "org/rustlang/core/sync/atomic/PointerCodec_core_sync_atomic_Atomic_of_bool_1bytes_b305b4c3a1"
            val var817: org.rustlang.runtime.Pointer = var16.projectStructField(var734, var8, 4L, 1L, var816)
            val var748: org.rustlang.core.sync.atomic.Ordering.Release = org.rustlang.core.sync.atomic.Ordering.Release()
            val var749: org.rustlang.core.sync.atomic.Ordering? = var748
            var771 = false
            
            try {
                _rj_c_61746f6d6963.`store$386714e2e6cd1183`(var817, true, var749)
            }finally {
                break@label3884 
            }
            
            var18 = var18
            var18 = var18.projectStructField(
            "thread_local/ThreadLocal_i32", "values", 504L, 8L, "org/rustlang/core/sync/atomic/PointerCodec_core_sync_atomic_Atomic_of_usize_8bytes_e040fd2cd8"
            )
            val var750: org.rustlang.core.sync.atomic.Ordering.Release = org.rustlang.core.sync.atomic.Ordering.Release()
            val var751: org.rustlang.core.sync.atomic.Ordering? = var750
            var771 = false
            
            try {
                _rj_c_61746f6d6963.`fetch_add$28b19f0d7993dbc4`(var18, 1L, var751)
            }finally {
                break@label3884 
            }
            
            val var752: org.rustlang.runtime.Pointer = var0
            val var753: org.rustlang.runtime.Pointer = var752
            val var754: org.rustlang.runtime.Pointer? = var753.retype(0L, null)
            var11 = org.rustlang.runtime.Pointer.addr(var754)
            var11 = var11 and 3L
            var var707: kotlin.Boolean = Long.compareUnsigned(var11, 0L) === 0
            var707 = var707
            if (!var707) {
                val var700: String = "MisalignedPointerDereference (required: const <std::mem::MaybeUninit<T> as std::mem::SizedTypeProperties>::ALIGN, found: copy _48)"
                val var701: RuntimeException = RuntimeException(var700)
                throw var701
            }
            
            val var755: org.rustlang.runtime.Pointer = var0
            val var756: org.rustlang.runtime.Pointer = var755
            val var757: org.rustlang.runtime.Pointer? = var756.retype(0L, null)
            var11 = org.rustlang.runtime.Pointer.addr(var757)
            var707 = Long.compareUnsigned(var11, 0L) === 0
            var707 = var707 and true
            var707 = var707 xor true
            var707 = var707
            if (!var707) {
                val var698: String = "NullReferenceConstructed"
                val var699: RuntimeException = RuntimeException(var698)
                throw var699
            }
            
            var0 = var0
            var771 = false
            
            try {
                var0 = Mono_d7d.`as_ptr$d7d94733bfac9df3`(var0)
            }finally {
                break@label3884 
            }
            
            val var758: org.rustlang.runtime.Pointer = var0
            val var759: org.rustlang.runtime.Pointer = var758
            val var760: org.rustlang.runtime.Pointer? = var759.retype(0L, null)
            var11 = org.rustlang.runtime.Pointer.addr(var760)
            var11 = var11 and 3L
            var707 = Long.compareUnsigned(var11, 0L) === 0
            var707 = var707
            if (!var707) {
                val var696: String = "MisalignedPointerDereference (required: const <T as std::mem::SizedTypeProperties>::ALIGN, found: copy _43)"
                val var697: RuntimeException = RuntimeException(var696)
                throw var697
            }
            
            val var761: org.rustlang.runtime.Pointer = var0
            val var762: org.rustlang.runtime.Pointer = var761
            val var763: org.rustlang.runtime.Pointer? = var762.retype(0L, null)
            var11 = org.rustlang.runtime.Pointer.addr(var763)
            var707 = Long.compareUnsigned(var11, 0L) === 0
            var707 = var707 and true
            var707 = var707 xor true
            var707 = var707
            if (!var707) {
                val var694: String = "NullReferenceConstructed"
                val var695: RuntimeException = RuntimeException(var694)
                throw var695
            }
            
            return var0
        }
        
        var var820: Throwable
        if (var771) {
            var820 = var681
        } else {
            var820 = var681
        }
        
        var820 = var820
        throw var820
    }
    
    fun `insert$d8d61639eb4ad4ba`(var0: org.rustlang.runtime.Pointer, var1: thread_local.thread_id.Thread, var2: kotlin.Int): org.rustlang.runtime.Pointer {
        return thread_local.mono.Mono_d8d.`insert$d8d61639eb4ad4ba$relative`(var0, 0L, 0L, var1, var2)
    }
}
