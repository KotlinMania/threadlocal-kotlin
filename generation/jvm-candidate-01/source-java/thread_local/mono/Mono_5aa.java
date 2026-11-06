package thread_local.mono;

import org.rustlang.core.result.Result_Refi32_Unit;
import org.rustlang.runtime.Pointer;
import thread_local.Closure_442c63082686f80c;
import threadlocal_jvm_probe.Closure_0f8c1a2c99f24853;

public class Mono_5aa {
   public static Pointer get_or$5aa1bceb17247e59$relative(Pointer var0, long var1, long var3, Closure_0f8c1a2c99f24853 var5) {
      var0 = Pointer.materializeRelative(var0, var1, var3);
      var5 = new Closure_0f8c1a2c99f24853();
      new Closure_442c63082686f80c(var5);
      var5 = new Closure_0f8c1a2c99f24853();
      Closure_442c63082686f80c var11 = new Closure_442c63082686f80c(var5);
      Result_Refi32_Unit var12 = Mono_1f1.get_or_try$1f1debabe7d5a5cb(var0, var11);
      Result_Refi32_Unit var13 = var12;
      return Mono_379.unchecked_unwrap_ok$379fc9f66b6381b7(var13);
   }

   public static Pointer get_or$5aa1bceb17247e59(Pointer var0, Closure_0f8c1a2c99f24853 var1) {
      return get_or$5aa1bceb17247e59$relative(var0, 0L, 0L, var1);
   }
}
