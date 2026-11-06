package thread_local.mono;

import org.rustlang.runtime.Pointer;
import thread_local.cached.CachedIterMut_i32;

public class Mono_03f {
   public static CachedIterMut_i32 into_iter$03f0fffac6ad71d2$relative(Pointer var0, long var1, long var3) {
      var0 = Pointer.materializeRelative(var0, var1, var3);
      return Mono_cd6.iter_mut$cd6f40a8479f17b4(var0);
   }

   public static CachedIterMut_i32 into_iter$03f0fffac6ad71d2(Pointer var0) {
      return into_iter$03f0fffac6ad71d2$relative(var0, 0L, 0L);
   }
}
