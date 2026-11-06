package thread_local.mono;

import org.rustlang.core.result.Result_Refi32_Unit;
import org.rustlang.runtime.Pointer;
import thread_local.Closure_a7ee33d39c48864b;
import threadlocal_jvm_probe.Closure_6d2b31d95fe29559;

public class Mono_650 {
   public static Pointer get_or$650c4793ff7887ca$relative(Pointer var0, long var1, long var3, Closure_6d2b31d95fe29559 var5) {
      var0 = Pointer.materializeRelative(var0, var1, var3);
      var5 = new Closure_6d2b31d95fe29559();
      new Closure_a7ee33d39c48864b(var5);
      var5 = new Closure_6d2b31d95fe29559();
      Closure_a7ee33d39c48864b var11 = new Closure_a7ee33d39c48864b(var5);
      Result_Refi32_Unit var12 = Mono_ded.get_or_try$ded45a1603b24ff0(var0, var11);
      Result_Refi32_Unit var13 = var12;
      return Mono_379.unchecked_unwrap_ok$379fc9f66b6381b7(var13);
   }

   public static Pointer get_or$650c4793ff7887ca(Pointer var0, Closure_6d2b31d95fe29559 var1) {
      return get_or$650c4793ff7887ca$relative(var0, 0L, 0L, var1);
   }
}
