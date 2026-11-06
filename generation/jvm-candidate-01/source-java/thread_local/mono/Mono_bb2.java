package thread_local.mono;

import org.rustlang.core.option.Option_Refi32;
import org.rustlang.runtime.Pointer;
import thread_local.Iter_i32;

public class Mono_bb2 {
   public static Option_Refi32 next$bb2d5cedd3a3adca$relative(Pointer var0, long var1, long var3) {
      var0 = Pointer.materializeRelative(var0, var1, var3);
      Pointer var5 = var0.projectStructField("thread_local/Iter_i32", "raw", 8L, 32L, "thread_local/PointerCodec_thread_local_RawIter_32bytes_f90e0c2aa6");
      var0 = var0;
      String var6 = "thread_local/Iter_i32";
      Iter_i32 var10 = (Iter_i32)var0.getObjectAs(var6);
      var10 = var10;
      Pointer var12 = Pointer.materializeRelative(var10.thread_local, var10.thread_local$rcj$elementOffset, var10.thread_local$rcj$byteOffset);
      return Mono_22d.next$22d8c19d887ff660(var5, var12);
   }

   public static Option_Refi32 next$bb2d5cedd3a3adca(Pointer var0) {
      return next$bb2d5cedd3a3adca$relative(var0, 0L, 0L);
   }
}
