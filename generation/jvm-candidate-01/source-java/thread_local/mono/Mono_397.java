package thread_local.mono;

import org.rustlang.core.mono.Mono_5d8;
import org.rustlang.core.mono.Mono_9e1;
import org.rustlang.core.sync._rj_c_61746f6d6963;
import org.rustlang.runtime.Pointer;

public class Mono_397 {
   public static void drop$3971486a5e41e0b1$relative(Pointer var0, long var1, long var3) {
      var0 = Pointer.materializeRelative(var0, var1, var3);
      Pointer var5 = var0;
      String var6 = "thread_local/Entry_i32";
      String var7 = "present";
      String var8 = "org/rustlang/core/sync/atomic/PointerCodec_core_sync_atomic_Atomic_of_bool_1bytes_b305b4c3a1";
      Pointer var31 = var5.projectStructField(var6, var7, 4L, 1L, var8);
      Pointer var32 = _rj_c_61746f6d6963.get_mut$1fae68cc10e00c77(var31);
      Pointer var33 = var32;
      boolean var9 = var33.getBoolean();
      if (var9) {
         var0 = var0;
         var0 = var0;
         var8 = "thread_local/Entry_i32";
         var7 = "value";
         var6 = "org/rustlang/core/cell/PointerCodec_core_cell_UnsafeCell_of_core_mem_maybe_uninit_MaybeUninit_of_i32_4bytes_cd7fc00014";
         Pointer var17 = var0.projectStructField(var8, var7, 0L, 4L, var6);
         Pointer var18 = Mono_5d8.get$5d807bea8679399c(var17);
         Pointer var25 = var18;
         Pointer var26 = var25;
         Pointer var27 = var26.retype(0L, null);
         long var10 = Pointer.addr(var27);
         var10 &= 3L;
         var9 = Long.compareUnsigned(var10, 0L) == 0;
         var9 = var9;
         if (!var9) {
            var6 = "MisalignedPointerDereference (required: const <std::mem::MaybeUninit<T> as std::mem::SizedTypeProperties>::ALIGN, found: copy _11)";
            RuntimeException var23 = new RuntimeException(var6);
            throw var23;
         }

         Pointer var28 = var18;
         Pointer var29 = var28;
         Pointer var30 = var29.retype(0L, null);
         var10 = Pointer.addr(var30);
         var9 = Long.compareUnsigned(var10, 0L) == 0;
         var9 &= true;
         var9 ^= true;
         var9 = var9;
         if (!var9) {
            var6 = "NullReferenceConstructed";
            RuntimeException var21 = new RuntimeException(var6);
            throw var21;
         }

         Pointer var19 = var18;
         Mono_9e1.as_mut_ptr$9e10da048e984fe3(var19);
      }
   }

   public static void drop$3971486a5e41e0b1(Pointer var0) {
      drop$3971486a5e41e0b1$relative(var0, 0L, 0L);
   }
}
