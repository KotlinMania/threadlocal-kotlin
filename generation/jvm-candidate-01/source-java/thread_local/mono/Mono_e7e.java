package thread_local.mono;

import org.rustlang.core.Tuple_Ptrthread_local_Entry_i32;
import org.rustlang.core.mono.Mono_5d8;
import org.rustlang.core.mono.Mono_9e1;
import org.rustlang.runtime.Pointer;

public class Mono_e7e {
   public static Pointer Closure_eb645039637dbe3e(Tuple_Ptrthread_local_Entry_i32 var0) {
      Pointer var9 = Pointer.materializeRelative(var0.field0, var0.field0$rcj$elementOffset, var0.field0$rcj$byteOffset);
      Pointer var10 = var9;
      String var1 = "thread_local/Entry_i32";
      String var2 = "value";
      String var3 = "org/rustlang/core/cell/PointerCodec_core_cell_UnsafeCell_of_core_mem_maybe_uninit_MaybeUninit_of_i32_4bytes_cd7fc00014";
      Pointer var23 = var10.projectStructField(var1, var2, 0L, 4L, var3);
      Pointer var24 = Mono_5d8.get$5d807bea8679399c(var23);
      Pointer var11 = var24;
      Pointer var12 = var11;
      Pointer var13 = var12.retype(0L, null);
      long var4 = Pointer.addr(var13);
      var4 &= 3L;
      boolean var6 = Long.compareUnsigned(var4, 0L) == 0;
      var6 = var6;
      if (!var6) {
         var3 = "MisalignedPointerDereference (required: const <std::mem::MaybeUninit<T> as std::mem::SizedTypeProperties>::ALIGN, found: copy _13)";
         RuntimeException var34 = new RuntimeException(var3);
         throw var34;
      } else {
         Pointer var14 = var24;
         Pointer var15 = var14;
         Pointer var16 = var15.retype(0L, null);
         var4 = Pointer.addr(var16);
         var6 = Long.compareUnsigned(var4, 0L) == 0;
         var6 &= true;
         var6 ^= true;
         var6 = var6;
         if (!var6) {
            var3 = "NullReferenceConstructed";
            RuntimeException var32 = new RuntimeException(var3);
            throw var32;
         } else {
            Pointer var25 = var24;
            Pointer var26 = Mono_9e1.as_mut_ptr$9e10da048e984fe3(var25);
            Pointer var17 = var26;
            Pointer var18 = var17;
            Pointer var19 = var18.retype(0L, null);
            var4 = Pointer.addr(var19);
            var4 &= 3L;
            var6 = Long.compareUnsigned(var4, 0L) == 0;
            var6 = var6;
            if (!var6) {
               var3 = "MisalignedPointerDereference (required: const <T as std::mem::SizedTypeProperties>::ALIGN, found: copy _8)";
               RuntimeException var30 = new RuntimeException(var3);
               throw var30;
            } else {
               Pointer var20 = var26;
               Pointer var21 = var20;
               Pointer var22 = var21.retype(0L, null);
               var4 = Pointer.addr(var22);
               var6 = Long.compareUnsigned(var4, 0L) == 0;
               var6 &= true;
               var6 ^= true;
               var6 = var6;
               if (!var6) {
                  var3 = "NullReferenceConstructed";
                  RuntimeException var28 = new RuntimeException(var3);
                  throw var28;
               } else {
                  return var26;
               }
            }
         }
      }
   }
}
