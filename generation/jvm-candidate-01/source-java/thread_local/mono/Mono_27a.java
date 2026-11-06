package thread_local.mono;

import org.rustlang.runtime.Pointer;
import threadlocal_jvm_probe.Closure_f2877ad9a9eebfa3;

public class Mono_27a {
   public static Pointer get_or$27a6104b285fbbb9$relative(Pointer var0, long var1, long var3, Closure_f2877ad9a9eebfa3 var5) {
      var0 = Pointer.materializeRelative(var0, var1, var3);
      var0 = var0.projectStructField(
         "thread_local/cached/CachedThreadLocal_i32", "inner", 0L, 512L, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc"
      );
      var5 = new Closure_f2877ad9a9eebfa3();
      var5 = var5;
      var5 = (Closure_f2877ad9a9eebfa3)Pointer.copyManagedValue(var5);
      var5 = var5;
      return Mono_358.get_or$358333352c4ac464(var0, var5);
   }

   public static Pointer get_or$27a6104b285fbbb9(Pointer var0, Closure_f2877ad9a9eebfa3 var1) {
      return get_or$27a6104b285fbbb9$relative(var0, 0L, 0L, var1);
   }
}
