package thread_local.mono;

import org.rustlang.runtime.Pointer;

public class Mono_311 {
   public static Pointer get_or_default$311576e6b87bd0f5$relative(Pointer var0, long var1, long var3) {
      var0 = Pointer.materializeRelative(var0, var1, var3);
      return Mono_5ef.get_or$5ef977f5c7fc3cbb(var0);
   }

   public static Pointer get_or_default$311576e6b87bd0f5(Pointer var0) {
      return get_or_default$311576e6b87bd0f5$relative(var0, 0L, 0L);
   }
}
