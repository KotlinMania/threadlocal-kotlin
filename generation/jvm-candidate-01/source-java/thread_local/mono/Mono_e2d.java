package thread_local.mono;

import thread_local.IntoIter_i32;
import thread_local.ThreadLocal_i32;
import thread_local.cached.CachedIntoIter_i32;
import thread_local.cached.CachedThreadLocal_i32;

public class Mono_e2d {
   public static CachedIntoIter_i32 into_iter$e2d8492cac267d2d(CachedThreadLocal_i32 var0) {
      ThreadLocal_i32 var2 = var0.inner;
      IntoIter_i32 var3 = Mono_da5.into_iter$da59ff0fd065c41b(var2);
      IntoIter_i32 var4 = var3;
      return new CachedIntoIter_i32(var4);
   }
}
