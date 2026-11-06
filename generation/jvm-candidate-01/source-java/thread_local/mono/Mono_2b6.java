package thread_local.mono;

import org.rustlang.core.Tuple_u64_org_rustlang_core_option_Option_usize;
import org.rustlang.runtime.Pointer;
import thread_local.Iter_i32;

public class Mono_2b6 {
   public static Tuple_u64_org_rustlang_core_option_Option_usize size_hint$2b642d6f7b847324$relative(Pointer var0, long var1, long var3) {
      var0 = Pointer.materializeRelative(var0, var1, var3);
      Pointer var5 = var0.projectStructField("thread_local/Iter_i32", "raw", 8L, 32L, "thread_local/PointerCodec_thread_local_RawIter_32bytes_f90e0c2aa6");
      var0 = var0;
      String var6 = "thread_local/Iter_i32";
      Iter_i32 var10 = (Iter_i32)var0.getObjectAs(var6);
      var10 = var10;
      Pointer var12 = Pointer.materializeRelative(var10.thread_local, var10.thread_local$rcj$elementOffset, var10.thread_local$rcj$byteOffset);
      return Mono_356.size_hint$35660d1c100e3ec9(var5, var12);
   }

   public static Tuple_u64_org_rustlang_core_option_Option_usize size_hint$2b642d6f7b847324(Pointer var0) {
      return size_hint$2b642d6f7b847324$relative(var0, 0L, 0L);
   }
}
