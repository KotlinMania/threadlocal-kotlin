package thread_local.mono;

import org.rustlang.core.result.Result_Refi32_Unit;
import org.rustlang.runtime.Pointer;
import thread_local.Closure_ba0f57d9a9284cf5;
import threadlocal_jvm_probe.Closure_0528cb93781be652;

public class Mono_408 {
   public static Pointer get_or$408fe4b147b90125$relative(Pointer var0, long var1, long var3, Closure_0528cb93781be652 var5) {
      var0 = Pointer.materializeRelative(var0, var1, var3);
      var5 = new Closure_0528cb93781be652();
      new Closure_ba0f57d9a9284cf5(var5);
      var5 = new Closure_0528cb93781be652();
      Closure_ba0f57d9a9284cf5 var11 = new Closure_ba0f57d9a9284cf5(var5);
      Result_Refi32_Unit var12 = Mono_e39.get_or_try$e399e93e55200ed6(var0, var11);
      Result_Refi32_Unit var13 = var12;
      return Mono_379.unchecked_unwrap_ok$379fc9f66b6381b7(var13);
   }

   public static Pointer get_or$408fe4b147b90125(Pointer var0, Closure_0528cb93781be652 var1) {
      return get_or$408fe4b147b90125$relative(var0, 0L, 0L, var1);
   }
}
