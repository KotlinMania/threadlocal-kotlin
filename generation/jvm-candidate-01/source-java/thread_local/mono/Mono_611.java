package thread_local.mono;

import org.rustlang.core.mono.Mono_69b;
import org.rustlang.core.option.Option_MutRefi32;
import org.rustlang.core.option.Option_MutRefthread_local_Entry_i32;
import org.rustlang.runtime.Pointer;
import thread_local.Closure_eb645039637dbe3e;
import thread_local.IterMut_i32;

public class Mono_611 {
   public static Option_MutRefi32 next$6115c36bbed499d1$relative(Pointer var0, long var1, long var3) {
      var0 = Pointer.materializeRelative(var0, var1, var3);
      Pointer var5 = var0.projectStructField("thread_local/IterMut_i32", "raw", 8L, 32L, "thread_local/PointerCodec_thread_local_RawIter_32bytes_f90e0c2aa6");
      var0 = var0;
      String var6 = "thread_local/IterMut_i32";
      IterMut_i32 var11 = (IterMut_i32)var0.getObjectAs(var6);
      var11 = var11;
      Pointer var13 = Pointer.materializeRelative(var11.thread_local, var11.thread_local$rcj$elementOffset, var11.thread_local$rcj$byteOffset);
      Option_MutRefthread_local_Entry_i32 var14 = Mono_7c6.next_mut$7c6fe8fa3b86e509(var5, var13);
      Option_MutRefthread_local_Entry_i32 var15 = var14;
      Closure_eb645039637dbe3e var10 = new Closure_eb645039637dbe3e();
      return Mono_69b.map$69bfea5ed2480ac9(var15, var10);
   }

   public static Option_MutRefi32 next$6115c36bbed499d1(Pointer var0) {
      return next$6115c36bbed499d1$relative(var0, 0L, 0L);
   }
}
