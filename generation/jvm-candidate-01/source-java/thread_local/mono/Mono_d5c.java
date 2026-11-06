package thread_local.mono;

import org.rustlang.core.option.Option_Refi32;
import org.rustlang.runtime.Pointer;
import thread_local._rj_c_7468726561645f6964;
import thread_local.thread_id.Thread;

public class Mono_d5c {
   public static Option_Refi32 get$d5c2989ec7628894$relative(Pointer var0, long var1, long var3) {
      var0 = Pointer.materializeRelative(var0, var1, var3);
      Thread var5 = _rj_c_7468726561645f6964.get();
      var0 = var0;
      var5 = var5;
      return Mono_dee.get_inner$deee656b5ea6e8b5(var0, var5);
   }

   public static Option_Refi32 get$d5c2989ec7628894(Pointer var0) {
      return get$d5c2989ec7628894$relative(var0, 0L, 0L);
   }
}
