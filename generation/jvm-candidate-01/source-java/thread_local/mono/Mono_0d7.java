package thread_local.mono;

import org.rustlang.core.Tuple_org_rustlang_core_option_Option_MutRefcore_option_Option_core_cell_Cell_core_option_Option_thread_local_thread_id_Thread;
import org.rustlang.core.option.Option_MutRefcore_option_Option_core_cell_Cell_core_option_Option_thread_local_thread_id_Thread;
import org.rustlang.runtime.Pointer;
import org.rustlang.std.mono.Mono_784;
import thread_local.Closure_fff852e3be0243b9;
import thread_local.ThreadLocal_i32;
import thread_local.thread_id.THREAD.__RUST_STD_INTERNAL_VAL$fdae8e654b9477a5$Static;

public class Mono_0d7 {
   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public static void clear$0d795785de6b9a3b$relative(Pointer var0, long var1, long var3) {
      var0 = Pointer.materializeRelative(var0, var1, var3);
      ThreadLocal_i32 var5 = Mono_a23.new$a23c7d19b8e6075f();
      ThreadLocal_i32 var6 = var5;
      ThreadLocal_i32 var7 = var6;

      label477: {
         label481: {
            try {
               var110 = var0;
            } catch (Throwable var104) {
               break label481;
            }

            Pointer var111 = var110;
            ThreadLocal_i32 var8 = var5;
            var7 = var8;

            try {
               var116 = "thread_local/ThreadLocal_i32";
            } finally {
               break label481;
            }

            ThreadLocal_i32 var9 = var5;
            var7 = var9;

            try {
               var9 = (ThreadLocal_i32)var111.getObjectAs(var116);
            } finally {
               break label481;
            }

            var8 = var5;
            var7 = var8;

            try {
               var8 = var9;
            } finally {
               break label481;
            }

            var9 = var5;
            var7 = var9;

            try {
               var122 = "thread_local/ThreadLocal_i32";
            } finally {
               break label481;
            }

            var6 = var5;
            var7 = var6;

            try {
               var113 = "drop";
            } finally {
               break label481;
            }

            ThreadLocal_i32 var10 = var5;
            var7 = var10;

            try {
               var123 = "(Lthread_local/ThreadLocal_i32;)V";
            } finally {
               break label481;
            }

            ThreadLocal_i32 var11 = var5;
            var7 = var11;

            try {
               var124 = "_rust_drop_fields";
            } finally {
               break label481;
            }

            var8 = var8;
            ThreadLocal_i32 var12 = var5;
            var7 = var12;

            label444:
            try {
               Pointer.dropAdtWithCleanup(var8, var122, var113, var123, var124);
               break label477;
            } finally {
               break label444;
            }
         }

         var0 = var0;
         var0 = var0;
         var7 = var7;
         var7 = var7;
         var0.set(var7);
         throw var104;
      }

      Pointer var125 = var0;
      var125 = var125;
      var5 = var5;
      var5 = var5;
      var125.set(var5);
   }

   public static void clear$0d795785de6b9a3b(Pointer var0) {
      clear$0d795785de6b9a3b$relative(var0, 0L, 0L);
   }

   public static Pointer Closure_b275bb3698bd9482(
      Tuple_org_rustlang_core_option_Option_MutRefcore_option_Option_core_cell_Cell_core_option_Option_thread_local_thread_id_Thread var0
   ) {
      Option_MutRefcore_option_Option_core_cell_Cell_core_option_Option_thread_local_thread_id_Thread var5 = var0.field0;
      Pointer var1 = __RUST_STD_INTERNAL_VAL$fdae8e654b9477a5$Static.__RUST_STD_INTERNAL_VAL;
      Option_MutRefcore_option_Option_core_cell_Cell_core_option_Option_thread_local_thread_id_Thread var6 = var5;
      Option_MutRefcore_option_Option_core_cell_Cell_core_option_Option_thread_local_thread_id_Thread var7 = (Option_MutRefcore_option_Option_core_cell_Cell_core_option_Option_thread_local_thread_id_Thread)Pointer.copyManagedValue(
         var6
      );
      var7 = var7;
      Closure_fff852e3be0243b9 var2 = new Closure_fff852e3be0243b9();
      return Mono_784.get$7841bcb4dc3a67a1(var1, var7, var2);
   }
}
