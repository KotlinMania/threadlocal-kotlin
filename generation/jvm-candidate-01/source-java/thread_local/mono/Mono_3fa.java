package thread_local.mono;

import org.rustlang.runtime.Pointer;
import thread_local.Iter_i32;
import thread_local.RawIter;
import thread_local.thread_local;

public class Mono_3fa {
   public static Iter_i32 iter$3fa1352d063bdd82$relative(Pointer var0, long var1, long var3) {
      var0 = Pointer.materializeRelative(var0, var1, var3);
      RawIter var5 = thread_local.new$76da5e3022d0afa1();
      var0 = var0;
      var5 = var5;
      return new Iter_i32(var0, var5);
   }

   public static Iter_i32 iter$3fa1352d063bdd82(Pointer var0) {
      return iter$3fa1352d063bdd82$relative(var0, 0L, 0L);
   }
}
