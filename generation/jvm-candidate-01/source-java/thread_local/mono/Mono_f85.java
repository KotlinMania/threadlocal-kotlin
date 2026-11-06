package thread_local.mono;

import org.rustlang.runtime.Pointer;

public class Mono_f85 {
   public static void clear$f8574cee548ed0af$relative(Pointer var0, long var1, long var3) {
      var0 = Pointer.materializeRelative(var0, var1, var3);
      var0 = var0.projectStructField(
         "thread_local/cached/CachedThreadLocal_i32", "inner", 0L, 512L, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc"
      );
      Mono_0d7.clear$0d795785de6b9a3b(var0);
   }

   public static void clear$f8574cee548ed0af(Pointer var0) {
      clear$f8574cee548ed0af$relative(var0, 0L, 0L);
   }
}
