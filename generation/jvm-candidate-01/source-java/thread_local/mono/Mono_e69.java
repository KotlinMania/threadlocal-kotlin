package thread_local.mono;

import org.rustlang.core.option.Option_i32;
import org.rustlang.runtime.Pointer;

public class Mono_e69 {
   public static Option_i32 next$e69969933e54fd94$relative(Pointer var0, long var1, long var3) {
      var0 = Pointer.materializeRelative(var0, var1, var3);
      var0 = var0.projectStructField(
         "thread_local/cached/CachedIntoIter_i32", "inner", 0L, 544L, "thread_local/PointerCodec_thread_local_IntoIter_of_i32_544bytes_956ff529f9"
      );
      return Mono_660.next$660cd2a81887648d(var0);
   }

   public static Option_i32 next$e69969933e54fd94(Pointer var0) {
      return next$e69969933e54fd94$relative(var0, 0L, 0L);
   }
}
