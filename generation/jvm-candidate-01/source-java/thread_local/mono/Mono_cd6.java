package thread_local.mono;

import org.rustlang.runtime.Pointer;
import thread_local.IterMut_i32;
import thread_local.cached.CachedIterMut_i32;

public class Mono_cd6 {
   public static CachedIterMut_i32 iter_mut$cd6f40a8479f17b4$relative(Pointer var0, long var1, long var3) {
      var0 = Pointer.materializeRelative(var0, var1, var3);
      var0 = var0.projectStructField(
         "thread_local/cached/CachedThreadLocal_i32", "inner", 0L, 512L, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc"
      );
      IterMut_i32 var8 = Mono_97a.iter_mut$97a3aed9ea8876ca(var0);
      IterMut_i32 var9 = var8;
      return new CachedIterMut_i32(var9);
   }

   public static CachedIterMut_i32 iter_mut$cd6f40a8479f17b4(Pointer var0) {
      return iter_mut$cd6f40a8479f17b4$relative(var0, 0L, 0L);
   }
}
