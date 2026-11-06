package thread_local.mono;

import org.rustlang.core.option.Option_Refi32;
import org.rustlang.runtime.Pointer;

public class Mono_132 {
   public static Option_Refi32 get$132510163cb0f5fd$relative(Pointer var0, long var1, long var3) {
      var0 = Pointer.materializeRelative(var0, var1, var3);
      var0 = var0.projectStructField(
         "thread_local/cached/CachedThreadLocal_i32", "inner", 0L, 512L, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc"
      );
      return Mono_d5c.get$d5c2989ec7628894(var0);
   }

   public static Option_Refi32 get$132510163cb0f5fd(Pointer var0) {
      return get$132510163cb0f5fd$relative(var0, 0L, 0L);
   }
}
