package thread_local.mono;

import org.rustlang.core.Tuple_Ptrorg_rustlang_core_option_Option_Refi32;
import org.rustlang.core._rj_c_666d74;
import org.rustlang.core.fmt.Arguments;
import org.rustlang.core.fmt.rt.Argument;
import org.rustlang.core.mono.Mono_3c3;
import org.rustlang.core.mono.Mono_f4f;
import org.rustlang.core.option.Option_Refi32;
import org.rustlang.core.result.Result_Unit_core_fmt_Error;
import org.rustlang.runtime.MemoryBytes;
import org.rustlang.runtime.Pointer;
import org.rustlang.runtime.SliceView;

public class Mono_cb9 {
   public static Result_Unit_core_fmt_Error fmt$cb90ab1cbccf359b$relative(Pointer var0, long var1, long var3, Pointer var5, long var6, long var8) {
      var0 = Pointer.materializeRelative(var0, var1, var3);
      var5 = Pointer.materializeRelative(var5, var6, var8);
      String var10 = "org/rustlang/core/option/PointerCodec_core_option_Option_of_Ref_to_i32_8bytes_d91198de95";
      Pointer var26 = Pointer.cellAligned(null, 8, var10, 8);
      String var11 = "org/rustlang/core/PointerCodec_Array1_of_core_fmt_rt_Argument_16bytes_868e71a4e2";
      Pointer var34 = Pointer.cellAligned(null, 16, var11, 8);
      Option_Refi32 var19 = Mono_132.get$132510163cb0f5fd(var0);
      Pointer var12 = var26;
      Option_Refi32 var20 = var19;
      var12.set(var20);
      Pointer var27 = var26;
      Tuple_Ptrorg_rustlang_core_option_Option_Refi32 var28 = new Tuple_Ptrorg_rustlang_core_option_Option_Refi32(var27);
      Pointer var29 = Pointer.materializeRelative(var28.field0, var28.field0$rcj$elementOffset, var28.field0$rcj$byteOffset);
      Argument var30 = Mono_f4f.new_debug$f4fad8d297a46dcb(var29);
      Argument[] var21 = new Argument[1];
      Argument var31 = var30;
      var21[0] = var31;
      Pointer var32 = var34;
      Pointer var33 = var32;
      Argument[] var22 = var21;
      var33.set(var22);
      byte[] var10003 = new byte[32];
      MemoryBytes.fillConstant(var10003, 0, "\u001aThreadLocal { local_data: À\u0002 }\u0000");
      SliceView var23 = new SliceView(
         Pointer.retype(
            Pointer.constantCell(
               "threadlocal_jvm_probe::memory::7ec5e288c01e7f49", (Object)var10003, 32L, "org/rustlang/core/PointerCodec_Array32_of_u8_32bytes_d20289c0ef", 1L
            ),
            1L,
            null
         ),
         0,
         32L
      );
      Pointer var35 = var34;
      Pointer var36 = var35;
      Argument[] var37 = (Argument[])var36.getObject();
      var37 = (Argument[])Pointer.arrayCarrier(var37, "[Lorg/rustlang/core/fmt/rt/Argument;");
      int var13 = var37.length;
      var37 = var37;
      SliceView var40 = new SliceView(var37, 0, var13);
      SliceView var41 = var40;
      Arguments var42 = Mono_3c3.new$3c33f443c9133f86(var23, var41);
      var5 = var5;
      Arguments var43 = var42;
      return _rj_c_666d74.write_fmt$7aa40c26e398ca10(var5, var43);
   }

   public static Result_Unit_core_fmt_Error fmt$cb90ab1cbccf359b(Pointer var0, Pointer var1) {
      return fmt$cb90ab1cbccf359b$relative(var0, 0L, 0L, var1, 0L, 0L);
   }
}
