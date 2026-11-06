package thread_local.mono;

import org.rustlang.core.result.Result_Refi32_Unit;
import org.rustlang.runtime.Pointer;
import thread_local.Closure_b3ae6de6e859fd10;

public class Mono_5ef {
   public static Pointer get_or$5ef977f5c7fc3cbb$relative(Pointer var0, long var1, long var3) {
      var0 = Pointer.materializeRelative(var0, var1, var3);
      new Closure_b3ae6de6e859fd10();
      Closure_b3ae6de6e859fd10 var5 = new Closure_b3ae6de6e859fd10();
      Result_Refi32_Unit var8 = Mono_c9a.get_or_try$c9a58c29864aa788(var0, var5);
      Result_Refi32_Unit var9 = var8;
      return Mono_379.unchecked_unwrap_ok$379fc9f66b6381b7(var9);
   }

   public static Pointer get_or$5ef977f5c7fc3cbb(Pointer var0) {
      return get_or$5ef977f5c7fc3cbb$relative(var0, 0L, 0L);
   }
}
