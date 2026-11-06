package thread_local.mono;

import org.rustlang.core.option.Option_MutRefi32;
import org.rustlang.runtime.Pointer;

public class Mono_d94 {
   public static Option_MutRefi32 next$d94f880a067a2500$relative(Pointer var0, long var1, long var3) {
      var0 = Pointer.materializeRelative(var0, var1, var3);
      var0 = var0.projectStructField(
         "thread_local/cached/CachedIterMut_i32", "inner", 0L, 40L, "thread_local/PointerCodec_thread_local_IterMut_of_i32_40bytes_8373888953"
      );
      return Mono_611.next$6115c36bbed499d1(var0);
   }

   public static Option_MutRefi32 next$d94f880a067a2500(Pointer var0) {
      return next$d94f880a067a2500$relative(var0, 0L, 0L);
   }
}
