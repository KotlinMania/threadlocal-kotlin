package thread_local.mono;

import org.rustlang.core.Tuple_Ptrorg_rustlang_core_cell_Cell_core_option_Option_thread_local_thread_id_Thread;
import org.rustlang.core.mono.Mono_0cd;
import org.rustlang.core.option.Option_thread_local_thread_id_Thread;
import org.rustlang.core.option.Option_thread_local_thread_id_Thread.None;
import org.rustlang.runtime.Pointer;

public class Mono_644 {
   public static void Closure_63ce051f2942be80(Tuple_Ptrorg_rustlang_core_cell_Cell_core_option_Option_thread_local_thread_id_Thread var0) {
      Pointer var4 = Pointer.materializeRelative(var0.field0, var0.field0$rcj$elementOffset, var0.field0$rcj$byteOffset);
      Option_thread_local_thread_id_Thread var1 = new None();
      var1 = var1;
      Mono_0cd.set$0cd7db7059e687ae(var4, var1);
   }
}
