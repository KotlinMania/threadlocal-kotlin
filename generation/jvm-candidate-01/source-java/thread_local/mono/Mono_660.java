package thread_local.mono;

import org.rustlang.core.mono.Mono_0ed;
import org.rustlang.core.option.Option_MutRefthread_local_Entry_i32;
import org.rustlang.core.option.Option_i32;
import org.rustlang.runtime.Pointer;
import thread_local.Closure_2743e0ba66dc2141;

public class Mono_660 {
   public static Option_i32 next$660cd2a81887648d$relative(Pointer var0, long var1, long var3) {
      var0 = Pointer.materializeRelative(var0, var1, var3);
      Pointer var5 = var0.projectStructField("thread_local/IntoIter_i32", "raw", 512L, 32L, "thread_local/PointerCodec_thread_local_RawIter_32bytes_f90e0c2aa6");
      var0 = var0.projectStructField(
         "thread_local/IntoIter_i32", "thread_local", 0L, 512L, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc"
      );
      Option_MutRefthread_local_Entry_i32 var9 = Mono_7c6.next_mut$7c6fe8fa3b86e509(var5, var0);
      Option_MutRefthread_local_Entry_i32 var10 = var9;
      Closure_2743e0ba66dc2141 var11 = new Closure_2743e0ba66dc2141();
      return Mono_0ed.map$0ed1e32f0524267e(var10, var11);
   }

   public static Option_i32 next$660cd2a81887648d(Pointer var0) {
      return next$660cd2a81887648d$relative(var0, 0L, 0L);
   }
}
