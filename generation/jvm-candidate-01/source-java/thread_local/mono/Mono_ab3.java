package thread_local.mono;

import org.rustlang.runtime.Pointer;

public class Mono_ab3 {
   public static Pointer get_or_default$ab34643c012fd504$relative(Pointer var0, long var1, long var3) {
      var0 = Pointer.materializeRelative(var0, var1, var3);
      return Mono_a22.get_or$a225181ddc273ad1(var0);
   }

   public static Pointer get_or_default$ab34643c012fd504(Pointer var0) {
      return get_or_default$ab34643c012fd504$relative(var0, 0L, 0L);
   }
}
