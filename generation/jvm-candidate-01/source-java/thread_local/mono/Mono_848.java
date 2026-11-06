package thread_local.mono;

import org.rustlang.runtime.Pointer;
import thread_local.IterMut_i32;

public class Mono_848 {
   public static IterMut_i32 into_iter$848a34c3bd549b56$relative(Pointer var0, long var1, long var3) {
      var0 = Pointer.materializeRelative(var0, var1, var3);
      return Mono_97a.iter_mut$97a3aed9ea8876ca(var0);
   }

   public static IterMut_i32 into_iter$848a34c3bd549b56(Pointer var0) {
      return into_iter$848a34c3bd549b56$relative(var0, 0L, 0L);
   }
}
