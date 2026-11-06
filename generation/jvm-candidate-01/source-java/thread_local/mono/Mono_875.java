package thread_local.mono;

import org.rustlang.core.Tuple_Ptrorg_rustlang_core_cell_Cell_core_option_Option_thread_local_thread_id_Thread;
import org.rustlang.core.mono.Mono_fb7;
import org.rustlang.core.option.Option_thread_local_thread_id_Thread;
import org.rustlang.core.option.Option_thread_local_thread_id_Thread.Some;
import org.rustlang.runtime.Pointer;
import thread_local._rj_c_7468726561645f6964;
import thread_local.thread_id.Thread;

public class Mono_875 {
   public static Thread Closure_483d68dab6e326be(Tuple_Ptrorg_rustlang_core_cell_Cell_core_option_Option_thread_local_thread_id_Thread var0) {
      Pointer var8 = Pointer.materializeRelative(var0.field0, var0.field0$rcj$elementOffset, var0.field0$rcj$byteOffset);
      Some var1 = Mono_fb7.get$fb7fe610d91df1b7(var8);
      Option_thread_local_thread_id_Thread var2 = var1;
      long var3 = Option_thread_local_thread_id_Thread._unionDiscriminant(var2);
      Thread var22;
      if (var3 != 1L) {
         if (var3 != 0L) {
            String var23 = "Unreachable code reached";
            RuntimeException var24 = new RuntimeException(var23);
            throw var24;
         }

         Pointer var9 = var8;
         Thread var10 = _rj_c_7468726561645f6964.get_slow(var9);
         Thread var11 = var10;
         var22 = var11;
      } else {
         var1 = var1;
         var1 = (Some)var1;
         Thread var14 = var1.value;
         Thread var15 = var14;
         Thread threadx = (Thread)Pointer.copyManagedValue(var15);
         threadx = threadx;
         threadx = threadx;
         threadx = (Thread)Pointer.copyManagedValue(threadx);
         threadx = threadx;
         threadx = threadx;
         var22 = threadx;
      }

      return var22;
   }
}
