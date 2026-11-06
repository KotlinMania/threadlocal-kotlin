package thread_local.mono;

import org.rustlang.core.Tuple_u64_org_rustlang_core_option_Option_usize;
import org.rustlang.runtime.Pointer;

public class Mono_177 {
   public static Tuple_u64_org_rustlang_core_option_Option_usize size_hint$177f3976fa4daa09$relative(Pointer var0, long var1, long var3) {
      var0 = Pointer.materializeRelative(var0, var1, var3);
      Pointer var5 = var0.projectStructField("thread_local/IntoIter_i32", "raw", 512L, 32L, "thread_local/PointerCodec_thread_local_RawIter_32bytes_f90e0c2aa6");
      var0 = var0.projectStructField(
         "thread_local/IntoIter_i32", "thread_local", 0L, 512L, "thread_local/PointerCodec_thread_local_ThreadLocal_of_i32_512bytes_27428909dc"
      );
      return Mono_7d0.size_hint_frozen$7d03b7d937a08307(var5, var0);
   }

   public static Tuple_u64_org_rustlang_core_option_Option_usize size_hint$177f3976fa4daa09(Pointer var0) {
      return size_hint$177f3976fa4daa09$relative(var0, 0L, 0L);
   }
}
