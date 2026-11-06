package thread_local.mono;

import org.rustlang.core.result.Result_Refi32_Unit;
import org.rustlang.runtime.Pointer;
import thread_local.Closure_1396aaac4f34b104;
import threadlocal_jvm_probe.Closure_a93d91db702c4b91;

public class Mono_0dc {
   public static Pointer get_or$0dcd205b05ae8334$relative(Pointer var0, long var1, long var3, Closure_a93d91db702c4b91 var5) {
      var0 = Pointer.materializeRelative(var0, var1, var3);
      var5 = new Closure_a93d91db702c4b91();
      new Closure_1396aaac4f34b104(var5);
      var5 = new Closure_a93d91db702c4b91();
      Closure_1396aaac4f34b104 var11 = new Closure_1396aaac4f34b104(var5);
      Result_Refi32_Unit var12 = Mono_41e.get_or_try$41e00b207ad7e726(var0, var11);
      Result_Refi32_Unit var13 = var12;
      return Mono_379.unchecked_unwrap_ok$379fc9f66b6381b7(var13);
   }

   public static Pointer get_or$0dcd205b05ae8334(Pointer var0, Closure_a93d91db702c4b91 var1) {
      return get_or$0dcd205b05ae8334$relative(var0, 0L, 0L, var1);
   }
}
