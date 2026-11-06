package thread_local.mono;

import org.rustlang.core.Tuple_Ptrthread_local_thread_id_ThreadGuard;
import org.rustlang.core.mono.Mono_cef;
import org.rustlang.runtime.Pointer;
import thread_local.Closure_1d613c4c37d881a7;

public class Mono_e5a {
   public static void Closure_1d613c4c37d881a7(Closure_1d613c4c37d881a7 var0, Tuple_Ptrthread_local_thread_id_ThreadGuard var1) {
      Pointer var7 = Pointer.materializeRelative(var1.field0, var1.field0$rcj$elementOffset, var1.field0$rcj$byteOffset);
      Pointer var8 = var7.projectStructField(
         "thread_local/thread_id/ThreadGuard", "id", 0L, 8L, "org/rustlang/core/cell/PointerCodec_core_cell_Cell_of_usize_8bytes_9b1390268c"
      );
      Pointer var6 = Pointer.materializeRelative(var0.arg0, var0.arg0$rcj$elementOffset, var0.arg0$rcj$byteOffset);
      long var2 = var6.getI64();
      var2 = var2;
      var2 = var2;
      Mono_cef.set$cef39895eb2c8d21(var8, var2);
   }
}
