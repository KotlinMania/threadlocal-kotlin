package thread_local.mono

import org.rustlang.core.Tuple_Ptrorg_rustlang_core_option_Option_Refi32
 import org.rustlang.core.fmt.Arguments
 import org.rustlang.core.fmt.rt.Argument
 import org.rustlang.core.mono.Mono_3c3
 import org.rustlang.core.mono.Mono_f4f
 import org.rustlang.core.option.Option_Refi32
 import org.rustlang.core.result.Result_Unit_core_fmt_Error
 import org.rustlang.runtime.MemoryBytes
 import org.rustlang.runtime.SliceView
 

object Mono_cb9 {
    fun `fmt$cb90ab1cbccf359b$relative`(var0: org.rustlang.runtime.Pointer?, var1: kotlin.Long, var3: kotlin.Long, var5: org.rustlang.runtime.Pointer?, var6: kotlin.Long, var8: kotlin.Long): Result_Unit_core_fmt_Error? {
        var var0: org.rustlang.runtime.Pointer? = var0
        var var5: org.rustlang.runtime.Pointer? = var5
        var0 = org.rustlang.runtime.Pointer.materializeRelative(var0, var1, var3)
        var5 = org.rustlang.runtime.Pointer.materializeRelative(var5, var6, var8)
        val var10: String = "org/rustlang/core/option/PointerCodec_core_option_Option_of_Ref_to_i32_8bytes_d91198de95"
        val var26: org.rustlang.runtime.Pointer = org.rustlang.runtime.Pointer.cellAligned(null, 8, var10, 8)
        val var11: String = "org/rustlang/core/PointerCodec_Array1_of_core_fmt_rt_Argument_16bytes_868e71a4e2"
        val var34: org.rustlang.runtime.Pointer = org.rustlang.runtime.Pointer.cellAligned(null, 16, var11, 8)
        val var19: Option_Refi32? = thread_local.mono.Mono_132.`get$132510163cb0f5fd`(var0)
        val var12: org.rustlang.runtime.Pointer = var26
        val var20: Option_Refi32? = var19
        var12.set(var20)
        val var27: org.rustlang.runtime.Pointer = var26
        val var28: Tuple_Ptrorg_rustlang_core_option_Option_Refi32 = Tuple_Ptrorg_rustlang_core_option_Option_Refi32(var27)
        val var29: org.rustlang.runtime.Pointer? = org.rustlang.runtime.Pointer.materializeRelative(var28.field0, var28.`field0$rcj$elementOffset`, var28.`field0$rcj$byteOffset`)
        val var30: Argument = Mono_f4f.`new_debug$f4fad8d297a46dcb`(var29)
        val var21: Array<Argument?> = kotlin.arrayOfNulls<Argument>(1)
        val var31: Argument = var30
        var21[0] = var31
        val var32: org.rustlang.runtime.Pointer = var34
        val var33: org.rustlang.runtime.Pointer = var32
        val var22: Array<Argument?> = var21
        var33.set(var22)
        val var10003: kotlin.ByteArray = kotlin.ByteArray(32)
        MemoryBytes.fillConstant(var10003, 0, "\u001aThreadLocal { local_data: À\u0002 }\u0000")
        val var23: SliceView = SliceView(
        org.rustlang.runtime.Pointer.retype(
        org.rustlang.runtime.Pointer.constantCell(
        "threadlocal_jvm_probe::memory::7ec5e288c01e7f49", var10003 as Object, 32L, "org/rustlang/core/PointerCodec_Array32_of_u8_32bytes_d20289c0ef", 1L
        ), 
        1L, 
        null
        ), 
        0, 
        32L
        )
        val var35: org.rustlang.runtime.Pointer = var34
        val var36: org.rustlang.runtime.Pointer = var35
        var var37: Array<Argument?> = var36.getObject() as Array<Argument?>
        var37 = org.rustlang.runtime.Pointer.arrayCarrier(var37, "[Lorg/rustlang/core/fmt/rt/Argument;") as Array<Argument?>
        val var13: kotlin.Int = var37.size
        var37 = var37
        val var40: SliceView = SliceView(var37, 0, var13)
        val var41: SliceView = var40
        val var42: Arguments = Mono_3c3.`new$3c33f443c9133f86`(var23, var41)
        var5 = var5
        val var43: Arguments = var42
        return org.rustlang.core._rj_c_666d74.`write_fmt$7aa40c26e398ca10`(var5, var43)
    }
    
    fun `fmt$cb90ab1cbccf359b`(var0: org.rustlang.runtime.Pointer?, var1: org.rustlang.runtime.Pointer?): Result_Unit_core_fmt_Error? {
        return thread_local.mono.Mono_cb9.`fmt$cb90ab1cbccf359b$relative`(var0, 0L, 0L, var1, 0L, 0L)
    }
}
