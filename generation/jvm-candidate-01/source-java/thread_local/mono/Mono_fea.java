package thread_local.mono;

import org.rustlang.core.result.Result_Refi32_RefStr;
import org.rustlang.runtime.Pointer;
import threadlocal_jvm_probe.Closure_fac561dba6447bf5;

public class Mono_fea {
   public static Result_Refi32_RefStr get_or_try$feafc0e293cbbad6$relative(Pointer var0, long var1, long var3, Closure_fac561dba6447bf5 var5) {
      var0 = Pointer.materializeRelative(var0, var1, var3);
      var0 = var0.projectStructField(
         "thread_local/cached/CachedThreadLocal_i32", "inner", 0L, 512L, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc"
      );
      var5 = new Closure_fac561dba6447bf5();
      var5 = var5;
      var5 = (Closure_fac561dba6447bf5)Pointer.copyManagedValue(var5);
      var5 = var5;
      return Mono_e6b.get_or_try$e6b3bae3956ed04e(var0, var5);
   }

   public static Result_Refi32_RefStr get_or_try$feafc0e293cbbad6(Pointer var0, Closure_fac561dba6447bf5 var1) {
      return get_or_try$feafc0e293cbbad6$relative(var0, 0L, 0L, var1);
   }
}
