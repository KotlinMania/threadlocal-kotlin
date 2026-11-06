package thread_local.mono;

import org.rustlang.core.result.Result_Refi32_Unit;
import org.rustlang.runtime.Pointer;
import thread_local.Closure_725caa66ec67483c;
import threadlocal_jvm_probe.Closure_f2877ad9a9eebfa3;

public class Mono_358 {
   public static Pointer get_or$358333352c4ac464$relative(Pointer var0, long var1, long var3, Closure_f2877ad9a9eebfa3 var5) {
      var0 = Pointer.materializeRelative(var0, var1, var3);
      var5 = new Closure_f2877ad9a9eebfa3();
      new Closure_725caa66ec67483c(var5);
      var5 = new Closure_f2877ad9a9eebfa3();
      Closure_725caa66ec67483c var11 = new Closure_725caa66ec67483c(var5);
      Result_Refi32_Unit var12 = Mono_ec5.get_or_try$ec55b9aab7b8653e(var0, var11);
      Result_Refi32_Unit var13 = var12;
      return Mono_379.unchecked_unwrap_ok$379fc9f66b6381b7(var13);
   }

   public static Pointer get_or$358333352c4ac464(Pointer var0, Closure_f2877ad9a9eebfa3 var1) {
      return get_or$358333352c4ac464$relative(var0, 0L, 0L, var1);
   }
}
